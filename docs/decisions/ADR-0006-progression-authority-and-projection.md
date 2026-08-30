# ADR-0006: Canonical Core Authority with Replaceable Progression Projection

- **Status:** Accepted provisionally for `0.0.3-prealpha`
- **Date:** 2026-08-29
- **Evidence updated:** 2026-08-30
- **Supersedes:** [ADR-0002](ADR-0002-progression-authority-spike.md)
- **Evidence class:** architecture, static integration, server-run, and limited client-run; owner/full runtime acceptance pending

## Decision

`sbb_core` is the sole canonical authority for civilization state, physical milestones, revisioning, and personal expertise. The following exact stack is admitted beneath it:

- ProgressiveStages `3.0.3` stores rebuildable access tokens and provides declarative enforcement/viewer rules.
- FTB Teams `2101.1.11` supplies shared token identity.
- FTB Quests `2101.1.34` is the canonical progression-map UI.
- FTB Library `2101.1.35` and Architectury `13.0.11+neoforge` are required runtime libraries.

The projection may be deleted and regenerated from canonical state. It may not originate, infer, or dual-write a civilization milestone. Quest completion and client UI state are never authority.

## Why ADR-0002 is superseded

ADR-0002 correctly rejected ProgressiveStages as the canonical backing store because its generic automation/identity contract does not cover SBB’s fail-closed semantics. It described a provisional custom-only runtime. The projection introduced for `0.0.2` and retained in `0.0.3` admits the useful parts of ProgressiveStages without changing that authority result: it is replaceable, not the source of truth.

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
- Static generation/config/source checks alone do not prove live FTB/ProgressiveStages/EMI behavior. The bounded evidence below proves one opening transition, while owner full-route, dedicated-restart, and two-player evidence remain release gates.

## Bounded v0.0.3 evidence

- Source candidate `84b5b81` loaded all 18 stage definitions and passed 15/15 required GameTests.
- A fresh import of MRPACK `b289b0353d5793b82c0f2757523058f61e9f074ea637afd0f77cde0cfb645dac` showed exactly four opening EMI entries. Natural east-facing loose-stone pickup committed the SBB milestone, projected `awakened` plus `stone_knowledge`, and reloaded EMI to exactly six entries in 120 ms.
- Same-JVM rejoin preserved the completed quest and six-entry index; the reconnect reload completed in 48 ms, followed by a second clean disconnect and normal client exit.
- This is limited developer evidence, not pristine survival or owner acceptance: a zombie killed the player during automation calibration, and temporary control/difficulty changes were used and then fully restored to the distributed controls and Normal difficulty.

## Replacement or rollback

To remove the projection, disable the integrations and preserve `sbb_core` saved data; no canonical migration is required. To replace `sbb_core` itself, a future ADR must define a versioned one-way migration, backup, dry-run report, failure recovery, and complete authority matrix. Dual canonical writes are forbidden.
