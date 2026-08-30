# Development Roadmap

The project advances by exit gates, not calendar promises. Later ages do not begin because enough time has passed; they begin when the previous layer is coherent and tested.

**Current gate:** Phase 5, `0.0.3-prealpha` Stone Age live polish. The deterministic build and automated suite pass, and a fresh r5 client passed the bounded opening reveal/rejoin smoke. The complete solo route, multiplayer, seed, dedicated-server restart, targeted-world, and adversarial matrices below are not complete. Phase 5 has **not** exited.

## Phase 0 — Repository and legal foundation

### Deliverables

- Git repository from this starter scaffold.
- Working-title disclaimer.
- Dependency/license register.
- Decision-record process.
- Packwiz bootstrap for Minecraft 1.21.1 NeoForge.
- Empty client and dedicated-server launch.

### Exit gate

The exact empty pack can be rebuilt from source on another machine.

## Phase 1 — Original SevTech forensic ledger

### Deliverables

- Complete advancement and age-transition inventory.
- Recipe, loot, mob, ore, structure, trade, dimension, and information-gating inventory.
- Original gameplay-purpose analysis.
- Known staging bugs and failure modes.
- Community strengths and complaints.
- Classification: exact reconstruction, functional reconstruction, intentional improvement, or omission.

### Exit gate

Every progression-critical original feature has an understood purpose and documented treatment. No replacement is chosen merely from memory.

## Phase 2 — Design the ending backward

### Deliverables

- Continuance Engine final fiction and function.
- Subsystem list.
- Capability dependency graph.
- Required persistent lanes from every age.
- Continuance Era advancement families.
- Reasons every off-world location exists.

### Exit gate

The complete civilization arc is coherent without naming third-party mods.

## Phase 3 — Architecture spikes

### A. Progression authority

Compare AStages, ProgressiveStages, and custom-only authority using identical test content.

Test:

- Item visibility/acquisition/use.
- Ore hiding and drops.
- Machine process.
- Loot and trade.
- Mob and structure.
- Dimension.
- EMI and journal visibility.
- Fake player/automation.
- Multiplayer transfer.
- Restart/reconnect/join-in-progress.

### B. Opening survival

Evaluate Cold Sweat, Farmer’s Delight, Butchercraft, Fisherman’s Trap, Thief, and candidate presentation mods.

### C. Technology spine

Evaluate Create → Modern Industrialization → AE2. Only then test whether IE, PneumaticCraft, Electrodynamics/Nuclear Science, or another supplement has a unique role.

### D. Mob director

Prove one civilization-stage transition changes vanilla encounter composition without health-sponge scaling.

### Exit gate

Architecture Decision Records select the stage authority, technology backbone direction, journal strategy, and initial mod set.

## Phase 4 — Core platform

### Deliverables

- `sbb_core` NeoForge project.
- Civilization/player/village/world saved data.
- Progression manifest loader.
- Registry classifier.
- Static reachability prototype.
- Advancement triggers.
- Audit and repair commands.
- Automated GameTest harness.
- Pack build/export pipeline.

### Exit gate

An intentionally unclassified item or leaking recipe fails validation, and state survives a dedicated-server restart.

## Phase 5 — Active candidate 0.0.3: Stone and Flame

### Current evidence

- The authored layer contains 8 chapters, 61 quests, 18 ProgressiveStages definitions (17 earned access tokens plus one never-granted future lock), 61 presentation-hidden milestone advancements, and 89 deterministic generated files.
- The full repository/progression/pack/provider/Java build suite passes with 17 provider locks, 80 indexed pack files, 72 bypass assertions, 22 progression tests, and 51 pack/Stone Age/butchery tests.
- Fifteen of fifteen GameTests passed on the current core source while loading all 18 stage definitions.
- Clean-client r3 exposed key-default, initial-EMI, and disconnect defects. Fresh import r4 proved the corrected controls and quest access but exposed water, lava, and milk beside the intended four EMI entries. Fresh import r5 passed the bounded opening transition: exact initial four, natural loose-stone pickup, immediate six-entry reveal, same-save stage/quest/inventory persistence, and two clean disconnects. The run remains limited developer smoke evidence because automation calibration caused one pre-progression zombie death and temporarily used Peaceful before restoring and saving Normal; it is not the full command-free survival route or owner acceptance.
- Deterministic client/server/core exports exist with checksums. This is build evidence, not gameplay acceptance.

### Content boundary

- Spawn with normal hunger.
- Viable food discovery in supported spawn classes.
- Loose resources and cutting edge.
- Physical knapping, deliberate tree felling, and stump-separated wood products.
- Primitive fishing/forage/hunting.
- Narrow Butchercraft carcass/meat-hook and Tannery seams, proven in isolated live probes but still gated on integrated progression and multiplayer acceptance.
- Protected fire and first meal.
- Temperature-only environmental pressure.
- First night without sleeping.
- Repeatable food.
- Bedroll.
- Village outsider state, hospitality, theft, consequences, restitution.
- Pottery and pit kiln.
- Charcoal, high heat, prospecting, copper preparation, crucible/mold, and first cast proof.
- Proper bed.
- First sparse sealed-hearth or selected vanilla archaeology observation recorded in the shared archive and journal; the sealed hearth is a source candidate, not an accepted ruin complex.

### Tests

- Final clean imported-client startup, controls, quest access, journal, EMI visibility/reveal, resource rendering, translations, and toast behavior.
- A 50-seed Modern Vanilla spawn/resource matrix. No legacy terrain-preset matrix is required.
- One complete command-free survival route through the first cast copper/Age 1 handoff.
- Exported dedicated-server startup, save/restart persistence, and join-in-progress.
- Two-player shared progression, resource contention, handoff, sleep, and crime/restitution behavior.
- Targeted biome, village, tree-felling, kiln, copper, loot/fishing/mob-drop, structure-shortcut, automation, and out-of-order/adversarial paths.
- GUI scales 1–4, including quest/EMI legibility and supported desktop/mobile-window layouts.

### Exit gate

Blind players can complete the slice without an external wiki, adversarial players cannot bypass it through known official content, and multiplayer state remains coherent.

## Phase 6 — Age 1 controlled heat and prospecting

Begin only after the complete `0.0.3` Phase 5 acceptance matrix passes:

- Replace the hidden `sbb:controlled_heat_future` placeholder with accepted gameplay and projection rules.
- Reproducible copper and tin prospecting instead of exposed vanilla ore progression.
- Constructed masonry heat, reusable fired vessels, and improved batch production.
- First bronze-alloy proof with explicit fuel, temperature, vessel, and recovery behavior.

### Exit gate

Controlled heat and alloying become reproducible without opening ordinary furnace or iron shortcuts.

## Phase 7 — Age 1 bronze civilization

- Durable bronze tools, fittings, containers, and material-quality choices.
- Regional exchange, village contracts and specialties, and transport pressure.
- Expeditions that reuse prospecting and settlement infrastructure.
- Advancement, archive, and lore layers that explain the demand for mechanical scale.
- A bounded Age 2 transition with no Create or other mechanical stack pre-admitted.

### Exit gate

Bronze enables new capabilities rather than only stronger tools, and hand production clearly creates demand for mechanics.

## Phase 8 — Age 2 mechanical benchmark

- Create or selected mechanical substrate.
- Water/wind/animal power.
- Processing and transport.
- Iron/steel.
- Mechanical village projects.
- Permanent infrastructure reuse.
- Mechanical capstone.

Document benchmark metrics:

- New verbs.
- Reward cadence.
- Required manual repetition.
- Infrastructure reuse.
- Information density.
- Exploration frequency.
- Multiplayer roles.
- Completion paths.

### Exit gate

Age 2 becomes the formal quality baseline that Ages 3–5 must match or exceed.

## Phase 9 — Age 3 industrial/electrical proof

Implement in four acts:

1. Thermal industry.
2. Generation/distribution.
3. Industrial chemistry.
4. Controlled factory.

The exact mod selection must remain narrower than a kitchen-sink tech stack.

### Exit gate

Electricity immediately improves existing settlements and workshops, industry grows from earlier infrastructure, and the player experiences the need for control/automation.

## Phase 10 — Age 4 information/atomic age

Implement:

1. Sensors and logic.
2. Precision electronics.
3. Digital logistics.
4. Atomic/extreme materials.
5. Orbital program.

### Exit gate

Automation solves an authored complexity problem, AE2 or equivalent feels earned, and the orbital platform depends on the full Overworld civilization.

## Phase 11 — Age 5 space/stellar age

Implement:

1. Orbital survival and logistics.
2. Vacuum manufacturing.
3. Persistent interplanetary economy.
4. Extreme energy.
5. Final Continuance Engine construction and activation.

### Exit gate

Every destination has a lasting role, every earlier age contributes to final operations, and completion opens the Continuance Era.

## Phase 12 — Continuance Era

- World Projects.
- Masteries.
- Wonders.
- Civilization goals.
- Archive completion.
- Trials.
- Records.
- Postgame flight and high-tier freedoms.
- Renewable local contracts/events.

### Exit gate

A completed server has substantial authored objectives across building, engineering, exploration, society, combat, and optimization.

## Phase 13 — Full beta and release hardening

### Test matrix

- Multiple full clean playthroughs.
- Solo, LAN, and dedicated servers.
- Join-in-progress at every age.
- Adversarial progression breaking.
- Randomized seeds on the supported default Modern Vanilla world contract.
- Save/restart/crash/migration.
- Performance profiling.
- Accessibility and keybinding review.
- License and attribution audit.
- Client/server packaging.

### Release gate

No known critical progression or information leaks, full campaign and postgame completable, reproducible builds, stable migrations, and documented administrator recovery.
