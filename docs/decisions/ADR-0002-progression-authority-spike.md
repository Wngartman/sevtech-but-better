# ADR-0002: Custom Progression Authority with a Replaceable Access Projection

- **Status:** Superseded by [ADR-0006](ADR-0006-progression-authority-and-projection.md)
- **Decision date:** 2026-08-29
- **Evidence date:** 2026-08-29
- **Supersedes:** the unexecuted three-way proposal previously in this file

## Decision

`sbb_core` remains the **only canonical civilization and physical-milestone authority**. ProgressiveStages `3.0.3` is now an admitted runtime dependency, but only as a rebuildable access-token and enforcement/viewer projection. AStages is not installed.

The custom model owns:

- one ordered, server-authoritative civilization stage;
- shared heat tier, milestones, archive state, and monotonic revision;
- UUID-keyed optional expertise and personal observations/reputation;
- versioned Overworld saved data and explicit migration/repair behavior;
- authoritative access decisions for reveal, obtain, possess/transfer, use/interact, process, loot/trade, and automation;
- stage-aware difficulty profile selection.

FTB Quests `2101.1.34` is the canonical progression-map UI. FTB Teams `2101.1.11` supplies shared identity for projected tokens, with FTB Library `2101.1.35` and Architectury `13.0.11+neoforge` as required libraries. KubeJS, LootJS, EMI, Jade, Patchouli, and future integrations remain consumers/adapters. No integration may originate a civilization transition or reinterpret a token as canonical world state.

This decision is provisional because no Minecraft client or persistent dedicated server was launched during the Codex implementation. Compilation/static/unit evidence and later owner-run GameTests/manual multiplayer evidence must remain distinct.

## Why a decision was possible without three installed experiments

The spike was deliberately bounded to official release metadata, official documentation, and release-matched source. It asked whether either third-party system already provided enough evidence to make it safer than the narrow custom state required by this slice. It did not ask which project advertises the most categories.

Both projects are active and technically substantial. Neither provided sufficient evidence for SBB's attribution and fail-closed requirements:

- AStages 2.5.2 has separate player and server stage stores and broad enforcement, but source-visible ownership fallbacks are permissive for unattended machines and some item checks explicitly exclude NeoForge fake players.
- ProgressiveStages 3.0.3 has strong team/server scope, validation, viewer, loot and trade work, but its own source reports uncovered AE2 and pipe transfers. Its generic automated-craft hook uses the nearest player and permits the craft when no player is found.
- Neither release establishes SBB's distinct semantic split between exactly one shared civilization age and optional personal knowledge, nor the bed/sleep and village/property semantics, without a custom state and policy layer.
- Maintaining that custom layer while also making either mod canonical would add translation/migration risk before it removed enough custom work.

The rational prototype choice remains custom authority, now with a narrow ProgressiveStages projection behind a clean seam. This gains its FTB Teams, FTB Quests, EMI, and declarative-enforcement surfaces without dual-writing civilization state.

## Exact alternatives examined

### AStages

- Official file: [AStages `2.5.2-1.21.1`](https://modrinth.com/mod/astages/version/chHxj2J2), published 2026-08-16 as `release`.
- Release source: [`v2.5.2-1.21.1`](https://github.com/Alessandro-Casale/AStages/tree/b791390c130c84d324012efe667b31a6e576849c).
- Published license label: `All Rights Reserved`.
- Source evidence:
  - world/server stages are persisted as Overworld `SavedData` and synchronized to clients in [`ServerStageData`](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/capability/ServerStageData.java#L33-L140);
  - player and server stages are unioned by [`AHolder`](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/api/holder/AHolder.java#L34-L99);
  - item use/place/hold checks exist, but inventory checks exclude `FakePlayer` in [`ItemServerEvents`](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/hook/restriction/ItemServerEvents.java#L177-L272);
  - vanilla furnace recipe enforcement resolves the placed block's owner and returns without denying when that player or the recipe is unavailable in [`AAbstractFurnaceBlockEntity`](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/mixin/recipe/minecraft/AAbstractFurnaceBlockEntity.java#L27-L44);
  - vanilla crafter enforcement likewise acts only when its recorded player resolves in [`ACrafterBlock`](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/mixin/recipe/minecraft/ACrafterBlock.java#L24-L36).

Those are useful mechanisms, but SBB cannot equate “no owner currently resolved” with authorization. Server-owned infrastructure, unattended automation, player deletion, and long-running-server reconnects need an explicit principal and policy.

### ProgressiveStages

- Official file: [ProgressiveStages `3.0.3`](https://modrinth.com/mod/progressivestages/version/KxB8xxEe), published 2026-08-11 as `release`.
- Release source: [`v3.0.3`](https://github.com/EnVisione/ProgressiveStages/tree/b867c2ef4590aca5c449341df364022cd3de45ad).
- Published license label: `All Rights Reserved`.
- Source evidence:
  - the project describes server authority and broad TOML-defined locks in its [release README](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/README.md#L1-L7);
  - team stages are serialized by team UUID in a server-level attachment in [`TeamStageData`](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/common/data/TeamStageData.java#L10-L150);
  - the public API exposes authoritative query, grant/revoke, synchronization and custom counters in [`ProgressiveStagesAPI`](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/common/api/ProgressiveStagesAPI.java#L27-L135);
  - loot filtering covers living/block drops and calls out generated chest, fishing and archaeology handling in [`LootEnforcer`](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/server/enforcement/LootEnforcer.java#L17-L25);
  - trade offers are hidden client-side and blocked again server-side in [`TradeEnforcer`](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/server/enforcement/TradeEnforcer.java#L20-L35);
  - the automated-craft API delegates identity to the nearest player and returns “allow” if none is found in [`ProgressiveStagesAPI`](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/common/api/ProgressiveStagesAPI.java#L421-L478);
  - the project's own coverage report calls Mekanism pipe transport and AE2 network transfer partial/uncovered in [`AutomationCompatNotes`](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/compat/AutomationCompatNotes.java#L12-L42);
  - its [testing handbook](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/TESTING.md#L411-L433) correctly requires single-player, dedicated-server, two-player, server-scope and optional-integration runs, but that checklist is a procedure, not a completed SBB run record.

ProgressiveStages is the stronger future re-evaluation candidate, particularly for its explicit validation and trade/viewer work. Its uncovered automation paths and generic identity model are nevertheless disqualifying for canonical authority in the present fail-closed slice.

### Canonical `sbb_core` authority

The prototype domain model uses one [`WorldStateModel`](../../core/sbb_core/src/main/java/dev/sbb/core/state/WorldStateModel.java), persisted exclusively through Overworld [`SbbWorldData`](../../core/sbb_core/src/main/java/dev/sbb/core/state/SbbWorldData.java), with:

- ordered `CivilizationStage` and `HeatTier` values;
- shared milestone/archive/revision state;
- UUID-keyed `PlayerProfile` data for optional `KILN_SENSE`, observations and reputation;
- witnessed crime records and restitution;
- explicit mob-profile selection;
- pure policy functions for logs/planks/crafting tables, furnace/smoker/blast furnace, beds and raw animal drops in [`ProgressionPolicy`](../../core/sbb_core/src/main/java/dev/sbb/core/policy/ProgressionPolicy.java), village response, pit-kiln transitions and future-namespace denial. The runtime-unwired stolen-transfer prototype described by this historical spike was removed from the Primitive Foundation candidate rather than shipping dead future code.

This is a smaller surface than reproducing a general-purpose stages mod. Its contract makes the SBB-specific principal explicit: a player, the civilization, a known machine owner, or a deliberately authorized public process. The current slice has not yet wired that contract to hoppers, pipes, external machines, fake players, or stolen item stacks, so unknown attribution is a required fail-closed destination rather than a current runtime claim.

## Comparison matrix

`Source` means the mechanism was located in release-matched official source. `Documented` means the official project says it exists. Neither means SBB runtime compatibility was tested.

| Required behavior | AStages 2.5.2 | ProgressiveStages 3.0.3 | Custom `sbb_core` prototype |
|---|---|---|---|
| One shared server authority | Source: server `SavedData`; separate player store also exists. SBB mapping would be custom. | Source/documented: server/team scopes and API. SBB's one-civilization mapping still needs policy. | Native model: exactly one civilization stage in Overworld data. |
| Personal optional knowledge | Generic player stages exist; semantic separation from macro stages is custom work. | Solo/team/server ownership exists; semantic separation and non-gating guarantee are custom work. | Separate UUID profile; expertise cannot advance civilization stage. |
| Item reveal/acquire/possess/use | Broad source-visible restrictions and viewer integrations. Runtime coverage unknown. | Broad source-visible locks, inventory scans and viewer integrations. Runtime coverage unknown. | Explicit manifest decisions; current registered scope is narrow and fail-closed. |
| Bed and sleep policy | Generic block/item interaction may gate a bed; proper-bed legitimacy and server sleep percentage were not evidenced. | Generic block/item/interactions and a sleep trigger exist; SBB legitimacy/sleep semantics were not evidenced. | Specific bed-use policy plus bedroll/proper-bed distinction; game adapter still requires owner-run acceptance. |
| Furnace/heat process | Vanilla furnace mixin exists, but unresolved/offline owner path returns permissively. | Recipe/item/block enforcement is documented; exact ownerless furnace attribution was not established in this pass. | Specific furnace/smoker/blast and heat-tier policy; machine principal is explicit. |
| Loot | Source-visible filtering; nearest-player fallback used in some paths. | Source-visible living/block/global loot filtering, including documented chest/fishing/archaeology intent. | Manifest loot policy plus LootJS exact adapters; custom authority evaluates final result/principal. |
| Trades | No release-matched trade-specific source was located in the bounded audit. | Source-visible offer hiding and server result denial. | Reputation-based villager interaction warning/refusal is source-wired but unexecuted; price modification and broad modded-trade adapters remain future work. |
| Multiplayer transfer | Inventory scans exist; offline player files and sync exist. Team/civilization semantics require adapter. | Team/server sync and inventory enforcement exist. Pipes/AE2 transfer are explicitly incomplete. | Manifest contract only; the unwired prototype policy was removed, and no runtime stolen-origin tag, laundering call, or external-transfer adapter exists. |
| Restart/reconnect/migration | Server `SavedData`, player persistence and login sync exist; SBB migration behavior untested. | Persistent team data, sync and migration code exist; SBB run record absent. | Versioned Overworld data and repair boundary; build/reload evidence must be reported separately. |
| Fake player / unattended automation | Partial: some checks exclude fake players; furnace/crafter depends on resolvable recorded player. | Partial: Create drop claim, but pipes/AE2 uncovered and generic autocraft uses nearest player/no-player allow. | Principal-aware manifest contract only for these paths; no external automation adapter is wired or runtime-tested in `0.0.1`. |
| Source/API maintenance | Active release/tag; plugin API; ARR. Broad mixin surface. | Active release/tag; public API, docs and many tests; ARR. Very broad feature surface. | Small SBB-owned surface; highest implementation duty, lowest semantic translation cost. |

## Clean replacement boundary

The canonical manifest and state schema must not encode a third-party stage object. Integrations consume an SBB-owned contract with these operations:

```text
snapshot(civilization, player) -> immutable revisioned view
decide(principal, action, resource, context) -> allow | deny(reason)
transition(expectedRevision, cause, proof) -> committed snapshot | explicit conflict
inspect / audit / repair -> permission-gated administrative result
```

Rules for any future replacement:

1. A third-party integration may be a discardable, rebuildable projection. To replace `sbb_core` as backing authority it must implement the full contract through a one-way migration. There is never dual canonical write.
2. Import is a versioned, one-way migration with a backup and dry-run report.
3. Personal expertise and civilization state remain distinct even if the replacement calls both “stages.”
4. Unknown automation principals fail closed.
5. Client caches receive a revisioned projection, never authority.
6. Rollback restores the previous saved-data version and removes the replacement before reopening the world.

## Evidence required to reconsider

Run the same two-stage fixture against custom authority and any challenger:

- reveal, obtain, possess, transfer, use, place and interact;
- crafting, campfire, furnace, smoker, blast furnace and one modded machine;
- proper bed, stolen/found bed, bedroll and multiplayer sleep percentage;
- block/mob/chest/fishing/archaeology loot and villager/wandering trades;
- EMI, Jade, Patchouli/manual, tooltip and advancement hiding/refresh;
- hopper, vanilla crafter, fake player, Create deployer/contraption, pipe and AE2-style network transfer;
- owner online, owner offline, owner removed, no nearby player and conflicting nearby players;
- two-player handoff, join-in-progress, reconnect, clean restart, crash/recovery and schema migration;
- operator-only audit/repair and intentional corruption diagnostics;
- representative performance with at least 1,000 classified resources and a busy settlement.

Only a complete evidence packet can supersede this ADR. Feature breadth or project popularity alone cannot.

## Consequences

- The first slice can implement its exact shared/personal semantics without a second database.
- `sbb_core` carries the burden of every selected integration and must not claim complete future-mod coverage.
- The current transfer/provenance and external-automation rows remain design contracts until runtime adapters and two-player/machine evidence exist. Static manifest validation cannot close them.
- Village refusal and nearby golem anger/calm are source-wired but unexecuted; stolen provenance, group laundering, trade prices, and a full generated multi-age ruin complex remain unimplemented. Limited r5 evidence proves only the opening EMI four-to-six reveal/rejoin seam. Current source has only the sparse, runtime-unverified `sbb_core:sealed_hearth_marker` first story layer.
- ProgressiveStages is admitted only as the access-token/enforcement/viewer projection. Its source-visible breadth is useful, but its token data is non-canonical and must be regenerable from `sbb_core`.
- FTB Quests is the single progression-map UI; Better Advancements was removed. FTB Teams identifies token-sharing groups but does not define civilization membership or advancement causes.
- The exact stack and config now have static, GameTest, and limited r5 client evidence. Client launch and one natural-stone quest/token/EMI reveal/rejoin seam passed; the complete route, later-stage refresh, dedicated restart, new-process reconnect, and two-player team behavior remain owner acceptance gates.
- AStages remains valuable comparative source, but its current attribution fallbacks conflict directly with fail-closed unattended automation.
- The prototype is a compiled/validated candidate only when build evidence exists; gameplay and dedicated-multiplayer acceptance remain owner gates.
