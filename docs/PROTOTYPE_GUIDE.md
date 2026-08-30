# The Hungry Night Prototype Guide

> [!CAUTION]
> **Historical and superseded:** this is the `0.0.1-prealpha` prototype record, not current build or gameplay guidance. Start with the [v0.0.4 Primitive Foundation design](PRIMITIVE_FOUNDATION_DESIGN_v0.0.4.md) and [v0.0.4 manual test handoff](MANUAL_TEST_HANDOFF_v0.0.4.md).

`0.0.1-prealpha` is one opening vertical slice for Minecraft 1.21.1 on NeoForge 21.1.249. It is a compiled candidate awaiting owner gameplay acceptance, not a finished release or an implementation of Ages 1–5.

## What the slice proves

The candidate replaces the ordinary first minutes with a physical chain:

```text
read the ground
-> gather loose stone or flint, sticks, fiber, roots, and clay
-> knap a sharp flake on a suitable surface
-> make cordage and haft a knife
-> make a primitive axe and process a log on a stump
-> establish a prepared campfire
-> fish, forage, or process a carcass
-> cook and eat an authored meal
-> survive a night without sleeping
-> set spawn with a non-skipping bedroll
-> establish village contact and a physical pit kiln
-> fire pottery and a crucible, make charcoal, and earn a proper bed
-> recognize the first archaeology clue
```

Normal wooden and stone tool ladders, the crafting table, furnaces, smoker, blast furnace, shield, bucket, early iron utility, found beds, ready steaks, and selected structure loot are controlled as progression surfaces rather than left as shortcuts.

## Reading the world

Sneak-use an empty hand on ordinary natural blocks:

- grass or similar ground: plant fiber and modest wild roots;
- gravel: loose flint;
- exposed stone: loose stone;
- leaves: fallen sticks;
- dirt beside water, after gathering stone: workable clay.

These are prototype interaction rules rather than generated pebble entities. They ensure supported ordinary biomes retain more than one opening food/material route without replacing vanilla terrain.

Use loose flint or stone against an appropriate solid surface to shape a cutting edge. The resulting sharp flake has a direct use, then becomes part of the hafted knife and primitive axe chain. The axe turns a log into a processing stump; three cuts produce two billets and bark.

## Food, fire, and shelter

The fish trap must be placed adjacent to water and produces a modest fish on a timer. Forage provides a second route. Livestock drops a carcass instead of ready food; process it with the sharp flake or hafted knife, then cook the resulting cuts on the authored protected campfire.

The protected campfire recipe uses tinder/fiber, two fallen branches, and loose stone. The friction firestarter uses two more branches and cordage, so the first hearth no longer depends on post-night tree processing. A lit hearth provides cooking, light, and a local warmth marker without adding thirst, wetness, or clothing chores.

The bedroll sets respawn and never skips time. A normal bed cannot be used until settlement progression has earned proper sleep. This includes beds found in villages.

## Pottery and heat

The pit kiln is a physical block process. Surround it with four accepted earth/clay/mud wall blocks and provide a lit campfire below. Use it to fire an unfired vessel and an unfired crucible. A later charge makes charcoal; the optional copper proof requires the fired crucible and demonstrates controlled heat without opening the full metallurgy age.

Process timers are deliberately short in this prototype so the manual test can validate the loop. They are tuning targets, not final balance.

## Society and discovery

Village law is an intentionally small proof. Contact at a village bell, an offered hospitality gift, witnessed protected-property actions, restitution, and player reputation are persisted. Reputation-based villager interaction warning/refusal and nearby golem anger/calm hooks are present in source but have not run in Minecraft. There is no price-adjustment adapter, stolen-item provenance, group-laundering path, stable regional ownership graph, gossip route, or contract system in this slice.

The first lore hook in this historical slice is source-wired to selected vanilla archaeology and ruin blocks and to publish a shared discovery/journal reveal. It did not include a full multi-age ruin. Current `0.0.3` source adds only a sparse `sbb_core:sealed_hearth_marker` block pile, whose world generation and discovery remain unverified.

## Commands

The following require operator permission level 2 except ordinary status views where the implementation permits them:

```text
/sbb status
/sbb stage inspect
/sbb stage grant <stage>
/sbb audit
/sbb repair
/sbb registry unclassified
```

`stage grant` is a diagnostic, not a survival progression path. The historical `/sbb mobprofile test` diagnostic was removed with the retired v0.0.1 later-age contract and must not be used as current guidance.

## Exact validation status

Compilation and non-GUI validation are automated by `tools/RUN_AUTOMATED_TESTS.ps1`. Artifact production is automated by `tools/BUILD_AND_EXPORT.ps1`. Neither script launches Minecraft. The manual client, fresh-world, dedicated multiplayer, UI/visual, sound, pacing, restart, and GameTest gates remain in `docs/MANUAL_TEST_HANDOFF.md`.

The progression manifest records release requirements beyond the current adapters. In particular, player inventory quarantine does not intercept external containers, hoppers, pipes, machines, or fake players; EMI hiding is a static startup list with no live stage refresh; and this historical archaeology milestone observes selected vanilla blocks. The later sparse sealed-hearth source feature is not a proven generated ruin complex.
