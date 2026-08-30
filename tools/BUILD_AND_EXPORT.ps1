[CmdletBinding()]
param(
    [switch]$SkipTests,
    [switch]$SkipCoreBuild,
    [switch]$Online,
    [string[]]$RuntimeLog = @()
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'BUILD_AND_EXPORT.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Invoke-BoundedProcess.ps1')

$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$buildRoot = Join-Path $repo 'build'
$logs = Join-Path $buildRoot 'logs'
$reports = Join-Path $buildRoot 'reports\artifacts'
$dist = Join-Path $repo 'dist'
$python = (Get-Command python -ErrorAction Stop).Source
& $python -c 'import sys; raise SystemExit(0 if sys.version_info >= (3, 11) else 2)'
if ($LASTEXITCODE -ne 0) {
    throw 'BUILD_AND_EXPORT.ps1 requires Python 3.11 or newer.'
}
New-Item -ItemType Directory -Force -Path $logs | Out-Null
New-Item -ItemType Directory -Force -Path $reports | Out-Null

if (-not $SkipTests) {
    $testArguments = @{}
    if ($Online) { $testArguments['Online'] = $true }
    if ($RuntimeLog.Count -gt 0) { $testArguments['RuntimeLog'] = $RuntimeLog }
    & (Join-Path $PSScriptRoot 'RUN_AUTOMATED_TESTS.ps1') @testArguments
}
else {
    Write-Host 'Unit/core tests skipped by request; mandatory static release gates still run.'
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'validate_repository.py'), '--report', (Join-Path $buildRoot 'reports\repository\static.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-repository-validation' -TimeoutSeconds 120
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'validate_kubejs_scripts.py'), '--report', (Join-Path $buildRoot 'reports\pack\kubejs-rhino.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-kubejs-rhino-validation' -TimeoutSeconds 60
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'generate_stone_age_content.py'), '--check') `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-stone-age-generation-check' -TimeoutSeconds 60
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'validate_stone_age.py'), '--report', (Join-Path $buildRoot 'reports\progression\stone-age.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-stone-age-validation' -TimeoutSeconds 60
    $runtimeLogInputs = @($RuntimeLog)
    if ($runtimeLogInputs.Count -eq 0) {
        $runtimeLogInputs = @((Join-Path $repo 'pack\tests\fixtures\runtime-clean.txt'))
    }
    $runtimeLogArguments = @((Join-Path $PSScriptRoot 'scan_runtime_log.py'), '--report', (Join-Path $buildRoot 'reports\pack\runtime-log-scan.json')) + $runtimeLogInputs
    Invoke-BoundedProcess -FilePath $python -Arguments $runtimeLogArguments `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-runtime-log-scan' -TimeoutSeconds 60
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $repo 'progression-spec\policy_validation.py'), '--report', (Join-Path $buildRoot 'reports\progression\unclassified.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-progression-validation' -TimeoutSeconds 60
    $packArguments = @((Join-Path $PSScriptRoot 'validate_pack.py'), '--report', (Join-Path $buildRoot 'reports\pack\static.json'))
    if ($Online) { $packArguments += '--online' }
    Invoke-BoundedProcess -FilePath $python -Arguments $packArguments `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'export-pack-validation' -TimeoutSeconds 180
}

$core = Join-Path $repo 'core\sbb_core'
$coreJar = Join-Path $core 'build\libs\sbb_core-0.0.2-prealpha.jar'
if (-not $SkipCoreBuild) {
    $null = Assert-JavaMajorVersion -RequiredMajor 21 -Context 'Core Gradle build'
    $gradleEnvironment = @{ 'GRADLE_USER_HOME' = (Join-Path $core '.gradle-user-home') }
    Invoke-BoundedProcess -FilePath (Join-Path $core 'gradlew.bat') `
        -Arguments @('--no-daemon', '--no-parallel', '--max-workers=2', 'build') `
        -WorkingDirectory $core -LogDirectory $logs -LogName 'core-build' -TimeoutSeconds 900 `
        -Environment $gradleEnvironment
}
if (-not (Test-Path -LiteralPath $coreJar -PathType Leaf)) {
    throw "First-party core artifact is missing: $coreJar"
}

if (Test-Path -LiteralPath $dist) {
    $allowedPatterns = @(
        '^SevTech-But-Better-[0-9]+\.[0-9]+\.[0-9]+-prealpha\.mrpack$',
        '^SevTech-But-Better-[0-9]+\.[0-9]+\.[0-9]+-prealpha-server\.zip$',
        '^sbb_core-[0-9]+\.[0-9]+\.[0-9]+-prealpha\.jar$',
        '^SHA256SUMS\.txt$'
    )
    $unexpected = @(Get-ChildItem -LiteralPath $dist -Force | Where-Object {
        $name = $_.Name
        -not ($allowedPatterns | Where-Object { $name -match $_ })
    })
    if ($unexpected.Count -gt 0) {
        throw "dist contains non-generated files; refusing to overwrite around them: $($unexpected.Name -join ', ')"
    }
}

$scratch = Join-Path $buildRoot ('.artifact-staging-' + [guid]::NewGuid().ToString('N'))
$first = Join-Path $scratch 'first'
$second = Join-Path $scratch 'second'
$distBackup = Join-Path $buildRoot ('.dist-backup-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Force -Path $first | Out-Null
New-Item -ItemType Directory -Force -Path $second | Out-Null
try {
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'build_artifacts.py'), '--repo', $repo, '--core-jar', $coreJar, '--output', $first, '--report', (Join-Path $reports 'first-build.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'artifact-build-first' -TimeoutSeconds 120
    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'build_artifacts.py'), '--repo', $repo, '--core-jar', $coreJar, '--output', $second, '--report', (Join-Path $reports 'second-build.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'artifact-build-second' -TimeoutSeconds 120

    foreach ($name in @('SevTech-But-Better-0.0.2-prealpha.mrpack', 'SevTech-But-Better-0.0.2-prealpha-server.zip', 'sbb_core-0.0.2-prealpha.jar', 'SHA256SUMS.txt')) {
        $firstHash = (Get-FileHash -Algorithm SHA256 -LiteralPath (Join-Path $first $name)).Hash
        $secondHash = (Get-FileHash -Algorithm SHA256 -LiteralPath (Join-Path $second $name)).Hash
        if ($firstHash -ne $secondHash) {
            throw "Determinism check failed for $name."
        }
    }

    Invoke-BoundedProcess -FilePath $python `
        -Arguments @((Join-Path $PSScriptRoot 'inspect_artifacts.py'), '--repo', $repo, '--dist', $first, '--report', (Join-Path $reports 'verified-staging-inspection.json')) `
        -WorkingDirectory $repo -LogDirectory $logs -LogName 'artifact-staging-inspection' -TimeoutSeconds 120

    $verifiedInspection = Get-Content -Raw -LiteralPath (Join-Path $reports 'verified-staging-inspection.json') | ConvertFrom-Json
    if (Test-Path -LiteralPath $distBackup) {
        throw "Unexpected artifact-promotion backup already exists: $distBackup"
    }
    if (Test-Path -LiteralPath $dist) {
        Move-Item -LiteralPath $dist -Destination $distBackup
    }
    try {
        # Promote the complete already-inspected directory in one rename. Never write
        # individual new files into an existing dist directory.
        Move-Item -LiteralPath $first -Destination $dist
        Invoke-BoundedProcess -FilePath $python `
            -Arguments @((Join-Path $PSScriptRoot 'inspect_artifacts.py'), '--repo', $repo, '--dist', $dist, '--report', (Join-Path $reports 'inspection.json')) `
            -WorkingDirectory $repo -LogDirectory $logs -LogName 'artifact-inspection' -TimeoutSeconds 120
        $finalInspection = Get-Content -Raw -LiteralPath (Join-Path $reports 'inspection.json') | ConvertFrom-Json
        foreach ($name in @('SevTech-But-Better-0.0.2-prealpha.mrpack', 'SevTech-But-Better-0.0.2-prealpha-server.zip', 'sbb_core-0.0.2-prealpha.jar', 'SHA256SUMS.txt')) {
            if ($verifiedInspection.artifacts.$name.sha256 -ne $finalInspection.artifacts.$name.sha256) {
                throw "Final dist hash differs from the verified staging build: $name"
            }
        }
        if (Test-Path -LiteralPath $distBackup) {
            Move-Item -LiteralPath $distBackup -Destination (Join-Path $scratch 'previous-dist')
        }
    }
    catch {
        if (Test-Path -LiteralPath $dist) {
            Move-Item -LiteralPath $dist -Destination (Join-Path $scratch 'failed-promotion')
        }
        if (Test-Path -LiteralPath $distBackup) {
            Move-Item -LiteralPath $distBackup -Destination $dist
        }
        throw
    }
}
finally {
    if ((Test-Path -LiteralPath $distBackup) -and -not (Test-Path -LiteralPath $dist)) {
        Move-Item -LiteralPath $distBackup -Destination $dist
    }
    if (Test-Path -LiteralPath $scratch) {
        $resolvedScratch = (Resolve-Path -LiteralPath $scratch).Path
        $resolvedBuild = (Resolve-Path -LiteralPath $buildRoot).Path
        if (-not $resolvedScratch.StartsWith($resolvedBuild, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "Scratch cleanup target escaped build root: $resolvedScratch"
        }
        Remove-Item -LiteralPath $resolvedScratch -Recurse -Force
    }
}

$inspection = Get-Content -Raw -LiteralPath (Join-Path $reports 'inspection.json') | ConvertFrom-Json
Write-Host 'Deterministic export PASS. SHA-256:'
foreach ($name in @('SevTech-But-Better-0.0.2-prealpha.mrpack', 'SevTech-But-Better-0.0.2-prealpha-server.zip', 'sbb_core-0.0.2-prealpha.jar')) {
    Write-Host "  $($inspection.artifacts.$name.sha256)  $name"
}
Write-Host 'No third-party JAR was bundled. No client/server was launched and no EULA was accepted.'
