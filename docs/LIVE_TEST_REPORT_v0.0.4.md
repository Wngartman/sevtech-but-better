# Live Test Report — v0.0.4 Primitive Foundation

**Snapshot date:** 2026-08-30<br>
**Current verdict:** exact-current automation `PASS 122/122`, final deterministic outputs built/inspected, and one exact-final-artifact client import/startup/UI/two-reload smoke passed; retired stale later-age policy tests excluded; the full route and final acceptance are not granted<br>
**Source baseline:** `acf4c2746549dcb8a40bb59bbb9dc4570ebec45a`

## What is known from current source inspection

- The working tree selects focused providers for every primitive mechanic and removes the overlapping SBB systems.
- The quest source has 5 chapters and exactly 12 required quests.
- The stage source has 13 definitions: 12 earned access tokens and one never-granted future lock.
- The runtime lock source declares 24 entries.
- Exact-current automation passes 122/122: 47/47 core tests across 16 suites, 70/70 pack tests, and 5/5 GameTests. The stale v0.0.1 schema, vertical-slice policy, prototype snapshot, validator, and 22 tests covering retired pit-kiln/charcoal/copper, mob-profile, and transfer-policy surfaces were deleted and are not current Primitive Foundation evidence. Current progression authority is `progression-spec/stone-age-v0.0.2.json` plus `tools/validate_stone_age.py`. Focused dedicated-seam tests passed 10/10 and focused pack seam checks passed 2/2 in the earlier suite. Exact 24-provider metadata/116 indexed sources, 386 release-candidate repository source files, isolated Packwiz export, and six live-downloaded provider-asset checks also passed.
- The exact-current headless run loaded all 13 stage definitions and passed all 5 required GameTests at 11:32:54 in 264.3 ms; the marker is `core/sbb_core/build/gametest-run/logs/latest.log`.
- The first integrated client launch crashed because `ButchercraftAngryGoalMixin` contained a non-private static helper. The complete fix moved `ButchercraftGoalPolicy` outside the defined mixin package to `dev.sbb.core.compat`.
- The first client run emitted six `CONFIG_SCHEMA_CORRECTION` warnings. Provider-generated canonical formatting/comments were copied back for `better_campfires-common.toml`, `primitivestart-common.toml`, `rocks-common.toml`, `simpleknapping-common.toml`, `treechop-client.toml`, and `treechop-common.toml`; a focused config regression was added. CI later caught a distinct reproducibility defect: Packwiz had indexed these files from CRLF working copies even though Git committed LF. The TOML semantics were unchanged, but the distributed bytes and hashes were not canonical. The index now hashes the committed LF bytes, its canonical parent is `03694b865b1e2865fe6c0f2a3cb07b453cd504c9270c72509faea479c4d53b89`, and the pack regression validates every indexed file hash plus controlled text line endings.
- The subsequent clean integrated client reached the main menu. `build/reports/pack/client-menu-runtime-log.json` records `PASS`, 179 scanned lines, and zero findings: no `Correcting`, `ERROR`, `FATAL`, or mixin failure.
- The second clean-world attempt crashed at 08:27:37 because `FriendlyOrNotSpeciesMixin` also contained a non-private static helper. The pure species decision now lives at `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`.
- `MixinStructureTest` source-scans every `*Mixin.java` and rejects non-private helper methods.
- The third clean world entered at 08:32. Empty inventory and exactly one FTB root were verified. Before any collection, EMI showed five entries: Butchercraft Blood was the extra fifth entry.
- Acceptance stopped at the information leak. The world was saved and exited without collecting items. Source now viewer-hides Blood with water, lava, and milk.
- The Simple Knapping dedicated crash is resolved against exact provider pin `LYGihTdT` by a dedicated-only cancellable `HEAD` mixin. Focused seam tests pass 10/10 and focused pack seam checks pass 2/2.
- Final deterministic outputs are built and inspected: core JAR 137,358 bytes, SHA-256 `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8`; MRPACK 179,225 bytes, SHA-256 `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA`; server ZIP 185,076 bytes, SHA-256 `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1`; checksum manifest 312 bytes, SHA-256 `F8498182E0DBCDDC5DE3C13E6E0A9A94DC87E61A9C7A32F0DCE403BDC161E50E`. Inspection passes with 24 client entries, 21 server entries, 92 pack-owned files, zero bundled third-party JARs, `eula=false`, and no server execution. The exact MRPACK now has bounded client runtime evidence; the exact server ZIP remains unexecuted.
- A fresh isolated Prism instance named `SBB v0.0.4 Canonical Artifact` imported exact MRPACK `A6EB09…` and contained the exact 137,358-byte `FB145F…` core. The main menu reported NeoForge `21.1.249` and 29 loaded mods. Fresh world `SBB v0.0.4 Canonical Smoke` used Survival, Normal difficulty, and Allow Commands OFF. It spawned at `-2.5 / 110 / 6.5` in `minecraft:meadow` with full health/hunger and an empty inventory/hotbar. EMI showed Page 1 of 1 with exactly `minecraft:stick`, `minecraft:flint`, `rocks:cobblestone_splitter`, and `ftbquests:book`. FTB Quests showed the sole root `Read the Ground` with `Break low-profile rocks on the ground to gather a loose rock and flint.` No item was collected and no quest completed.
- The exact-final client saved and quit cleanly, appeared in the world list as Survival, and reloaded twice to the same view before two further clean Save and Quit operations. The three in-world intervals were 12:21:56.017–12:24:02.118 (about 2m06s), 12:24:42.858–12:25:31.955 (about 49s), and 12:26:14.929–12:26:58.356 (about 43s): about 3m39s total in-world and about 5m02s from first join to final world exit. The exact four EMI entries remained after reload. The combined canonical `latest.log`/`debug.log` scanner passed 6,052 lines, including the final normal title-screen shutdown; `build/reports/pack/canonical-client-runtime-log.json` records the result. All dimensions saved cleanly.
- Disposable fresh/start, restart, and reload dedicated cycles passed with 1,638 recipes, 2 added/391 removed/0 failed, all 13 stages, and zero corrections/errors on the pre-cleanup 147,537-byte runtime-evidence core, SHA-256 `740C47EFE283976274A9CE2DB46C27D3F8EC866E3901A0D656EDC667173FCD59`. No exact-final-output dedicated cycle or complete client route is claimed. The separate pre-refresh jungle startup recorded below predates the final snow-target refresh; the canonical meadow smoke does not.
- The untouched fresh survival client using that pre-cleanup runtime-evidence core started successfully. Before any collection, EMI showed exactly `minecraft:stick`, `minecraft:flint`, `rocks:cobblestone_splitter`, and `ftbquests:book`; Blood was absent. Exactly one FTB root and the Read the Ground prose were verified.
- Obsolete root-level legacy advancements and retired `pit_kiln`/`fish_trap` bundled-manifest entries are removed. The rewritten core README now matches the thin v0.0.4 boundary.
- Static EMI snapshots are 4 spawn, 4 awakened, 5 stone, 6 edge, 7 knife, 8 fiber, 27 twine, 29 food, 34 firecraft/cooking, 36 night, 37 hatchet/woodcraft, and 67 under the never-granted future lock. The current slice tops out at 37; 24 usable equivalents are permanently viewer-hidden.
- Six bounded Butchercraft yield tables replace provider stock extremes.
- Six required provider item textures pass exact 16×16 and zero-partial-alpha checks.
- The latest live route exposed ProgressiveStages' Jade `stage_lock` and `stage_lock_entity` integration as a duplicate enforcement blocker. The pack now owns `config/jade/plugins.json` and pins both options to `false` so Jade remains presentation rather than authority.
- The same route review found that fishing was not yet a true hand-craft option. The primitive fishing rod now uses a shapeless 2×2 recipe of two sticks plus two Primitive Start twine.
- Packwiz validation covers 24 pins, 116 indexed source files, and 92 pack-owned export files. Repository validation covers 386 release-candidate source files, including the deliberately reviewed startup PNG and final snow-target data while excluding the two protected owner-untracked files. The added pack tests cover the provider-native Overworld deadfall gap, snow seams, indexed-file hashes, and canonical text line endings. The exact-final basic client smoke now passes, but command-free gameplay proof for Jade, fishing, food, deadfall, and snow remains pending.
- Route tracing subsequently exposed incorrect food milestone-condition IDs and incomplete fish/cooked paths. Advancement resources remain `food_route_fish`, `food_route_forage`, and `food_route_hunt`; their repaired conditions use `food_from_water`, `food_from_forage`, and `food_from_hunt`. Current source maps raw-kelp pickup to the food route and vanilla-campfire dried kelp to the cooked-meal milestone. A bounded post-twine canonical-knife wild-root seam drops at most one potato from admitted vegetation and converges through vanilla campfire baked potato. Focused checks pass; fresh live proof remains open.
- The initial Rock/Stick `canSurvive` approach did not address the natural-generation target blocker and is retired. The corrected data leaves `HeightmapPlacement` on `MOTION_BLOCKING_NO_LEAVES` and admits exactly air or `minecraft:snow` at the native cell across 11 configured overrides—2 rocks plus 9 Overworld sticks. Vanilla `SimpleBlockFeature` calls provider `canSurvive` there before replacing thin snow. Eleven placed overrides retain rarity 2, count 2, the native heightmap, and biome filter; crimson/warped overrides are absent so upstream nylium predicates remain authoritative. The independent compact selection-shape mixins remain, with zero custom snow/`canSurvive` code. Focused worldgen validation, six provider-seam tests, targeted compile/MixinStructure, and full pack validation pass. Density/biome ownership, air-above-snow survival, model offset, and snow preservation are not added. Fresh snowy-chunk proof remains open.
- Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level model/service APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. Treat this as migration/retirement debt, not active later-age gameplay.
- One pre-final-snow-refresh Survival world, `SBB v0.0.4 Final Acceptance 5`, started with Allow Commands visibly off, Normal difficulty, the modded-datapack warning accepted, title-screen evidence of 29 loaded mods, FE484C plus all 24 provider pins, and a dense bamboo-jungle/jungle spawn. The reviewed clean F2 capture is `05-exact-current-jungle-start-commands-off.png` (2,142,937 bytes; SHA-256 `82EB5961C17134573BFAF0D4C36433000F5078966850415B6886564AF9773C32`). The roughly 21-minute session saved/exited cleanly. Synthetic input changed UI/camera state but could not move the player—F3 XYZ stayed exactly `0.698 / 95.000000 / 1.434`—and the movement control was restored to `S` before quit. This proves one historical command-off jungle-targeted startup only; no current-output behavior, resource availability, route step, snowy start, or survival-night result follows.

These facts prove the named exact-current automated checks, exact canonical-LF deterministic artifact identities/structure, one exact-final MRPACK import/startup/basic-UI/two-reload smoke, two repaired client helper crashes, and bounded pre-refresh Simple Knapping dedicated evidence. They do not prove the latest Jade/fishing/food/deadfall/snow fixes in gameplay, an exact-output dedicated run, any progression transition, the command-free route (still 0/12 quests), the remaining 19 starts, multiplayer, progression/stage/item persistence, full visual quality, migration, or owner acceptance.

## Current evidence matrix

| Gate | Status | Evidence |
|---|---|---|
| Exact lock/index parity | AUTOMATED PASS | 24 provider files; 116 indexed sources; 92 pack-owned export files; canonical LF index parent `03694b865b1e2865fe6c0f2a3cb07b453cd504c9270c72509faea479c4d53b89`. |
| Pack test suite | AUTOMATED PASS | 70/70. |
| Retired v0.0.1 policy contract | EXCLUDED FROM CURRENT EVIDENCE | The 22 stale later-age tests covered retired pit-kiln/charcoal/copper, mob-profile, and transfer-policy surfaces and were removed from the active pipeline. |
| Exact provider metadata | AUTOMATED PASS | 24 providers and 116 indexed sources. |
| Isolated Packwiz export | AUTOMATED PASS | Export validation and final artifact inspection passed; exact identities are recorded below. |
| Repository validation | AUTOMATED PASS | 386 release-candidate source files; protected owner-untracked files excluded. |
| Java/core tests | EXACT-CURRENT AUTOMATED PASS | 47/47 across 16 suites. |
| Focused dedicated seam | AUTOMATED PASS | 10/10 core seam tests and 2/2 focused pack seam checks. |
| Full automation total | EXACT-CURRENT AUTOMATED PASS | 122/122 = core 47 + pack 70 + GameTests 5. |
| Mixin helper structure | AUTOMATED PASS | `MixinStructureTest` scans every `*Mixin.java` and rejects non-private helper declarations. |
| NeoForge GameTests | EXACT-CURRENT AUTOMATED SERVER-RUN PASS | 5/5 required tests; all 13 stages loaded; 264.3 ms at 11:32:54; marker `core/sbb_core/build/gametest-run/logs/latest.log`. |
| Configured EMI snapshots | STATIC PASS | Exact current-slice counts rise from 4 to 37; the never-granted future snapshot is 67; 24 usable equivalents are permanently viewer-hidden. |
| Butchercraft yield bounds | STATIC PASS | Six pack-authored yield tables replace stock extremes. |
| Provider asset scan | STATIC PASS | Six exact 16×16 textures; zero partial-alpha pixels. Live render unverified. |
| Jade duplicate stage-lock blocker | FIXED IN PACK; LIVE RETEST PENDING | Pack-owned `config/jade/plugins.json` sets ProgressiveStages `stage_lock=false` and `stage_lock_entity=false`; exact-export retest remains open. |
| Primitive fishing route | FIXED IN PACK; LIVE RETEST PENDING | Fishing rod is a shapeless 2×2 hand craft from two sticks and two Primitive Start twine. |
| Food evidence and kelp routes | EXACT-CURRENT AUTOMATED PASS; LIVE RETEST PENDING | Resource advancements remain `food_route_fish`/`food_route_forage`/`food_route_hunt`; repaired milestone conditions are `food_from_water`/`food_from_forage`/`food_from_hunt`. Raw-kelp forage and campfire-dried-kelp cooked-meal paths are built and tested. |
| Wild-root food convergence | FOCUSED PASS; LIVE RETEST PENDING | After twine, the canonical knife can extract at most one potato from admitted wild-root vegetation, consuming one durability; vanilla campfire baked potato is cooked-meal evidence. |
| Overworld deadfall gap | EXACT-CURRENT AUTOMATED PASS; LIVE RETEST PENDING | Bounded oak-stick fallback covers the provider-native gap while its exact blacklist excludes every provider-owned stick biome plus oceans; pack tests lock the complete set. |
| Thin-snow rock/stick support | EXACT-CURRENT AUTOMATED PASS; LIVE RETEST PENDING | Eleven configured and eleven placed Overworld overrides admit air or thin snow at the native cell; provider survival and replacement remain authoritative. Nether predicates, density/biome ownership, air-above-snow survival, model offset, and snow preservation are unchanged/not added. Shape-only selection mixins remain; custom snow/`canSurvive` code is absent. |
| Core-only optional mixin targets | EXPECTED WARN | `ClassNotFound` for absent Butchercraft, Friendly or Not, and This Rocks targets on the reduced dev classpath. The full integrated client subsequently reached the menu without a mixin failure. |
| Initial integrated client launch | FAIL, FIXED | Non-private static helper in `ButchercraftAngryGoalMixin`; `ButchercraftGoalPolicy` moved completely to `dev.sbb.core.compat`. |
| Provider config schema and bytes | CORRECTED, REGRESSION ADDED | Six initial schema-correction warnings; provider-written canonical TOML formatting/comments copied back for all six files. Packwiz's later CRLF-working-copy/LF-commit mismatch changed bytes but not TOML semantics; every indexed hash and controlled text line ending is now checked. |
| Clean integrated client launch and log scan | CLIENT-RUN PASS — MENU ONLY | Reached the main menu; runtime scanner passed 179 lines with zero findings and no `Correcting`, `ERROR`, `FATAL`, or mixin failure. |
| Exact-final MRPACK import and menu | CLIENT-RUN PASS | Fresh isolated Prism instance `SBB v0.0.4 Canonical Artifact` imported `A6EB09…`; bundled core exactly `FB145F…` / 137,358 bytes; NeoForge 21.1.249; 29 loaded mods. |
| Exact-final meadow startup and basic UI | CLIENT-RUN BOUNDED PASS | Fresh `SBB v0.0.4 Canonical Smoke`; Survival, Normal, commands OFF; `minecraft:meadow` spawn at `-2.5 / 110 / 6.5`; full health/hunger; empty inventory/hotbar; exact-four EMI Page 1 of 1; sole `Read the Ground` root and exact prose rendered. No item was collected and no quest or route step was completed. |
| Exact-final runtime logs | CLIENT-RUN PASS AT STARTUP BOUNDARY | Canonical `latest.log` plus `debug.log` scanner passed 6,052 lines, including the final normal title-screen shutdown; all dimensions saved cleanly. Report: `build/reports/pack/canonical-client-runtime-log.json`. |
| Pre-final-snow-refresh Survival startup | CLIENT-RUN PARTIAL PASS — HISTORICAL STARTUP ONLY | Allow Commands visibly off; modded-datapack warning accepted; 29 loaded mods; FE484C plus 24 pins; dense bamboo-jungle/jungle world entered. No current-output, information-surface, resource, route, or survival-night result follows. |
| Pre-final-snow-refresh movement/route attempt | ENVIRONMENT INPUT BLOCKER; SAVED/EXITED CLEANLY | About 21 minutes; synthetic input changed UI/camera but F3 XYZ remained `0.698 / 95.000000 / 1.434`; control restored to `S` before quit. This is not a gameplay defect or route result. |
| Second clean-world attempt | FAIL, FIXED | Crashed at 08:27:37 on `FriendlyOrNotSpeciesMixin`'s non-private helper; pure policy moved to `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`. |
| Third clean-world entry | CLIENT-RUN PARTIAL PASS | Entered at 08:32 with an empty inventory; exactly one FTB root was visible. |
| Third-world spawn EMI surface | CLIENT-RUN FAIL, FIXED | Five entries instead of four; live-hover identified `butchercraft:blood_fluid`. Run stopped, saved, and exited. |
| Pre-cleanup untouched fresh-client spawn EMI | CLIENT-RUN PASS — HISTORICAL INPUT | Exactly stick, flint, cobblestone splitter, and FTB Quest book; Blood absent. Superseded at the startup/UI boundary by the exact-final smoke, but retained as historical evidence. |
| Source-fluid viewer hide | STATIC/FOCUSED/CLIENT PASS | Blood, water, lava, and milk are viewer-hidden without gameplay fluid locks; corrected fresh-world proof exists. |
| Quest/EMI opening surface | EXACT-FINAL CLIENT-RUN PASS AT SPAWN | EMI Page 1 of 1 showed the exact four starting entries; one FTB root and exact Read the Ground prose rendered. No progression transition, stage reveal, live EMI refresh, or later layout result exists. |
| Command-free survival route to first tree | UNVERIFIED | 0 completed routes. |
| Basic world save/reload | EXACT-FINAL CLIENT-RUN PASS | Initial clean Save and Quit, saved Survival world visible in list, then two reload/save/quit cycles to the same view. This proves basic world persistence only; quest/stage/item/progression persistence and cross-process reconciliation remain unverified. |
| Twenty fresh starts | PARTIAL / UNVERIFIED | Exact-final matrix is 1/20: one meadow startup/basic-UI smoke; remaining 19 starts and all material/route checks remain open. |
| Targeted biome starts | PARTIAL / UNVERIFIED | Exact-final meadow start proved startup only. Historical forest and pre-refresh bamboo-jungle/jungle evidence are not counted as current-output matrix proof. Material availability, route viability, and every other required biome remain open. |
| Exact-current output set | EXACT BUILD/INSPECTOR PASS; CLIENT BASIC SMOKE PASS; DEDICATED/ROUTE PENDING | Core `FB145F…` 137,358 bytes; MRPACK `A6EB09…` 179,225 bytes; server ZIP `69B389…` 185,076 bytes; checksum manifest `F84981…` 312 bytes. Inspector: client 24, server 21, pack-owned 92, bundled third-party 0, `eula=false`. Exact MRPACK startup/UI/two-reload smoke passed; server ZIP remains unexecuted. |
| Pre-canonical CRLF-indexed output/smoke | EXACT BYTE-DIFFERENT HISTORICAL INPUT; NOT COUNTED | MRPACK `47F598…` used CRLF working-copy bytes where Git committed LF. Its forest smoke ran about 5m53s in-world, but it is not the canonical artifact and contributes zero current-matrix starts. TOML semantics were unchanged; the distribution byte identity was not. |
| Pre-final-snow-refresh output set | EXACT HISTORICAL BUILD/RUNTIME INPUT | Core 139,072 bytes, SHA-256 `FE484C613455AE50E7FD0AD1654802B8060295FFD63C41FC6F45A665C19A9F6F`; MRPACK `AD01F7…`; server ZIP `C228F8…`. This set predates the finalized data-only snow target. |
| Pre-cleanup runtime-evidence core JAR | EXACT HISTORICAL INPUT | 147,537 bytes; SHA-256 `740C47EFE283976274A9CE2DB46C27D3F8EC866E3901A0D656EDC667173FCD59`. The explicitly labeled pre-cleanup dedicated/client evidence in this report belongs to this build, not the current source. |
| Pre-cleanup dedicated server fresh/start/restart/reload | SERVER-RUN PASS — HISTORICAL INPUT | Exact Simple Knapping pin `LYGihTdT`; 1,638 recipes, 2 added/391 removed/0 failed, 13 stages, zero corrections/errors. Exact-export repetition remains open. |
| Two-player/team/late-join | UNVERIFIED | Not run. |
| GUI scales 1–4 and quest layout | PARTIAL / UNVERIFIED | One root and its detail were reviewed at the isolated default scale; scales 1–4 and the full graph remain open. |
| Provider models, textures, collisions, particles, and feedback | PARTIAL / UNVERIFIED | One spawn screenshot includes a visible ground rock; the required visual matrix remains open. |
| Final deterministic v0.0.4 artifacts and hashes | BUILT/HASHED/INSPECTED; CLIENT BASIC SMOKE PASS; HIGHER RUNTIME PENDING | Exact identities are recorded above and in `dist/SHA256SUMS.txt`. The exact MRPACK passed the bounded smoke; the exact server ZIP, command-free route, and higher gates remain open. No release or owner-acceptance claim follows. |
| Owner gameplay acceptance | NOT GRANTED | Explicitly pending. |

## Reviewed live-feedback packet

The first four reviewed screenshots remain bounded pre-fix/failure evidence from the third clean-world attempt, not proof of the later corrected client or route/visual acceptance:

- [`01-third-clean-world-untouched-spawn.png`](live-feedback/v0.0.4/01-third-clean-world-untouched-spawn.png)
- [`02-third-clean-world-single-root-quest.png`](live-feedback/v0.0.4/02-third-clean-world-single-root-quest.png)
- [`03-read-the-ground-quest-detail.png`](live-feedback/v0.0.4/03-read-the-ground-quest-detail.png)
- [`04-spawn-emi-blood-leak-before-fix.png`](live-feedback/v0.0.4/04-spawn-emi-blood-leak-before-fix.png)

The separate pre-final-snow-refresh startup/setup evidence is [`05-exact-current-jungle-start-commands-off.png`](live-feedback/v0.0.4/05-exact-current-jungle-start-commands-off.png). It proves the bounded historical command-off jungle start described above, not current-output behavior, movement, resource availability, the route, or broad visual acceptance. Exact identities and capture notes are in [`live-feedback/v0.0.4/README.md`](live-feedback/v0.0.4/README.md).

No new screenshot is claimed for the canonical artifact smoke. Its machine-readable runtime evidence is `build/reports/pack/canonical-client-runtime-log.json`; the world/instance observations are bounded to the startup/UI/save-reload facts recorded above.

## Required live route

A valid route uses a fresh isolated instance and survival world, with no creative mode or progression commands. It must prove natural stone/flint and deadfall, jungle viability, bare-hand tree denial, physical knapping, canonical knife/fiber/twine, at least two food choices, cow/pig retaliation, one Butchercraft carcass, physical campfire construction and primitive ignition, cooked food, a full sleepless night, the canonical hatchet, satisfying TreeChop felling, and save/reload reconciliation.

If the route deadlocks, the run stops. The defect is documented and fixed, then the route restarts in a new clean world; commands are not used to continue around it.

## Start matrix

| Environment | Runs complete | Required check |
|---|---:|---|
| Plains | 0 | stone/flint, stick, eventual fiber, viable food |
| Meadow | 1 startup/basic-UI only | Exact-final command-off world entered, saved, reloaded twice, and saved cleanly after each session; material checks and route viability remain open. |
| Forest | 0 exact-final | The byte-different pre-canonical `47F598…` forest smoke is historical and not counted. |
| Jungle (mandatory) | 0 exact-final | One pre-refresh command-off bamboo-jungle/jungle startup is retained as historical setup evidence only; it is not counted in the exact-final matrix, and material/no-dead-end proof remains open. |
| Taiga | 0 | same |
| Savanna | 0 | same |
| Swamp | 0 | same |
| Snowy biome/edge | 0 | same |
| Coast | 0 | same |
| Desert edge | 0 | same |
| Additional starts to reach at least 20 | 0 of 19 remaining | same |

## Historical evidence boundary

The v0.0.3 exact-source 15/15 GameTests, r5 four-to-six-entry EMI smoke, rejoin timings, and recorded artifacts/hashes remain valid only for that older implementation. They do not prove the new providers, deleted registries, 12-quest graph, 13-stage set, or new route. The later `47F598…` forest smoke (about 5m53s in-world) is likewise not counted: its six provider TOMLs came from CRLF working-copy bytes while Git committed LF, so it is byte-different from the canonical-LF distribution even though the TOML semantics did not change. The roughly 21-minute FE484C jungle startup is also historical and contributes no current start or route credit.

No merge, tag, release, CurseForge publication, or owner-acceptance claim follows from this report.
