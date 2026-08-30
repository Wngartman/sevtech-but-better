[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$ServerDirectory,
    [switch]$AllowManagedInstanceMutation,
    [ValidateRange(30, 900)][int]$ReadyTimeoutSeconds = 180
)

if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'OWNER_RUN_SERVER_SMOKE.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
. (Join-Path $PSScriptRoot 'Invoke-BoundedProcess.ps1')

if (-not $AllowManagedInstanceMutation) {
    throw 'This two-restart smoke mutates a managed test world. Re-run with -AllowManagedInstanceMutation after verifying the target.'
}

$server = (Resolve-Path -LiteralPath $ServerDirectory).Path
$serverRoot = [System.IO.Path]::GetPathRoot($server)
if ($server -eq $serverRoot -or [string]::IsNullOrWhiteSpace([System.IO.Path]::GetFileName($server))) {
    throw "Refusing broad server target: $server"
}

$markerPath = Join-Path $server '.sbb-server-instance.json'
$manifestPath = Join-Path $server 'server-manifest.json'
$statusPath = Join-Path $server 'INSTALL_STATUS.txt'
foreach ($requiredPath in ($markerPath, $manifestPath, $statusPath)) {
    if (-not (Test-Path -LiteralPath $requiredPath -PathType Leaf)) {
        throw 'Refusing arbitrary server target: required SBB managed-instance evidence is missing.'
    }
}
$marker = Get-Content -Raw -LiteralPath $markerPath | ConvertFrom-Json
$manifest = Get-Content -Raw -LiteralPath $manifestPath | ConvertFrom-Json
$status = Get-Content -Raw -LiteralPath $statusPath
if ($marker.schema_version -ne 1 -or $marker.marker -ne 'sevtech-but-better-managed-server') {
    throw 'Refusing server target with an invalid SBB managed-instance marker.'
}
if ($status -notmatch '(?m)^Managed-instance marker:\s*sevtech-but-better-managed-server\s*$') {
    throw 'Refusing server target whose install status lacks the SBB marker.'
}
if ($marker.pack_version -ne $manifest.version -or
    $marker.minecraft -ne $manifest.target.minecraft -or
    $marker.neoforge -ne $manifest.target.loader_version) {
    throw 'SBB managed-instance marker and server manifest disagree.'
}
$coreFilename = [string]$marker.core.filename
if ([System.IO.Path]::GetFileName($coreFilename) -ne $coreFilename -or
    $coreFilename -ne [string]$manifest.first_party_core.filename -or
    [string]$marker.core.sha256 -ne [string]$manifest.first_party_core.sha256) {
    throw 'SBB first-party core identity metadata is invalid.'
}
$corePath = Join-Path (Join-Path $server 'mods') $coreFilename
if (-not (Test-Path -LiteralPath $corePath -PathType Leaf)) {
    throw "SBB first-party core is missing: $coreFilename"
}
$actualCoreHash = (Get-FileHash -Algorithm SHA256 -LiteralPath $corePath).Hash.ToLowerInvariant()
if ($actualCoreHash -ne [string]$marker.core.sha256) {
    throw 'SBB first-party core SHA-256 does not match the managed-instance marker.'
}

$runScript = Join-Path $server 'run.bat'
$eulaPath = Join-Path $server 'eula.txt'
if (-not (Test-Path -LiteralPath $runScript -PathType Leaf)) {
    throw "NeoForge run.bat is missing: $runScript"
}
if (-not (Test-Path -LiteralPath $eulaPath -PathType Leaf)) {
    throw 'eula.txt is absent. This script will not create it or accept the EULA.'
}
$eula = Get-Content -Raw -LiteralPath $eulaPath
if ($eula -notmatch '(?m)^\s*eula\s*=\s*true\s*$') {
    throw 'The owner has not independently accepted the EULA. This script will not change eula.txt.'
}
$javaExecutable = Assert-JavaMajorVersion -RequiredMajor 21 -Context 'NeoForge dedicated-server smoke'
$javaBinDirectory = Split-Path -Parent $javaExecutable

$logDirectory = Join-Path $server 'logs'
New-Item -ItemType Directory -Force -Path $logDirectory | Out-Null
$expectedSbbLog = "Initializing sbb_core $($marker.pack_version) with physical milestone authority and ProgressiveStages access projection"

function Invoke-SbbServerCycle {
    param(
        [Parameter(Mandatory)][int]$Cycle,
        [Parameter(Mandatory)][string]$ExpectedSbbLog
    )

    $stdoutPath = Join-Path $logDirectory "sbb-owner-smoke-cycle-$Cycle.stdout.log"
    $stderrPath = Join-Path $logDirectory "sbb-owner-smoke-cycle-$Cycle.stderr.log"
    $latestPath = Join-Path $server 'logs\latest.log'
    $priorWriteTicks = $null
    $priorLength = $null
    if (Test-Path -LiteralPath $latestPath -PathType Leaf) {
        $priorLatest = Get-Item -LiteralPath $latestPath
        $priorWriteTicks = $priorLatest.LastWriteTimeUtc.Ticks
        $priorLength = $priorLatest.Length
    }

    $startInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = $env:ComSpec
    $startInfo.WorkingDirectory = $server
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardInput = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    $processPath = [Environment]::GetEnvironmentVariable('PATH', 'Process')
    $startInfo.Environment['PATH'] = $javaBinDirectory + [System.IO.Path]::PathSeparator + $processPath
    [void]$startInfo.ArgumentList.Add('/d')
    [void]$startInfo.ArgumentList.Add('/c')
    [void]$startInfo.ArgumentList.Add($runScript)
    [void]$startInfo.ArgumentList.Add('nogui')

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $startInfo
    $started = $false
    $stdoutTask = $null
    $stderrTask = $null
    $cyclePassed = $false
    try {
        Write-Host "OWNER action: starting managed SBB dedicated-server smoke cycle $Cycle of 2."
        if (-not $process.Start()) { throw 'Failed to start the managed SBB server process.' }
        $started = $true
        $stdoutTask = $process.StandardOutput.ReadToEndAsync()
        $stderrTask = $process.StandardError.ReadToEndAsync()
        $deadline = [DateTime]::UtcNow.AddSeconds($ReadyTimeoutSeconds)
        $ready = $false
        while (-not $process.HasExited -and [DateTime]::UtcNow -lt $deadline) {
            Start-Sleep -Milliseconds 250
            if (-not (Test-Path -LiteralPath $latestPath -PathType Leaf)) { continue }
            try {
                $latest = Get-Item -LiteralPath $latestPath
                $logChanged = $null -eq $priorWriteTicks -or
                    $latest.LastWriteTimeUtc.Ticks -ne $priorWriteTicks -or
                    $latest.Length -ne $priorLength
                if (-not $logChanged) { continue }
                $latestText = Get-Content -Raw -LiteralPath $latestPath
                if ($latestText -match 'Done \([0-9.,]+s\)!' -and $latestText.Contains($ExpectedSbbLog)) {
                    $ready = $true
                    break
                }
            }
            catch [System.IO.IOException] {
                continue
            }
        }
        if (-not $ready) {
            throw "Managed SBB server cycle $Cycle did not show both the core identity and ready markers within ${ReadyTimeoutSeconds}s."
        }

        function Invoke-SbbConsoleProof(
            [string]$Command,
            [string]$Marker,
            [string]$Description,
            [int]$TimeoutSeconds = 30
        ) {
            $baseline = Get-Content -Raw -LiteralPath $latestPath
            $process.StandardInput.WriteLine($Command)
            $process.StandardInput.Flush()
            $commandDeadline = [DateTime]::UtcNow.AddSeconds($TimeoutSeconds)
            while (-not $process.HasExited -and [DateTime]::UtcNow -lt $commandDeadline) {
                Start-Sleep -Milliseconds 200
                try {
                    $currentLog = Get-Content -Raw -LiteralPath $latestPath
                    if ($currentLog.Length -ge $baseline.Length -and
                        $currentLog.Substring($baseline.Length).Contains($Marker)) { return }
                }
                catch [System.IO.IOException] { }
            }
            throw "Managed SBB server cycle $Cycle did not prove $Description."
        }

        if ($Cycle -eq 1) {
            # This is intentionally destructive only to the explicitly acknowledged,
            # newly prepared test instance. Refuse a reused/progressed world.
            Invoke-SbbConsoleProof 'sbb stage inspect' 'Civilization authority=custom:sbb_core stage=prologue' 'the fresh prologue precondition'
            Invoke-SbbConsoleProof 'sbb stage grant settlement' 'Granted shared stage settlement' 'the controlled settlement state mutation'
            Invoke-SbbConsoleProof 'sbb stage inspect' 'Civilization authority=custom:sbb_core stage=settlement' 'the in-memory settlement state'
            Invoke-SbbConsoleProof 'save-all flush' 'Saved the game' 'a flushed world save'
        }
        else {
            Invoke-SbbConsoleProof 'sbb stage inspect' 'Civilization authority=custom:sbb_core stage=settlement' 'settlement state after a fresh process restart'
        }

        $process.StandardInput.WriteLine('stop')
        $process.StandardInput.Flush()
        $process.StandardInput.Close()
        if (-not $process.WaitForExit(30000)) {
            try { $process.Kill($true) } catch { }
            throw "Managed SBB server cycle $Cycle reached ready state but did not stop cleanly within 30s."
        }
        if ($process.ExitCode -ne 0) {
            throw "Managed SBB server cycle $Cycle exited with code $($process.ExitCode)."
        }
        $cyclePassed = $true
    }
    finally {
        if ($started -and -not $process.HasExited) {
            try {
                $process.StandardInput.WriteLine('stop')
                $process.StandardInput.Flush()
                $process.StandardInput.Close()
            }
            catch { }
            if (-not $process.WaitForExit(15000)) {
                try { $process.Kill($true) } catch { }
                try { [void]$process.WaitForExit(5000) } catch { }
            }
        }
        if ($null -ne $stdoutTask) {
            try {
                [System.IO.File]::WriteAllText($stdoutPath, $stdoutTask.GetAwaiter().GetResult(), [System.Text.UTF8Encoding]::new($false))
            }
            catch { }
        }
        if ($null -ne $stderrTask) {
            try {
                [System.IO.File]::WriteAllText($stderrPath, $stderrTask.GetAwaiter().GetResult(), [System.Text.UTF8Encoding]::new($false))
            }
            catch { }
        }
        $process.Dispose()
    }
    if ($cyclePassed) {
        Write-Host "Managed SBB dedicated-server smoke cycle $Cycle PASS: core marker, ready marker, SBB state evidence, and clean stop observed."
    }
}

Invoke-SbbServerCycle -Cycle 1 -ExpectedSbbLog $expectedSbbLog
Invoke-SbbServerCycle -Cycle 2 -ExpectedSbbLog $expectedSbbLog
Write-Host 'Two-cycle managed SBB dedicated-server restart smoke PASS: settlement state survived save/stop and a fresh process.'
