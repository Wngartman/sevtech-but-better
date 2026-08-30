# SevTech But Better Engineering Constitution

## Scope and safety

- This repository targets Minecraft 1.21.1 on NeoForge with Java 21 and Packwiz.
- Work only inside this repository. Use project-local temporary and build directories.
- The v0.0.4 Primitive Foundation milestone authorizes bounded control of one clearly named disposable SBB launcher instance, disposable test worlds, the Minecraft client, and project-local GameTest/server processes. Never touch unrelated applications, instances, worlds, windows, or accounts.
- Do not install global software, change Windows/system/network settings, accept a Minecraft EULA, or start interactive authentication. A server process must remain isolated, bounded, non-public, and explicitly terminated after its test.
- Prefer non-GUI validation where it proves the behavior, but static or compiled evidence cannot replace the required clean-import, client, GameTest, restart, multiplayer, model, quest-layout, or full-route runtime evidence.
- Keep Gradle conservative: no parallel build and at most two workers. Commands must terminate and must not leave child processes running.

## Product constitution

- Progression is causal: each capability solves a limitation the player has already experienced.
- Future content is normally absent, including recipes, EMI/Ponder/manual information, loot, trades, interactions, and automation—not merely shown behind a lock.
- The default Overworld and ordinary ecology stay recognizably vanilla.
- Difficulty comes from vulnerability, preparation, tactical vanilla-focused threats, infrastructure, and consequences; never add thirst, wetness chores, generic elite affixes, or health-sponge scaling.
- The v0.0.4 opening owns one bounded product proof only: natural ground materials, physical knapping, a primitive knife, plant fiber, twine, one viable food route, a physically built campfire, one non-skipped night, a primitive hatchet, and the first felled tree. Pottery, charcoal, copper, permanent hearths, proper beds, and later settlement work are future milestones.
- Villages are societies with ownership, witnessed crime, hospitality, proportional consequences, and restitution. Multiplayer attribution and recovery are first-class.
- Exactly one server-authoritative system owns civilization stage. Personal expertise is optional and cannot gate the shared age path.
- Admit a dependency only for a unique persistent purpose with a defined reveal stage, leak audit, multiplayer behavior, configuration boundary, maintenance story, and later reuse.
- **Binding mod-first order:** (1) use a focused mod, (2) use that mod with config/datapack/KubeJS, (3) add a thin `sbb_core` adapter only for a missing integration seam, and (4) write a custom system only when no suitable mod exists. Every exception must record the candidates tested and the exact missing capability.
- Use an established focused mod as the authoritative owner of a generic mechanic when it passes the exact pack contract. `sbb_core` owns civilization state, cross-mod evidence, access-token projection, reconciliation, shared progression, story state, diagnostics, migrations, leak protection, and truly unique gaps. It should not normally own generic pebbles, branches, fiber, knapping, felling, carcasses, tanning, livestock retaliation, low-level crime, campfires, charcoal, or rituals.
- When a provider is selected, remove the overlapping SBB item, block, registry, worldgen, recipe, loot, quest, and creative/EMI surface. Do not retain a player-facing duplicate as a fallback.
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
- A compile is evidence of compilation only. Bounded client smoke evidence must be labeled by the behavior it actually proves and cannot be promoted into full-route, restart, multiplayer, owner-acceptance, playable, or milestone-complete status.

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

Do not use Gradle `runClient` as the distributed-pack acceptance path. Run the exported pack through the isolated launcher instance. GameTest and server smoke targets may be run during v0.0.4 when they remain bounded, use disposable project-local state, require no EULA acceptance, and leave no process running.

## Current v0.0.4 live-test boundary

- Preserve the known-good source baseline `acf4c2746549dcb8a40bb59bbb9dc4570ebec45a` through `backup/primitive-foundation-v0.0.4-acf4c27` and continue only on `milestone/stone-age-v0.0.2` / draft PR #1.
- Treat all v0.0.2/v0.0.3 screenshots and reports as historical evidence, not proof that the rebuilt v0.0.4 path works.
- Test in a disposable instance named clearly for SBB v0.0.4. Never reuse or overwrite an owner world.
- Record evidence as static, compiled, server-run, client-run, multiplayer-run, or owner-unverified. A client launch is not a full-route pass; a command-driven diagnostic world is not survival acceptance.
- The current source tree has 5 quest chapters, 12 quests, and 13 stage definitions (12 earned access tokens plus `sbb:controlled_heat_future`). The clean headless GameTest rerun loaded all 13 stage definitions. A fresh isolated import of exact MRPACK `A6EB09…` into `SBB v0.0.4 Canonical Artifact` verified core `FB145F…`, reached the menu with 29 mods, and entered `SBB v0.0.4 Canonical Smoke` as Survival/Normal/commands-OFF in `minecraft:meadow` at `-2.5 / 110 / 6.5`. Full health/hunger, empty inventory/hotbar, the exact four-entry EMI starting slice, and the sole Read the Ground root with exact prose were verified. Clean save/quit and two reload/save/quit cycles passed; the combined canonical `latest.log`/`debug.log` scan passed 6,052 lines. This proves one exact-final startup/basic-UI/basic-world-persistence smoke, not resource availability, progression transition, route, stage/item persistence, full graph/scales, or multiplayer.
- Exact-current automation passes 122/122: 47/47 core tests across 16 suites, 70/70 pack tests, and 5/5 GameTests. The final GameTest run completed at 11:32:54 in 264.3 ms and loaded all 13 stages; its marker is `core/sbb_core/build/gametest-run/logs/latest.log`. Focused snow-worldgen validation, six provider-seam tests, targeted compile/MixinStructure, exact 24-provider metadata/116 indexed sources, 386-file release-candidate repository validation, isolated Packwiz export, and six live-downloaded provider-asset checks also passed. The retired v0.0.1 later-age schema/snapshot/validator/tests are deleted and excluded; current progression authority is `progression-spec/stone-age-v0.0.2.json` plus `tools/validate_stone_age.py`.
- The first integrated crash was fixed only after `ButchercraftGoalPolicy` moved completely out of the defined mixin package to `dev.sbb.core.compat`. A second clean-world attempt crashed at 08:27:37 for the same class of defect in `FriendlyOrNotSpeciesMixin`; its pure policy now lives at `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`.
- The third clean world entered at 08:32 with an empty inventory and one visible FTB root, then correctly stopped when Butchercraft Blood leaked as a fifth spawn-EMI entry. After the source hide, an untouched fresh survival client using the pre-cleanup runtime-evidence core showed exactly four entries—`minecraft:stick`, `minecraft:flint`, `rocks:cobblestone_splitter`, and `ftbquests:book`—with Blood absent.
- The Simple Knapping dedicated crash is resolved against exact provider pin `LYGihTdT` by a dedicated-only cancellable `HEAD` mixin. Focused seam tests passed 10/10 and focused pack seams passed 2/2 before the current food-route repair. The final core is 137,358 bytes, SHA-256 `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8`; its 159 entries contain no provider classes or legacy root advancements, 14 Stone Age advancements, exactly two shape-only This Rocks mixins, and no snow policy/`canSurvive` handler. The earlier FE484C/AD01F7/C228F8 trio predates the final snow target and is historical only.
- Final deterministic outputs are built and inspected: MRPACK 179,225 bytes, SHA-256 `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA`; server ZIP 185,076 bytes, SHA-256 `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1`; checksum manifest 312 bytes, SHA-256 `F8498182E0DBCDDC5DE3C13E6E0A9A94DC87E61A9C7A32F0DCE403BDC161E50E`. Inspector: client 24, server 21, pack-owned 92, bundled third-party 0, `eula=false`, server not executed. Exact-output command-free client route and dedicated checks remain open.
- Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. This is migration/retirement debt, not active later-age gameplay.
- Static safety cleanup removes obsolete root-level legacy advancements and the retired `pit_kiln`/`fish_trap` entries from the bundled vertical-slice manifest. The core README describes the current thin orchestration/adapter boundary rather than retired v0.0.3 systems.
- Core-only development may log expected `ClassNotFound` warnings for optional Butchercraft, Friendly or Not, and This Rocks mixin targets absent from that reduced classpath. The full exported graph must not be excused by that boundary.
- The command-free first-tree route (0/12 quests), remaining 19 fresh starts and full targeted-biome matrix, two-player/late-join matrix, complete GUI-scale/in-world visual review, quest/stage/item save-rejoin, migration, exact-export dedicated runtime, and owner acceptance remain unverified until recorded in the v0.0.4 live report.
- Stop at owner gameplay acceptance. Do not merge, tag, publish a release, deploy Pages, or publish to CurseForge.

## Definition of done for the 0.0.4-prealpha candidate

- `sbb_core` compiles on Java 21; unit/static tests pass; GameTest code and resources compile.
- Packwiz metadata resolves without unauthorized bundled JARs; deterministic client/server candidate exports and checksums are produced and inspected.
- Each primitive mechanic has one documented authoritative provider; `sbb_core` retains only the smallest state/evidence/staging adapter required by the pack contract, with deleted duplicates recorded.
- The 12-quest route ends at the first tree. Future mechanics are absent from quests and hidden from opening recipes, EMI, loot, and interactions.
- To satisfy this definition, the exact current candidate must pass the automated suite, clean client/log smoke, command-free first-tree route, 20-start/targeted-biome matrix, dedicated restart, two-player/late-join checks, and GUI-scale/visual review.
- Manual acceptance instructions state exact steps, pacing targets, pass/fail criteria, logs to collect, and every untested claim.
- Documentation, dependency/license register, website, workflows, and reported status match the actual implementation.
- No merge, tag, release, CurseForge publication, or owner-acceptance claim is made as part of this milestone work.
