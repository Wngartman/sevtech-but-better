# ADR-0007: Remove the Legacy Terrain Preset from Milestone Scope

- **Status:** Accepted
- **Date:** 2026-08-29
- **Supersedes in part:** [ADR-0004](ADR-0004-world-and-ecology.md)

## Decision

The supported campaign world for `0.0.2-prealpha` and the foreseeable first release line is Minecraft 1.21.1’s default Modern Vanilla terrain. The previously proposed single legacy terrain preset is removed from scope and is not a pending v1 decision.

This does not delete existing worlds or change a generated-world setting. No legacy preset was admitted, installed, or used to produce accepted saves.

## Rationale

A second terrain contract multiplies irreversible validation work across spawn safety, visible ground resources, food routes, rivers/coasts, villages, structures, archaeology, ore/prospecting clues, every future world feature, and long-lived chunk borders. It does not advance the current project thesis enough to justify that cost before one default-world route is accepted.

Legacy visual character can be expressed through optional builds, resource presentation, structure design, or a future separately supported project without making generation a compatibility promise.

## Consequences

- `legacy_world_preset_count_v1` becomes `0`.
- Modern Vanilla is the only world preset in the manual seed and route matrices.
- Moderner Beta and similar terrain replacements remain research candidates only and are not held for milestone admission.
- Documentation must not advertise legacy terrain as a launch choice or replayability feature.
- Reconsideration requires a new ADR after the default forever-world path has accepted generation, migration, structure, resource, and performance evidence.
