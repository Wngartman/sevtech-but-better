[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$InstanceDirectory,
    [switch]$InstallNeoForge
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'OWNER_INSTALL_SERVER.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Invoke-BoundedProcess.ps1')

$manifestPath = Join-Path $PSScriptRoot 'server-manifest.json'
if (-not (Test-Path -LiteralPath $manifestPath -PathType Leaf)) {
    throw 'Run this owner-triggered script from an extracted SBB server preparation ZIP.'
}
$manifest = Get-Content -Raw -LiteralPath $manifestPath | ConvertFrom-Json
$target = [System.IO.Path]::GetFullPath($InstanceDirectory)
$targetRoot = [System.IO.Path]::GetPathRoot($target)
if ($target -eq $targetRoot -or [string]::IsNullOrWhiteSpace([System.IO.Path]::GetFileName($target))) {
    throw "Refusing broad server target: $target"
}
if (Test-Path -LiteralPath $target) {
    throw "Target already exists; choose a new empty path so no server data can be overwritten: $target"
}
$targetParent = Split-Path -Parent $target
New-Item -ItemType Directory -Force -Path $targetParent | Out-Null
$resolvedParent = (Resolve-Path -LiteralPath $targetParent).Path
$stage = Join-Path $resolvedParent ('.sbb-server-install-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $stage | Out-Null

function Get-Sha512([string]$Path) {
    return (Get-FileHash -Algorithm SHA512 -LiteralPath $Path).Hash.ToLowerInvariant()
}

function Copy-OwnedTree([string]$Name) {
    $source = Join-Path $PSScriptRoot $Name
    if (-not (Test-Path -LiteralPath $source)) { throw "Server preparation is missing $Name" }
    Copy-Item -LiteralPath $source -Destination (Join-Path $stage $Name) -Recurse
}

try {
    Copy-OwnedTree 'config'
    Copy-OwnedTree 'kubejs'
    Copy-OwnedTree 'mods'
    New-Item -ItemType Directory -Force -Path (Join-Path $stage 'logs') | Out-Null

    $coreFilename = [string]$manifest.first_party_core.filename
    if ([System.IO.Path]::GetFileName($coreFilename) -ne $coreFilename) {
        throw 'Server manifest contains an unsafe first-party core filename.'
    }
    $corePath = Join-Path (Join-Path $stage 'mods') $coreFilename
    if (-not (Test-Path -LiteralPath $corePath -PathType Leaf)) {
        throw "Server preparation is missing the first-party core: $coreFilename"
    }
    if ((Get-Item -LiteralPath $corePath).Length -ne [int64]$manifest.first_party_core.size) {
        throw "First-party core size mismatch: $coreFilename"
    }
    $coreSha256 = (Get-FileHash -Algorithm SHA256 -LiteralPath $corePath).Hash.ToLowerInvariant()
    if ($coreSha256 -ne $manifest.first_party_core.sha256) {
        throw "First-party core SHA-256 mismatch: $coreFilename"
    }

    foreach ($mod in $manifest.mods) {
        $destination = Join-Path (Join-Path $stage 'mods') $mod.filename
        Write-Host "Downloading and verifying $($mod.name) $($mod.filename)..."
        Invoke-WebRequest -UseBasicParsing -TimeoutSec 90 -Uri $mod.url -OutFile $destination
        if ((Get-Item -LiteralPath $destination).Length -ne [int64]$mod.size) {
            throw "Size mismatch for $($mod.filename)."
        }
        $actual = Get-Sha512 $destination
        if ($actual -ne $mod.sha512) {
            throw "SHA-512 mismatch for $($mod.filename)."
        }
    }

    $installer = Join-Path $stage 'neoforge-installer.jar'
    Invoke-WebRequest -UseBasicParsing -TimeoutSec 90 -Uri $manifest.loader_installer.url -OutFile $installer
    $installerHash = (Get-FileHash -Algorithm SHA256 -LiteralPath $installer).Hash.ToLowerInvariant()
    if ($installerHash -ne $manifest.loader_installer.sha256) {
        throw "NeoForge installer SHA-256 mismatch: $installerHash"
    }

    if ($InstallNeoForge) {
        $javaExecutable = Assert-JavaMajorVersion -RequiredMajor 21 -Context 'NeoForge dedicated-server installation'
        Invoke-BoundedProcess -FilePath $javaExecutable -Arguments @('-jar', $installer, '--installServer') `
            -WorkingDirectory $stage -LogDirectory (Join-Path $stage 'logs') -LogName 'neoforge-install' -TimeoutSeconds 600
    }

    Copy-Item -LiteralPath $manifestPath -Destination (Join-Path $stage 'server-manifest.json')
    $instanceMarker = [ordered]@{
        schema_version = 1
        marker = 'sevtech-but-better-managed-server'
        pack_version = [string]$manifest.version
        minecraft = [string]$manifest.target.minecraft
        neoforge = [string]$manifest.target.loader_version
        core = [ordered]@{
            filename = $coreFilename
            sha256 = $coreSha256
        }
    }
    $markerJson = $instanceMarker | ConvertTo-Json -Depth 4
    [System.IO.File]::WriteAllText(
        (Join-Path $stage '.sbb-server-instance.json'),
        $markerJson + "`n",
        [System.Text.UTF8Encoding]::new($false)
    )

    @"
SBB server files were downloaded and hash-verified.
Managed-instance marker: sevtech-but-better-managed-server
NeoForge installed: $([bool]$InstallNeoForge)
EULA accepted: false
Server started: false

The owner must review Mojang's EULA independently. This installer never writes eula.txt.
"@ | Set-Content -LiteralPath (Join-Path $stage 'INSTALL_STATUS.txt') -Encoding utf8NoBOM

    Move-Item -LiteralPath $stage -Destination $target
    Write-Host "Prepared server at $target"
    Write-Host 'No EULA was accepted and no server was started.'
}
catch {
    if (Test-Path -LiteralPath $stage) {
        $resolvedStage = (Resolve-Path -LiteralPath $stage).Path
        if (-not $resolvedStage.StartsWith($resolvedParent, [System.StringComparison]::OrdinalIgnoreCase)) {
            throw "Staging cleanup target escaped its parent: $resolvedStage"
        }
        Remove-Item -LiteralPath $resolvedStage -Recurse -Force
    }
    throw
}
