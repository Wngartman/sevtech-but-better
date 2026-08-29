# Multiplayer and Story Architecture

## Design target

The entire campaign, mystery, village system, and postgame must work on:

- Single-player.
- LAN.
- Small cooperative dedicated servers.
- Long-running worlds with players joining and leaving over time.

Multiplayer is not a later compatibility pass.

## State scopes

### World/civilization scoped

- Macro-age and capability stages.
- Ore/world visibility.
- Structures and dimensions.
- Mob-era profile.
- Major recipes and machines.
- Capstones and Continuance Engine state.
- Shared archive entries once published.
- World Projects and group records.

### Player scoped

- Optional expertise.
- Personal field observations.
- Individual village reputation and crimes.
- Personal mastery advancements.
- Tutorial acknowledgements.
- Cosmetic choices.

### Village/region scoped

- Settlement identity and specialty.
- Ownership claims.
- Contracts and shortages.
- Local reputation.
- Gossip and regional reputation spread.
- Infrastructure connections.
- Damage and restoration state.

## Civilization membership

For v1.0, a world has one cooperative civilization progression authority. This avoids contradictory ore visibility, world events, and structure states.

Future competitive-team support would require separate dimensions or a substantially different architecture and is out of scope.

## Story delivery rules

### Critical knowledge is redundant

No essential clue exists only as one consumable book in one chest.

Critical discoveries may be represented by:

- A world trigger recorded when any member investigates a site.
- A recoverable artifact that can be scanned into the archive.
- Several alternative structures carrying equivalent evidence.
- A journal entry reconstructed from the world state if an item is lost.

### Shared archive

A player may publish personal observations to a communal archive through a lectern, archive block, research table, or equivalent interaction.

Publishing:

- Makes the lore readable to other members.
- Does not automatically grant personal optional expertise unless teaching is intended.
- Cannot be permanently reversed by breaking one block; the server retains the record.

### Multi-age ruins

A site can retain per-world solved states:

1. Observed.
2. Outer clue interpreted.
3. Mechanism opened.
4. Device powered.
5. Data decoded.
6. Final destination or purpose revealed.

All players see stable world changes. Personal journals can note who observed which layer.

## Join-in-progress

When a new player joins an advanced civilization:

- The world age and available technologies apply immediately.
- A catch-up journal summarizes established capabilities and major story facts.
- Earlier advancement branches remain viewable as history.
- Optional expertise is not all granted automatically.
- The player can learn through demonstrations, archive study, or completing compact mastery tasks.
- The settlement can lawfully provide equipment, avoiding a naked player versus late-era mob profile.

## Advancement rules

### Main progression

- Civilization capstones grant shared stages once.
- Contributions may be accumulated asynchronously.
- The player who places the final component does not receive exclusive credit.
- All members receive the main advancement/state update when appropriate.

### Optional expertise

- Usually personal.
- Can sometimes be taught or copied after one player masters it.
- Gives convenience, information, alternate equivalent methods, or small efficiency.
- Never gates a mandatory age or unique resource.

### Forever-world projects

- Server-wide project progress.
- Individual contribution history.
- Personal badges for roles and mastery.
- No requirement for every registered player to be online.

## Village reputation in multiplayer

### Personal crime first

Minor theft and trespass affect the offender. Other players are not automatically punished.

### Civilization responsibility later

Group reputation can decline when the civilization:

- Stores or trades identified stolen goods.
- Repeatedly protects wanted members from restitution.
- Uses stolen village infrastructure.
- Participates in coordinated violence.
- Breaks shared contracts.

### Restitution

A teammate may:

- Return stolen goods.
- Pay compensation.
- Complete repair/supply contracts.
- Negotiate a truce.

Serious crimes still require substantial effort and may retain historical consequences even after hostility ends.

### Anti-grief controls

- Clear protected-region feedback.
- Warnings for likely accidental minor actions.
- Administrator audit/repair commands.
- Configurable handling for public servers.
- No permanent global lockout from one crop break.

## Story choices

Meaningful choices should affect infrastructure and relationships, not create dozens of brittle campaign branches.

Examples:

- Cooperative, independent, or criminal village economy.
- Water, wind, steam, fuel, or mixed power strategy.
- Different internal research order.
- Which ruins and regions are investigated first.
- Which village specialties become central trade partners.
- How the final project is supplied and located.

Most choices remain reversible at a cost, preserving a forever world and preventing one early decision from deleting entire systems.

## Bosses, rituals, and events

- Scale to nearby participants.
- Solo completion remains possible.
- More players add simultaneous objectives or roles before large health scaling.
- Rituals accept cooperative participation but have a solo form.
- Critical progression cannot be lost because the initiating player disconnects.
- Event state survives a server restart or rolls back safely.

## Dedicated-server requirements

- No client-only authority.
- Atomic stage transitions.
- Versioned world data and migrations.
- Reconnect and duplicate-reward protection.
- Configurable backups before major migrations.
- Commands to inspect civilization, player, village, archive, event, and project state.
- Logs for stage grants, crime/reputation changes, capstone activation, and migrations.
