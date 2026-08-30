[CmdletBinding()]
param(
    [ValidateRange(60, 3600)][int]$TimeoutSeconds = 900
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'OWNER_RUN_GAMETESTS.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Invoke-BoundedProcess.ps1')

$repo = (Resolve-Path -LiteralPath (Join-Path $PSScriptRoot '..')).Path
$core = Join-Path $repo 'core\sbb_core'
$gradle = Join-Path $core 'gradlew.bat'
if (-not (Test-Path -LiteralPath $gradle -PathType Leaf)) {
    throw "Gradle wrapper not found: $gradle"
}

Write-Host 'OWNER action: this runs the NeoForge GameTest server. It does not accept the EULA.'
$null = Assert-JavaMajorVersion -RequiredMajor 21 -Context 'NeoForge GameTest server'
$gradleEnvironment = @{ 'GRADLE_USER_HOME' = (Join-Path $core '.gradle-user-home') }
Invoke-BoundedProcess -FilePath $gradle `
    -Arguments @('--no-daemon', '--no-parallel', '--max-workers=2', 'runGameTestServer') `
    -WorkingDirectory $core -LogDirectory (Join-Path $repo 'build\logs') `
    -LogName 'owner-gametest' -TimeoutSeconds $TimeoutSeconds -Environment $gradleEnvironment

$gameTestLog = Join-Path $core 'build\gametest-run\logs\latest.log'
if (-not (Test-Path -LiteralPath $gameTestLog -PathType Leaf)) {
    throw "GameTest process returned successfully without a Minecraft log: $gameTestLog"
}
$gameTestOutput = Get-Content -LiteralPath $gameTestLog -Raw
if ($gameTestOutput -notmatch '=+\s+\d+\s+GAME TESTS COMPLETE\b') {
    throw "GameTest process returned successfully without executing the registered tests. Log: $gameTestLog"
}
if ($gameTestOutput -match '\brequired tests failed\b' -or $gameTestOutput -match 'Mod loading has failed') {
    throw "GameTest log contains a required-test or mod-loading failure. Log: $gameTestLog"
}
if ($gameTestOutput -match 'not correct\. Correcting') {
    throw "GameTest runtime corrected a shipped configuration instead of loading it exactly. Log: $gameTestLog"
}
Write-Host "GameTest execution marker PASS: $gameTestLog"
