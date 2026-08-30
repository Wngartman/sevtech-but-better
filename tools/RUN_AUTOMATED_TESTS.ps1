[CmdletBinding()]
param(
    [switch]$Online,
    [switch]$SkipCore,
    [string[]]$RuntimeLog = @()
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'RUN_AUTOMATED_TESTS.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Invoke-BoundedProcess.ps1')

$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$reports = Join-Path $repo 'build\reports'
$logs = Join-Path $repo 'build\logs'
New-Item -ItemType Directory -Force -Path (Join-Path $reports 'repository') | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $reports 'pack') | Out-Null
New-Item -ItemType Directory -Force -Path (Join-Path $reports 'progression') | Out-Null
New-Item -ItemType Directory -Force -Path $logs | Out-Null
$python = (Get-Command python -ErrorAction Stop).Source
& $python -c 'import sys; raise SystemExit(0 if sys.version_info >= (3, 11) else 2)'
if ($LASTEXITCODE -ne 0) {
    throw 'RUN_AUTOMATED_TESTS.ps1 requires Python 3.11 or newer.'
}

Write-Host 'Validating repository links, source hygiene, site syntax, and Gradle wrapper pins...'
Invoke-BoundedProcess -FilePath $python `
    -Arguments @((Join-Path $repo 'tools\validate_repository.py'), '--report', (Join-Path $reports 'repository\static.json')) `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'repository-validation' -TimeoutSeconds 120

Write-Host 'Parsing every KubeJS/LootJS source with the conservative Rhino grammar...'
Invoke-BoundedProcess -FilePath $python `
    -Arguments @((Join-Path $repo 'tools\validate_kubejs_scripts.py'), '--report', (Join-Path $reports 'pack\kubejs-rhino.json')) `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'kubejs-rhino-validation' -TimeoutSeconds 60

Write-Host 'Checking deterministic Stone Age generation, quest structure, stages, registry references, and bypass matrix...'
Invoke-BoundedProcess -FilePath $python `
    -Arguments @((Join-Path $repo 'tools\generate_stone_age_content.py'), '--check') `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'stone-age-generation-check' -TimeoutSeconds 60
Invoke-BoundedProcess -FilePath $python `
    -Arguments @((Join-Path $repo 'tools\validate_stone_age.py'), '--report', (Join-Path $reports 'progression\stone-age.json')) `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'stone-age-validation' -TimeoutSeconds 60

$runtimeLogInputs = @($RuntimeLog)
if ($runtimeLogInputs.Count -eq 0) {
    $runtimeLogInputs = @((Join-Path $repo 'pack\tests\fixtures\runtime-clean.txt'))
    Write-Host 'No owner runtime log supplied; executing the scanner against the committed clean fixture.'
}
else {
    Write-Host "Scanning $($runtimeLogInputs.Count) supplied runtime log(s) for fatal integration markers..."
}
$runtimeLogArguments = @((Join-Path $repo 'tools\scan_runtime_log.py'), '--report', (Join-Path $reports 'pack\runtime-log-scan.json')) + $runtimeLogInputs
Invoke-BoundedProcess -FilePath $python -Arguments $runtimeLogArguments `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'runtime-log-scan' -TimeoutSeconds 60

function Get-PackSourceFingerprint([string]$Root) {
    $resolvedRoot = (Resolve-Path -LiteralPath $Root).Path
    $fingerprint = @{}
    Get-ChildItem -LiteralPath $resolvedRoot -Recurse -File -Force | ForEach-Object {
        $relative = [System.IO.Path]::GetRelativePath($resolvedRoot, $_.FullName).Replace('\', '/')
        $fingerprint[$relative] = (Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash
    }
    return $fingerprint
}

function Assert-FingerprintEqual([hashtable]$Before, [hashtable]$After, [string]$Context) {
    if ($Before.Count -ne $After.Count) {
        throw "$Context changed the source file count."
    }
    foreach ($relative in $Before.Keys) {
        if (-not $After.ContainsKey($relative) -or $After[$relative] -ne $Before[$relative]) {
            throw "$Context mutated pack source: $relative"
        }
    }
}

Write-Host 'Validating the pinned Packwiz tool with an isolated real refresh and Modrinth export...'
$packwiz = & (Join-Path $PSScriptRoot 'Bootstrap-Packwiz.ps1')
$packwiz = $packwiz | Select-Object -Last 1
$sourcePack = Join-Path $repo 'pack'
$sourceBefore = Get-PackSourceFingerprint $sourcePack
$packwizValidation = Join-Path $repo ('build\.packwiz-validation-' + [guid]::NewGuid().ToString('N'))
$stagingPack = Join-Path $packwizValidation 'pack'
$packwizExport = Join-Path $packwizValidation 'packwiz-validation.mrpack'
New-Item -ItemType Directory -Path $stagingPack -Force | Out-Null
try {
    Get-ChildItem -LiteralPath $sourcePack -Force | ForEach-Object {
        Copy-Item -LiteralPath $_.FullName -Destination $stagingPack -Recurse -Force
    }
    Invoke-BoundedProcess -FilePath $packwiz `
        -Arguments @('--cache', (Join-Path $packwizValidation 'cache'), '--config', (Join-Path $packwizValidation 'packwiz.toml'), 'refresh') `
        -WorkingDirectory $stagingPack -LogDirectory $logs -LogName 'packwiz-isolated-refresh' -TimeoutSeconds 60
    Invoke-BoundedProcess -FilePath $packwiz `
        -Arguments @('--cache', (Join-Path $packwizValidation 'cache'), '--config', (Join-Path $packwizValidation 'packwiz.toml'), 'modrinth', 'export', '--output', $packwizExport) `
        -WorkingDirectory $stagingPack -LogDirectory $logs -LogName 'packwiz-isolated-export' -TimeoutSeconds 180
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'validate_packwiz_export.py'), '--repo', $repo, '--staging-pack', $stagingPack, '--export', $packwizExport, '--report', (Join-Path $reports 'pack\packwiz-export.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'packwiz-isolated-inspection' -TimeoutSeconds 60
    $sourceAfter = Get-PackSourceFingerprint $sourcePack
    Assert-FingerprintEqual $sourceBefore $sourceAfter 'Isolated Packwiz validation'
}
finally {
    if (Test-Path -LiteralPath $packwizValidation) {
        $resolvedValidation = (Resolve-Path -LiteralPath $packwizValidation).Path
        $resolvedBuild = (Resolve-Path -LiteralPath (Join-Path $repo 'build')).Path
        if (-not $resolvedValidation.StartsWith($resolvedBuild + [System.IO.Path]::DirectorySeparatorChar, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "Packwiz validation cleanup target escaped build root: $resolvedValidation"
        }
        Remove-Item -LiteralPath $resolvedValidation -Recurse -Force
    }
}

Write-Host 'Validating progression schema, DAG, gates, reachability, and classification report...'
Invoke-BoundedProcess -FilePath $python `
    -Arguments @((Join-Path $repo 'progression-spec\policy_validation.py'), '--report', (Join-Path $reports 'progression\unclassified.json')) `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'progression-validation' -TimeoutSeconds 60
Invoke-BoundedProcess -FilePath $python `
    -Arguments @('-m', 'unittest', 'discover', '-s', (Join-Path $repo 'progression-spec\tests'), '-p', 'test_*.py', '-v') `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'progression-tests' -TimeoutSeconds 60

Write-Host 'Validating Packwiz metadata, adapters, journal locks, and cross-layer recipes...'
$packReportName = if ($Online) { 'online.json' } else { 'static.json' }
$packLogName = if ($Online) { 'pack-validation-online' } else { 'pack-validation' }
$packArguments = @((Join-Path $repo 'tools\validate_pack.py'), '--report', (Join-Path $reports "pack\$packReportName"))
if ($Online) { $packArguments += '--online' }
Invoke-BoundedProcess -FilePath $python -Arguments $packArguments `
    -WorkingDirectory $repo -LogDirectory $logs -LogName $packLogName -TimeoutSeconds 180
Invoke-BoundedProcess -FilePath $python `
    -Arguments @('-m', 'unittest', 'discover', '-s', (Join-Path $repo 'pack\tests'), '-p', 'test_*.py', '-v') `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'pack-tests' -TimeoutSeconds 60

if (-not $SkipCore) {
    $core = Join-Path $repo 'core\sbb_core'
    $null = Assert-JavaMajorVersion -RequiredMajor 21 -Context 'Core Gradle tests'
    $gradleEnvironment = @{ 'GRADLE_USER_HOME' = (Join-Path $core '.gradle-user-home') }
    Invoke-BoundedProcess -FilePath (Join-Path $core 'gradlew.bat') `
        -Arguments @('--no-daemon', '--no-parallel', '--max-workers=2', 'test') `
        -WorkingDirectory $core -LogDirectory $logs -LogName 'core-unit-tests' -TimeoutSeconds 600 `
        -Environment $gradleEnvironment
}

Write-Host "Automated validation PASS (online=$([bool]$Online), core=$(-not [bool]$SkipCore))."
Write-Host 'No Minecraft client, dedicated server, or GameTest server was started.'
