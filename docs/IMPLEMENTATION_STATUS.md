# Implementation Status

**Candidate:** `0.0.4-prealpha — Primitive Foundation`<br>
**Snapshot:** 2026-08-30<br>
**State:** current-source automation and final deterministic build/inspection pass; exact-final MRPACK import/startup/basic-UI/two-reload smoke passes. The command-free route, exact dedicated runtime, and higher acceptance gates remain open

This page separates source inspection from validation. The v0.0.3 automated/GameTest/r5/artifact record is historical and does not validate the rebuilt provider graph or opening.

## Present in the working tree (`STATIC`)

- Binding implementation order: focused mod; mod plus config/datapack/KubeJS; mod plus thin `sbb_core` adapter; custom only when no suitable focused mod exists.
- One selected owner per generic mechanic:
  - This Rocks! `1.8.0` — natural ground rocks and sticks.
  - Simple Knapping `1.1.0` — physical tool-head shaping.
  - Primitive Start `1.0.0` — plant fiber, twine, primitive knife, primitive hatchet.
  - Build Your Campfire `2.2.0` — physical first campfire and ignition.
  - HT's TreeChop `0.19.3` — standing-tree felling.
  - Butchercraft `2.6.5` — species carcasses and butchery. Tannery `1.0.3` remains pinned with all recipes disabled; it has no granted route ownership/admission, and any hide-processing use requires separate admission and live testing.
  - Friendly or Not `1.0.4` — adult cow/pig retaliation.
  - Thief `1.2.4` — low-level stealing, witness, and vanilla reputation.
- `sbb_core` remains server-authoritative for shared milestones/state and retains only provider evidence, stage projection, reconciliation, story, diagnostics, migrations, leak protection, and narrow adapters.
- The old player-facing SBB ground-resource, fiber/cordage, knapping, primitive-tool, campfire/hearth, felling/stump, generic-carcass, livestock-retaliation, low-level village-law, pit-kiln/future-heat, bedroll/storage/fish-trap, and obsolete presentation surfaces are removed or retired in the current diff.
- FTB Quests source contains 5 chapters and exactly 12 required quests. The route ends at the first felled tree.
- ProgressiveStages source contains 13 definitions: 12 earned access tokens and the never-granted `sbb:controlled_heat_future` lock.
- Exact-current automation passes 122/122: 47/47 core tests across 16 suites, 70/70 pack tests, and 5/5 GameTests. The final-source GameTest run completed at 11:32:54 in 264.3 ms and loaded all 13 stages. Focused dedicated-seam tests passed 10/10 and focused pack seam checks passed 2/2 in the earlier suite. Exact 24-provider metadata/116 indexed sources, 386 release-candidate repository source files, an isolated Packwiz export, and six live-downloaded provider-asset checks also passed. The retired 22-test v0.0.1 later-age progression-spec contract is excluded from current evidence.
- The clean headless rerun loads all 13 stage definitions and passes 5/5 GameTests with no `ERROR`.
- Core-only development logs expected `ClassNotFound` warnings for optional Butchercraft, Friendly or Not, and This Rocks mixin targets absent from that reduced classpath. This is not evidence that those targets load in the distributed pack.
- The first integrated launch crashed because `ButchercraftAngryGoalMixin` had a non-private static helper. The final repair moved `ButchercraftGoalPolicy` completely outside the defined mixin package to `dev.sbb.core.compat`.
- The first run emitted six `CONFIG_SCHEMA_CORRECTION` warnings. Provider-written canonical formatting/comments were copied back for the six TOMLs and a focused config regression was added. CI later caught that Packwiz had indexed their CRLF working-copy bytes while Git committed LF; the index now hashes the canonical committed LF bytes and line endings are regression-checked.
- A subsequent clean integrated client reached the main menu. The runtime scanner passed 179 lines with no `Correcting`, `ERROR`, `FATAL`, or mixin-failure finding.
- The second clean-world attempt crashed at 08:27:37 on a non-private helper in `FriendlyOrNotSpeciesMixin`; the decision now lives in `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`.
- `MixinStructureTest` source-scans every `*Mixin.java` and fails on non-private helper declarations.
- The third clean world entered at 08:32 with an empty inventory and exactly one FTB root. Spawn EMI exposed five entries because Butchercraft Blood leaked. Acceptance stopped; the world was saved and exited without collection.
- The source fluid tag viewer-hides Blood, water, lava, and milk. The exact-final meadow smoke repeated the corrected exact-four spawn surface—stick, flint, cobblestone splitter, and FTB Quest book—with Blood absent before and after reload. The sole FTB root and exact Read the Ground prose were verified; live progression reveal/refresh and later information surfaces remain open.
- The Simple Knapping dedicated seam is resolved against exact provider pin `LYGihTdT` by a dedicated-only cancellable `HEAD` mixin. Focused seam tests pass 10/10 and focused pack seams pass 2/2.
- Final deterministic outputs are built and inspected: core 137,358 bytes SHA-256 `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8`, MRPACK 179,225 bytes SHA-256 `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA`, server ZIP 185,076 bytes SHA-256 `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1`, and checksum manifest 312 bytes SHA-256 `F8498182E0DBCDDC5DE3C13E6E0A9A94DC87E61A9C7A32F0DCE403BDC161E50E`. Inspector results are client 24, server 21, pack-owned 92, bundled third-party 0, `eula=false`. The exact MRPACK/client has bounded runtime evidence; the exact server ZIP remains unexecuted. The earlier `47F598…` CRLF-indexed artifact and FE484C/AD01F7/C228F8 trio are byte-different historical inputs only.
- A fresh isolated Prism import created `SBB v0.0.4 Canonical Artifact` from MRPACK `A6EB09…` and verified bundled core `FB145F…` / 137,358 bytes, NeoForge 21.1.249, and 29 mods. Fresh `SBB v0.0.4 Canonical Smoke` used Survival, Normal, commands OFF and entered `minecraft:meadow` at `-2.5 / 110 / 6.5` with full health/hunger and an empty inventory/hotbar. Exact-four EMI Page 1 of 1 rendered before and after reload; the sole Read the Ground root/title/prose rendered during the initial session. Clean save/quit and two reload/save/quit cycles passed. About 3m39s in-world over about 5m02s wall time produced a 6,052-line combined canonical `latest.log`/`debug.log` scan with `PASS`; report `build/reports/pack/canonical-client-runtime-log.json` records the bounded result. This proves one exact-final startup/basic-UI/basic-world-persistence smoke and 0/12 quests, not a route or progression-persistence result.
- One pre-final-snow-refresh Survival world started with Allow Commands visibly off, Normal difficulty, the modded-datapack warning accepted, title-screen evidence of 29 loaded mods, FE484C plus all 24 provider pins, and a dense bamboo-jungle/jungle spawn. The roughly 21-minute session saved/exited cleanly. Synthetic inputs changed UI/camera but F3 XYZ remained exactly `0.698 / 95.000000 / 1.434`; the movement control was restored to `S` before quit. This is one bounded historical command-off start, not a completed route or proof of current-output behavior or jungle resource viability.
- Disposable fresh/start, restart, and reload dedicated cycles passed with 1,638 recipes, 2 added/391 removed/0 failed, 13 stages, and zero corrections/errors on the pre-cleanup 147,537-byte runtime-evidence core, SHA-256 `740C47EFE283976274A9CE2DB46C27D3F8EC866E3901A0D656EDC667173FCD59`. That historical runtime input is not the current-source binary or final distribution-artifact identity.
- Static safety cleanup removes obsolete root-level legacy advancements and retired `pit_kiln`/`fish_trap` entries from the bundled vertical-slice manifest. The core README now documents the thin v0.0.4 orchestration/adapter boundary.
- Static EMI snapshots contain: spawn 4, awakened 4, stone 5, edge 6, knife 7, fiber 8, twine 27, food 29, firecraft 34, cooking 34, night 36, hatchet 37, woodcraft 37, and never-granted future 67. The current slice tops out at 37. Twenty-four equivalent/incidental items are permanently hidden from the viewer while remaining usable.
- Six bounded Butchercraft yield tables replace provider stock extremes.
- The provider-asset scan passes six exact 16×16 item textures—Primitive Start knife, hatchet, fiber, twine and Simple Knapping knife blade, axe head—with zero partial-alpha pixels. Live rendering is unverified.
- The latest live route exposed ProgressiveStages' Jade `stage_lock` and `stage_lock_entity` integration as a duplicate enforcement blocker. The pack now owns `config/jade/plugins.json` and sets both to `false`, preserving `sbb_core` authority and Jade's presentation-only role.
- The fishing option was not yet a true hand-craft route. The primitive fishing rod is now a shapeless 2×2 recipe using two sticks plus two Primitive Start twine. Both latest fixes await fresh exact-export live retest.
- Route tracing then exposed incorrect food milestone-condition IDs, incomplete fish/cooked paths, and a provider-native Overworld deadfall gap. The advancement resources remain `food_route_fish`, `food_route_forage`, and `food_route_hunt`; their repaired conditions use `food_from_water`, `food_from_forage`, and `food_from_hunt`. Current source maps raw-kelp pickup to the food route, maps vanilla-campfire dried kelp to the cooked-meal milestone, adds a bounded post-twine canonical-knife wild-root potato drop that converges through vanilla campfire baked potato, and supplies a bounded oak-stick fallback. Its exact blacklist excludes every provider-owned stick biome plus oceans, including `#c:is_cherry_grove`, `#c:is_dark_forest`, and `#c:is_mangrove_swamp`. Focused checks pass; fresh live retest is pending.
- The corrected This Rocks snow data leaves vanilla `HeightmapPlacement` on `MOTION_BLOCKING_NO_LEAVES` and changes exactly 11 configured targets—2 rocks plus 9 Overworld sticks—to admit air or `minecraft:snow` at the native candidate cell. Vanilla `SimpleBlockFeature` then calls the provider block's `canSurvive` at that cell and replaces thin snow, so the provider evaluates the actual substrate and its y=0 model remains ground-level. Eleven placed overrides retain rarity 2, count 2, the native heightmap, and biome filter. Crimson/warped overrides are absent, preserving upstream nylium predicates. The earlier custom Rock/Stick `canSurvive` injections/policy are retired; the independent compact selection-shape mixins remain. Focused worldgen validation, six provider-seam tests, targeted compile/MixinStructure, and full pack validation pass. Density/biome ownership is unchanged; the seam grants no air-above-snow survival, model offset, or snow preservation. Fresh snowy-chunk proof remains open.
- Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level model/service APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. Treat this as migration/retirement debt, not active later-age gameplay.

## Exact current opening

`Read the Ground -> Gather Deadfall -> Open Knapping -> The First Knife -> Cut Plant Fiber -> Twist and Bind -> Choose a Meal -> Build Your Campfire -> Cook a Meal -> Through the Night -> Haft a Hatchet -> Fell the First Tree`

Pottery, charcoal, copper, permanent hearths, proper beds, settlement systems, and later Stone Age mechanics are outside v0.0.4.

## Evidence not yet collected

- Every legitimate quest/stage/EMI transition beyond the verified untouched-spawn surface.
- Command-free survival route to the first tree.
- Nineteen additional fresh starts and the remaining targeted-biome matrix; the one exact-final meadow start proves startup/basic UI only, not material availability or a route. Historical forest and jungle starts are not counted.
- Quest/stage/item/progression persistence across save/reload and rejoin; basic world reload alone passed.
- Repeat of the passing dedicated fresh/start/shutdown/restart/reload cycle against the exact final `69B389…` server ZIP and `FB145F…` core.
- Two-player/team/late-join behavior.
- GUI scales 1–4, quest/EMI reveal, models, textures, collisions, particles, and feedback.
- Exact-final dedicated-server runtime plus the client command-free route; bounded client import/startup/basic-save proof now passes.
- Owner gameplay acceptance.

## Principal live risks

- This Rocks availability has no accepted density guarantee, and gravel rocks require literal gravel.
- The bounded This Rocks configured-target snow seam passes static/focused validation but has no fresh snowy-chunk placement proof.
- Simple Knapping per-world SavedData may overlay datapack recipes/patterns.
- Build Your Campfire dual-flint ignition uses untuned provider RNG.
- TreeChop timing, actual durability, jungle/player-built trees, reload, and cooperative use are unverified.
- Butchercraft carcass/duplication behavior, Friendly-or-Not retaliation plus Butchercraft-goal suppression, and Thief village behavior are not integrated-live verified.
- Source deletion does not prove old registry IDs are absent at runtime or that v0.0.3 worlds can migrate safely.
- Dormant serialized legacy records and low-level APIs remain migration/retirement debt. Normal gameplay does not activate them, but permission-2 `/sbb repair` can inspect/normalize legacy tombstones.

Current reports: [mod-first audit](MOD_FIRST_AUDIT_v0.0.4.md), [deletion report](PRIMITIVE_DELETION_REPORT_v0.0.4.md), [design](PRIMITIVE_FOUNDATION_DESIGN_v0.0.4.md), [live status](LIVE_TEST_REPORT_v0.0.4.md), [manual handoff](MANUAL_TEST_HANDOFF_v0.0.4.md), and [known issues](KNOWN_ISSUES_v0.0.4.md).

Keep draft PR #1 unmerged. Do not tag, release, publish to CurseForge, or claim owner acceptance.
