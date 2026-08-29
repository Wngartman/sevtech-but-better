# SevTech But Better Engineering Constitution

## Scope and safety

- This repository targets Minecraft 1.21.1 on NeoForge with Java 21 and Packwiz.
- Work only inside this repository. Use project-local temporary and build directories.
- Never launch Minecraft, `runClient`, a launcher, an IDE, a browser, a persistent server, a watcher, or any GUI. Never control the desktop or touch unrelated processes.
- Do not install global software, change Windows/system/network settings, accept a Minecraft EULA, or start interactive authentication.
- Safe validation is bounded and non-GUI: compilation, unit/static tests, GameTest source compilation, metadata/export checks, site builds, and terminal HTTP checks.
- Keep Gradle conservative: no parallel build and at most two workers. Commands must terminate and must not leave child processes running.

## Product constitution

- Progression is causal: each capability solves a limitation the player has already experienced.
- Future content is normally absent, including recipes, EMI/Ponder/manual information, loot, trades, interactions, and automation—not merely shown behind a lock.
- The default Overworld and ordinary ecology stay recognizably vanilla.
- Difficulty comes from vulnerability, preparation, tactical vanilla-focused threats, infrastructure, and consequences; never add thirst, wetness chores, generic elite affixes, or health-sponge scaling.
- The opening owns the product proof: loose materials, shaping, cordage and hafting, deliberate wood processing, food and carcass processing, prepared fire, non-skippable early nights, pottery/pit firing, charcoal, and controlled heat.
- Villages are societies with ownership, witnessed crime, hospitality, proportional consequences, and restitution. Multiplayer attribution and recovery are first-class.
- Exactly one server-authoritative system owns civilization stage. Personal expertise is optional and cannot gate the shared age path.
- Admit a dependency only for a unique persistent purpose with a defined reveal stage, leak audit, multiplayer behavior, configuration boundary, maintenance story, and later reuse.
- Do not build Ages 1–5 in the pre-alpha slice. Preserve their ambition through clean interfaces, research, and authored future reuse rather than runtime content soup.
- Do not invent a project license or claim affiliation with SevTech, Darkosto, DarkPacks, Mojang, or Microsoft.

## Source-of-truth order

Resolve contradictions in this order:

1. The newest explicit owner requirement.
2. `PROJECT_STATE.yml`.
3. Root `README.md`.
4. Detailed files under `docs/` and accepted ADRs.
5. Older exploratory notes.

## Engineering rules

- Inspect current state and recent changes before editing. Preserve unrelated user work.
- Make the smallest coherent root-cause change and follow existing project patterns.
- Keep canonical stage/progression policy machine-readable under `progression-spec/`; generated adapters must not become competing authorities.
- Server-side enforcement must cover direct players, inventory transfer, loot/trades, substitute recipes/tags, structure shortcuts, and automation/fake-player paths where applicable.
- Saved data is versioned, explicit on failure, restart-safe, and repairable. Developer commands require operator permission.
- Use original code/assets or properly licensed dependencies. Do not commit third-party JARs, secrets, local absolute paths, Minecraft run state, or caches.
- Keep reports in `docs/`, scripts in `tools/`, build outputs under `build/` or `dist/`, and temporary files under `.tmp/`.
- A compile is evidence of compilation only. Do not describe the candidate as gameplay-verified until the owner returns the manual client/multiplayer results.

## Standard commands

Run from the repository root in PowerShell:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\RUN_AUTOMATED_TESTS.ps1
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\PREPARE_MANUAL_INSTANCE.ps1
```

Core-only fallback:

```powershell
$env:GRADLE_USER_HOME = Join-Path $PWD 'core\sbb_core\.gradle-user-home'
.\core\sbb_core\gradlew.bat --no-daemon --no-parallel --max-workers=2 build
```

Never run `runClient`. Server/GameTest smoke commands are owner-triggered only and must use a disposable repository-local directory.

## Definition of done for 0.0.1-prealpha

- `sbb_core` compiles on Java 21; unit/static tests pass; GameTest code and resources compile.
- Packwiz metadata resolves without unauthorized bundled JARs; deterministic client/server candidate exports and checksums are produced and inspected.
- The opening mechanics and the major vanilla/structure/village/future-content bypass policies are implemented and covered by automated checks where non-GUI validation permits.
- Shared stage, personal expertise, bed/heat gates, village/reputation hooks, progression manifest loading, repair/audit commands, and one stage-aware mob profile transition have testable implementations.
- Manual fresh-world and multiplayer acceptance instructions state exact steps, pacing targets, pass/fail criteria, logs to collect, and all untested claims.
- Documentation, dependency/license register, website, workflows, and reported status match the actual implementation.
- The public site may say “development prototype awaiting owner gameplay acceptance”; no final gameplay release or acceptance claim is published before that test.
- Final repository state is clean except deliberately documented build artifacts.
