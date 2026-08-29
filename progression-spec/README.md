# Progression Specification

This directory will become the machine-readable source of truth for progression policy.

The specification should describe capabilities and resources—not duplicate hand-written lists for EMI, recipes, loot, trades, machines, and tests.

## Core concepts

### Stages

Hierarchical identifiers such as:

```text
prologue.foraging
prologue.fire
age_0.pottery
age_1.bronze
age_2.mechanical_power
age_3.electrical_grid
age_4.digital_logistics
age_5.orbital_industry
continuance.flight
```

### Capabilities

Player/world abilities such as:

- Cut wood.
- Preserve food.
- Fire ceramics.
- Cast bronze.
- Transmit mechanical power.
- Generate/distribute electricity.
- Route digital inventory.
- Sustain orbital life support.

### Resources

Items, blocks, fluids, gases, entities, structures, dimensions, manuals, screens, and machine processes.

### Policies

A resource can have distinct stages for:

- Reveal.
- Obtain.
- Possess.
- Use.
- Place.
- Process.
- Automate.
- Trade.
- Loot.
- World generation.

## Fail-closed behavior

Any player-facing registry entry, recipe type, loot source, trade, world feature, or integration added by a dependency update must be classified or explicitly ignored. Unknown content fails validation before release.

## Generated/validated outputs

- Staging configuration.
- KubeJS recipes/tags.
- LootJS rules.
- EMI visibility.
- Advancement and journal metadata.
- In Control profiles.
- Static reachability graph.
- GameTest cases.
- Human-readable documentation.
