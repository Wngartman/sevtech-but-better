# 0.0.3-prealpha manual acceptance entry point

The canonical and current procedure is
[`docs/MANUAL_TEST_HANDOFF_v0.0.3.md`](../docs/MANUAL_TEST_HANDOFF_v0.0.3.md).
Do not use the superseded 0.0.1 steps or artifact names that previously lived in
this file.

From the repository root, begin with:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
Get-Content .\dist\SHA256SUMS.txt
```

Continue only if the build passes and the checksums are present, then follow the canonical handoff for the
exact build, clean launcher import, one-process client smoke, command-free route,
targeted worlds, dedicated-server restart, two-player checks, evidence return,
and stop rules.

Use only uniquely named disposable instances and worlds. Never overwrite owner
data, reuse a failed acceptance instance, accept an EULA on the owner's behalf,
or treat a clean build or log scan as gameplay acceptance.
