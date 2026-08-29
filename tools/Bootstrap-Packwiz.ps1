[CmdletBinding()]
param(
    [switch]$Offline
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'Bootstrap-Packwiz.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'

$lockPath = Join-Path $PSScriptRoot 'packwiz-toolchain.lock.json'
$binDir = Join-Path $PSScriptRoot '.bin'
$exePath = Join-Path $binDir 'packwiz.exe'
$archivePath = Join-Path $binDir 'packwiz-windows-x64.zip'
$lock = Get-Content -Raw -LiteralPath $lockPath | ConvertFrom-Json

function Get-Sha256([string]$Path) {
    return (Get-FileHash -Algorithm SHA256 -LiteralPath $Path).Hash.ToLowerInvariant()
}

New-Item -ItemType Directory -Force -Path $binDir | Out-Null

if (Test-Path -LiteralPath $exePath) {
    $actual = Get-Sha256 $exePath
    if ($actual -eq $lock.executable_sha256) {
        Write-Output $exePath
        exit 0
    }
    throw "Existing project-local Packwiz binary has unexpected SHA-256: $actual"
}

if ($Offline) {
    throw "Packwiz is not cached at $exePath and -Offline was requested."
}

Write-Host "Downloading pinned Packwiz Actions artifact for commit $($lock.commit)..."
$downloaded = $false
$downloadErrors = @()
foreach ($uri in @($lock.official_download_url, $lock.fallback_download_url)) {
    try {
        $headers = @{ 'Accept' = 'application/vnd.github+json'; 'User-Agent' = 'sbb-packwiz-bootstrap/0.0.1' }
        if ($uri -eq $lock.official_download_url -and -not [string]::IsNullOrWhiteSpace($env:GITHUB_TOKEN)) {
            $headers['Authorization'] = "Bearer $($env:GITHUB_TOKEN)"
        }
        Invoke-WebRequest -UseBasicParsing -TimeoutSec 60 -Headers $headers -Uri $uri -OutFile $archivePath
        $downloaded = $true
        break
    }
    catch {
        $downloadErrors += "$uri -> $($_.Exception.Message)"
    }
}
if (-not $downloaded) {
    throw "Pinned Packwiz artifact could not be downloaded. The GitHub Actions artifact may have expired. $($downloadErrors -join ' | ')"
}
$archiveHash = Get-Sha256 $archivePath
if ($archiveHash -ne $lock.archive_sha256) {
    Remove-Item -LiteralPath $archivePath -Force
    throw "Packwiz archive SHA-256 mismatch. Expected $($lock.archive_sha256), got $archiveHash."
}

Expand-Archive -LiteralPath $archivePath -DestinationPath $binDir -Force
Remove-Item -LiteralPath $archivePath -Force
if (-not (Test-Path -LiteralPath $exePath)) {
    throw 'Pinned Packwiz artifact did not contain packwiz.exe.'
}
$exeHash = Get-Sha256 $exePath
if ($exeHash -ne $lock.executable_sha256) {
    Remove-Item -LiteralPath $exePath -Force
    throw "Packwiz executable SHA-256 mismatch. Expected $($lock.executable_sha256), got $exeHash."
}

Write-Output $exePath
