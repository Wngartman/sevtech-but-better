# Candidate Installation

> [!CAUTION]
> **Historical and superseded:** this file installs the `0.0.1-prealpha` candidate. Do not use its artifact names or commands for the current milestone. Use the [v0.0.4 manual test handoff](MANUAL_TEST_HANDOFF_v0.0.4.md); no accepted v0.0.4 artifacts exist yet.

This installs a **test candidate**, not a gameplay-accepted release. Use a new launcher profile and a disposable world.

## Prerequisites

- Windows 10/11 x64.
- A 64-bit Java 21 runtime available as `java`.
- PowerShell 7.4 or newer available as `pwsh`.
- Python 3.11 or newer available as `python`.
- Internet access for Gradle, Packwiz, NeoForge, and provider-referenced mod files.
- A launcher that imports Modrinth `.mrpack` files for the client test.
- A legitimate Minecraft Java installation/account for the owner-run client test.

No global Gradle or Packwiz installation is required. The Gradle Wrapper and a hash-pinned, project-local Packwiz bootstrap are included.

## Build and inspect

From the repository root:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
```

Expected files:

```text
dist/SevTech-But-Better-0.0.1-prealpha.mrpack
dist/SevTech-But-Better-0.0.1-prealpha-server.zip
dist/sbb_core-0.0.1-prealpha.jar
dist/SHA256SUMS.txt
```

The build creates each archive twice and compares hashes before writing `dist/`, then inspects archive entries, provider references, embedded first-party JARs, deterministic timestamps/order, and the checksum file. It does not launch Minecraft, run GameTests, accept the EULA, or start a server.

Optionally make a separate handoff directory:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\PREPARE_MANUAL_INSTANCE.ps1
```

The default destination is `build/manual-instance`. The script refuses to overwrite an existing destination.

## Client candidate

1. Verify `dist/SHA256SUMS.txt` with `Get-FileHash` or rerun the build.
2. In the owner's launcher, choose its import-from-file/import-modpack action.
3. Select `dist/SevTech-But-Better-0.0.1-prealpha.mrpack`.
4. Keep the generated profile separate from valued instances and confirm Minecraft 1.21.1, NeoForge 21.1.249, and Java 21 before launch.
5. Do not copy an existing world into the profile. Create a new default survival world with no starter chest for acceptance.

The client pack downloads third-party files from their pinned Modrinth provider URLs and bundles only the first-party `sbb_core` JAR plus pack-owned configuration/scripts. LootJS is deliberately installed in the client profile because its integrated-server loot rules are required in single-player; its exact NeoForge JAR declares both-side loading, but actual client compatibility remains a manual gate.

## Dedicated-server candidate

The server ZIP is preparation material, not a running server and not a preaccepted EULA. Extract it to a new project-local directory:

```powershell
Expand-Archive -LiteralPath .\dist\SevTech-But-Better-0.0.1-prealpha-server.zip -DestinationPath .\build\server-preparation-001
pwsh -NoProfile -ExecutionPolicy Bypass -File .\build\server-preparation-001\OWNER_INSTALL_SERVER.ps1 -InstanceDirectory .\build\manual-server-001 -InstallNeoForge
```

The owner installer downloads provider-referenced server mods, verifies pinned hashes, verifies the NeoForge installer, and performs NeoForge's bounded server installation only when `-InstallNeoForge` is supplied. It never writes `eula.txt` or starts the server.

If the owner independently reviews and accepts Mojang's EULA, they may create the server's `eula.txt` themselves and then run the bounded ready/stop check:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\OWNER_RUN_SERVER_SMOKE.ps1 -ServerDirectory .\build\manual-server-001
```

That script refuses an absent/nonaccepted EULA, waits for the ready marker, sends `stop`, and force-terminates on a timeout. It is owner-only and was not run by Codex.

## Updating or uninstalling

Do not update individual mods in place during acceptance; exact versions are part of the test identity. To discard the candidate, close Minecraft/launcher processes and remove only the new disposable launcher profile or project-local manual-server directory. Preserve any logs/world that reproduce a defect until it has been triaged.
