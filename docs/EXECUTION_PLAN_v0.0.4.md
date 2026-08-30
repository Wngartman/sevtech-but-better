# Primitive Foundation v0.0.4 execution plan

Status: exact-current automation passes 122/122; the retired 22-test v0.0.1 later-age progression-spec contract is excluded. Exact 24-provider metadata covers 116 indexed sources and repository validation covers 386 release-candidate source files. Final deterministic outputs are built and inspected: core `FB145F…`, MRPACK `A6EB09…`, server ZIP `69B389…`, checksum manifest `F84981…`. A fresh canonical Prism import into `SBB v0.0.4 Canonical Artifact` loaded 29 mods and world `SBB v0.0.4 Canonical Smoke` in Survival/Normal/commands-off at meadow `-2.5 / 110 / 6.5`; exact-four EMI/Read the Ground rendering and two clean save/reloads passed. The bounded smoke ran about 3m39 in-world over about 5m02 wall time, collected nothing, and completed 0/12 quests. The current matrix is 1/20 meadow startup/basic UI only; Jade/fishing/food/deadfall/snow gameplay, remaining starts, the unexecuted exact server ZIP, multiplayer, progression persistence, full live visuals, migration, and owner acceptance remain open.

## Frozen starting point

- Working branch: `milestone/stone-age-v0.0.2`
- Known-good baseline: `acf4c2746549dcb8a40bb59bbb9dc4570ebec45a`
- Local rollback reference: `backup/primitive-foundation-v0.0.4-acf4c27`
- Draft pull request: `#1`
- Owner-authored untracked files excluded from all edits and commits: `Codex-SevTech-But-Better-v0.0.3-Live-Polish-Prompt.md`, `START_HERE.md`

## Strict playable boundary

The milestone begins with natural ground materials and ends immediately after the first tree is felled:

`ground materials -> knapping -> knife -> fiber -> twine -> food -> campfire -> first night -> hatchet -> first tree`

Pottery, charcoal, copper, permanent hearths, settlement systems, and every later Stone Age mechanic are out of scope. They may remain documented as future work but must not appear in the first-hour quest graph or opening EMI surface.

## Binding implementation rule

Every generic mechanic is implemented in this order:

1. focused mod;
2. focused mod plus configuration, datapack, or KubeJS;
3. focused mod plus a thin `sbb_core` adapter; and
4. custom code only when no suitable focused mod exists.

`sbb_core` remains authoritative for shared civilization state, provider evidence, access-token projection, team/rejoin reconciliation, story state, diagnostics, migrations, leak protection, and unique gaps. It does not retain a player-facing fallback for a mechanic owned by an admitted provider.

## Current source snapshot

Source inspection on 2026-08-30 shows:

- 5 FTB Quests chapters and exactly 12 required quests;
- 13 ProgressiveStages definitions: 12 earned access tokens plus `sbb:controlled_heat_future`, which is never granted in this milestone;
- This Rocks! `1.8.0` owns natural rocks/sticks;
- Simple Knapping `1.1.0` owns physical shaping;
- Primitive Start `1.0.0` owns plant fiber, twine, the primitive knife, and the primitive hatchet;
- Build Your Campfire `2.2.0` owns physical campfire construction/ignition;
- HT's TreeChop `0.19.3` owns standing-tree felling;
- Butchercraft `2.6.5` owns species carcasses and butchery. Tannery provider `1.0.3` remains pinned with all recipes disabled; it has no granted current/future ownership, and any hide-processing route requires separate admission and live testing;
- Friendly or Not `1.0.4` owns livestock retaliation; and
- Thief `1.2.4` owns low-level stealing, witness, and vanilla-reputation behavior.

The overlapping SBB ground-resource, fiber/cordage, knapping, primitive-tool, first-fire/hearth, tree-felling/stump, generic-carcass, livestock-retaliation, low-level village-law, and later Stone Age content has been removed or retired in the working tree. Obsolete root-level legacy advancements and retired `pit_kiln`/`fish_trap` entries are removed from the bundled vertical-slice manifest, and the core README describes the current thin boundary. Exact-current automation passes 122/122: core 47 across 16 suites, pack 70, and GameTests 5; the stale 22-test v0.0.1 later-age progression-spec contract is retired. Exact 24-provider metadata covers 116 indexed sources, and repository validation covers 386 release-candidate source files. The first two client helper crashes and the third-world Blood leak remain recorded as fixed failures. Exact Simple Knapping pin `LYGihTdT` plus a dedicated-only cancellable `HEAD` mixin passed disposable fresh/restart/reload cycles on the earlier pre-cleanup `740C47…` runtime JAR. Static EMI snapshots grow from 4 entries at spawn to 37 at hatchet/woodcraft; the never-granted future snapshot is 67, and 24 usable equivalent/incidental items are permanently viewer-hidden. Six bounded Butchercraft yield tables and six exact 16×16 provider textures pass static validation. Final deterministic outputs are core `FB145F…`, MRPACK `A6EB09…`, server ZIP `69B389…`, and checksum manifest `F84981…`; the canonical fresh meadow client startup/basic UI/two-reload smoke passes with 0/12 quests, while the command-free route and exact server execution remain pending.

The latest live attempt then exposed ProgressiveStages' Jade `stage_lock`/`stage_lock_entity` integration as a duplicate enforcement blocker and the fishing option as not yet hand-craftable. Pack-owned `config/jade/plugins.json` now disables both options, and the primitive fishing rod is a shapeless 2×2 recipe of two sticks plus two Primitive Start twine. Route tracing then found stale food milestone-condition IDs plus missing coherent forage/cooked paths. The advancement resources remain `food_route_fish`, `food_route_forage`, and `food_route_hunt`; their repaired conditions are `food_from_water`, `food_from_forage`, and `food_from_hunt`. The current build maps raw-kelp pickup to the food route and vanilla-campfire dried kelp to the cooked-meal milestone. A bounded oak-stick fallback covers the provider-native Overworld deadfall gap without overlapping provider-owned biomes: its exact blacklist includes `#c:is_cherry_grove`, `#c:is_dark_forest`, `#c:is_mangrove_swamp`, `#c:is_plains`, `#c:is_swamp`, `#minecraft:is_forest`, `#minecraft:is_jungle`, `#minecraft:is_ocean`, `#minecraft:is_savanna`, and `#minecraft:is_taiga`. The corrected This Rocks data targets exactly air or thin snow at the native `MOTION_BLOCKING_NO_LEAVES` candidate across 11 configured and 11 placed Overworld overrides. Vanilla `SimpleBlockFeature` still calls provider `canSurvive` at that cell and replaces thin snow. The placed overrides retain rarity 2/count 2/heightmap/biome filters; crimson and warped overrides are absent so provider nylium predicates remain authoritative. Shape-only selection mixins remain, but no custom snow/`canSurvive` code remains. Static/focused validation passes; fresh snowy-chunk proof is pending. Packwiz refresh covers 116 indexed sources.

## Ordered gates

1. **Candidate proof** — verify exact 1.21.1 NeoForge files, dependencies, licenses, native behavior, and configuration surfaces in isolated probes.
2. **Single ownership** — select one owner for ground resources, knapping, primitive tools/fiber, first fire, tree felling, carcasses, retaliation, and low-level law. Do not retain duplicate player-facing mechanics.
3. **Focused integration** — reduce `sbb_core` to milestone/state orchestration and thin compatibility where an admitted mod cannot expose the required event directly.
4. **First-hour presentation** — at most six quest chapters, only the current step visible, no optional `?` markers, sparse stage-aware EMI, readable opaque assets, and no future-tech leakage.
5. **Automated evidence** — deterministic generation, unit/data/KubeJS/pack validation, alpha scan, GameTests, clean client and dedicated-server logs, and save/reload checks.
6. **Survival evidence** — complete the required command-free sequence in a fresh isolated world, then audit 20 fresh starts across the named biome matrix with jungle mandatory. A blocked route is fixed and restarted in a new clean world; it is never bypassed with creative mode or commands.
7. **Publication handoff** — reproducible MRPACK, server ZIP, core JAR, SHA-256 manifest, privacy/status audit, and an honestly updated draft PR. No merge, tag, release, CurseForge publication, or owner-acceptance claim.

## Commit boundaries

1. Mod admission and exact lock/Packwiz/license metadata.
2. Core ownership reduction and adapters.
3. First-hour progression, quests, stages, recipes, loot, and assets.
4. Tests, validation, CI, and live-evidence documentation.
5. Deterministic package metadata and final PR reconciliation.

## Evidence labels

Decisions use `STATIC`, `AUTOMATED`, `COMPILED`, `SERVER-RUN`, `CLIENT-RUN`, `SURVIVAL-RUN`, `MULTIPLAYER-RUN`, or `OWNER-UNVERIFIED`. A lower label never substitutes for a higher runtime gate. Exact-current v0.0.4 evidence is `AUTOMATED` 122/122, including 5/5 GameTests. The canonical final MRPACK adds a bounded `CLIENT-RUN`: fresh meadow startup/basic UI and two reloads, about 3m39 in-world over about 5m02 wall time, with 0/12 quests and no collected items. Earlier disposable dedicated cycles used documented pre-refresh builds; the exact server ZIP is unexecuted. Quest transitions, the command-free route, remaining 19 starts, multiplayer, route persistence, full visuals, migration, and owner acceptance remain open.
