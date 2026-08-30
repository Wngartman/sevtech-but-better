[CmdletBinding()]
param(
    [string]$Destination
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'PREPARE_MANUAL_INSTANCE.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Invoke-BoundedProcess.ps1')

$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$dist = Join-Path $repo 'dist'
$reports = Join-Path $repo 'build\reports\artifacts'
$logs = Join-Path $repo 'build\logs'
$python = (Get-Command python -ErrorAction Stop).Source
& $python -c 'import sys; raise SystemExit(0 if sys.version_info >= (3, 11) else 2)'
if ($LASTEXITCODE -ne 0) {
    throw 'PREPARE_MANUAL_INSTANCE.ps1 requires Python 3.11 or newer.'
}
if ([string]::IsNullOrWhiteSpace($Destination)) {
    $Destination = Join-Path $repo 'build\manual-instance'
}
$target = [System.IO.Path]::GetFullPath($Destination)
$targetRoot = [System.IO.Path]::GetPathRoot($target)
if ($target -eq $targetRoot -or [string]::IsNullOrWhiteSpace([System.IO.Path]::GetFileName($target))) {
    throw "Refusing broad manual-instance target: $target"
}
if (Test-Path -LiteralPath $target) {
    throw "Destination already exists; choose a new path so manual evidence is never overwritten: $target"
}

Invoke-BoundedProcess -FilePath $python `
    -Arguments @((Join-Path $PSScriptRoot 'inspect_artifacts.py'), '--repo', $repo, '--dist', $dist, '--report', (Join-Path $reports 'inspection.json')) `
    -WorkingDirectory $repo -LogDirectory $logs -LogName 'manual-prep-inspection' -TimeoutSeconds 120

$targetParent = Split-Path -Parent $target
New-Item -ItemType Directory -Force -Path $targetParent | Out-Null
$resolvedParent = (Resolve-Path -LiteralPath $targetParent).Path
$stage = Join-Path $resolvedParent ('.sbb-manual-stage-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $stage | Out-Null
try {
    foreach ($name in @(
        'SevTech-But-Better-0.0.2-prealpha.mrpack',
        'SevTech-But-Better-0.0.2-prealpha-server.zip',
        'sbb_core-0.0.2-prealpha.jar',
        'SHA256SUMS.txt'
    )) {
        Copy-Item -LiteralPath (Join-Path $dist $name) -Destination (Join-Path $stage $name)
    }
    Copy-Item -LiteralPath (Join-Path $PSScriptRoot 'MANUAL_INSTANCE_CHECKLIST.md') -Destination (Join-Path $stage 'MANUAL_INSTANCE_CHECKLIST.md')
    Copy-Item -LiteralPath (Join-Path $reports 'inspection.json') -Destination (Join-Path $stage 'artifact-inspection.json')
    Move-Item -LiteralPath $stage -Destination $target
}
catch {
    if (Test-Path -LiteralPath $stage) {
        $resolvedStage = (Resolve-Path -LiteralPath $stage).Path
        if (-not $resolvedStage.StartsWith($resolvedParent, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "Manual staging cleanup target escaped its parent: $resolvedStage"
        }
        Remove-Item -LiteralPath $resolvedStage -Recurse -Force
    }
    throw
}

Write-Host "Manual acceptance bundle prepared at $target"
Write-Host 'Nothing was imported or launched; no server was executed and no EULA was accepted.'
