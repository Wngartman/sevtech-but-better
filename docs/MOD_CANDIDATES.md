# Mod Candidate Audit

**Snapshot date:** 2026-08-29  
**Target:** Minecraft 1.21.1 NeoForge

This document is a shortlist for prototypes. It is not permission to install every listed mod. A candidate becomes a dependency only after it passes purpose, configuration, staging, multiplayer, performance, licensing, and leak tests.

## Decision statuses

- **Baseline:** expected foundation unless testing exposes a blocker.
- **Strong candidate:** likely useful; needs integration prototype.
- **Compare:** one of several alternatives should be selected.
- **Narrow evaluation:** may provide one unique role; most content could be disabled.
- **Study only:** useful ideas or code, but likely not a dependency.
- **Deferred:** do not select during the opening vertical slice.
- **Reject by default:** inclusion requires unusually strong evidence.

## 1. Build and pack-development foundation

| Candidate | Purpose | Status | Main concerns |
|---|---|---|---|
| NeoForge 1.21.1 | Loader and custom core API | Baseline | Freeze exact build after compatibility spike |
| Packwiz | Git-friendly dependency manifest and exports | Baseline | Distribution metadata and provider rules |
| KubeJS | Recipes, tags, custom items, integration scripting | Baseline | Not sufficient as sole progression authority |
| LootJS | Data-driven loot modifications | Baseline | Must remain generated/validated by central policy |
| EMI | Recipe and item viewer | Strong candidate | Future content must be absent, not merely marked locked |
| Patchouli | Field-journal prototype | Compare | Dynamic entry evolution and shared archive may require custom UI |
| Better Advancements | Larger advancement presentation | Narrow evaluation | Presentation only; avoid dependency if vanilla/custom UI suffices |
| Advancement Plaques | Milestone presentation | Optional polish | Extra dependency; must not overwhelm frequent minor advancements |

### Notes

KubeJS remains valuable for fast iteration, recipes, tags, and integrations. On the 1.21 line, advanced loot work should be handled through LootJS rather than assuming old KubeJS worldgen/loot behavior. The project’s progression manifest must generate or validate these scripts so they do not become disconnected lists.

Packwiz should manage the official pack because its metadata works well in Git and supports CurseForge/Modrinth export and hosted pack distribution.

## 2. Progression-authority candidates

### AStages

**Official project:** https://www.curseforge.com/minecraft/mc-mods/astages

Useful capabilities advertised for 1.21.1 include restrictions for recipes, items, loot, mobs, ores, dimensions, screens, structures, regions, and integrations with KubeJS and recipe viewers.

**Advantages**

- Broad enforcement surface.
- Existing integrations with EMI/JEI/REI, Jade, KubeJS, and In Control.
- Directly aligned with age-gated packs.

**Questions**

- Can it cleanly represent one shared civilization plus personal optional knowledge?
- Can `sbb_core` atomically grant a stage and audit all dependent rules?
- How are fake players, custom machines, reconnects, and world-stage changes handled?
- Does client information update without stale visibility?

**Status:** Compare in architecture spike.

### ProgressiveStages

**Official project:** https://www.curseforge.com/minecraft/mc-mods/progressivestages

Advertises server-authoritative staged content, an in-game editor, synchronization across resources and recipe viewers, and validation commands.

**Advantages**

- Explicit server authority and validation focus.
- Concealed progression-map concepts.
- Potentially reduces hand-authored configuration.

**Questions**

- Can its map model support SBB’s advancement-first presentation and nonlinear branch ordering?
- Can it integrate custom civilization/team ownership without becoming a second state store?
- How complete is enforcement for nonstandard machine recipes, fake players, loot, structures, and custom dimensions?

**Status:** Compare in architecture spike.

### Custom-only `sbb_core`

**Advantages**

- Exact shared-world, personal-knowledge, village, story, and postgame semantics.
- One state authority with no translation layer.
- Fail-closed classification and custom tests can be designed from the start.

**Costs**

- Largest code and maintenance burden.
- Must reproduce many common restriction integrations.
- More work before a playable slice exists.

**Status:** Required comparison branch; custom code is required regardless, but full custom authority is not yet selected.

### Selection rule

Only one system owns canonical progression state. If a third-party staging mod is selected, `sbb_core` must treat it as the authority or a stateless enforcement adapter—not maintain a conflicting duplicate stage database.

## 3. Early survival and settlement

### Cold Sweat

**Official project:** https://www.curseforge.com/minecraft/mc-mods/cold-sweat

**Purpose:** biome/altitude/dimension/block/clothing temperature.

**Required configuration:** disable or neutralize wetness, weather-exposure, wind-like maintenance, and any thirst-adjacent behavior. Normal Overworld travel must remain manageable; temperature should matter mainly in extremes and be solved progressively by clothing, shelter, heating/cooling, and environmental systems.

**Status:** Strong prototype candidate.

### Farmer’s Delight

**Official project:** https://www.curseforge.com/minecraft/mc-mods/farmers-delight

**Purpose:** cooking workstations, knives, meals, crop/food substrate, and a more physical kitchen.

**Integration plan:**

- Rewrite recipes and unlocks.
- Audit village crop and loot generation.
- Use the knife/tool concepts without allowing immediate animal processing bypasses.
- Keep the food roster curated; do not add multiple large food addons by default.

**Status:** Strong candidate.

### Butchercraft

**Official project:** https://www.curseforge.com/minecraft/mc-mods/butchercraft

**Purpose:** animal carcass/butcher-block/meat-hook processing. Its pack-maker support exposes knife and workstation outputs through JSON datapacks and loot tables, which is unusually suitable for an authored pack.

**Integration plan:**

- Replace ordinary animal drops with carcass/processing flow.
- Permit crude early processing with poor yield.
- Improve yield, speed, cuts, and preservation through knowledge and better tools.
- Keep visual/gore presentation within the desired tone.
- Ensure village livestock ownership and crime hooks apply before carcass conversion.

**Status:** Strong prototype candidate.

### Fisherman’s Trap

**Official project:** https://www.curseforge.com/minecraft/mc-mods/fishermans-trap

**Purpose:** passive fish trapping using bait, suitable for the first stable food route.

**Integration plan:**

- Replace the recipe with fiber/branch/primitive components.
- Restrict catches to curated vanilla food and early materials.
- Prevent treasure and progression loot.
- Require periodic meaningful maintenance, then allow batch servicing through optional expertise.
- Disable or avoid excessive tiers.

**Status:** Prototype; replace with a small custom block if control is insufficient.

### No Tree Punching Remastered

**Official project:** https://www.curseforge.com/minecraft/mc-mods/no-tree-punching-remastered

**Purpose:** loose stones, flint, and believable early tools.

**Assessment:** the 1.21.1 remake is very new and SBB needs exact rules for branches, bark, cutting edges, tree harvesting, stage visibility, and multiplayer behavior. It may be useful as a reference or temporary prototype, but a custom primitive module is likely cleaner.

**Status:** Study only.

### Custom early systems still required

- Loose-resource placement and spawn guarantees.
- Tree-punching prevention and staged harvesting.
- Cutting-edge/knapping interaction.
- Protected fire and ember persistence.
- Bedroll and proper-bed gate.
- Pit kiln and constructed kiln.
- Early shelter/settlement validation where needed.
- Forage guarantee by spawn-region class.
- Animal carcass ownership and decay policy.

## 4. Villages and social systems

### Thief

**Official project:** https://modrinth.com/mod/thief

Thief already uses vanilla villager reputation and witnessed crimes. Its protected actions include crops, hay, containers, job sites, beds, bells, village animals, and claimed-bed use. Reputation levels influence prices, trade refusal, and golem aggression, and the project is configurable.

**Why it fits:** it closely matches the desired rule that villages remain physically open but socially protected.

**Required SBB extensions:**

- Outsider/guest/trusted/allied progression.
- Hospitality gifts and village-specific contracts.
- Claimed-block ownership beyond default tags.
- Stolen-item origin data and laundering detection.
- Delayed regional reputation spread.
- Personal versus civilization reputation.
- Restitution, repair, and negotiated redemption.
- Stage-aware trades and village benefits.
- Persistent village specialization and long-term infrastructure projects.
- Multiplayer anti-grief safeguards and administrator repair tools.

**Status:** Strong foundation candidate.

### MoreJS

**Official project:** https://www.curseforge.com/minecraft/mc-mods/morejs

**Purpose:** KubeJS events for villager/wanderer trades, structures, and related pack-development hooks.

**Assessment:** useful if the exact 1.21.1 build and APIs are stable. It should not replace custom village state, but may reduce glue code for trade generation.

**Status:** Narrow evaluation.

### Guard Villagers and broad village-overhaul mods

Adding a new ambient guard mob or a full kingdom simulator conflicts with the mostly-vanilla ecology and risks allowing a third-party system to define the story. Iron golems plus custom village events may be sufficient.

**Status:** Reject by default; study individual ideas only.

## 5. World generation and discovery

### Vanilla generation

Default. SBB modifies only progression-critical ores, deposits, surface indicators, selected vanilla structures, and sparse lore sites.

### Moderner Beta

**Official project:** https://modrinth.com/mod/moderner-beta

**Purpose:** optional legacy terrain preset, potentially release 1.6.4-style or Beta 1.7.3-style.

**Risks:** current newer branch maturity, interaction with modded features, structure placement, biome tags, ore deposits, spawn guarantees, and dimension generation.

**Gate:** a legacy preset is official only after every required resource, village system, ruin family, and structure can generate and be located reliably.

**Status:** Deferred until the Modern Vanilla slice is stable.

### Structure strategy

Prefer:

1. Reworking vanilla structures.
2. Small data-driven SBB structures.
3. Custom code for revisitable/multi-age sites.

Avoid broad dungeon packs that inject uncontrolled loot, mobs, or visual styles.

## 6. Mechanical and technology spine

### Create

**Official project:** https://modrinth.com/mod/create

**Purpose:** Age 2 physical mechanical power, visible processing, workshop design, lifts, rail/transport, and player-readable machines.

**Integration rules:**

- Reveal capability slices, not the whole mod.
- Rewrite Ponder/EMI visibility by stage.
- Audit contraptions and deployers as fake-player bypasses.
- Keep manual and village processes relevant.
- Disable or delay features that jump directly into later logistics or industry.

**Status:** Strong candidate.

### Modern Industrialization

**Official project:** https://www.curseforge.com/minecraft/mc-mods/modern-industrialization

**Purpose:** leading candidate for the deep industrial/electrical/automation backbone. Its explicit goal of total automation aligns with the causal transition from workshops to factories, provided its native sequence is rewritten around SBB’s civilization arc.

**Why it may be preferable to stacking tech mods:**

- One coherent machine/processing substrate.
- Long technological depth suitable for Ages 3–4.
- Modern 1.21.1 NeoForge support.
- Open-source project and established pack usage.

**Risks:**

- Native tier progression may feel like a conventional tech tree.
- It can duplicate Create or optional electrical mods.
- Machine blocks could make industry less physically legible than desired.
- Resource generation and automation must be fully audited.

**Prototype questions:**

- Which steam/electric/advanced capabilities can be exposed independently?
- Can native early-game content be removed cleanly and bridged from Create?
- Can large visible structures and grids remain important?
- Is its nuclear/late content sufficient, or is one focused supplement needed?
- Can recipes and machine processes be generated from the central progression policy?

**Status:** Leading Age 3–4 backbone candidate.

### Applied Energistics 2

**Official project:** https://modrinth.com/mod/ae2

**Purpose:** late Age 4 response to an authored storage/logistics problem.

**Rules:**

- No early convenience unlock.
- The player must first experience physical storage and routing complexity.
- Reveal basic networking, storage, crafting, spatial/advanced capabilities in separate stages.
- Audit autocrafting and substitutions as progression-leak vectors.
- Avoid large convenience addons until the base system proves insufficient.

**Status:** Strong late-game candidate.

## 7. Technology supplements under evaluation

### Immersive Engineering

**Official project:** https://modrinth.com/mod/immersiveengineering

Potential unique roles:

- Visible wires and poles.
- Large industrial multiblocks.
- Physical generators and industrial aesthetic.
- Village/settlement-scale infrastructure.

Concern: substantial overlap with MI processing, power, and materials. Include only if a tightly defined subset gives the industrial age physicality that MI cannot provide.

**Status:** Narrow evaluation.

### PneumaticCraft: Repressurized

**Official project:** https://www.curseforge.com/minecraft/mc-mods/pneumaticcraft-repressurized

Potential unique roles:

- Pressure as an intermediate control/manufacturing system.
- Sensors, programmable logistics, drones, and assembly.
- Industrial environmental interactions.

Concerns:

- Overlap with MI/AE2 control and logistics.
- Powerful armor, mobility, and tools can violate endgame flight rules.
- Broad content may become its own chapter.

**Status:** Narrow evaluation; only select if it owns a persistent unique role.

### Electrodynamics and Nuclear Science

**Official projects:**

- https://www.curseforge.com/minecraft/mc-mods/electrodynamics
- https://www.curseforge.com/minecraft/mc-mods/nuclear-science

Potential role: a more focused physical electricity/atomic branch if MI’s capabilities or presentation are insufficient.

Concerns: overlap, custom-license review, recipe control, machine duplication, and whether both together simply create another full tech stack.

**Status:** Compare against MI/IE, not add automatically.

### Mekanism

**Official project:** https://www.curseforge.com/minecraft/mc-mods/mekanism

Potential narrow roles: high-end chemistry, fission/fusion, gases, or extreme processing.

High risks:

- All-in-one progression dominance.
- Easy ore multiplication and power escalation.
- Jetpacks and mobility.
- Digital logistics overlap.
- Tendency to make other systems obsolete.

**Status:** Reject by default; include only a heavily constrained subset if no smaller implementation can provide the final required capability.

## 8. Space and off-world systems

### Ad Astra

**Official project:** https://www.curseforge.com/minecraft/mc-mods/ad-astra

A 1.21.1 NeoForge port became available on the snapshot date. That makes it a real candidate but not a stable decision. It needs dedicated-server, AE2/tech-stack, dimension, worldgen, vehicle, oxygen, temperature, and save-migration testing over time.

**Status:** Deferred/watch.

### Stellaris

**Official project:** https://modrinth.com/mod/stellaris

An established 1.21.1 NeoForge alternative. Audit:

- Planet generation and visual fit.
- Ambient mobs and structures.
- Rocket and suit progression.
- Resource and machine controllability.
- Multiplayer and server performance.
- Ability to assign persistent economic roles to destinations.

**Status:** Deferred/compare.

### Custom space layer

No base mod will determine SBB’s age design. Custom integration is required for:

- Staged launch/orbit/planet access.
- Ground-to-orbit logistics.
- Persistent outpost validation.
- Multi-age ruins and story.
- Off-world industry roles.
- Final project components.
- Flight restrictions.

## 9. Mob difficulty and encounter control

### In Control!

**Official project:** https://www.curseforge.com/minecraft/mc-mods/in-control

**Official docs:** https://mcjty.eu/docs/mods/control-mods/control-mods-20

Its JSON rules can control spawning, attributes, loot, experience, effects, block interactions, and event-driven spawns. It is the strongest current rules-engine candidate for age-aware vanilla encounters.

**Required custom bridge:** resolve civilization age, local players, settlement/structure context, reputation, and event state into rule conditions or precomputed profiles.

**Status:** Strong candidate.

### Improved Mobs

**Official project:** https://modrinth.com/mod/improved-mobs

It deliberately increases difficulty drastically through stats and abilities. That broad approach risks health inflation, unpredictable interactions, and loss of authored age identity.

**Status:** Reject by default.

### Project: New Wind

**Official project:** https://modrinth.com/mod/project-new-wind

Its stated philosophy of tactical behavior rather than pure stat inflation is aligned with SBB, but the project is young and modifies a broader set of survival mechanics. Study behavior ideas and source/license; do not make it a core dependency yet.

**Status:** Study only.

### Custom mob director

Required regardless of In Control selection:

- Stage-aware encounter profiles.
- Local-player scaling.
- Equipment and role assignment.
- Infrastructure-defense events.
- Join-in-progress safety.
- Lore guardians and bosses.
- Postgame trials.
- Clear transition messaging and administrator controls.

## 10. Mod-admission scorecard

Each candidate receives 0–3 points in each category:

| Category | 0 | 1 | 2 | 3 |
|---|---|---|---|---|
| Unique purpose | None | Mostly duplicate | Distinct subset | Essential capability |
| Causal fit | Arbitrary | Weak | Plausible | Directly solves authored problem |
| Staging control | Uncontrollable | Major gaps | Manageable adapters | Fully data/API controlled |
| Information hiding | Leaks future | Major work | Mostly controllable | Complete |
| Persistent relevance | One-use | Short chapter | Several ages | Whole-game role |
| Multiplayer | Broken/unknown | Major issues | Workable | Designed well |
| Performance | Unacceptable | Risky | Manageable | Strong |
| Visual/world fit | Conflicts | Noticeable mismatch | Adaptable | Natural fit |
| Maintenance/license | Blocker | Significant risk | Manageable | Strong/open/active |

A score does not automatically admit a mod; severe progression, licensing, or multiplayer blockers override totals.
