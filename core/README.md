# `sbb_core`

Future NeoForge core mod.

## Responsibilities

- Canonical civilization/player/village/world state or adapter to the selected authority.
- Atomic stage transitions.
- Capability checks.
- Custom advancement triggers.
- Village ownership, hospitality, crime extensions, stolen-property origin, gossip, and restitution.
- Shared field archive and multi-age ruin state.
- Mob-era director and event orchestration.
- Progression manifest loading and validation.
- Automation/fake-player ownership rules.
- Diagnostics, audits, repair, and migrations.
- Forever-world project validation and records.
- Continuance Engine and postgame unlocks.

## Non-responsibilities

- Reimplement every recipe in Java.
- Become a giant standalone content mod.
- Duplicate systems that KubeJS, LootJS, datapacks, or a selected staging adapter can express safely.

## Proposed commands

```text
/sbb audit
/sbb registry unclassified
/sbb reachability <stage>
/sbb stage inspect [player|civilization]
/sbb stage grant|revoke ...
/sbb diagnose player <name>
/sbb diagnose village <id>
/sbb repair progression
/sbb repair archive
/sbb project inspect <id>
/sbb event inspect
```
