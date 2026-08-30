# ADR-0006: Canonical Core Authority with Replaceable Progression Projection

- **Status:** Accepted and retained for `0.0.4-prealpha`
- **Date:** 2026-08-29
- **Evidence updated:** 2026-08-30
- **Supersedes:** [ADR-0002](ADR-0002-progression-authority-spike.md)
- **Evidence class:** architecture decision; v0.0.3 and prior forest/jungle runtime evidence is historical. Exact-current v0.0.4 automation, final deterministic build/inspection, and one canonical fresh meadow client startup/UI/two-reload smoke pass. Jade/fishing/food/deadfall/snow gameplay, the unexecuted exact server ZIP, route progression/persistence, multiplayer, migration, and owner acceptance remain pending

## Decision

`sbb_core` is the sole canonical authority for civilization state, physical milestones, revisioning, and personal expertise. The following exact stack is admitted beneath it:

- ProgressiveStages `3.0.3` stores rebuildable access tokens and provides declarative enforcement/viewer rules.
- FTB Teams `2101.1.11` supplies shared token identity.
- FTB Quests `2101.1.34` is the canonical progression-map UI.
- FTB Library `2101.1.35` and Architectury `13.0.11+neoforge` are required runtime libraries.

The projection may be deleted and regenerated from canonical state. It may not originate, infer, or dual-write a civilization milestone. Quest completion and client UI state are never authority.

## Why ADR-0002 is superseded

ADR-0002 correctly rejected ProgressiveStages as the canonical backing store because its generic automation/identity contract does not cover SBB’s fail-closed semantics. It described a provisional custom-only runtime. The projection introduced for `0.0.2`, exercised in `0.0.3`, and retained in `0.0.4` admits the useful parts of ProgressiveStages without changing that authority result: it is replaceable, not the source of truth.

## Required boundary

```text
sbb_core commit(expected revision, physical proof)
→ immutable canonical snapshot
→ idempotent stage projection
→ FTB Team distribution
→ FTB Quests / EMI presentation
```

- Projection failure must not corrupt or roll back canonical state.
- Repeating projection must not duplicate grants.
- A team change may alter who receives projected access, never the historical civilization record.
- Personal expertise remains UUID-scoped even when access tokens are shared.
- A late joiner reads canonical state and receives a fresh projection.
- Operator repair must report drift before correcting it.

## Consequences

- FTB Quests replaces Better Advancements as the one progression-map UI.
- FTB XMod Compat remains omitted because the exact Quests JAR declares it optional and the selected integration does not require it.
- Some enforcement may be duplicated as defense in depth, but canonical decisions are never duplicated.
- ProgressiveStages’ uncovered pipe/AE2 and no-nearby-player automation cases remain relevant; external transfer authority still belongs to first-party adapters.
- Static generation/config/source checks alone do not prove live FTB/ProgressiveStages/EMI behavior. Current evidence must match the exact provider graph, 12-quest route, and 13-stage set.

## v0.0.4 source boundary

The current source maps 12 persisted physical milestones to 12 earned access tokens and retains `sbb:controlled_heat_future` as the thirteenth, never-granted definition. FTB Quests presents 12 required quests across five chapters. Focused mods now own the physical interactions; `sbb_core` observes their evidence and remains the only system allowed to commit milestones. Neither a provider inventory stack, a quest completion, nor a ProgressiveStages token is sufficient authority by itself.

Exact-current automation passes 122/122: core 47 across 16 suites, pack 70, and GameTests 5; focused dedicated seam checks passed 10/10 core and 2/2 pack in the earlier suite. The stale 22-test v0.0.1 later-age progression-spec contract is retired and excluded. Exact provider metadata covers 24 pins/116 indexed sources, and repository validation covers 386 release-candidate files. Final inspected outputs are core `FB145F…`, MRPACK `A6EB09…`, server `69B389…`, and manifest `F84981…`. The canonical MRPACK passed fresh isolated import, 29-mod Survival/Normal/commands-off meadow startup at `-2.5 / 110 / 6.5`, exact-four EMI/Read the Ground rendering, and two clean save/reloads. About 3m39 in-world over about 5m02 wall time completed 0/12 quests, so the exact-current matrix is only 1/20 meadow startup/basic UI. The exact server ZIP is unexecuted; successful earned projection/EMI refresh, route progression persistence, and two-player distribution remain unverified.

Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level model/service APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. This is migration/retirement debt, not a second progression authority or active later-age gameplay.

The latest live route reinforced this decision: ProgressiveStages' Jade stage-lock integration became a duplicate enforcement blocker. Pack-owned `config/jade/plugins.json` now sets both `stage_lock` and `stage_lock_entity` to `false`, leaving Jade as presentation and `sbb_core` as authority. The corrected 2×2 fishing-rod recipe, repaired `food_from_water`/`food_from_forage`/`food_from_hunt` milestone conditions within the unchanged `food_route_*` advancement resources, raw-kelp forage path, campfire-dried-kelp cooked path, bounded oak-stick deadfall fallback with an exact no-overlap blacklist for every provider-owned stick biome plus oceans, and narrow This Rocks snow-support seam pass exact-current automation and await fresh exact-export live proof.

## Historical bounded v0.0.3 evidence

- Source candidate `84b5b81` loaded all 18 stage definitions and passed 15/15 required GameTests.
- A fresh import of MRPACK `b289b0353d5793b82c0f2757523058f61e9f074ea637afd0f77cde0cfb645dac` showed exactly four opening EMI entries. Natural east-facing loose-stone pickup committed the SBB milestone, projected `awakened` plus `stone_knowledge`, and reloaded EMI to exactly six entries in 120 ms.
- Same-JVM rejoin preserved the completed quest and six-entry index; the reconnect reload completed in 48 ms, followed by a second clean disconnect and normal client exit.
- This is limited developer evidence, not pristine survival or owner acceptance: a zombie killed the player during automation calibration, and temporary control/difficulty changes were used and then fully restored to the distributed controls and Normal difficulty.

## Replacement or rollback

To remove the projection, disable the integrations and preserve `sbb_core` saved data; no canonical migration is required. To replace `sbb_core` itself, a future ADR must define a versioned one-way migration, backup, dry-run report, failure recovery, and complete authority matrix. Dual canonical writes are forbidden.
