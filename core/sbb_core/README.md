# `sbb_core` 0.0.4-prealpha

Server-authoritative NeoForge orchestration for the Primitive Foundation opening on Minecraft 1.21.1 / Java 21.

`sbb_core` no longer registers generic primitive items, blocks, world generation, carcasses, campfires, or tree-felling content. Focused mods own those systems; the core records physical evidence, projects shared progression, prevents knowledge leaks, and supplies only the compatibility seams that the admitted providers require.

## Authoritative providers

- **This Rocks! Forge** owns low-profile ground rocks, flint-bearing stones, and fallen sticks.
- **Primitive Start** owns the flint knife, flint hatchet, plant fiber, twine, vegetation cutting, and hand-log restriction.
- **Simple Knapping** owns the interactive 5x5 knife-head and axe-head shaping interfaces.
- **Build Your Campfire 2.2** owns physical four-firewood construction, the unlit campfire, primitive ignition, and direct campfire cooking.
- **HT's TreeChop** owns persisted, size-sensitive cooperative chopping and tree felling.
- **Butchercraft** owns species carcasses, hooks, presentation, and processing. **Butchercraft: Tannery** remains pinned as a disabled dependency: all of its recipes are disabled, it owns no current or future route by implication, and any hide-processing use requires separate admission and live testing.
- **Friendly or Not** owns retaliation AI; the SBB seam narrows it to adult cows and pigs.
- **Thief** owns low-level village witnesses, property, crime, trade refusal, and golem response.

## Core responsibilities

The core owns one saved, server-authoritative milestone record with per-team receipts. Physical provider events complete the bounded route:

`awakened -> read_the_land / fallen_wood -> cutting_edge -> primitive_knife -> fibers_of_life -> twist_and_bind -> one food route -> food_from_land -> fire_by_design -> first_cooked_meal -> hungry_night -> hatchet -> first_tree`

`StoneAgeStagePlan` projects those receipts one way into the 13 ProgressiveStages definitions. FTB Quests consumes 14 display-less generated advancements under `data/sbb_core/advancement/stone_age`; the core has no second visible advancement tree. Reconciliation runs for joining players and team members, so a restart does not require a second physical action.

The JSON progression manifest explicitly gates critical vanilla boundaries while incomplete unclassified content remains report-only. It gates the vanilla crafting table and furnace family beyond the opening and contains no retired SBB primitive registry IDs. Complete runtime-registry classification remains a release-boundary report until a full capture is supplied.

## Compatibility seams

- `PrimitiveFoundationEvidenceBridge` recognizes admitted provider IDs and tags for ground collection, fallen wood, canonical tools, fiber/twine, food choice, campfire construction/ignition, cooking, night survival, and bed denial.
- `SimpleKnappingPatternGate` admits only the exact 5x5 knife and axe patterns at their knowledge boundaries.
- `SimpleKnappingDedicatedNetworkMixin` replaces the provider's eager client-handler linkage only on a physical dedicated server. Physical clients and integrated servers keep the provider's original registration path.
- `TreeChopEvidenceBridge` records only a completed provider operation with the canonical flint hatchet and ensures exactly one durability charge when the provider did not charge it.
- `FriendlyOrNotSpeciesMixin` limits retaliation to adult cows and pigs.
- `ButchercraftAngryGoalMixin` suppresses only Butchercraft's duplicate generic angry-animal target/attack goals; carcasses, hooks, workstations, tempting, and processing remain provider-owned.

## Commands

All commands require permission level 2 and exist for diagnostics or recovery, not ordinary progression:

- `/sbb status`
- `/sbb stage inspect`
- `/sbb stage grant <stage>`
- `/sbb audit`
- `/sbb repair`
- `/sbb registry unclassified`

## Validation

Safe local validation:

```powershell
$env:GRADLE_USER_HOME = "$PWD\.gradle-user-home"
.\gradlew.bat --no-daemon --no-parallel --max-workers=2 test build
.\gradlew.bat --stop
```

The repository-wide runner validates Java policy and provider contracts, generated progression data, pack scripts, exact provider pins, provider assets, and the exported pack index:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File ..\..\tools\RUN_AUTOMATED_TESTS.ps1 -Online
```

The owner GameTest runner starts a disposable NeoForge server and executes the five required core tests:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File ..\..\tools\OWNER_RUN_GAMETESTS.ps1 -TimeoutSeconds 600
```

Automated validation and server smoke tests do not replace the fresh, command-free survival route, start-biome matrix, multiplayer smoke, or owner visual acceptance. Those results belong in `docs/LIVE_TEST_REPORT_v0.0.4.md`.

The project license remains intentionally unselected. `All Rights Reserved` is private-prototype metadata, not a newly invented public license.
