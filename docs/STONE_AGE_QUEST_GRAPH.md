# Stone Age Quest Graph

> [!CAUTION]
> **Historical v0.0.3 graph:** the current opening is the five-chapter, 12-quest route in [PRIMITIVE_FOUNDATION_DESIGN_v0.0.4.md](PRIMITIVE_FOUNDATION_DESIGN_v0.0.4.md).

**Canonical manifest:** [`progression-spec/stone-age-v0.0.2.json`](../progression-spec/stone-age-v0.0.2.json)

**Generated UI entry:** [`pack/config/ftbquests/quests/chapters/before_the_first_fire.snbt`](../pack/config/ftbquests/quests/chapters/before_the_first_fire.snbt), followed by seven concept-sized chapters
**Static counts:** 61 total — 36 required, 14 optional, 6 mastery, 5 story

The graph is a generated presentation candidate. Each quest observes a hidden `sbb_core:stone_age/*` advancement criterion. The presence of a quest or advancement JSON file does not prove its live trigger is wired.

## Reading the map

- Gold/main path: physical proof required for Copper Dawn.
- Optional: alternate route or useful knowledge; cannot gate the capstone.
- Mastery: repeated skill or efficiency proof; cannot grant required materials.
- Story: village or ruin observation; cannot block survival or the capstone.
- Hidden future: `sbb:controlled_heat_future` remains inaccessible after Copper Dawn.

## Twenty-minute diagnostic route

This is a **tuning target**, not a speedrun promise or current test result. Start a fresh default world, avoid commands, and record actual elapsed time.

| Window | Intended observable route | Failure signal |
|---|---|---|
| 0–3 min | Open FTB Quests; locate and pick up visible loose stone/flint, fallen wood, and fiber. | No readable first action, unusable spawn, or future nodes disclosed. |
| 3–7 min | Place/use the knapping workpiece and produce a sharp flake. | Crafting-grid substitute, unclear interaction, item loss, or unlimited free flakes. |
| 7–12 min | Twist cordage and haft a primitive knife; begin the hatchet branch. | One missing material deadlocks all food routes or vanilla tools bypass the chain. |
| 10–17 min | Complete one viable food route and establish the authored protected hearth. | Village/found food or an unauthored campfire awards the milestone. |
| 15–20 min | Cook and eat the authored first meal; prepare to endure the first complete night. | Vanilla cooked food substitutes, quest grants the item, or the milestone fires without causal hearth proof. |

At minute 20 record the node reached, hunger/health, route chosen, deaths, external knowledge used, confusing interactions, and any world geography delay. Do not mark the route failed solely because The Hungry Night is still underway; do mark it failed if no legitimate food/fire route was discoverable.

## Full required route

### Opening and survival

1. Awakened, Empty-Handed.
2. Read the Ground, Fallen Wood, Fibers of Life.
3. The First Edge and Twist and Bind.
4. A Tool, Not a Rock.
5. Complete one of Water, Forage, or Hunt; converge at Food From the Land.
6. Fire by Design; Cooked, Not Raw.
7. Survive The Hungry Night; use A Place to Return.

### Wood, shelter, and material work

8. The Hatchet; The First Tree.
9. A Working Stump; Billet, Bark, and Firewood.
10. Woven Storage and A Hearth Under Cover.
11. Tools for Stone; Grind and Crush.
12. Clay at the Waterline; Shape the Earth.
13. The Pit Kiln; A Vessel That Lasts.

### Stable settlement

14. Cook in Batches; Keep What You Catch.
15. A Sustainable Table.
16. A Real Bed.

### Controlled heat and copper proof

17. Bury the Fire; Black Fuel.
18. Hotter Than a Hearth.
19. The Hidden Vein; Stone to Powder.
20. Fired Crucible and Mold.
21. The First Metal.
22. The Copper Dawn.

## Non-gating branches

- Knowledge/skill: Forager’s Eye, Stone Lore, Knapping Rhythm, Firekeeper, Trap Tender, Clean Cuts, Long Dark, Toolmaker, No Wasted Timber, Shelter Builder, Kiln Sense, Hideworker, Hearth Cook, Safe Stores, Prospector’s Eye, No Ore Wasted, Full-Cycle Potter.
- Story: The Village Watches, A Gift Freely Given, A Price for Taking, Restitution, Marks Beneath the Soil.

Village and story nodes are authored graph content, not evidence of finished systems. Source includes one sparse `sbb_core:sealed_hearth_marker` block-pile feature that is intended to record exact coordinates into personal observation and the shared archive when used. It is not a full ruin complex, and world generation, rendering, discovery, persistence, ownership, provenance, laundering, trade, and golem behavior remain unverified.

## Graph acceptance checks

- Every required node has a live, causally correct event source.
- At least one food branch is completable in each accepted spawn class, and two are normally discoverable.
- Optional/mastery/story nodes can be ignored without blocking Copper Dawn.
- Team completion and late join do not duplicate or lose canonical milestones.
- FTB Quests never grants a required item, stage, or civilization transition.
- The hidden future token and all Age 1 content remain absent after the capstone.
