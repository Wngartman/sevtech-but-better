# Primitive Deletion Report — v0.0.4

**Evidence level:** source comparison plus online automated and headless GameTest validation against `acf4c2746549dcb8a40bb59bbb9dc4570ebec45a`<br>
**State:** deletions are present in the candidate; exact-current automation and final deterministic build/inspection pass. The canonical client has only a bounded 1/20 meadow startup/basic-UI/two-reload smoke with 0/12 quests; earlier dedicated evidence used pre-refresh builds, and exact server execution, the command-free route, and full in-world orphan/migration acceptance remain unverified

## Why these systems were removed

The v0.0.3 implementation duplicated generic mechanics that are now assigned to focused providers. The v0.0.4 architecture requires one player-facing owner. Retaining old registries, recipes, loot, worldgen, quests, or EMI entries as fallbacks would create ambiguity and progression leaks.

## Removed or retired duplicate surfaces

| Area | Representative SBB source removed/retired | Selected replacement |
|---|---|---|
| Ground resources and spawn seeding | `GroundResourceBlock`, `SpawnResourceSeeder`, `SpawnResourceAudit`, `SpawnResourcePlan`; SBB loose stone/flint/fallen branch IDs, blockstates, models, loot, biome modifiers, configured/placed features, and tags | This Rocks! |
| Fiber and cordage | Fiber tuft worldgen; custom plant-fiber and cordage registry entries, recipes, models, textures, and tags | Primitive Start plant fiber and twine |
| Knapping and first edge | `KnappingSurfaceBlock`, `KnappingStoneItem`, `HandstoneItem`, `KnappingPolicy`; custom sharp-flake/hafted-knife items, recipes, models, and textures | Simple Knapping plus Primitive Start knife |
| First fire and hearth | `FirestarterItem`, `FireIgnitionPolicy`, `AuthoredHearthService`, `SealedHearthMarkerBlock`; custom firestarter/protected-campfire/hearth recipes, markers, models, loot, and worldgen | Build Your Campfire |
| Hatchet and felling | `PrimitiveAxeItem`, `FellingLogBlock`, `FellingLogBlockEntity`, `TreeFellingScanner`, `TreeFellingPolicy`, `LogHarvestPolicy`; custom primitive-axe/felling-log assets and stump route | Primitive Start hatchet plus HT's TreeChop |
| Carcasses and food proxies | `CarcassItem`, generic carcass registry/loot, and SBB meat proxy paths | Butchercraft species carcasses, hooks, cuts, and recipes |
| Livestock response | `ReactiveLivestockPolicy` and its custom event path | Friendly or Not, narrowed to adult cows/pigs |
| Village law | `VillageLawPolicy` and low-level custom witness/event handling | Thief for low-level behavior; SBB retains only civilization-scale interpretation |
| Later Stone Age systems | `PitKilnBlock`, `PitKilnBlockEntity`, `PitKilnProcess`, `FiredVesselItem`, copper/heat policies, kilns, vessels, molds, charcoal/copper recipes and advancements | Out of scope for v0.0.4; no current replacement claim |
| Other out-of-scope primitive blocks | Bedroll, fish trap, processing stump, woven basket, sealed-hearth marker, related block entities, recipes, loot, models, and textures | Deferred; none belongs in the first-tree milestone |
| Obsolete presentation | Old 61-node quest surface, obsolete root-level legacy advancements, and player-facing assets for deleted mechanics | Five chapters, 12 required quests, 14 current hidden Stone Age evidence advancements |

The current diff also removes the broad `SbbBlocks`, `SbbItems`, `SbbBlockEntities`, `SbbEffects`, and `SbbTags` registration layer associated with the retired player-facing content. This does not mean `sbb_core` was removed.

## Retained `sbb_core` responsibility

The core remains responsible for:

- versioned shared civilization and team milestone state;
- one-way milestone-to-ProgressiveStages projection;
- provider evidence observation and causal milestone completion;
- rejoin/restart reconciliation and repair diagnostics;
- shared story/metastate interpretation;
- future-information and progression-leak protection; and
- narrow adapters where a provider does not expose the exact event or policy seam.

Current thin integrations include `PrimitiveFoundationEvidenceBridge`, `SimpleKnappingPatternGate`, `TreeChopEvidenceBridge`, This Rocks compact selection-shape mixins plus configured/placed target data, the Friendly or Not species mixin, `ButchercraftAngryGoalMixin`, and the exact-pin Simple Knapping dedicated network seam. The retired Rock/Stick `canSurvive` injection approach and all snow handlers/policy are removed; the two independent shape-only mixins remain. Eleven configured overrides—2 rocks plus 9 Overworld sticks—admit air or thin snow at the native `MOTION_BLOCKING_NO_LEAVES` cell; vanilla `SimpleBlockFeature` then calls provider `canSurvive` at that cell and replaces thin snow. Eleven placed overrides retain rarity 2/count 2/heightmap/biome filters, and absent crimson/warped overrides preserve upstream nylium predicates. Focused worldgen validation, six provider-seam tests, targeted compile/MixinStructure, and full pack validation pass. The seam changes no Nether behavior, density/biome ownership, air-above-snow survival/model offset, or snow preservation; fresh snowy-chunk proof remains open. The two client helper failures were repaired through compat policies and remain covered by `MixinStructureTest`. The `LYGihTdT` Simple Knapping seam uses a dedicated-only cancellable `HEAD` mixin and passed 10/10 focused core checks and 2/2 pack seam checks; pre-cleanup disposable fresh/restart/reload cycles also passed. Exact-current automation is 122/122; the stale 22-test v0.0.1 later-age contract is retired. Final inspected outputs are core `FB145F…`, MRPACK `A6EB09…`, server `69B389…`, and manifest `F84981…`. Obsolete root-level legacy advancements and the retired `pit_kiln`/`fish_trap` entries are removed from the bundled vertical-slice manifest; the core README now describes only current orchestration/adapters. The canonical client passed only a bounded meadow startup/basic-UI/two-reload smoke with 0/12 quests; exact server execution, the command-free route, live AI, physical knapping, full-route orphan checks, and migration remain unverified.

Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level model/service APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. Treat this as migration/retirement debt, not active later-age gameplay. This report therefore does not claim that every legacy data model or service API was physically deleted.

## Remaining deletion acceptance gates

- Import/load the exact final `FB145F…`/`A6EB09…`/`69B389…` output set; the prior `47F598…` forest smoke and FE484C/AD01F7/C228F8 trio are historical and must not be counted as current.
- Search the live registry, creative inventory, EMI, recipes, loot, worldgen, quests, commands, and saved data for every retired `sbb_core` ID.
- Confirm fresh worlds do not generate retired blocks and old v0.0.3 assets do not mask missing provider resources.
- Confirm no duplicate SBB event handler awards the same milestone as a provider bridge.
- Decide and document migration behavior before claiming an existing v0.0.3 world can be opened safely. Fresh-world acceptance does not prove migration compatibility.

Until those checks pass, this report describes source-tree deletion, not accepted runtime absence.
