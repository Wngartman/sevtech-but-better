# SevTech But Better

> **Working title:** a modern, multiplayer-first reconstruction of the design philosophy that made early *SevTech: Ages* exceptional—then carried with equal depth through industry, information technology, space, and a long-lived postgame.

**Status:** `0.0.4-prealpha` Primitive Foundation with passing current-source automation, final deterministic outputs built and inspected, and one bounded exact-final MRPACK meadow startup/UI/two-reload smoke; the command-free route and higher acceptance gates remain open<br>
**Target:** Minecraft **1.21.1**, **NeoForge**<br>
**Research snapshot:** 2026-08-29<br>
**Canonical rule:** This README is the source of truth for high-level project decisions. Detailed specifications live in [`docs/`](docs/).

> [!IMPORTANT]
> “SevTech But Better” is an uncleared working title. This project is not affiliated with Darkosto, DarkPacks, Mojang, or Microsoft. The repository is public for transparent prototype engineering; no final gameplay release, naming clearance, or repository-wide reuse license is claimed.

## Validate the candidate

On Windows with Java 21, Python 3.11+, and PowerShell 7.4+:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
```

The current working tree is a substantial mod-first rebuild on top of known-good baseline `acf4c2746549dcb8a40bb59bbb9dc4570ebec45a`. Its source declares 5 FTB Quests chapters, exactly 12 required quests, and 13 ProgressiveStages definitions: 12 earned access tokens plus the never-granted `sbb:controlled_heat_future` lock. Exact-current automation passes 122/122: 47/47 core tests across 16 suites, 70/70 pack tests, and 5/5 GameTests. The final GameTest run completed at 11:32:54 in 264.3 ms and loaded all 13 stages; its marker is `core/sbb_core/build/gametest-run/logs/latest.log`. Focused snow-worldgen validation, six provider-seam tests, targeted compile/MixinStructure, exact 24-provider metadata/116 indexed sources, 386-file release-candidate repository validation, isolated Packwiz export, and six live-downloaded provider-asset checks also passed. A stale 22-test v0.0.1 progression-spec schema/snapshot/validator/test contract for retired pit-kiln/charcoal/copper, mob-profile, and transfer-policy surfaces was deleted and is not counted as v0.0.4 evidence. The current canonical progression source is `progression-spec/stone-age-v0.0.2.json`, validated by `tools/validate_stone_age.py`.

Static EMI snapshots contain 4 entries at spawn/awakened, then 5 stone, 6 edge, 7 knife, 8 fiber, 27 twine, 29 food, 34 firecraft/cooking, 36 night, and 37 hatchet/woodcraft; the never-granted future snapshot is 67. The current slice tops out at 37. Twenty-four equivalent or incidental items remain usable but are permanently viewer-hidden. Four source fluids—water, lava, milk, and Butchercraft Blood—are viewer-hidden without gameplay fluid locks. Six bounded Butchercraft yield tables replace provider stock extremes. The asset scan passed the six required 16×16 item textures with zero partial-alpha pixels; the full visual matrix remains unverified.

The first integrated client launch exposed a non-private static helper in `ButchercraftAngryGoalMixin`. The final repair required moving the pure policy completely outside the defined mixin package to `dev.sbb.core.compat.ButchercraftGoalPolicy`. That run also reported six `CONFIG_SCHEMA_CORRECTION` warnings; provider-generated canonical TOML formatting/comments were copied back and a focused regression was added. A later menu launch passed a 179-line runtime scan with no `Correcting`, `ERROR`, `FATAL`, or mixin-failure finding. CI then caught that Packwiz had indexed those six TOMLs from CRLF working copies while Git committed LF; the canonical index now hashes the committed LF bytes, with unchanged TOML semantics and a new reproducible artifact identity.

A second clean-world attempt then crashed at 08:27:37 because `FriendlyOrNotSpeciesMixin` also retained a non-private static helper. Its policy now lives at `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`. The third clean world entered successfully at 08:32 with an empty inventory and one FTB root, but untouched-spawn EMI exposed Butchercraft Blood as a fifth entry. Acceptance stopped immediately; the world was saved and exited. After the source hide, an untouched fresh survival client using the documented pre-cleanup runtime-evidence core started successfully and showed exactly four entries—`minecraft:stick`, `minecraft:flint`, `rocks:cobblestone_splitter`, and `ftbquests:book`—with Blood absent. Exactly one FTB root and the Read the Ground prose were also verified.

Final deterministic outputs are built and inspected: core JAR 137,358 bytes, SHA-256 `FB145FD1513F39B8D13211CCFC12609211A36605C982B0BFAD1F8E0BB2EEC5D8`; MRPACK 179,225 bytes, SHA-256 `A6EB09B4C69A4964FDB8E21DF99D9A4E6481FA1D311D879100F64308A4F576AA`; server ZIP 185,076 bytes, SHA-256 `69B389E4E2287230AE60B6EB5521968862A6B3157841571CD16EF899F83531B1`. The 312-byte checksum manifest is SHA-256 `F8498182E0DBCDDC5DE3C13E6E0A9A94DC87E61A9C7A32F0DCE403BDC161E50E`. Inspection passes with 24 client entries, 21 server entries, 92 pack-owned files, no bundled third-party JARs, `eula=false`, and no server execution. A fresh isolated Prism import of exact MRPACK `A6EB09…` as `SBB v0.0.4 Canonical Artifact` verified bundled core `FB145F…`, reached NeoForge 21.1.249 with 29 mods, and created `SBB v0.0.4 Canonical Smoke` as Survival/Normal/commands OFF. The exact-final `minecraft:meadow` start at `-2.5 / 110 / 6.5` showed full health/hunger, an empty inventory/hotbar, EMI Page 1 of 1 with exactly `minecraft:stick`, `minecraft:flint`, `rocks:cobblestone_splitter`, and `ftbquests:book`, and the sole `Read the Ground` root with its exact prose. Clean save/quit and two reload/save/quit cycles passed; the canonical `latest.log` plus `debug.log` scanner passed 6,052 lines. About 3m39s was spent in-world across about 5m02s wall time. This is 1/20 current-output starts and proves basic world persistence only. The complete 0/12 route, remaining 19 starts/targeted biomes, exact-output dedicated run, multiplayer, quest/stage/item persistence, complete visuals, migration, and owner acceptance remain unverified. The earlier `47F598…` forest smoke is byte-different pre-canonical CRLF-indexed history and is not counted; FE484C/AD01F7/C228F8 remains historical.

The latest live route exposed additional pack-level dead ends. ProgressiveStages' Jade stage locks are disabled, the fishing rod is a true 2×2 hand craft, corrected food milestone conditions converge through kelp and bounded wild-root potato routes, and a bounded non-overlapping oak-stick fallback covers the provider-native Overworld deadfall gap. Its exact blacklist excludes every provider-owned stick biome plus oceans, including the cherry-grove, dark-forest, and mangrove-swamp conventional tags. The corrected This Rocks snow target now covers 11 configured and 11 placed Overworld overrides while preserving Nether predicates. Packwiz covers 116 indexed sources and repository validation covers 386 release-candidate source files. The post-fix aggregate and exact-final basic client smoke pass; command-free gameplay and snowy-chunk proof remain pending.

Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. This is migration/retirement debt, not active later-age gameplay.

> [!NOTE]
> The long-term rules below are design contracts, not claims about accepted v0.0.4 behavior. This milestone stops immediately after the first tree. Pottery, charcoal, copper, permanent hearths, proper beds, settlement systems, and later Stone Age content are deliberately outside the current playable boundary.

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

A mod is admitted only when it has a defined capability, entry point, long-term role, staging strategy, and maintenance case. The permanent implementation order is binding:

1. Focused mod.
2. Focused mod plus configuration, datapack, or KubeJS.
3. Focused mod plus the thinnest possible `sbb_core` adapter.
4. Custom implementation only when no suitable focused mod can satisfy the contract.

`sbb_core` is the server-authoritative orchestrator for civilization state, cross-mod evidence, access projection, team reconciliation, story state, diagnostics, migrations, leak protection, and truly unique gaps. It does not normally own generic rocks, sticks, fiber, knapping, primitive tools, campfires, tree felling, carcasses, tanning, livestock retaliation, or low-level crime. Once a provider is admitted, overlapping SBB registries, recipes, worldgen, loot, quests, creative entries, and EMI entries are removed.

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

- Forage accepted edible plants.
- Catch fish with the admitted fishing route.
- Hunt, obtain a species carcass, and process it through Butchercraft.

A killed animal should yield a Butchercraft species carcass rather than a generic SBB carcass or free finished steaks. The Primitive Start knife, Butchercraft hook/recipes, and current knowledge determine what can be recovered; this integrated live route remains unverified.

The complete v0.0.4 progression rhythm is exactly:

```text
Read the Ground
→ Gather Deadfall
→ Open Knapping
→ The First Knife
→ Cut Plant Fiber
→ Twist and Bind
→ Choose a Meal (forage, fish, or Butchercraft hunt)
→ Build Your Campfire
→ Cook a Meal
→ Through the Night
→ Haft a Hatchet
→ Fell the First Tree
```

That is the entire current slice. The broader heat, sleep, village, and settlement sequences below remain future design only.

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

This section defines the long-term village contract. The v0.0.4 source candidate selects Thief `1.2.4` for low-level stealing, witness, and vanilla reputation behavior while `sbb_core` retains only civilization-scale narrative interpretation. Real-village behavior, restart, multiplayer attribution, restitution, and the absence of duplicate SBB law handling remain runtime-unverified.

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

The v0.0.4 source lock currently declares 24 third-party entries. The primitive providers selected in this working tree are Primitive Start `1.0.0`, Simple Knapping `1.1.0`, This Rocks! `1.8.0`, HT's TreeChop `0.19.3`, Build Your Campfire `2.2.0`, Friendly or Not `1.0.4`, Thief `1.2.4`, Butchercraft `2.6.5`, and Butchercraft: Tannery provider `1.0.3` (embedded metadata still says `1.0.2`). The foundation also retains EMI, Default Options/Balm, ProgressiveStages, Architectury, FTB Library/Teams/Quests, FerriteCore, Rhino, KubeJS, LootJS, Jade, Patchouli, and ModernFix. Exact source-lock metadata lives in [`pack/runtime-mods.lock.json`](pack/runtime-mods.lock.json); Packwiz/index validation passes for 24 files across 116 indexed sources. The exact Simple Knapping pin is `LYGihTdT`; disposable dedicated fresh/restart/reload cycles passed with the documented pre-cleanup runtime-evidence core. Canonical LF deterministic outputs are built and inspected, and the exact MRPACK has bounded current startup/UI/save-reload evidence; exact-output dedicated and command-free route checks remain open.

### Foundation candidates

| Candidate | Proposed purpose | Current disposition |
|---|---|---|
| Packwiz | Reproducible pack manifest, Git workflow, exports | Selected build layer |
| KubeJS | Narrow recipe and viewer adapters | Locked in the source pack; not stage authority |
| LootJS | Narrow animal and structure loot rewriting | Locked adapter; live behavior unverified |
| Patchouli | Sparse advancement-gated field journal | Locked presentation layer with exact client schema; complete journal UI/accessibility smoke pending |
| EMI | Recipe and item viewer | Static snapshots pass; the exact-final meadow smoke showed Page 1 of 1 with exactly stick, flint, cobblestone splitter, and FTB Quest book before and after reload. Live progression refresh and quest/stage/item persistence remain unverified. |
| Default Options / Balm | Seed conflict-free clean-instance controls without overwriting later player changes | Selected; the v0.0.4 clean-instance control check is unverified |
| AStages | Broad restrictions and integrations | Not selected for this slice |
| ProgressiveStages | Access-token/enforcement/viewer projection | Locked beneath `sbb_core`; canonical stages now load from native config paths without bundled showcase stages |
| FTB Quests / Teams | Canonical progression UI and shared token identity | Source contains 5 chapters/12 quests; the exact-final meadow smoke rendered the sole Read the Ground root and exact prose at the isolated default GUI scale. Full layout, progression persistence, and two-player behavior remain unverified. |

### Survival and society candidates

| Candidate | Proposed purpose | Current disposition |
|---|---|---|
| Cold Sweat | Temperature only | Deferred; configuration and live restraint unproven |
| Farmer’s Delight | Cooking workstations, knives, meals, agriculture substrate | Deferred pending full loot/recipe/trade audit |
| This Rocks! `1.8.0` | Natural ground rocks and fallen sticks | Selected owner; SBB supplies compact selection-shape mixins, narrows configured/placed worldgen, observes evidence, and admits air or thin snow at the provider's native heightmap candidate. Vanilla `SimpleBlockFeature` still calls provider `canSurvive` at that cell and replaces the thin snow, so the provider sees the actual substrate and the y=0 model remains ground-level. Density/biome ownership is unchanged; twenty-start availability, snowy-chunk behavior, and visuals are unverified. |
| Simple Knapping `1.1.0` | Physical 5×5 tool-head shaping | Selected owner at exact provider pin `LYGihTdT`; SBB gates admitted patterns/evidence and supplies a dedicated-only cancellable `HEAD` network seam. Pre-cleanup disposable dedicated fresh/restart/reload cycles pass; exact-export repetition, physical guide/pattern gameplay, and multiplayer remain unverified. |
| Primitive Start `1.0.0` | Plant fiber, twine, primitive knife, primitive hatchet | Selected owner; bundled shortcut recipes are replaced by the pack's knapping/hafting seams. Live vegetation and tool feel are unverified. |
| Build Your Campfire `2.2.0` | Physical first campfire and ignition | Selected owner; SBB observes four-firewood provenance and ignition. Dual-flint RNG and survival feel are unverified. |
| HT's TreeChop `0.19.3` | Standing-tree felling | Selected owner; SBB constrains the canonical hatchet and records completion. Timing, durability, jungle, reload, and cooperative felling are unverified. |
| Butchercraft `2.6.5` / Tannery provider `1.0.3` | Species carcasses, hooks, and butchery; Tannery dependency disabled | Butchercraft is selected for carcasses/butchery. The Blood leak was caught, and the exact-final meadow smoke repeated the corrected four-entry spawn surface with Blood absent before and after reload. Carcass, duplication, restart, and multiplayer behavior remain unverified. Tannery embeds metadata `1.0.2`, all its recipes are disabled, and any hide-processing route requires separate admission/live testing. |
| Friendly or Not `1.0.4` | Livestock retaliation | Selected owner with a narrow adult cow/pig SBB species adapter; live AI behavior is unverified. |
| Thief `1.2.4` | Low-level village crime, witness, and reputation | Selected owner; `sbb_core` retains civilization-scale interpretation only. Integrated village and multiplayer behavior is unverified. |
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
Focused primitive providers with thin SBB orchestration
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

> Ground materials → physical knapping → primitive knife → plant fiber → twine → one food route → physically built campfire → cooked meal → one sleepless night → primitive hatchet → first felled tree.

### First architecture-spike results

1. **Progression authority:** `sbb_core` remains canonical; ProgressiveStages is admitted only as a rebuildable access/enforcement projection, with FTB Quests as UI and FTB Teams as identity. See ADR-0006.
2. **Opening survival:** focused providers own each generic primitive interaction; `sbb_core` is reduced to shared state, evidence, staging, reconciliation, and narrow adapters.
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
docs/PRIMITIVE_FOUNDATION_DESIGN_v0.0.4.md Exact 12-quest/13-stage opening contract
docs/STONE_AGE_MOD_ADMISSION.md   Exact admitted stack and held-candidate gaps
docs/INFORMATION_GATING.md        Viewer, loot, transfer, and automation bypass matrix
docs/MOD_FIRST_AUDIT_v0.0.4.md    Current provider ownership and adapter boundary
docs/PRIMITIVE_DELETION_REPORT_v0.0.4.md Removed duplicate SBB systems
docs/LIVE_TEST_REPORT_v0.0.4.md   Current evidence and explicitly unrun matrices
docs/MANUAL_TEST_HANDOFF_v0.0.4.md Exact remaining acceptance route
docs/KNOWN_ISSUES_v0.0.4.md       Open source and runtime gates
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
