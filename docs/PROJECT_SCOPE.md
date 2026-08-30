# Project Scope

## Mission

Create a long-form, staged Minecraft experience that begins with food, fire, shelter, and material craft; develops through settlement, metallurgy, mechanics, electricity, computation, atomic science, and space; concludes with one integrated civilization-scale project; and then supports a durable forever world through trackable postgame achievements.

The pack must feel like its own game while remaining recognizably Minecraft.

## Primary experience goals

1. **Discovery:** the player understands more of the world over time.
2. **Causality:** new technology solves a problem already experienced.
3. **Materiality:** important early processes are tangible before they become automated.
4. **Freedom:** the player chooses settlement, food, energy, social, transport, and research strategies.
5. **Integration:** selected mods behave as one civilization rather than independent chapters.
6. **Reward:** every major step improves ordinary play soon after completion.
7. **Danger:** combat and expeditions remain relevant as the civilization becomes stronger.
8. **Persistence:** old infrastructure and discoveries retain value.
9. **Multiplayer:** every system is designed for shared servers and asynchronous contribution.
10. **Longevity:** the end of the campaign opens a meaningful postgame rather than ending the world.

## In scope for v1.0

### Campaign

- Prologue, Ages 0–5, final Continuance Engine-class project.
- Advancement-led main progression.
- Optional expertise and quality-of-life discoveries.
- Environmental story and evolving field journal.
- Revisited ruins with multi-age interactions.
- One coherent central mystery.

### Survival

- Food as the first practical priority without forced spawn hunger.
- Primitive fishing, traps, forage, hunting, and animal processing.
- Campfire cooking and protected fire.
- Bedroll before proper sleep.
- Temperature based on environment and technology.
- Pottery, pit kiln, charcoal, and metallurgy.
- No thirst, wetness, or weather-exposure maintenance.

### World and ecology

- Modern Vanilla world generation as the only supported campaign preset.
- No legacy terrain preset; [ADR-0007](decisions/ADR-0007-remove-legacy-terrain-preset.md) removes that compatibility promise.
- Mostly vanilla structures, selectively altered.
- Mostly vanilla mobs.
- Sparse custom ruins and lore-specific entities.

### Society

- Villages with ownership, witness-based crime, reputation, hospitality, contracts, regional consequences, and redemption.
- Cooperation, independence, and criminality as viable economic approaches.
- Long-term village relevance.

### Technology

- Mechanical, industrial, electrical, information, atomic, orbital, and stellar systems.
- Equal design depth in later ages.
- No early unrestricted flight.
- One minimal, nonredundant technology spine.

### Multiplayer

- Shared civilization age and world changes.
- Individual optional expertise and reputation.
- Shared archive and non-consumable critical lore.
- Dedicated-server support.
- Join-in-progress support.
- Contributions that can be made asynchronously.

### Postgame

- Separate Continuance Era advancement families.
- Server-wide world projects.
- Personal and group masteries.
- Trackable engineering, settlement, exploration, and combat records.
- Renewable contracts/events without requiring an online service.

### Engineering

- Custom NeoForge core mod.
- Canonical progression manifest.
- Static reachability analysis.
- Automated GameTests.
- Reproducible Packwiz build.
- Save migrations, diagnostics, repair tools, and audit commands.

## Out of scope for v1.0

- Supporting arbitrary user-added mods without loss of staging guarantees.
- Multiple Minecraft versions or mod loaders.
- Independent competing civilizations at different ages in the same shared Overworld.
- Thirst, wetness, body-moisture, or constant nutrition systems.
- Large biome replacement packs.
- Ambient modded-mob collections.
- Random elite affixes or generic level scaling.
- Early jetpacks, elytra, creative flight, angel rings, or equivalent spells.
- A conventional quest book as the main interface.
- “Craft everything from every mod” chapters.
- One-off dimensions.
- Skyblock, hardcore-only, or alternate campaigns.
- Several unrelated endings.
- Subjective build judging without machine-verifiable criteria.

## Quality gates

### Mod admission gate

A mod must have:

- A unique capability.
- A causal reason to exist.
- A defined reveal stage.
- A staging and information-hiding plan.
- A later-age role.
- Acceptable performance and multiplayer behavior.
- Configurability or APIs sufficient for integration.
- No unavoidable terrain, mob, loot, flight, or progression conflict.

### Age gate

An age is not complete until it:

- Introduces at least three new verbs.
- Eliminates at least one old friction.
- Reuses at least three earlier systems.
- Includes discovery, establishment, integration, and capstone acts.
- Has an immediate practical payoff.
- Establishes the need for the next age.
- Passes blind, adversarial, solo, and multiplayer testing.

### Release gate

No release candidate may contain a known:

- Campaign-bypassing acquisition or processing path.
- Future-information leak.
- Multiplayer state divergence.
- Save-breaking migration issue.
- Required dead-end recipe or unobtainable component.
- Structure/world-preset resource omission.

## Project success criteria

The project succeeds when players describe it as:

- A different game built inside Minecraft.
- Difficult but understandable.
- Slow without wasting time.
- Deep after the early ages instead of becoming a mod dump.
- Worth maintaining as a permanent multiplayer world.
- Replayable because of geography, choices, discovery order, and infrastructure—not because content is randomly shuffled without purpose.
