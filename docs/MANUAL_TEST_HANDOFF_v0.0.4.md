# Manual Test Handoff — v0.0.4 Primitive Foundation

**Status:** exact-current automation 122/122, final outputs built/inspected, and one exact-final MRPACK meadow startup/UI/two-reload smoke passed; the command-free route and higher acceptance remain open<br>
**Purpose:** prove the exact first-hour route without creative mode, progression commands, or reused worlds

## Safety and identity

- Work only from the milestone branch and record the exact source commit/diff used.
- Use a uniquely named disposable v0.0.4 launcher instance and new worlds. Never overwrite an owner instance or world.
- Do not accept a dedicated-server EULA on the owner's behalf, expose a server publicly, sign into a new account, merge, tag, release, or publish.
- Treat every v0.0.3 artifact, instance, world, log, screenshot, and hash as historical. Do not reuse it for v0.0.4 acceptance.

## Prerequisite gate

The exact-current prerequisite suite passes 122/122 (core 47 across 16 suites, pack 70, GameTests 5), exact 24-provider metadata/116 indexed sources, 386-file release-candidate repository validation, isolated Packwiz export, and six live-downloaded provider-asset checks. The stale 22-test v0.0.1 later-age progression-spec contract is excluded. The final-source GameTest run passed 5/5 with all 13 stages at 11:32:54 in 264.3 ms. Final outputs are core 137,358 bytes SHA-256 `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8`, MRPACK 179,225 bytes SHA-256 `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA`, server ZIP 185,076 bytes SHA-256 `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1`, and 312-byte checksum manifest SHA-256 `F8498182E0DBCDDC5DE3C13E6E0A9A94DC87E61A9C7A32F0DCE403BDC161E50E`; structural inspection passes. The prior CRLF-indexed `47F598…` artifact and FE484C/AD01F7/C228F8 outputs are byte-different historical inputs only. The Simple Knapping dedicated repair uses exact provider pin `LYGihTdT` plus a dedicated-only cancellable `HEAD` mixin. Disposable server cycles passed on the earlier pre-cleanup `740C47…` runtime JAR; the exact `69B389…` server ZIP has not been executed. If an imported exact final client reports config correction, missing provider targets, unexpected spawn EMI, `ERROR`, `FATAL`, or mixin failure, stop.

One exact-final prerequisite smoke now passes. A fresh isolated Prism import of `A6EB09…` as `SBB v0.0.4 Canonical Artifact` verified bundled core `FB145F…`, NeoForge 21.1.249, and 29 mods. `SBB v0.0.4 Canonical Smoke` entered `minecraft:meadow` at `-2.5 / 110 / 6.5` in Survival/Normal with commands OFF, full health/hunger, empty inventory/hotbar, exact-four EMI Page 1 of 1, and the sole Read the Ground root with exact prose. Initial save/quit and two reload/save/quit cycles passed; the canonical `latest.log`/`debug.log` scanner passed 6,052 lines. The smoke spent about 3m39s in-world across about 5m02s wall time. Credit this only as 1/20 startup/basic-UI and basic world persistence. It completed 0/12 quests and did not test materials, provider mechanics, progression transitions, stage/item persistence, or route timing. The older `47F598…` forest smoke is pre-canonical CRLF-vs-LF byte history and contributes no current matrix credit.

One pre-final-snow-refresh command-off dense bamboo-jungle/jungle world entered and saved/exited cleanly on FE484C. Its reviewed startup capture is `live-feedback/v0.0.4/05-exact-current-jungle-start-commands-off.png`, SHA-256 `82EB5961C17134573BFAF0D4C36433000F5078966850415B6886564AF9773C32`. The attempted automated route made no movement: synthetic key/mouse paths changed UI/camera but F3 XYZ remained `0.698 / 95.000000 / 1.434`; the movement control was restored to `S` before quit. Do not credit current-output proof or route steps from that session. Continue only with reliable player input in a safe disposable world built from the exact final output, commands still off.

The latest live attempt stopped on newer pack/route blockers. Before continuing, verify that pack-owned `config/jade/plugins.json` keeps ProgressiveStages `stage_lock=false` and `stage_lock_entity=false`, and that the primitive fishing rod is a shapeless 2×2 hand craft from two sticks plus two Primitive Start twine. Also verify that resource advancements remain `food_route_fish`, `food_route_forage`, and `food_route_hunt` while their repaired milestone conditions are `food_from_water`, `food_from_forage`, and `food_from_hunt`; raw-kelp pickup is a forage route; vanilla-campfire dried kelp is a cooked-meal route; the post-twine canonical-knife wild-root potato drop converges through vanilla campfire baked potato; and the bounded oak-stick fallback covers the provider-native Overworld deadfall gap without overlapping any provider-owned stick biome or ocean. In fresh snowy chunks, verify natural provider rocks/sticks occupy and replace the native thin-snow target cell at ground level. The data-only seam is limited to 11 configured and 11 placed Overworld overrides, must retain provider survival, rarity/count/heightmap/biome behavior, and must leave crimson/warped nylium predicates unchanged. It must not create air-above-snow placement, model offsets, or snow preservation. These repairs pass static/focused checks but do not yet have fresh live proof; any recurrence stops the run.

## Fresh-client checks

1. Import the exact fresh MRPACK into a new instance.
2. Verify expected mod count/versions and scan `latest.log` plus `debug.log` for missing dependencies, config correction, KubeJS errors, mixin failure, registry errors, missing models/textures, and server/client-only loading mistakes.
3. Create a new survival world with no bonus chest and no commands.
4. Confirm no useful starting items, normal difficulty/settings, FTB Quests access, exactly one immediate root, and no mystery `?` quest.
5. Before collecting anything, open EMI and require exactly four entries: `ftbquests:book`, `minecraft:flint`, `minecraft:stick`, and `rocks:cobblestone_splitter`. Butchercraft Blood, water, lava, milk, and all later entries must be absent. If the count is not exactly four, stop and retain the world/logs/screenshots rather than continuing the route.

## Command-free route

Complete in order:

1. Find and normally collect natural This Rocks stone/flint.
2. Find and normally collect a fallen This Rocks stick. Repeat with the quest book held to prove it does not block pickup.
3. Confirm a jungle start is not a dead end.
4. Punch an ordinary tree with an empty hand and confirm no mining progress.
5. Open Simple Knapping through the admitted rock/flint interaction and shape the first knife blade.
6. Produce the canonical Primitive Start flint knife from that blade and an admitted handle.
7. Cut actual vegetation for Primitive Start plant fiber and make Primitive Start twine. Inspect both items for opaque/readable art.
8. Prove at least two of the forage, fish, and Butchercraft hunt choices. Confirm one choice advances the shared food quest without requiring all three.
9. Attack an adult cow or pig and verify believable Friendly or Not retaliation without RPG-like stats or unrelated species joining.
10. Obtain and process one species carcass through Butchercraft. Check models, hook interaction, yields, knife use, and duplication.
11. Physically assemble an unlit Build Your Campfire campfire from four admitted firewood pieces.
12. Ignite it with the dual-flint primitive method; record attempts, consumption, feedback, and any rain behavior.
13. Cook and eat accepted food at the campfire.
14. Survive one complete dusk-to-dawn interval without a bed.
15. Shape the Simple Knapping axe head and bind the canonical Primitive Start flint hatchet.
16. Fell an ordinary standing tree through HT's TreeChop. Record tree size, elapsed time, hits, tool damage, drops, animation/feedback, and whether the intended slow-but-satisfying feel is met.
17. Save, return to title, reload, and verify milestones, stages, quests, inventory, and EMI persist exactly once.

At every step check that only the immediate quest and appropriate EMI surface are visible. Pottery, charcoal, copper, permanent hearth, proper bed, and later settlement content must not leak.

## Twenty-start matrix

Run at least 20 fresh starts. Include plains, forest, jungle, taiga, savanna, swamp, snowy biome/edge, coast, and desert edge; jungle is mandatory. For every start record seed, spawn biome, search radius/time, and access to natural stone/flint, an admitted stick/handle, eventual fiber vegetation, and viable food.

Any dead start fails the matrix. Retain its seed and logs; do not teleport or seed resources to make it pass.

## Dedicated server and multiplayer

- The pre-cleanup runtime-evidence candidate passed fresh/start, restart, and reload cycles with exact Simple Knapping pin `LYGihTdT`; repeat the same cycle against the exact `69B389…` server ZIP and `FB145F…` core.
- Start the exported server in an isolated local directory only after the owner has handled any required EULA decision.
- Verify startup, one-player join, controlled shutdown, restart, and exact state reconciliation.
- With two players, verify shared team milestone projection, simultaneous/repeated evidence, item handoff, late join, disconnect/rejoin, no duplicate quest rewards, and no cross-team leakage.
- Cooperatively fell trees of different sizes and confirm exactly one intended hatchet durability charge per completed operation.
- Exercise livestock retaliation, Butchercraft processing, campfire use, and first-night state with both players.

## Visual and UI matrix

At GUI scales 1–4 inspect all five chapters and 12 quests for text fit, dependency hiding, icons, tooltips, no placeholder `?`, and correct live reveal. In-world, inspect rocks/sticks from several directions, knapping surface/patterns, fiber/twine, knife/hatchet, unlit/lit campfire, carcasses/hooks/cuts, retaliation feedback, tree-felling feedback, dropped items, and particles. Capture screenshots only after removing account/server identifiers.

## Stop and evidence rules

Stop immediately on crash, data loss, duplication, deadlock, missing natural resources, progression skip, future-content leak, broken model/texture, server divergence, or unrecoverable state. Preserve the instance/world/logs, write the minimal reproducer, fix the cause, and restart in a new clean world.

Return exact source/artifact hashes, launcher/runtime versions, both logs, 20-start table, route timings, TreeChop measurements, screenshots, server restart evidence, multiplayer observations, and every failure. A completed checklist is engineering evidence, not owner acceptance by itself.
