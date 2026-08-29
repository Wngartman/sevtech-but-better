# Pack Layer

This directory will hold the Packwiz-managed modpack.

## Rules

- Pin exact versions.
- Never update dependencies automatically into a release branch.
- Every update produces registry, recipe, loot, trade, worldgen, and recipe-type diffs.
- Provider metadata must respect CurseForge/Modrinth distribution rules.
- Client and dedicated-server exports are tested separately.
- Candidate mods live in isolated spike branches until admitted.

## Initial bootstrap

The first pack should contain only platform/testing dependencies. Do not install the full candidate list.

Suggested first branches:

```text
spike/staging-astages
spike/staging-progressive
spike/staging-custom
spike/opening-survival
spike/tech-spine
spike/mob-director
```
