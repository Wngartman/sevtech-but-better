# ADR-0002: Progression Authority Spike

- **Status:** Proposed
- **Date:** 2026-08-29

## Context

SBB requires shared civilization stages, personal optional knowledge, hidden future information, world changes, fake-player enforcement, multiplayer recovery, and fail-closed classification.

AStages and ProgressiveStages both advertise relevant 1.21.1 capabilities. A custom authority provides exact semantics but has the highest implementation cost.

## Decision to make

Compare three implementations using the same two-stage test pack:

1. AStages as authority plus `sbb_core` integration.
2. ProgressiveStages as authority plus `sbb_core` integration.
3. `sbb_core` as full authority.

## Required tests

- Item reveal, obtain, possess, use, place, and interact.
- Recipe and machine process.
- Loot, trade, fishing, block/mob drop.
- Ore/world visibility.
- Structure, entity, portal, and dimension.
- EMI, tooltip, manual, and advancement visibility.
- Hopper, pipe, contraption, and fake player.
- Multiplayer transfer.
- Shared stage and personal expertise.
- Restart, reconnect, join-in-progress, crash recovery, and migration.
- Validation and administrator repair.

## Acceptance rule

Select one canonical authority. No design may require two independent stage databases that can disagree.
