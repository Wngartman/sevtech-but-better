# Primitive Foundation Design — v0.0.4

## Milestone boundary

The complete playable boundary is:

`ground materials -> knapping -> knife -> fiber -> twine -> food -> campfire -> first night -> hatchet -> first tree`

The milestone ends immediately when the first ordinary standing tree is felled through HT's TreeChop. Pottery, charcoal, copper, permanent hearths, proper beds, settlement progression, and every later Stone Age system are out of scope.

## Exact quest graph

The source contains 5 chapters and exactly 12 required quests. FTB Quests is presentation; physical provider evidence recorded by `sbb_core` is authoritative.

| # | Chapter | Quest | Required physical proof | Access projection |
|---:|---|---|---|---|
| 1 | Read the Ground | Read the Ground | Break and collect a natural This Rocks ground rock/flint | `sbb:awakened`, `sbb:stone_knowledge` |
| 2 | Read the Ground | Gather Deadfall | Break and collect a natural This Rocks fallen stick | no new token |
| 3 | Make an Edge | Open Knapping | Open Simple Knapping with the admitted rock/flint interaction and produce the knife-blade evidence | `sbb:edge_knowledge` |
| 4 | Make an Edge | The First Knife | Combine the Simple Knapping blade with an admitted stick into the Primitive Start flint knife | `sbb:knife_knowledge` |
| 5 | Fiber and Food | Cut Plant Fiber | Use the Primitive Start knife on accepted vegetation | `sbb:fiber_knowledge` |
| 6 | Fiber and Food | Twist and Bind | Produce Primitive Start twine | `sbb:twine_knowledge` |
| 7 | Fiber and Food | Choose a Meal | Complete forage, fish, or Butchercraft hunt evidence; one route completes the quest | `sbb:food_knowledge` |
| 8 | Fire and Night | Build Your Campfire | Physically assemble four admitted firewood pieces and ignite the provider campfire | `sbb:firecraft_knowledge` |
| 9 | Fire and Night | Cook a Meal | Cook and eat accepted food at the campfire | `sbb:cooking_knowledge` |
| 10 | Fire and Night | Through the Night | Remain alive from dusk to dawn without a bed | `sbb:night_knowledge` |
| 11 | The First Tree | Haft a Hatchet | Knap the admitted axe head and bind the Primitive Start flint hatchet | `sbb:hatchet_knowledge` |
| 12 | The First Tree | Fell the First Tree | Fell one ordinary standing tree through HT's TreeChop | `sbb:woodcraft_knowledge` |

The three food advancement resources (`food_route_forage`, `food_route_fish`, and `food_route_hunt`) converge on the single required Choose a Meal quest and `food_knowledge` token. Their repaired milestone conditions are `food_from_forage`, `food_from_water`, and `food_from_hunt`. This is why 12 quests use 14 hidden evidence advancements. Raw-kelp pickup is forage evidence and vanilla-campfire dried kelp is cooked-meal evidence. After twine, cutting admitted wild-root vegetation with the canonical knife produces at most one potato and costs one knife durability; vanilla campfire baked potato converges on cooked-meal evidence without a custom duplicate recipe. Focused checks pass; live proof remains pending.

## Exact stage set

There are 13 definitions:

1. `sbb:awakened`
2. `sbb:stone_knowledge`
3. `sbb:edge_knowledge`
4. `sbb:knife_knowledge`
5. `sbb:fiber_knowledge`
6. `sbb:twine_knowledge`
7. `sbb:food_knowledge`
8. `sbb:firecraft_knowledge`
9. `sbb:cooking_knowledge`
10. `sbb:night_knowledge`
11. `sbb:hatchet_knowledge`
12. `sbb:woodcraft_knowledge`
13. `sbb:controlled_heat_future`

The first 12 are rebuildable access tokens derived from persisted physical milestones. `sbb:controlled_heat_future` is a never-granted future lock. Quest completion must never create access authority.

## Interaction contracts

- Natural materials must be available without bonus chests, commands, creative mode, or an SBB spawn-seeding fallback.
- The This Rocks snow adapter may only broaden the configured target at the native `MOTION_BLOCKING_NO_LEAVES` candidate from air to air-or-`minecraft:snow`. Vanilla `SimpleBlockFeature` must still call provider `canSurvive` at that same cell and replace thin snow, leaving actual-substrate evaluation and the ground-level y=0 model intact. It may not change density/biome ownership, grant air-above-snow survival, add a model offset, or preserve snow in the occupied tile.
- Holding the quest book must not prevent collection. Admitted equivalent sticks/handles should satisfy the same material contract.
- Simple Knapping owns the physical 5×5 shaping surface. Only the knife blade is initially admitted; the axe head becomes available after the night proof.
- Primitive Start owns the final knife/hatchet items and fiber/twine. Its shortcut recipes are removed and replaced with the pack's shaping/hafting seams.
- Food is a choice. The player is never required to complete all three routes.
- Build Your Campfire owns both unlit and lit campfire states. There is no separate hearth-knowledge microstage.
- The first night cannot be skipped with a bed.
- Bare-hand tree punching must not progress. HT's TreeChop owns felling, and the first crude hatchet should feel slow rather than artificially timer-gated.
- EMI and FTB Quests reveal only the immediate causal step; no placeholder question-mark quests or later Stone Age content may leak.

## Static presentation and balance checks

The configured EMI entry counts are monotonic: spawn 4, awakened 4, stone 5, edge 6, knife 7, fiber 8, twine 27, food 29, firecraft 34, cooking 34, night 36, hatchet 37, woodcraft 37, and never-granted future 67. The current slice tops out at 37. Twenty-four equivalent/incidental items are permanently viewer-hidden while remaining usable; concealment must not become an interaction denial. Four source fluids—water, lava, milk, and Butchercraft Blood—are viewer-hidden without gameplay fluid locks. The canonical fresh meadow smoke showed Page 1 of 1 with the corrected four-entry surface and Blood absent before and after reload. Later live reveal/refresh and persistence remain open.

Jade is presentation only, not a second stage authority. The pack owns `config/jade/plugins.json` and disables ProgressiveStages `stage_lock` plus `stage_lock_entity` after live testing exposed that integration as a route blocker. The fishing choice must also be available before a crafting table: its corrected shapeless 2×2 recipe uses two sticks and two Primitive Start twine. These changes, the repaired food milestone-condition IDs/kelp paths, and the snow-support seam pass exact-current automation but await fresh exact-export live retest.

Six bounded Butchercraft yield tables replace provider stock extremes. The provider asset scan verifies six exact 16×16 textures—Primitive Start flint knife, flint hatchet, plant fiber, twine and Simple Knapping flint knife blade, flint axe head—with zero partial-alpha pixels. These checks do not prove in-game UI fit, dropped/held rendering, lighting, or animation.

## Evidence boundary

Everything above is the intended contract plus bounded evidence. Exact-current automation passes 122/122 (core 47 across 16 suites, pack 70, GameTests 5), with focused dedicated seam checks at 10/10 core and 2/2 pack in the earlier suite. Exact provider metadata covers 24 pins/116 indexed sources, and repository validation covers 386 release-candidate files. Final inspected outputs are core `FB145F…`, MRPACK `A6EB09…`, server ZIP `69B389…`, and manifest `F84981…`. The canonical fresh meadow startup/basic UI and two world save/reloads pass, totaling about 3m39 in-world over about 5m02 wall time. The matrix is 1/20 meadow startup/basic UI only and the route remains 0/12 quests. Dormant migration-compatible schema remains retirement debt as documented above. No run has proved exact server ZIP behavior, any route quest, pacing, live stage refresh, quest/stage/item persistence, the remaining 19 starts, fresh snowy-chunk behavior, full model quality, or multiplayer reconciliation. See [LIVE_TEST_REPORT_v0.0.4.md](LIVE_TEST_REPORT_v0.0.4.md).
