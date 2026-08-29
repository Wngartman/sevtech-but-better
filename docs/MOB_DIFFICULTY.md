# Age-Aware Mob Difficulty

## Goal

Keep mostly vanilla mobs threatening as the civilization becomes stronger without turning them into health sponges or filling the world with unrelated creatures.

Difficulty should answer the player’s capabilities. New armor, transport, lighting, walls, factories, ranged weapons, automation, and flight all change encounter design.

## Scaling authority

- World/civilization age selects the base threat profile.
- Region, structure, dimension, village state, and authored events modify it.
- Nearby participating players determine local group scaling.
- Server uptime and offline days do not advance difficulty.
- Players joining an advanced world inherit access to the civilization’s equipment and shelter rather than being forced through stone-age combat against final-era enemies.

## Scaling priorities

1. **Composition:** combine vanilla roles in more deliberate groups.
2. **Equipment:** use age-appropriate armor, weapons, shields, crossbows, potions, and tools.
3. **Behavior:** improve positioning, retreat, flanking, target selection, and objective pressure where reliable.
4. **Context:** raids, escorts, defenses, darkness, structures, transport routes, and industrial failures.
5. **Limited attributes:** modest health, armor, movement, or damage adjustments where needed.
6. **Rare custom entities:** only for lore, bosses, or off-world life.

## What not to do

- Do not multiply every mob’s health each age.
- Do not spawn random champions with particles and affixes.
- Do not give ordinary enemies unavoidable one-hit attacks.
- Do not make mobs grief irreplaceable builds without warning and recovery tools.
- Do not scale from total server player count when most players are elsewhere.
- Do not let difficulty advance while nobody is progressing.

## Era profiles

### Prologue and Age 0 — Vulnerability

Normal vanilla mobs are already dangerous because the player lacks:

- Proper armor.
- Shield access.
- Reliable healing.
- Secure lighting.
- Night skipping.
- Durable weapons.

Changes should be minimal:

- Carefully tuned spawn composition around shelters and caves.
- Clear audio/visual warnings.
- No random super mobs.
- Natural caves remain a shelter-versus-danger tradeoff.

### Age 1 — Organized threats

The player gains metal tools and a stable settlement, so encounters begin using:

- Better-equipped zombies and skeletons in limited proportions.
- Regional vanilla variants.
- Mixed groups rather than isolated enemies.
- Threats during trade routes and prospecting expeditions.
- More meaningful raids or hostile patrols.

The settlement’s walls, lighting, and weapons should noticeably help.

### Age 2 — Siege and mobility pressure

Mechanical civilization provides stronger weapons, transport, and production.

Appropriate responses:

- Shielded and crossbow-equipped roles.
- Coordinated ranged/melee groups.
- Threats around rail construction, mines, and mechanical works.
- Village raids that require defenses and logistics.
- Limited enemies capable of reaching poorly designed elevated defenses through vanilla-consistent methods.

Avoid globally teaching every zombie to destroy the player’s base. Use opt-in or warned events for infrastructure pressure.

### Age 3 — Industrial vulnerability

The player now depends on grids, pumps, rail, fuel, and factories. Difficulty can target objectives rather than only health:

- Defend substations, trains, mines, or village infrastructure.
- Restore power while enemies pressure the site.
- Enemy equipment adapted to industrial-era weapons.
- Rare sabotage behaviors in authored events.
- More dangerous Nether resource operations.

Ordinary nightly survival should not become constant base destruction.

### Age 4 — Counter-technology and ancient defenses

The player gains programmable logistics, advanced ranged options, and high-tier armor.

Responses:

- High-threat vanilla formations.
- Improved End/Nether structure encounters.
- Rare recovered guardians at ancient sites.
- Enemies that force movement or interrupt automated defenses.
- Environmental/energy objectives during combat.

Custom entities are allowed only when the story or mechanic cannot be expressed through a vanilla mob.

### Age 5 — Off-world and civilization-scale threats

- Hostile environments are often as important as creatures.
- Off-world life is sparse, location-specific, and lore-aware.
- Defense events involve cargo, habitats, life support, communications, or orbital facilities.
- Bosses and final encounters test the civilization’s systems, not only personal DPS.

### Continuance Era — Opt-in trials

Repeatable trials can offer explicit tiers and records:

- Settlement defense.
- Freight escort.
- Grid-failure recovery.
- Orbital breach response.
- Boss rematches with constraints.
- No-flight or limited-resource variants.

Players choose when to trigger these events. They should not make a forever world permanently exhausting.

## Multiplayer scaling

### Local participation

Determine encounter scaling from players who are:

- Within the event region.
- Not spectators.
- Recently active in the objective.
- Equipped/eligible according to the civilization age.

### Scaling methods

Prefer:

- Additional tactical roles.
- Multiple objectives.
- Wider attack directions.
- More simultaneous tasks.
- Slightly increased elite presence.

Use health scaling sparingly and cap it.

### Contribution and failure

- Record defense contributions without making damage dealt the only metric.
- Healing, repairs, logistics, power restoration, and civilian protection count.
- Failure damages reputation/resources or requires rebuilding, but does not permanently brick progression.

## Proposed implementation

### In Control layer

Use JSON rules for:

- Spawn eligibility.
- Mob composition.
- Attributes and equipment where supported.
- Loot and experience.
- Event-driven spawns.
- Structure/dimension/biome conditions.

### `sbb_core` layer

Provide:

- Civilization-age predicates.
- Local participant count.
- Village and settlement context.
- Authored event orchestration.
- Equipment/AI hooks not available in data rules.
- Trial scoring and records.
- Transition cleanup so pre-age mobs do not remain incorrectly configured.
- Audit and administrator commands.

## Test requirements

- Solo and 2–8 local participant profiles.
- Dedicated-server restart during events.
- Players entering/leaving an event region.
- Joining an advanced world.
- Peaceful/Normal/Hard policy decision.
- Mob farms and automation exploits.
- Loot-stage integrity.
- No unbounded attribute stacking.
- No performance collapse in large settlements.
