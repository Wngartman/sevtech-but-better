# `sbb_core` 0.0.3-prealpha

Server-authoritative NeoForge core for the Hungry Night vertical slice.

Pinned toolchain: Minecraft 1.21.1, NeoForge 21.1.249, ModDevGradle 2.0.144, Gradle 9.2.1, Java 21. The NeoForge pin comes from official Maven metadata; the build layout follows the official 1.21.1 ModDevGradle MDK.

## Authority and persistence

- Exactly one civilization authority exists: custom `SbbWorldData` stored in the Overworld as `data/sbb_core_civilization.dat`. It owns the shared civilization stage, heat tier, milestones, shared archive, crime ledger, and optional mob-profile test override.
- Saved data is explicitly versioned at v2. Loading accepts the legacy v0/v1 layouts, normalizes invalid enum/UUID/list values, logs migration or corruption findings, and exposes permission-gated audit/repair commands. V2 persists one-time join grace, actor-scoped pending hearth crafts, exact authored-hearth coordinates, and the existing shared/personal records.
- Player profiles remain inside the same canonical saved record but never advance the civilization by themselves. The only implemented optional expertise is `KILN_SENSE`, awarded to every player responsible for a qualifying vessel/crucible firing even when the shared pit-kiln milestone already exists or that actor logs out before completion; it reveals exact kiln progress.
- The JSON progression manifest is an integration boundary, not a second stage owner. Invalid reloads fail closed to the previous valid manifest. Declared future namespace `create` is denied; unclassified content remains `report_only` for this incomplete capture.

## Interaction-driven slice

Normal play does not require `/sbb stage grant`.

1. Small pickup blocks for loose stone, loose flint, fallen branches, fiber tufts, and optional clay lumps are injected as sparse, biome-filtered placed features. Empty-hand use collects them; breaking uses explicit loot tables. On the first login, a persisted, deterministic safety plan non-destructively attempts to place stone, flint, branch, and fiber on empty supported positions within 18 blocks of shared spawn, while clay remains site-dependent. The older finite sneak-forage transformations remain as fallback routes across dirt, sand, snow, gravel, stone, leaves, and water-adjacent ground.
2. Use loose flint on the dry top of a sturdy block to place a thin, visible knapping workpiece. It persists its world state, returns the original flint if broken early, rejects empty-hand/flint clicks, and needs exactly three deterministic strikes with a reusable loose-stone percussor. The final visible strike yields one sharp flake and completes `cutting_edge`; there is no recipe-grid fallback.
3. Bare-hand log mining is stopped at break-speed, left-click, harvest, and final-break hooks for both `#minecraft:logs` and the `sbb_core:admitted_logs` extension tag. Survival/adventure players receive zero progress, no drop, and a rate-limited action-bar/wood-hit hint. Creative players bypass it; the explicit debug bypass is permission level 2 while holding a debug stick. Crafting the primitive axe records `hatchet`. Sneak-use it at the grounded base of a bounded, canopied tree to snapshot up to 64 connected admitted logs without loading chunks. Four to nine size-scaled strikes deepen a persistent visible notch; completion recovers each unchanged upper log once, leaves the base as a processing stump, and records `first_tree` plus `working_stump`. Three further stump cuts yield two worked billets, one bark sheet, and two split firewood, then record `wood_products`.
4. The protected campfire recipe is exactly stick + worked billet + plant fiber + loose stone. Vanilla campfire and vanilla campfire-fish recipes are false-overridden. Its craft proof is persistent and actor-scoped; the matching placement records the exact dimension/coordinates in shared state and a marker on that campfire block entity. Only a lit, recorded, marked hearth applies the small server-side `hearth_warmth` effect.
5. Two independent early food paths are present: a deterministic fish trap catches cod after 60 seconds beside horizontal water, and finite forage yields edible wild roots across the ground types above. A third path replaces common passive-animal meat drops with a carcass, which must be cut using a flake or knife. Only consuming authored `cooked_meat` or `prepared_fish`, after `cutting_edge` and protected-hearth placement, completes `first_cooked_meal`.
6. A bedroll sets a forced respawn position but cannot skip time. `hungry_night` requires continuous Overworld presence from nightfall to dawn; death/respawn, logout, dimension change, a long tick gap, or a server restart fails that attempt closed.
7. A pit kiln progresses only with four dirt/clay/mud walls and a lit campfire directly below. It persists mode, progress, completion, charcoal charge, reusable-crucible proof, and last actor. Breaking it returns intact input or completed output. It fires two distinct objects (`unfired_vessel` and `unfired_crucible`), makes charcoal, and can make a small copper bead only with charcoal-tier heat plus a fired crucible.
8. Prologue advances automatically to Settlement only after cutting edge, authored cooked meal, survived night, bedroll, and first pit firing. Any vanilla bed can skip time only after Settlement, charcoal-tier heat, and one exact pack-authored `sbb:settlement_proper_bed` craft: three `sbb_core:bedroll` over three `minecraft:oak_planks`, producing `minecraft:white_bed`. A found village bed cannot supply that persisted proof. Copper proof is visible foreshadowing only: it does **not** unlock Metallurgy or later ages in this candidate.

The Field Journal item opens Patchouli book `sbb:field_journal` when Patchouli 1.21.1 is present. Patchouli is a `compileOnly` soft integration and is not bundled. If it is absent or its API linkage fails, the same item remains a concrete server-readable fallback for stage, heat, shared milestone/archive entries, personal expertise, and latest personal observation. Patchouli is presentation only and never owns progression.

Village law uses an actual `ServerLevel.isVillage` POI boundary plus a nearby villager with line of sight. Witnessed chest/barrel/bed/crop/workstation/hay damage or use and common-livestock killing affect only the offender's single prototype reputation score; it is not yet per-village. Negative reputation produces a visible wary-trade response and wanted/hostile reputation refuses trade. Serious witnessed harm temporarily alerts one nearby golem; bell restitution shortens or clears that anger in proportion to remaining debt. Gifts/restitution at a witnessed village bell can repair reputation. Ruin interactions record sparse personal coordinates plus a shared archive milestone. Finer ownership and stable cross-chunk village identity are deliberately future work.

The default early mob profile is vulnerability-oriented. The settlement profile gives a bounded minority of newly spawned zombies a non-dropping stone sword after vanilla spawn finalization; it does not inflate health. On that player's first login while the organized profile is active, a persisted one-time five-minute grace suppresses organized equipment on new zombies within 32 blocks. Prologue logins do not spend it. Logging out or restarting ends any remaining transient window, and reconnecting cannot refresh it.

## Server commands

All commands require permission level 2.

- `/sbb status`
- `/sbb stage inspect`
- `/sbb stage grant <stage>` — monotonic recovery/test command; future stages are not normal 0.0.1 gameplay
- `/sbb audit`
- `/sbb repair`
- `/sbb registry unclassified` — separately reports boundary-unlisted, outside-boundary report-only, and future-namespace-denied counts plus the first 20 of each
- `/sbb mobprofile test <early|settlement|early_vulnerability|organized_threats|off>`

Canonical advancement IDs are:

`sbb_core:read_the_land`, `sbb_core:cutting_edge`, `sbb_core:hatchet`, `sbb_core:first_tree`, `sbb_core:working_stump`, `sbb_core:wood_products`, `sbb_core:food_from_water`, `sbb_core:first_cooked_meal`, `sbb_core:hungry_night`, `sbb_core:place_to_return`, `sbb_core:stranger_at_gate`, `sbb_core:fire_in_earth`, `sbb_core:charcoal`, `sbb_core:home_not_hole`, `sbb_core:echoes_beneath_soil`, and `sbb_core:copper_proof`.

## Validation

Safe local validation (does not launch Minecraft):

```powershell
$env:GRADLE_USER_HOME = "$PWD\.gradle-user-home"
.\gradlew.bat --no-daemon --no-parallel --max-workers=2 test compileJava processResources
.\gradlew.bat --no-daemon --no-parallel --max-workers=2 build
.\gradlew.bat --stop
```

Seven NeoForge GameTests are compile-registered in `SbbGameTests`: critical opening gates/food causality/forage, kiln structure, recoverable quarantine, actual bare-hand log speed/harvest hooks, actual ground-resource pickup blocks, the three-strike knapping workpiece, and deliberate felling through three-cut stump products. Their original empty structure is deterministically generated at `build/generated/sbbGameTestResources/data/sbb_core/structure/empty.nbt` and packaged as `data/sbb_core/structure/empty.nbt`.

Owner-only integration command (starts a disposable GameTest server; Codex does not run it):

```powershell
$env:GRADLE_USER_HOME = "$PWD\.gradle-user-home"
.\gradlew.bat --no-daemon --no-parallel --max-workers=2 runGameTestServer
```

## Known runtime boundaries

- This build is compile/unit/resource/package validated only until an owner runs the dedicated GameTest server or a real multiplayer world. Do not treat compiled GameTests as executed GameTests.
- Data-driven biome modifiers and configured/placed feature JSON are structurally validated and packaged but have not been registry-decoded or observed across real generated biomes. The first-login seeder is source/compile tested only; it never overwrites non-air blocks and retries if the four required resources cannot all be placed in loaded spawn chunks.
- Knapping, felling, and stump GameTests are compiled but not executed. The felling scanner intentionally requires a grounded base, tagged canopy evidence, and a bounded connected-log cluster; giant/custom trees beyond 64 connected logs fail closed, and pack authors must extend `sbb_core:admitted_logs`/`sbb_core:admitted_canopies` for nonstandard trees. Visual models use lightweight vanilla-texture geometry and still require owner in-game readability acceptance.
- Player-inventory transfer enforcement scans once per second and moves denied stacks intact into an empty personal ender-storage slot. If storage is full, the stack remains preserved but unusable and a warning is recorded. Hoppers/pipes that keep items entirely outside player inventories are not intercepted in this slice.
- Protected-hearth provenance verifies the exact authored ingredient multiset, then carries a persistent pending proof on the crafter rather than on the physical item stack. This prevents a found campfire from qualifying by itself, but a crafter can transfer the crafted stack and later spend the pending proof on another campfire; stack-attached provenance is not implemented. Shared first-meal causality still requires at least one successfully recorded authored-hearth placement, while warmth requires the exact recorded live hearth position and block-entity marker.
- Village ownership is intentionally POI-and-witness scoped, not a per-container deed graph. Prototype village IDs are dimension/chunk based, so crimes and bell restitution across chunk boundaries can mismatch. Stolen-item provenance and `TransferPolicy` laundering are pure-policy/test seams only, not runtime adapters. Loot-table provenance, arbitrary modded substitutes, and non-player automation remain part of the manifest capture backlog.
- Mechanical through Continuance are namespace/integration placeholders. Only an explicit operator recovery/test grant can enter them here.

The project license remains intentionally unselected. `All Rights Reserved` is private-prototype metadata, not a newly invented public license.
