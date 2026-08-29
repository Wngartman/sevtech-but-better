if ($PSVersionTable.PSVersion -lt [version]'7.4.0') {
    throw 'Invoke-BoundedProcess.ps1 requires PowerShell 7.4 or newer.'
}

Set-StrictMode -Version Latest

function Assert-JavaMajorVersion {
    [CmdletBinding()]
    param(
        [ValidateRange(1, 99)][int]$RequiredMajor = 21,
        [string]$Context = 'This operation'
    )

    $javaPath = $null
    $javaHomeValue = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'Process')
    if (-not [string]::IsNullOrWhiteSpace($javaHomeValue)) {
        $javaCandidate = Join-Path $javaHomeValue 'bin\java.exe'
        if (-not (Test-Path -LiteralPath $javaCandidate -PathType Leaf)) {
            throw "$Context requires Java $RequiredMajor, but process JAVA_HOME does not contain bin\java.exe."
        }
        $javaPath = $javaCandidate
    }
    else {
        $javaCommand = Get-Command java -ErrorAction SilentlyContinue
        if ($null -eq $javaCommand) {
            throw "$Context requires Java $RequiredMajor, but java.exe is unavailable and JAVA_HOME is unset."
        }
        $javaPath = $javaCommand.Source
    }

    $startInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = $javaPath
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    [void]$startInfo.ArgumentList.Add('-XshowSettings:properties')
    [void]$startInfo.ArgumentList.Add('-version')

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $startInfo
    try {
        if (-not $process.Start()) {
            throw "$Context could not start java.exe for its prerequisite check."
        }
        $stdoutTask = $process.StandardOutput.ReadToEndAsync()
        $stderrTask = $process.StandardError.ReadToEndAsync()
        if (-not $process.WaitForExit(15000)) {
            try { $process.Kill($true) } catch { }
            throw "$Context Java prerequisite check exceeded 15 seconds."
        }
        $output = $stdoutTask.GetAwaiter().GetResult() + "`n" + $stderrTask.GetAwaiter().GetResult()
        if ($process.ExitCode -ne 0) {
            throw "$Context Java prerequisite check failed with exit code $($process.ExitCode)."
        }
        $versionMatch = [regex]::Match($output, '(?m)^\s*java\.specification\.version\s*=\s*(\d+)\s*$')
        if (-not $versionMatch.Success) {
            throw "$Context could not determine java.specification.version."
        }
        $actualMajor = [int]$versionMatch.Groups[1].Value
        if ($actualMajor -ne $RequiredMajor) {
            throw "$Context requires Java $RequiredMajor; the selected java.exe reports major $actualMajor."
        }
        Write-Host "$Context Java $RequiredMajor prerequisite PASS."
        return $javaPath
    }
    finally {
        $process.Dispose()
    }
}

function Invoke-BoundedProcess {
    [CmdletBinding()]
    param(
        [Parameter(Mandatory)][string]$FilePath,
        [string[]]$Arguments = @(),
        [Parameter(Mandatory)][string]$WorkingDirectory,
        [Parameter(Mandatory)][string]$LogDirectory,
        [Parameter(Mandatory)][string]$LogName,
        [hashtable]$Environment = @{},
        [ValidateRange(1, 86400)][int]$TimeoutSeconds
    )

    New-Item -ItemType Directory -Force -Path $LogDirectory | Out-Null
    $stdoutPath = Join-Path $LogDirectory "$LogName.stdout.log"
    $stderrPath = Join-Path $LogDirectory "$LogName.stderr.log"
    $startInfo = [System.Diagnostics.ProcessStartInfo]::new()
    $startInfo.FileName = $FilePath
    $startInfo.WorkingDirectory = $WorkingDirectory
    $startInfo.UseShellExecute = $false
    $startInfo.CreateNoWindow = $true
    $startInfo.RedirectStandardOutput = $true
    $startInfo.RedirectStandardError = $true
    foreach ($argument in $Arguments) {
        [void]$startInfo.ArgumentList.Add($argument)
    }
    foreach ($key in $Environment.Keys) {
        $startInfo.Environment[[string]$key] = [string]$Environment[$key]
    }

    $process = [System.Diagnostics.Process]::new()
    $process.StartInfo = $startInfo
    try {
        if (-not $process.Start()) {
            throw "Failed to start $FilePath."
        }
        $stdoutTask = $process.StandardOutput.ReadToEndAsync()
        $stderrTask = $process.StandardError.ReadToEndAsync()
        if (-not $process.WaitForExit($TimeoutSeconds * 1000)) {
            try { $process.Kill($true) } catch { }
            throw "Process exceeded ${TimeoutSeconds}s and was terminated: $FilePath"
        }
        $stdout = $stdoutTask.GetAwaiter().GetResult()
        $stderr = $stderrTask.GetAwaiter().GetResult()
        [System.IO.File]::WriteAllText($stdoutPath, $stdout, [System.Text.UTF8Encoding]::new($false))
        [System.IO.File]::WriteAllText($stderrPath, $stderr, [System.Text.UTF8Encoding]::new($false))
        if ($stdout) { Write-Host $stdout.TrimEnd() }
        if ($stderr) { Write-Host $stderr.TrimEnd() }
        if ($process.ExitCode -ne 0) {
            throw "Process failed with exit code $($process.ExitCode): $FilePath. Logs: $stdoutPath, $stderrPath"
        }
    }
    finally {
        $process.Dispose()
    }
}
