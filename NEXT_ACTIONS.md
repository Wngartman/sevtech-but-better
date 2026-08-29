# Next Actions

These are ordered execution steps, not a general wish list.

## 1. Create the remote repository

Use this starter directory as the initial commit. Recommended repository name while private:

```text
sevtech-but-better
```

Keep it private until the public name, licenses, attribution, and use of original SevTech material are reviewed.

## 2. Bootstrap three separate test environments

Do **not** combine all candidates into one pack yet.

### A. Progression-authority spike

Create three branches or isolated instances using the same two-stage test content:

- AStages + thin `sbb_core` adapter.
- ProgressiveStages + thin `sbb_core` adapter.
- Custom-only authority prototype.

The test includes one item, ore, recipe, machine, loot table, trade, mob, structure, dimension, fake player, EMI entry, and multiplayer transfer.

### B. Opening-survival spike

Test only:

- Cold Sweat, configured for temperature without wetness/weather exposure.
- Farmer’s Delight.
- Butchercraft.
- Fisherman’s Trap.
- Thief.
- KubeJS/LootJS/EMI/Patchouli support.

Record every behavior that must be disabled, rewritten, or replaced.

### C. Technology-spine sandbox

Test:

- Create.
- Modern Industrialization.
- Applied Energistics 2.

Determine whether MI can provide the industrial/electrical backbone without Immersive Engineering, PneumaticCraft, Electrodynamics, or Mekanism becoming full overlapping stacks.

## 3. Build the forensic SevTech ledger

Extract from the original project:

- Advancements and age transitions.
- Hidden content and world changes.
- Recipe and processing rewrites.
- Mob, loot, trade, structure, dimension, and automation staging.
- Known leak classes and bugs.
- Early systems that stayed useful and late systems that became disconnected.

Classify every feature as exact reconstruction, functional reconstruction, intentional improvement, or justified omission.

## 4. Write the first machine-readable progression specification

Begin with:

- `prologue.foraging`
- `prologue.cutting_edge`
- `prologue.fire`
- `prologue.first_meal`
- `prologue.first_night`
- `prologue.repeatable_food`
- `prologue.bedroll`
- `age_0.village_contact`
- `age_0.pottery`
- `age_0.pit_kiln`
- `age_0.proper_bed`
- `age_0.first_ruin`

Every resource involved must declare reveal, obtain, use, automation, loot, trade, and multiplayer policy.

## 5. Implement the opening vertical slice

Target internal version:

```text
0.0.1-prealpha — The Hungry Night
```

Completion boundary:

> First meal, first night, repeatable food, bedroll, village outsider interaction, pit kiln, proper bed, and first lore discovery.

## 6. Build the first adversarial tests

Attempt to bypass the slice through:

- Village beds, hay, crops, chests, workstations, livestock, and golems.
- Shipwrecks, buried treasure, ruined portals, trial chambers, and other vanilla structures.
- Fishing loot.
- Mob drops.
- Multiplayer item transfers.
- Hoppers, pipes, fake players, and contraptions.
- EMI, manuals, tooltips, and advancement visibility.
- Restart, reconnect, death, and joining an advanced world.

## 7. Design the endgame backward before expanding the pack

Define the Continuance Engine subsystems and required capability lanes now. Use those dependencies to determine what Ages 1–5 must establish and preserve.

## 8. Freeze an age only after its exit gate passes

No later age begins implementation until the current age is coherent, multiplayer-safe, rewarding, and free of known critical leaks.
