# Prototype Architecture

> [!CAUTION]
> **Historical and superseded:** this describes the bounded `0.0.1-prealpha` architecture snapshot. The current authority/projection boundary is [ADR-0006](decisions/ADR-0006-progression-authority-and-projection.md); current provider ownership is in the [v0.0.4 mod-first audit](MOD_FIRST_AUDIT_v0.0.4.md), and current evidence limits are in the [v0.0.4 live test report](LIVE_TEST_REPORT_v0.0.4.md).

This document describes the implemented `0.0.1-prealpha` candidate. It is not a promise that later-age systems already exist.

## Authority and data flow

`sbb_core` is the only canonical progression authority. `SbbWorldData` is versioned Overworld `SavedData`; it owns the shared civilization stage, shared discoveries, mob profile, and per-player records. Personal expertise and village reputation are records inside that same server-owned data set. KubeJS, LootJS, EMI, Patchouli, and Jade are adapters or presentation layers and never own stage state.

```text
world interaction / consumption / survival event
                    |
                    v
         sbb_core server policy
                    |
          +---------+----------+
          |                    |
          v                    v
  versioned SbbWorldData   authored milestone trigger
          |                    |
          +---------+----------+
                    v
       access decision / advancement / journal reveal
```

The shared civilization stage advances monotonically. A player joining an established world receives the world state, while optional expertise begins personal and never gates the main path. Operator-only repair and test commands require permission level 2.

## Enforcement layers

No single hook can close every Minecraft acquisition path. The prototype therefore uses layered enforcement, with current adapters distinguished from manifest-only contracts:

1. `sbb_core` handles selected block interaction, break/drop replacement, item use, consumption milestones, sleep, player-inventory classification quarantine, narrow village hooks, process state, and mob equipment. The old runtime-unwired transfer prototype was removed from the Primitive Foundation candidate; item stacks do not carry stolen provenance.
2. KubeJS removes ordinary crafting recipes that recreate the wooden/stone/furnace ladder and adds only authored settlement replacements.
3. LootJS removes ready-to-eat animal drops and filters high-risk vanilla structure loot.
4. KubeJS supplies static startup exclusions to EMI. A live stage-to-client bridge and post-stage EMI refresh/reveal do not exist in this slice.
5. The progression manifest declares the release contract for reveal, obtain, use, automation, loot, trade, transfer, and information policy. Static validation proves the declaration is internally coherent, not that every runtime adapter exists. The manifest is validated against a prototype registry snapshot; `/sbb registry unclassified` supplies the live-world audit boundary.

During player-inventory polling, denied items are moved intact to recoverable ender storage when space exists. If recovery storage is full, the item is not silently deleted; the player and log receive an explicit error. This mechanism does not inspect external storage or record stolen origin.

## Physical process state

- Knapping is a server-validated world-surface interaction, not a crafting-grid recipe.
- A primitive axe converts a log to a processing stump; three deliberate cuts yield billets and bark.
- Fish traps and pit kilns are block entities, so progress survives save/reload.
- A pit kiln validates its walls and heat source, then performs timed pottery, crucible, charcoal, or copper-proof work.
- Copper proof requires the reusable fired crucible; it demonstrates the next heat boundary but does not implement Age 1.
- A bedroll sets respawn without changing time. Vanilla bed use remains blocked until the proper-bed milestone.

## Runtime dependency boundary

The runtime pack deliberately contains only presentation, scripting, loot-control, and performance foundations. Create, temperature systems, large cooking stacks, and other future candidates remain out until their entire reveal and bypass surface is proven. See `pack/runtime-mods.lock.json` and `docs/DEPENDENCY_LICENSES.md` for exact versions and redistribution handling.

## Tests and the manual gate

Pure unit tests cover serializable state, progression decisions, village/mob policy, pit-kiln transitions, and manifest loading. Static tests cover the complete policy schema, DAG and capability reachability, mutation failures, Packwiz metadata, scripts, resources, links, and secret/path hygiene. NeoForge GameTests compile and are registered, but running them starts a game-test server and is intentionally owner-only. Client rendering, sounds, controls, pacing, multiplayer behavior, and save/reload acceptance are likewise manual gates.

## Replacement boundaries

- The `SbbStateService` boundary is the only place an alternative staging backend may replace `SbbWorldData`.
- Pack scripts may adapt recipes, loot, or viewer presentation but may not infer or persist stages.
- `MobProfileDirector` accepts the civilization profile rather than world age, leaving a narrow future bridge to authored encounter rules.
- Village hooks intentionally form a small prototype: witnessed property use, hospitality, restitution, reputation bands, reputation-based villager interaction warning/refusal, and nearby golem anger/calm hooks. These trade/golem paths are source-wired but have not been executed in Minecraft; price modifiers, stable regional ownership, item provenance, and group laundering are later work.
- This historical snapshot’s ruin proof observes a narrow set of vanilla archaeology/ruin blocks and has no full multi-age structure. Current `0.0.3` source adds only a sparse `sbb_core:sealed_hearth_marker` block-pile layer; generation and discovery remain unverified.

## Known architectural limits

The checked-in registry snapshot is declared incomplete because a full registry capture requires a game/server session. Unknown player-facing resources within the selected namespaces are intended to fail closed; other namespaces are reported until they are explicitly admitted. Player inventory is the current quarantine boundary. External storage, hoppers, pipes, mod machines, and fake-player transfers are neither intercepted nor runtime-tested; those surfaces remain mandatory release gates. The first village and archaeology hooks are deliberately bounded proofs rather than the complete society/story systems.
