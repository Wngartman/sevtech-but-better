# SevTech But Better

> **Working title:** a modern, multiplayer-first reconstruction of the design philosophy that made early *SevTech: Ages* exceptional—then carried with equal depth through industry, information technology, space, and a long-lived postgame.

**Status:** `0.0.3-prealpha` automated/build/GameTest-validated live-polish candidate with a limited developer client smoke; full-route and owner acceptance remain pending
**Target:** Minecraft **1.21.1**, **NeoForge**<br>
**Research snapshot:** 2026-08-29<br>
**Canonical rule:** This README is the source of truth for high-level project decisions. Detailed specifications live in [`docs/`](docs/).

> [!IMPORTANT]
> “SevTech But Better” is an uncleared working title. This project is not affiliated with Darkosto, DarkPacks, Mojang, or Microsoft. The repository is public for transparent prototype engineering; no final gameplay release, naming clearance, or repository-wide reuse license is claimed.

## Build the candidate

On Windows with Java 21, Python 3.11+, and PowerShell 7.4+:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
```

The current `0.0.3-prealpha` working candidate compiles `sbb_core` and passes the bounded repository, progression, pack, online-provider, deterministic export, and exact-source GameTest gates. The clean validation snapshot at `84b5b81` covered 574 tracked source files, 89 deterministic generated quest files, 72 bypass assertions, 80 indexed pack files, and 15/15 GameTests. A fresh r5 Prism import then proved the intended four-entry opening EMI index, a natural world-generated loose-stone discovery with a 120 ms live reveal to exactly six entries, and a same-JVM rejoin that retained the completed quest and six-entry index after a 48 ms reload. This was a limited developer smoke, not a pristine playthrough: the player died to a zombie before progression while automation was being calibrated, and temporary controls and Peaceful difficulty were used afterward before every setting was restored to the distributed Normal/default state. No exported dedicated-server, two-player, 50-seed, complete survival-route, owner, EULA, tag, or release acceptance is claimed.

> [!NOTE]
> The long-term rules below are design contracts, not a claim that every surface is accepted in `0.0.3`. The generated Stone Age layer contains 8 chapters, 61 quests, 18 stage definitions (17 earned access tokens plus one never-granted future lock), 61 hidden milestone advancements, and 89 deterministic files. The r5 developer smoke proved only the opening quest/EMI discovery-and-rejoin seam; the complete UI/accessibility matrix, full route pacing, 50-seed spawn coverage, exported dedicated restart, and two-player behavior remain unverified. The slice still has no end-to-end stolen-item provenance, group-laundering logic, comprehensive external hopper/pipe/fake-player interception, or full generated ruin complex.

---

## 1. Project thesis

This is not a kitchen-sink pack with ages pasted over a mod list. It is a purpose-built game in Minecraft where the player reconstructs civilization through a causal sequence of problems and discoveries.

The intended identity is:

- **SevTech-style staged discovery:** the world, recipes, information, resources, mobs, structures, and possibilities unfold as knowledge advances.
- **Vintage Story-style material early game:** food, fire, shelter, pottery, kilns, charcoal, prospecting, and metallurgy feel physical and earned.
- **Hard survival and combat:** the player is vulnerable and must prepare, but there is no thirst, wetness, weather-exposure chore loop, random mob soup, or inflated-health difficulty.
- **Deep expert technology:** mechanical, industrial, electrical, information, atomic, and space systems are equally authored and interconnected.
- **Skyrim-style passive story:** ruins, artifacts, villages, environmental clues, and revisitable locations reveal a central mystery without converting Minecraft into a linear RPG.
- **Minecraft freedom:** players choose where to settle, how to obtain food and power, which branches to explore first, how to relate to villages, and how to build their civilization.
- **A forever-world postgame:** completing the main megaproject begins a new set of trackable world projects, masteries, discoveries, engineering records, wonders, and combat trials.

The guiding sentence is:

> **The player should do this because it solves a problem they already understand—not because the next chapter says to do it.**

---

## 2. Non-negotiable design rules

### 2.1 Progression is causal

Every mandatory capability must answer seven questions:

1. What existing pressure or limitation does the player experience?
2. How does the player understand that limitation?
3. What viable approaches can solve it?
4. What genuinely new capability is earned?
5. What immediate improvement does it provide?
6. Why will it remain useful later?
7. What new limitation naturally appears after success?

A progression step fails review when its only rationale is “finish this mod, then begin the next mod.”

### 2.2 The world unfolds; it does not merely lock recipes

Before discovery, future content should normally be absent from the player’s perspective. Staging may govern:

- Items, recipes, tags, fluids, gases, and machine processes.
- Ore visibility, drops, surface samples, and prospecting information.
- Loot, archaeology, fishing, trades, and advancement rewards.
- Mobs, equipment, encounter composition, structures, portals, and dimensions.
- EMI/recipe-viewer entries, tooltips, manuals, maps, overlays, and advancement branches.
- Automation, fake players, hoppers, pipes, contraptions, and multiplayer transfers.

Intentional foreshadowing is authored. Accidental disclosure is a progression leak.

### 2.3 Mostly vanilla world and ecology

The default Overworld remains recognizably Minecraft:

- Vanilla terrain language, biomes, caves, rivers, oceans, vegetation, and most structures.
- Mostly vanilla passive and hostile mobs.
- Sparse custom ruins and world features with explicit progression or story purposes.
- New creatures only in specific lore-critical encounters, sealed locations, bosses, or off-world ecosystems where no vanilla entity can serve the role.

The pack must not become a biome showcase or ambient modded-mob catalog.

### 2.4 Hardship without survival-stat maintenance

Included:

- Difficult early food establishment.
- Several early nights that cannot be skipped.
- Weak tools, limited healing, dangerous caves, meaningful temperatures, costly mistakes, and prepared expeditions.
- Infrastructure bottlenecks, dangerous industrial processes, and tactically stronger encounters.

Excluded:

- Thirst.
- Wetness or weather-exposure status.
- Wind chill or drying clothing.
- Constant nutrition bookkeeping.
- Generic enemy health multiplication as the main difficulty mechanism.
- Arbitrary level requirements, random elite affixes, or unavoidable spawn deaths.

Temperature may respond to biome, altitude, time, dimension, nearby heat/cooling, clothing, shelter, and technology. Rain can extinguish exposed fire or affect crops and rituals, but it does not make the player “wet.”

### 2.5 Grind teaches, then yields to infrastructure

Manual work is valuable while it teaches a process and establishes material value. Once the player understands it, batch processing or automation should arrive before large-volume demand.

Good grind:

- Learning knapping, firing the first pottery, designing a workshop, preparing a dangerous trip, building a railway, balancing a power grid.

Bad grind:

- Repeating the same interaction hundreds of times, crafting meaningless intermediates, waiting without decisions, or revisiting a remote location only because of an intentionally tiny drop rate.

### 2.6 Mods are implementation tools

A mod is admitted only when it has a defined capability, entry point, long-term role, staging strategy, and reason it is preferable to a smaller custom system.

Popularity is not a reason. Redundant machines, complete “mod chapters,” uncontrolled loot, broad world replacement, and one-use dimensions are grounds for rejection.

### 2.7 Modern and future ages receive equal depth

The pack does not peak in Age 2 and unravel into a kitchen sink. Every macro-age follows:

1. **Discovery** — encounter a new problem, material, phenomenon, or clue.
2. **Establishment** — make the capability reliable.
3. **Integration** — connect it to existing civilization.
4. **Capstone** — prove mastery through a functional project.

Each age must:

- Introduce at least three new gameplay verbs.
- Remove at least one old friction.
- Reuse at least three earlier systems.
- Provide immediate, meaningful rewards.
- End in a project that creates the need for the next age.

---

## 3. Player experience: the opening

The player spawns with normal hunger. Food is not an emergency timer at second one, but ordinary Minecraft food shortcuts are gone.

### Early viable food routes

- Primitive line fishing, spear fishing, or a baited fish trap.
- Berries, mushrooms, eggs, and limited edible forage.
- Rare wild crops that can begin a small farm.
- Hunting after creating a proper cutting edge.
- Village hospitality earned through a gift or service.

A killed animal does not simply explode into useful steaks and leather. It creates a carcass or processing interaction. A sharp flake, knife, suitable workstation, and knowledge determine what can be recovered. Killing without preparation is wasteful rather than magically profitable.

The first progression rhythm is:

```text
Observe the land
→ find a viable food route
→ gather loose stone, branches, fiber, and tinder
→ make a cutting edge
→ obtain and prepare food
→ establish protected fire
→ cook the first meal
→ survive the first night without sleeping
→ establish repeatable food and fuel
→ create a bedroll that sets spawn but does not skip night
→ begin pottery and permanent settlement
```

### Heat progression

```text
Open fire
→ protected campfire
→ drying and smoking
→ pit firing
→ constructed kiln
→ charcoal production
→ controlled high heat
→ primitive metallurgy
→ masonry furnace
```

The vanilla furnace remains unavailable until the player has earned reliable masonry and thermal control.

### Sleep progression

- **No early night skipping.** Found or stolen beds do not bypass this.
- **Bedroll:** portable spawn setting and limited rest; does not skip night.
- **Proper bed:** requires processed textiles or treated hides, a stable frame, permanent shelter, and a settlement milestone; enables normal multiplayer sleep rules.

---

## 4. Villages are societies, not loot chests

A village is somebody’s home. The player remains free to trespass or steal, but actions carry persistent consequences.

This section defines the long-term village contract. The `0.0.3` source candidate is deliberately narrower: witnessed crime/restitution state plus source-wired villager refusal and nearby golem anger hooks, without end-to-end item provenance, group laundering, trade-price adjustment, regional ownership, or completed runtime acceptance.

### Reputation states

- Outsider
- Guest
- Trusted
- Allied
- Distrusted
- Wanted
- Hostile

### Legitimate first contact

An outsider can walk public paths, speak to villagers, read notices, and learn what the settlement needs. Meaningful trading, lodging, private storage, workshops, crops, livestock, beds, and job-site blocks require permission.

Guest status is earned through a modest but time-consuming hospitality gift or service—for example prepared fish, firewood, hides, pottery, charcoal, grain, medicine, or repairing a damaged structure. It should normally require real preparation, preventing a village spawn from deleting the early game.

### Crime and consequences

Potential crimes include:

- Opening protected containers.
- Harvesting claimed crops.
- Breaking beds, workstations, bells, or structural blocks.
- Using a claimed bed.
- Killing livestock.
- Attacking villagers or golems.
- Carrying, selling, or integrating stolen property.

Consequences scale by severity and witnesses:

- Warnings and price penalties.
- Trade refusal and loss of guest status.
- Golem aggression.
- Local wanted status.
- Delayed regional reputation spread through trade routes or gossip.
- Expensive restitution, repair, supply contracts, or defense obligations.

Minor crime is not globally or permanently fatal. Reputation spreads believably, redemption exists, and serious violence costs far more than a stolen meal.

### Multiplayer crime policy

Crime begins as a personal reputation. A teammate’s minor theft does not make every player kill-on-sight. Civilization reputation is affected when the group repeatedly enables the offender, launders stolen goods into shared infrastructure, or refuses restitution. Other players may negotiate repayment or repair damage.

### Long-term village purpose

Villages can provide:

- Regional crops and traditions.
- Maps and knowledge.
- Bulk contracts.
- Skilled-labor abstractions.
- Rail, power, communication, and supply projects.
- Off-world settlement support.
- Participation in the final civilization network.

Cooperation, independence, and criminality are meaningful economic strategies—not dialogue-tree endings.

---

## 5. Passive story and replayability

### Central mystery

A prior civilization reached a technological or metaphysical threshold and deliberately fragmented, sealed, or obscured its knowledge. The player initially appears to be inventing civilization, then gradually realizes they are reconstructing it.

The story explains why:

- Ruins contain clues but not free late-game machines.
- Ritual and technology describe different understandings of the same world rules.
- Some materials are initially unreadable or disguised.
- Rare anomalies exist only around sealed locations.
- The final project requires rebuilding a functioning civilization rather than finding one key.

### Delivery

Story is discovered through:

- Reworked vanilla structures.
- Sparse custom ruins.
- Archaeology, damaged tools, field notes, carvings, pottery marks, abandoned camps, inactive machinery, and unusual geology.
- Advancement descriptions and field-journal observations that appear only after discovery.
- Multi-age locations that reveal new layers when the player gains metallurgy, mechanical power, electricity, computation, and spaceflight.

There is no countdown, permanent quest arrow, or required wall of dialogue.

### Replayability

- Essential clues have several possible world placements.
- Discovery order can vary without breaking the central story.
- Villages have regional specialties and needs.
- Food, power, transport, and settlement choices depend on geography.
- Modern Vanilla geography produces different settlement problems without a second supported terrain contract.
- Branch order within an age is flexible.
- Choices change infrastructure and consequences without permanently deleting most content.

---

## 6. Progression architecture

### Prologue — Survival

**Problem:** no dependable food, fire, tools, temperature control, or sleep.<br>
**Capabilities:** foraging, fishing, hunting/butchery, campfire cooking, primitive shelter, bedroll.<br>
**Reward:** repeatable survival and a stable respawn.<br>
**Next limitation:** daily survival consumes nearly all labor.

### Age 0 — Settlement

**Problem:** temporary survival cannot support exploration or sustained craft.<br>
**Capabilities:** agriculture, food preservation, pottery, pit kiln, textiles/hides, storage, permanent hearth, village relations.<br>
**Reward:** proper bed, stable food, batch cooking, durable containers, permanent settlement.<br>
**Next limitation:** stone, bone, clay, and hand labor constrain scale and precision.

### Age 1 — Metallurgy and organized society

**Problem:** primitive tools cannot support durable or precise infrastructure.<br>
**Capabilities:** prospecting, charcoal, copper/tin/bronze, casting, improved tools, trade networks.<br>
**Reward:** saws, durable knives, farm tools, containers, fittings, carts, better weapons and construction.<br>
**Next limitation:** high-volume processing is exhausting by hand.

### Age 2 — Mechanical civilization

**Problem:** manual production cannot support a growing settlement or serious metallurgy.<br>
**Capabilities:** water/wind/animal power, shafts and transmission, milling, sawing, pressing, pumping, batching, iron/steel, rail and lifts.<br>
**Reward:** workshops, bulk food/material processing, practical transport, cranes, elevators, early continuous production.<br>
**Next limitation:** mechanical networks are physically cumbersome, difficult to control, poor at long-distance transmission, and insufficient for precision chemistry.

### Age 3 — Industry and electricity

**Problem:** mechanical power cannot efficiently serve distributed mines, factories, controlled heat, communication, or chemical processes.<br>
**Capabilities:** steam/fuel systems, bulk extraction, electrical generation and distribution, motors, pumps, lighting, batteries, electrochemistry, industrial heat, telegraph/radio, safety instrumentation.<br>
**Reward:** electrified settlements, remote power, controllable factories, climate control, industrial materials, high-volume infrastructure.<br>
**Next limitation:** the resulting civilization has too many machines, materials, signals, inventories, and failure states to coordinate manually.

### Age 4 — Information, precision, and atomic power

**Problem:** industrial complexity exceeds human manual coordination; advanced components demand precision and extreme energy.<br>
**Capabilities:** sensors, relays, logic, programmable control, digital logistics, precision fabrication, advanced chemistry, high-density power, atomic science, orbital engineering.<br>
**Reward:** reliable automated factories, searchable storage, remote monitoring, advanced materials, high-output energy, orbital launch capability.<br>
**Next limitation:** the final technologies require vacuum, low gravity, off-world matter, and an energy/infrastructure scale unavailable on one planet.

### Age 5 — Orbital, interplanetary, and stellar civilization

**Problem:** the Overworld cannot supply the conditions, materials, or energy required to complete the recovered design.<br>
**Capabilities:** life support, orbital construction, vacuum manufacturing, interplanetary logistics, permanent outposts, fusion/extreme power, autonomous systems.<br>
**Reward:** a functioning multi-world civilization and the ability to construct the final project.<br>
**Capstone:** activate the Continuance Engine or its eventual replacement name.

Every off-world location must have an ongoing economic, scientific, manufacturing, or story purpose. No planet exists only to provide one colored ore.

---

## 7. One true campaign endgame

### Working concept: The Continuance Engine

The final objective is comparable in importance to an ATM Star, but it is not a crafting-grid trophy. It is a functional civilization-scale installation assembled and operated through subsystems:

- Biological support and food reserves.
- Advanced ceramics and thermal regulation.
- Structural alloys and mechanical stabilization.
- Industrial manufacturing.
- Electrical generation and distribution.
- Automated logistics and computation.
- Atomic or fusion-scale energy containment.
- Orbital construction and off-world materials.
- Navigation, targeting, or dimensional control.

Completion proves that the player’s civilization can sustain the machine, not merely that a storage system contains representative items from every mod.

### Post-completion rewards

Only after this point may the pack grant freedoms that would trivialize earlier play:

- Personal flight, jetpacks, or unrestricted elytra-equivalent travel.
- High-tier long-range transport.
- Near-limitless clean energy.
- Extremely powerful logistics or matter manipulation.
- Optional postgame exploration and construction systems.
- Advanced settlement and world-shaping capabilities.

---

## 8. The Forever World

Campaign completion begins the **Continuance Era**, with separate advancement families designed for a long-lived world.

### Advancement families

1. **World Projects** — server-wide infrastructure with measurable operating requirements.
2. **Engineering Masteries** — prove command of selected mechanics through sustained, integrated systems.
3. **Civilization** — village alliances, regional services, transport, power, food, and off-world settlements.
4. **Wonders** — validated large structures and monuments with functional subsystems.
5. **Archive** — lore fragments, archaeology, rare natural discoveries, and completed historical sets.
6. **Trials** — age-scaled combat events, defenses, boss rematches, and constrained challenges.
7. **Records** — sustained throughput, uptime, efficiency, distance, stockpile, and network-complexity achievements.
8. **Personal Masteries** — optional individual badges and quality-of-life accomplishments.

### What counts as a good long-term objective

A good objective validates a system, not a pile of items.

Examples:

- Maintain a closed-loop production line at a defined throughput for thirty minutes.
- Supply power, food, and transport to several allied villages with target uptime.
- Operate an orbital factory that depends on an Overworld supply chain and returns a finished product.
- Connect settlements across several regions through rail and communication infrastructure.
- Maintain a certified emergency reserve of food, fuel, and medical supplies for a civilization.
- Complete every optional ruin set and resolve contradictory accounts in the archive.
- Defend a village network from a late-era coordinated assault without losing critical infrastructure.
- Build and operate every essential capability represented by the final selected mods—described as technologies, not “complete Mod X.”

Bad objectives include arbitrary million-item stockpiles with no use, crafting every decorative block, or asking the player to repeat solved work solely to increase playtime.

### Trackable custom criteria

`sbb_core` will likely need custom triggers for:

- Sustained item/fluid/energy throughput.
- Grid uptime and failure recovery.
- Closed-loop production.
- Certified stockpiles across approved storage networks.
- Distinct settlements or dimensions connected.
- Village alliance and contract completion counts.
- Validated multiblock or region-scale projects.
- Off-world habitat self-sufficiency.
- Artifact/lore-set completion.
- Defense events and challenge constraints.
- Contributions by multiple players to shared projects.

World projects are shared; personal masteries remain individual. Every required objective must be solo-completable, while multiplayer lets people specialize and contribute asynchronously.

See [`docs/FOREVER_WORLD.md`](docs/FOREVER_WORLD.md).

---

## 9. Multiplayer from beginning to end

### Shared civilization state

- Macro-age and world-changing unlocks are shared by the cooperative civilization.
- Ore visibility, structure state, mob era, dimensions, major recipes, and capstones are world/civilization scoped.
- The server is authoritative.
- Progression is transactional, versioned, auditable, repairable, and resilient to reconnects and updates.

### Personal state

- Optional expertise.
- Personal observations and journal history.
- Individual village reputation and crime.
- Personal mastery badges.
- Cosmetic discoveries.

### Shared knowledge

A discovery can be published to a communal archive, copied, or taught. Critical story information is never a one-use item that one player can consume or lose. Essential clues synchronize once recorded.

### Join-in-progress

A new player joining an established civilization:

- Inherits the world’s available technology.
- Receives a condensed field-journal briefing.
- Can replay or review earlier discoveries without forcing the server to regress.
- Is not expected to survive late-era mob difficulty with stone tools; the settlement can equip them using already-unlocked systems.

### Asynchronous cooperation

- Capstones accept accumulated contributions.
- Main progression does not require every member online simultaneously.
- Rituals, defenses, and bosses may reward cooperation but must scale to solo play.
- Local encounter scaling uses nearby participating players, not total server population.

See [`docs/MULTIPLAYER_AND_STORY.md`](docs/MULTIPLAYER_AND_STORY.md).

---

## 10. Mob difficulty progression

The ecology remains mostly vanilla. Difficulty scales when the civilization completes age capstones—not merely because real-world days passed while a server was offline.

Scaling priorities, in order:

1. Encounter composition.
2. Equipment and tactical roles.
3. AI behavior and coordination.
4. Location, objectives, and pressure on infrastructure.
5. Limited attribute adjustments.
6. Rare lore-specific custom entities only when necessary.

Avoid exponential health and damage inflation.

### Era outline

- **Prologue/Age 0:** normal vanilla mobs are dangerous because the player lacks armor, sleep, shields, healing, and lighting.
- **Age 1:** better-equipped vanilla enemies, regional variants, smarter use of terrain, and threats to farms or travel.
- **Age 2:** coordinated groups, shields/crossbows/armor, raids and siege-like pressure appropriate to mechanical settlements.
- **Age 3:** industrial-era assaults target power, transport, lighting, or exposed logistics; enemies gain counters to established defenses rather than huge health pools.
- **Age 4:** rare high-threat ancient guardians, stronger Nether/End encounters, and tactical counters to ranged, automated, and electrical power.
- **Age 5:** hostile off-world environments and narrowly authored non-vanilla entities; civilization-scale defense events.
- **Continuance Era:** opt-in repeatable trials and world events with explicit rewards and configurable intensity.

`In Control!` is the leading data-driven candidate for spawn, attribute, loot, effect, and event rules, bridged to civilization stages by `sbb_core`. Broad “make every mob drastically stronger” mods are not the default solution.

See [`docs/MOB_DIFFICULTY.md`](docs/MOB_DIFFICULTY.md).

---

## 11. Technical architecture

### Platform

- Minecraft 1.21.1
- NeoForge
- Java 21
- Packwiz for version-controlled pack assembly and distribution

### Layers

```text
progression-spec/       Canonical stages, capabilities, visibility, acquisition, use, and automation policy
core/sbb_core/          Server authority, custom triggers, integrations, audits, migrations, villages, story, difficulty
canonical authority     One `SbbWorldData` state owner; projected tokens are rebuildable, not a second authority
ProgressiveStages       Access-token and enforcement/viewer projection only
FTB Teams / Quests      Shared token identity and the canonical progression-map UI
KubeJS / LootJS         Recipes, tags, loot, and rapid integration scripting
Datapacks               Advancements, structures, loot, world features, and data-driven content
Field journal           Pack-owned evolving documentation and shared archive
Static analyzer         Reachability, unclassified content, dead ends, and leak detection
GameTests               In-world interaction, automation, restart, multiplayer, and migration tests
Packwiz                  Reproducible dependency and export layer
```

### Single source of progression truth

The same manifest must drive or validate:

- Recipe and item visibility.
- Acquisition, possession, use, placement, and interaction.
- Machine and automation permissions.
- Loot, trades, structures, and dimensions.
- Mob era and event policies.
- Advancement and journal presentation.
- Automated tests.

The long-term target is fail-closed classification. This prototype statically fails on unknown entries in its declared snapshot, while the incomplete live registry boundary remains report-only until the owner captures and reviews the full runtime registry. Named critical player-facing shortcuts are enforced directly in `sbb_core` regardless of that temporary fallback. Manifest automation, transfer, provenance, trade, and UI policies are release contracts; their presence is not evidence that an adapter exists.

### Leak classes

- Acquisition
- Processing
- Interaction
- Automation/fake player
- World generation
- Information/UI
- Multiplayer transfer
- Persistence/migration
- Tag substitution
- Command or mod interaction

No official release ships with a known campaign-bypassing leak or future-information leak in the supported locked mod set.

---

## 12. Current mod research shortlist

This remains a **test bench**, not the final mod list. The prototype admits 17 exact third-party files: EMI, Default Options, Balm, ProgressiveStages, Architectury, FTB Library, FTB Teams, FTB Quests, FerriteCore, Rhino, KubeJS, LootJS, Jade, Patchouli, ModernFix, Butchercraft, and Butchercraft: Tannery. Exact provider IDs, hashes, environments, licenses, dependencies, and purposes are locked in [`pack/runtime-mods.lock.json`](pack/runtime-mods.lock.json). Better Advancements was removed; XMod Compat, Create, and larger survival/technology candidates are not installed. Isolated Butchercraft/Tannery probes and integrated stack loading succeeded, but that does not replace the pending complete client route and multiplayer acceptance.

### Foundation candidates

| Candidate | Proposed purpose | Current disposition |
|---|---|---|
| Packwiz | Reproducible pack manifest, Git workflow, exports | Selected build layer |
| KubeJS | Narrow recipe and viewer adapters | Locked in the source pack; not stage authority |
| LootJS | Narrow animal and structure loot rewriting | Locked adapter; live behavior unverified |
| Patchouli | Sparse advancement-gated field journal | Locked presentation layer with exact client schema; complete journal UI/accessibility smoke pending |
| EMI | Recipe and item viewer | Locked with ProgressiveStages recipe/item hiding; r5 proved the exact four-entry opening, 120 ms natural-stone reveal to six, and same-JVM persistence, while later-stage and bypass surfaces remain pending |
| Default Options / Balm | Seed conflict-free clean-instance controls without overwriting later player changes | Locked for Space = Jump, FTB Quests Recenter = unbound, and Open Quests = Right Bracket; r5 proved these defaults and restored them after calibration, while the owner acceptance pass remains pending |
| AStages | Broad restrictions and integrations | Not selected for this slice |
| ProgressiveStages | Access-token/enforcement/viewer projection | Locked beneath `sbb_core`; canonical stages now load from native config paths without bundled showcase stages |
| FTB Quests / Teams | Canonical progression UI and shared token identity | Locked; r5 loaded 8 chapters/61 nodes and retained the opening completion through a same-JVM rejoin, while the full UI and two-player behavior remain pending |

### Survival and society candidates

| Candidate | Proposed purpose | Current disposition |
|---|---|---|
| Cold Sweat | Temperature only | Deferred; configuration and live restraint unproven |
| Farmer’s Delight | Cooking workstations, knives, meals, agriculture substrate | Deferred pending full loot/recipe/trade audit |
| Butchercraft `2.6.5` / Tannery provider `1.0.3` | Physical carcass, meat-hook, and tanning seams | Isolated live probes produced a native cow carcass and exercised scrape/tan data; integrated progression and multiplayer gates remain. Tannery embeds version `1.0.2`, which does not match its provider version. |
| Fisherman’s Trap | Primitive passive fishing substrate | Replaced by narrow custom fish-trap block |
| Thief | Witnessed village crime and vanilla reputation foundation | Watchlist; opening proof replaced by custom hooks |
| Moderner Beta | Legacy terrain replacement | Removed from supported scope by ADR-0007 |

### Technology candidates

| Candidate | Proposed purpose | Current disposition |
|---|---|---|
| Create | Visible Age 2 mechanical workshops, power, transport, processing | Strong candidate with selective staging |
| Modern Industrialization | Deep industrial/electrical/automation backbone | Leading Age 3–4 backbone candidate |
| Applied Energistics 2 | Late response to genuine logistics complexity | Strong late Age 4 candidate |
| Immersive Engineering | Physical wires, large generators, visible industry | Evaluate only for non-duplicative roles |
| PneumaticCraft: Repressurized | Pressure control, assembly, sensors, drones | Evaluate narrowly; disable/gate flight and overlaps |
| Electrodynamics + Nuclear Science | Focused electrical/atomic alternative | Evaluate against MI’s existing capabilities |
| Mekanism | Possible narrow chemistry/fusion implementation | High-risk; broad power and flight make rejection plausible |

The current preferred spine to prototype is:

```text
Custom primitive systems
→ Create mechanical workshops
→ Modern Industrialization industrial/electrical backbone
→ AE2 only after authored logistics overload
→ selected atomic and orbital systems
→ custom Continuance Engine
```

This deliberately avoids installing several overlapping full-stack technology mods by default.

### Space candidates

- **Ad Astra:** now has a 1.21.1 NeoForge release, but that port is brand new as of this research snapshot and must not be locked without sustained compatibility testing.
- **Stellaris:** established 1.21.1 NeoForge alternative to audit for dimensions, mobs, generation, progression control, and multiplayer behavior.
- **Custom layer:** regardless of the base space mod, SBB must author planet roles, logistics, story, staging, and the final project. The base mod cannot dictate the age design.

### Mob-control candidates

- **In Control!:** leading rules engine candidate.
- **Project: New Wind:** study for tactical vanilla-mob ideas, but currently too young and broad to adopt as a core dependency without review.
- **Improved Mobs:** not preferred; its generic drastic scaling conflicts with the tactical, age-authored approach.
- **Custom `sbb_core` director:** required to bridge civilization age, local player count, settlement state, and authored events.

Full notes and official source links are in [`docs/MOD_CANDIDATES.md`](docs/MOD_CANDIDATES.md) and [`docs/RESEARCH_SOURCES.md`](docs/RESEARCH_SOURCES.md).

---

## 13. Development strategy

### Do not begin with the full mod list

The first playable target is a finished vertical slice:

> Spawn → find food → make a cutting edge → prepare food → establish fire → cook → survive a night → establish repeatable food → make a bedroll → meet a village as an outsider → choose cooperation/independence/crime → begin pottery → fire a pit kiln → unlock a proper bed → record the first ruin or archaeology clue in the shared archive.

### First architecture-spike results

1. **Progression authority:** `sbb_core` remains canonical; ProgressiveStages is admitted only as a rebuildable access/enforcement projection, with FTB Quests as UI and FTB Teams as identity. See ADR-0006.
2. **Opening survival:** narrow custom mechanics replaced unproven broad stacks; Cold Sweat and Farmer's Delight remain deferred.
3. **Technology spine:** Create → Modern Industrialization → AE2 remains a future isolated sandbox and is absent from this runtime.
4. **Mob director:** one stage-aware vanilla-zombie equipment profile and a no-restart operator toggle compile in the slice.
5. **Multiplayer state:** the server-owned model and pure transfer-policy tests exist; live two-player, restart, and join-in-progress acceptance remain owner work, and stolen provenance plus external automation transfer adapters are not implemented.

### First release gate

The project does not expand into Age 1 until the opening slice is:

- Understandable without an external mod wiki.
- Fun in solo and multiplayer.
- Free of known progression/information leaks.
- Stable through restart and reconnect.
- Resistant to village, structure, loot, automation, and multiplayer bypasses.
- Difficult because of meaningful limitations rather than missing explanations.

See [`docs/ROADMAP.md`](docs/ROADMAP.md) and [`NEXT_ACTIONS.md`](NEXT_ACTIONS.md).

---

## 14. Scope boundaries for v1.0

### Included

- Prologue through Age 5 and one authored campaign ending.
- Continuance Era forever-world advancements.
- Solo and cooperative shared progression.
- Mostly vanilla terrain and mobs.
- Modern Vanilla as the only supported terrain preset.
- Temperature without thirst or wetness.
- Village ownership, law, reputation, contracts, and redemption.
- Passive environmental story and field journal.
- Custom progression core and automated leak testing.
- Dedicated-server support and join-in-progress.
- Deep mechanical, industrial, electrical, information, atomic, and space eras.

### Excluded

- Arbitrary user-added mod compatibility guarantees.
- Multiple Minecraft versions or loaders.
- Competitive teams with separate world ages in one dimension.
- Thirst, wetness, wind chill, or constant survival-stat upkeep.
- Giant biome/mob collections.
- Early unrestricted flight.
- Random affix mobs and generic health-sponge scaling.
- Traditional “complete every mod” chapters.
- One-use dimensions.
- Multiple disconnected final goals.
- Skyblock or alternate campaign modes in v1.0.

---

## 15. Definition of done

Version 1.0 is complete when:

1. A clean world can progress from the first meal to the Continuance Engine.
2. The Continuance Era provides substantial, trackable long-term play.
3. Every registered player-facing resource and acquisition path is classified.
4. There are no known campaign-bypassing or future-information leaks in the official build.
5. Each age solves a visible problem and creates the reason for the next.
6. Modern and future eras meet the same quality metrics as the early game.
7. Every major included mod has a unique, persistent purpose.
8. Earlier infrastructure remains materially relevant.
9. Every mandatory region or dimension has lasting value.
10. Story progression is robust in solo, LAN, and dedicated multiplayer.
11. Join-in-progress, reconnects, restarts, and supported updates preserve state.
12. Mob difficulty scales tactically with civilization age and local participation.
13. The final project integrates the civilization rather than checking a storage inventory.
14. The pack is reproducibly buildable and distributable from the repository.

---

## Repository map

```text
README.md                         Canonical high-level project specification
NEXT_ACTIONS.md                   Immediate execution queue
docs/PROJECT_SCOPE.md             Detailed inclusions, exclusions, and quality gates
docs/PROGRESSION_CAUSALITY.md     Problem → capability → reward → next limitation map
docs/STONE_AGE_DESIGN.md          Stone Age milestone contract and evidence boundary
docs/STONE_AGE_QUEST_GRAPH.md     Generated 61-node graph and timed routes
docs/STONE_AGE_MOD_ADMISSION.md   Exact admitted stack and held-candidate gaps
docs/INFORMATION_GATING.md        Viewer, loot, transfer, and automation bypass matrix
docs/STONE_AGE_PROGRESSION_v0.0.3.md Current authored progression and safety contract
docs/LIVE_TEST_REPORT_v0.0.3.md   Current live evidence and explicitly unrun matrices
docs/MANUAL_TEST_HANDOFF_v0.0.3.md Exact remaining owner acceptance route
docs/MOD_CANDIDATES.md            Current mod audit and decision status
docs/ROADMAP.md                   Development phases and exit gates
docs/FOREVER_WORLD.md             Continuance Era achievement system
docs/MULTIPLAYER_AND_STORY.md     Shared state, crime, knowledge, and narrative rules
docs/MOB_DIFFICULTY.md            Age-aware vanilla-focused difficulty system
docs/RESEARCH_SOURCES.md          Official links used in the current research snapshot
docs/decisions/                   Architecture Decision Records
progression-spec/                 Canonical policy schema, manifest, and declared registry snapshot
core/sbb_core/                    Java 21 NeoForge core mod
pack/                             Packwiz project, locked metadata, scripts, journal/config
tools/                            Safe tests, deterministic export, manual-instance preparation
site/                             Static GitHub Pages source
dist/                             Generated candidate artifacts and checksums (not source authority)
.github/                          Issue and contribution templates
```

---

## Immediate decision rule

When a future idea is proposed, evaluate it in this order:

1. Which existing player problem does it solve?
2. Does it preserve Minecraft freedom?
3. Does it fit the mostly vanilla world and ecology?
4. Does it deepen an age without duplicating another system?
5. Can it be completely staged and tested?
6. Does it remain useful later?
7. Is the reward worth the effort?
8. Would a smaller custom implementation be better?

When the answer is unclear, the feature remains a prototype rather than becoming a dependency.
