# Core modules

The implemented Java 21 / NeoForge 21.1.249 module is [`sbb_core/`](sbb_core/).
Its own [README](sbb_core/README.md) records the exact mechanics, commands,
build evidence, GameTest handoff, and runtime-only risks.

## Current responsibility

- One versioned Overworld `SavedData` authority for shared civilization state,
  archive, heat, milestones, village-crime records, mob-profile override, and
  per-player observations, reputation, and optional expertise.
- Server-side opening gates and physical primitive-process implementations that
  pack scripts cannot safely own.
- Custom advancement triggers, manifest loading, audit/repair commands, and a
  bounded Settlement mob-profile transition.

## Deliberately incomplete boundary

This pre-alpha does not yet implement full stolen-item provenance, external
automation/fake-player attribution, generated multi-age structures, later-age
event orchestration, project validation, or the Continuance Engine. Those are
architecture contracts and future milestones, not current runtime claims.

KubeJS, LootJS, datapacks, and presentation mods own narrow adapters only; none
is a second progression-state database.
