# Stone Age Balance Targets

> [!CAUTION]
> **Historical v0.0.3 targets:** only the ground-to-first-tree route is in v0.0.4. Record new timings through the current [manual handoff](MANUAL_TEST_HANDOFF_v0.0.4.md) before tuning.

These numbers are hypotheses for `0.0.3-prealpha` owner testing. None is a measured full-route result. Record actual distributions before tuning recipes, drops, durability, or process duration.

## Timing targets

| Capability | Target elapsed from fresh spawn | What the time should contain |
|---|---:|---|
| First readable loose resource | 0:30–2:00 | Looking and moving, not menu archaeology. |
| Sharp flake | 4–8 min | Learn the physical knapping interaction once. |
| Cordage + hafted knife | 8–14 min | Gather, bind, and understand the tool’s purpose. |
| One legitimate food route | 10–18 min | Route discovery plus preparation, not lucky ready-to-eat loot. |
| Protected hearth + first cooked meal | 15–25 min | Establish fuel/fire causality and eat an authored output. |
| Hungry Night proof | 20–35 min | One complete unskipped night, adjusted for spawn time. |
| Bedroll | 25–45 min | A useful respawn reward immediately after the night. |
| First deliberate tree + stump products | 35–70 min | Hatchet, felling, and three-step processing without repetitive padding. |
| Shelter, storage, stone tools | 50–100 min | A camp becomes workable before inventory friction dominates. |
| Fired vessel | 75–150 min | Clay discovery, construction, firing, pause/recovery understanding. |
| Repeatable food + proper bed | 120–210 min | Stability is earned; sleep is not delayed after it stops teaching. |
| Charcoal + high-heat kiln | 150–270 min | Parallelizable slow process and a meaningful heat upgrade. |
| Prospecting + first cast copper | 210–360 min | Reuse stone work, pottery, and charcoal; avoid random ore grind. |
| Copper Dawn full route | 4–7 hours | One focused first-time run, excluding optional/mastery completion. |

The 20-minute route in [Quest Graph](STONE_AGE_QUEST_GRAPH.md#twenty-minute-diagnostic-route) is a diagnostic slice. It is not evidence that a player should finish the age in 20 minutes.

## Interaction budgets

- Knapping: three meaningful strikes for the first workpiece candidate; each hit must visibly change state. Final count remains subject to play evidence.
- Tree felling: size-scaled work with persistent notch state. Small ordinary trees should teach the action without consuming several tools; large trees may demand more work and must not multiply drops.
- Stump processing: the current candidate uses three distinct cuts to separate billet, bark, and firewood. Three identical invisible clicks fail the clarity target.
- Pit kiln: progress may pause on lost enclosure/heat, must not reset silently, and must return loaded input when deliberately broken.
- Charcoal/high heat: long timers should run while the player builds, gathers, or cooks. More than two consecutive minutes with no useful parallel action is a pacing defect.
- Repetition: no mandatory primitive action should require more than 12 identical cycles before batch or convenience improvement appears.

These are design targets for compiled/static physical candidates, not confirmed runtime constants.

## Resource and risk targets

- Ordinary accepted spawn classes should expose loose stone/flint, wood, fiber, and at least two plausible food routes within a five-minute search radius.
- Failure may waste time or some fuel; it must not silently destroy unique progression inputs or corrupt the world.
- Tool durability must permit learning plus recovery. A first tool breaking before it can complete its taught task is a blocker.
- Hunting should be optional, risky, and materially useful. The provider-referenced Butchercraft path must not become the only practical food route; its isolated server proof and integrated stack load are not full-route acceptance.
- One animal must never produce vanilla ready food/leather in addition to Butchercraft/SBB-authorized carcass outputs.
- One pit-kiln or charcoal batch should prove the mechanic; scale demand comes only after batch handling exists.
- Copper yield must prove control without encouraging strip-mining before prospecting knowledge.

## Multiplayer fairness targets

- Shared milestone propagation: visually observable within 2 seconds under normal local/LAN conditions; measure rather than assume.
- Reconnect: canonical stage and completed milestones identical after clean restart.
- Personal expertise: Kiln Sense and similar optional knowledge remain actor-specific.
- Join in progress: no forced replay of consumed world proofs; catch-up information must not grant restricted items.
- Team changes: no stage loss, duplication, or unauthorized grant when leaving/rejoining FTB Teams.

## Tuning decision rule

Fix causality, data loss, bypasses, unclear state, and unrecoverable failure before reducing duration. Tune from at least three fresh runs with recorded seed, route, elapsed checkpoints, deaths, and external-help use. A single expert speedrun is not the baseline.
