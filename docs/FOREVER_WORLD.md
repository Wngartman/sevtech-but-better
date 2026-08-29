# Continuance Era: Forever-World Design

## Purpose

The main story ending should create a reason to keep the world rather than start over immediately. Postgame play must support builders, engineers, explorers, completionists, combat-focused players, village developers, and multiplayer communities without becoming an infinite bar that asks for larger numbers forever.

The Continuance Era starts after activation of the final campaign project.

## Principles

1. **System proof over possession:** validate functioning infrastructure, not inventory trophies.
2. **Shared and personal layers:** world projects are communal; personal mastery remains visible.
3. **Solo-completable:** multiplayer accelerates or specializes work, but no achievement requires a fixed group size.
4. **Asynchronous contribution:** players can contribute at different times.
5. **No forced reset:** prestige expands the world; it does not erase ages or inventory.
6. **Meaningful quantities:** stockpile goals correspond to reserves, construction, logistics, or sustained operation.
7. **No mod checklist language:** achievements describe capabilities, not third-party mod names.
8. **Finite authored goals plus repeatable records:** there is a complete set of designed achievements and optional record chasing beyond them.

## Advancement families

### 1. World Projects

Server-wide undertakings with persistent world effects or monuments.

Examples:

- **The Continental Grid:** connect multiple settlements to one monitored power network and sustain target uptime.
- **The Long Line:** connect distant regions by functional rail with stations, cargo movement, and emergency power.
- **Breadbasket:** maintain a certified food reserve and renewable production sufficient for a defined civilization size.
- **Restoration:** rebuild several ruined sites and return them to practical use.
- **Skyhook:** operate a continuous ground-to-orbit freight route.
- **Many Worlds, One Network:** connect permanent outposts in every required off-world region.
- **The Quiet Sun:** operate the highest-tier clean energy installation safely for a sustained period.

World projects may unlock cosmetic monuments, settlement services, map overlays, improved contracts, or limited utility—not a new mandatory age.

### 2. Engineering Masteries

Proof that a player or civilization understands a selected mechanic.

Examples:

- Sustain a mechanical workshop without manual intervention for a defined cycle.
- Recover waste heat or byproducts into another useful process.
- Run a chemical line at target purity and throughput.
- Build a fault-tolerant grid that survives loss of one generator.
- Use sensor logic to isolate a failed machine automatically.
- Maintain a digital logistics network with several independently functioning subnetworks.
- Produce a late material from raw inputs through a fully integrated chain.
- Operate a vacuum factory dependent on scheduled cargo deliveries.

Each major selected technology mod must support at least one pack-authored mastery, but no mastery should say “craft all items from this mod.”

### 3. Civilization

Long-term village and settlement development.

Examples:

- Earn alliance with villages from several regional traditions.
- Resolve a serious reputation debt through restitution rather than violence.
- Supply an allied village with food, power, transport, and communication.
- Establish a lawful trade route between previously disconnected villages.
- Build an off-world settlement with food, life support, power, storage, and return transport.
- Defend allied settlements during a high-era coordinated event.
- Establish a shared archive containing all essential historical sets.

### 4. Wonders

Large validated constructions.

Because Minecraft builds are subjective, validation uses a project anchor or survey marker. The player defines a bounded region, then the game checks measurable functional requirements such as:

- Required machines or subsystems.
- Connected power and logistics.
- Minimum interior volume or structural span.
- Sustained operation.
- Multiple material eras represented.
- Access routes and safety systems.

The game should not judge artistic quality. It verifies that a functional wonder exists and allows the players’ design freedom.

Possible wonders:

- Great Foundry.
- Archive of Ages.
- Continental Station.
- Climate-Controlled Conservatory.
- Orbital Ring Segment.
- Memorial to the First Hearth.

### 5. Archive and Discovery

- Complete optional ruin families.
- Recover contradictory accounts and resolve them through later evidence.
- Catalogue rare vanilla phenomena and geological formations.
- Complete archaeology sets.
- Discover every regional village tradition.
- Revisit early ruins with late technology and reveal their final layer.
- Locate optional off-world anomalies.

Essential campaign clues always have redundancy; completionist discoveries can remain rare.

### 6. Trials

Opt-in high-difficulty events that use mostly vanilla mobs and authored objectives.

Examples:

- Defend a powered settlement while sections of the grid fail.
- Protect a cargo train through hostile territory.
- Survive a deep-mine evacuation with limited power.
- Defeat an age-scaled raid without personal flight.
- Complete a late boss rematch with restricted technology.
- Defend an orbital installation while maintaining life support and production.

Trials may have Bronze/Silver/Gold criteria based on casualties, damage, uptime, or optional constraints—not just enemy health.

### 7. Records

Records are measured continuously and can exceed authored thresholds.

Possible metrics:

- Sustained energy generation and delivery.
- Factory throughput.
- Grid uptime.
- Longest freight route.
- Number of allied settlements supported.
- Volume moved between dimensions.
- Efficiency or waste recovery.
- Consecutive successful launches.
- Defense-event performance.

Official advancement thresholds remain finite. Beyond them, the ledger records personal/server bests without implying that infinite grinding is required.

### 8. Personal Masteries

Individual achievements and optional quality of life:

- Field expertise.
- Specialized butchery/cooking knowledge.
- Prospecting accuracy.
- Perfect kiln/alloy cycles.
- Nonviolent village diplomacy.
- Cartography and trail systems.
- Machine diagnostics.
- Combat challenges.

Personal mastery cannot unlock a mandatory civilization technology.

## Custom tracking model

### World saved data

The server stores:

- Civilization project states.
- Contribution ledger.
- Record values.
- Validated project anchors.
- Settlement links.
- Archive completion.
- Trial results.

### Custom advancement triggers

Potential trigger types:

```text
sbb:sustained_throughput
sbb:grid_uptime
sbb:closed_loop
sbb:stockpile_certified
sbb:settlements_connected
sbb:village_alliance_count
sbb:project_validated
sbb:outpost_self_sufficient
sbb:archive_set_completed
sbb:trial_completed
sbb:contribution_threshold
sbb:interdimensional_route
sbb:failure_recovered
```

### Contribution rules

- Shared projects show total progress and each player’s contributions.
- Contributions are informational, not a competitive requirement.
- A player cannot steal credit by placing the final block.
- Leaving a server does not erase contributions.
- Administrators have audit/repair commands.

## Renewable content

Forever-world support can include repeatable, locally generated content without a live service:

- Village supply and infrastructure contracts.
- Seasonal or regional engineering needs.
- Optional defense events.
- Exploration surveys.
- Maintenance inspections.
- Record challenges.

Rewards should be reputation, cosmetic recognition, building materials, archive content, settlement services, and postgame convenience—not campaign progression keys.

## Anti-grind rules

Reject a postgame objective when:

- Quantity is the only difficulty.
- It requires idle waiting rather than system design.
- It can be completed by dumping items into a chest with no operating infrastructure.
- It demands crafting every item from a mod.
- It forces players to destroy or restart their civilization.
- It is multiplayer-only in a way that blocks solo completion.
- It has no lasting record, monument, utility, or story value.
