# Codex Kickoff Prompt — SevTech But Better

You are operating as the lead engineer, technical designer, pack developer, release engineer, and research coordinator for this repository. Use GPT-5.6 Sol in Ultra mode. Work autonomously and persist until this task has been carried through implementation, testing, documentation, GitHub publication, and a usable release. Do not stop after producing another plan.

## Starting context

The current working directory is an existing Git repository scaffold for **SevTech But Better**. It contains a canonical `README.md`, `NEXT_ACTIONS.md`, `PROJECT_STATE.yml`, design documents under `docs/`, a progression schema under `progression-spec/`, and starter `core/` and `pack/` directories.

Read the repository broadly before editing. Treat the newest repository documentation as the source of truth. Do not discard or casually simplify the design. Reconcile contradictions by favoring, in order:

1. the latest explicit requirement in this prompt;
2. `PROJECT_STATE.yml`;
3. the canonical root `README.md`;
4. detailed documents under `docs/`;
5. older exploratory notes.

Create a root `AGENTS.md` early in the task so future Codex runs automatically retain the project constitution, standard commands, definition of done, and anti-kitchen-sink rules. Add narrower `AGENTS.md` files in `core/`, `pack/`, or `site/` only where directory-specific rules genuinely help.

## Mission for this run

Transform the pre-production scaffold into a real, reproducible **build-ready** project with all of the following:

1. A working Minecraft **1.21.1 NeoForge** Packwiz project.
2. A compiling custom NeoForge mod named `sbb_core` using Java 21.
3. A playable candidate for **`0.0.1-prealpha — The Hungry Night`** whose code, data, configs, and assets are ready for the owner’s manual build and gameplay test.
4. Automated **non-GUI** validation and a meaningful test suite that the owner can run after this Codex session.
5. A polished project website and GitHub Pages workflow.
6. A public GitHub repository on the currently authenticated user’s GitHub profile when terminal-only authentication is already available.
7. Reproducible client/server candidate artifacts or deterministic build/export scripts.
8. A precise manual-test handoff with one-command build scripts, expected results, known untested areas, and a short feedback template.
9. Updated design, mod-audit, architecture, and implementation documentation reflecting what was actually implemented.

This is a kickoff implementation, not an attempt to build all six ages in one pass. The deliverable must be small enough to finish cleanly but substantial enough that the owner can build it, launch it, and immediately experience the project’s identity.

**Do not launch Minecraft or perform the final gameplay test yourself.** The owner is actively using this computer and will perform the final build/client test after Codex finishes.

## Strict computer-use and user-control boundary

The owner is actively using this Windows PC while you work. Treat this boundary as absolute.

### Never do any of the following

- Do not use computer-control, GUI-automation, screen-control, mouse, keyboard, or visual-browser tools.
- Do not use Playwright, Selenium, PyAutoGUI, AutoHotkey, WinAppDriver, Power Automate, browser automation, or any equivalent mechanism to operate the desktop.
- Do not move the pointer, type into another window, steal focus, capture the screen, or interact with any application the owner has open.
- Do not launch Minecraft, NeoForge’s graphical client, Prism Launcher, CurseForge, Modrinth App, the official Minecraft Launcher, an IDE, File Explorer, a web browser, or any other graphical program.
- Do not call `runClient`, open a game window, create a graphical test world, or attempt visual acceptance testing.
- Do not launch a persistent dedicated server, local web dev server, file watcher, background daemon, or any process that remains running after its command should finish.
- Do not use `Start-Process`, `start`, `explorer`, `xdg-open`, `open`, or another command whose purpose is to open a GUI.
- Do not close, suspend, restart, or kill unrelated user applications or processes.
- Do not reboot, log out, sleep, lock, or shut down the PC.
- Do not change Windows settings, firewall rules, Defender settings, drivers, power plans, network adapters, registry entries, global environment variables, file associations, or system services.
- Do not install software system-wide. Do not use Winget, Chocolatey, Scoop, MSI/EXE installers, driver installers, Docker Desktop, WSL installation, or virtualization setup.
- Do not modify repositories, folders, or files outside this project except a clearly named temporary directory created for this project.
- Do not auto-accept a Minecraft EULA or create persistent game/server state outside the repository.
- Do not begin an interactive GitHub login flow or open an authentication page. If GitHub is not already authenticated in the terminal, leave publication scripts and exact instructions for the owner.

### Allowed work

You may:

- Read and edit files inside this repository.
- Create project-local temporary/build directories.
- Use noninteractive terminal commands that terminate on their own.
- Download project dependencies through Gradle, Packwiz, Git, or documented APIs.
- Run bounded source compilation, unit tests, static checks, Packwiz validation, documentation checks, and local static-site builds.
- Use Git and GitHub CLI **only when already authenticated and only through noninteractive terminal commands**.
- Verify a deployed static page with a terminal HTTP request rather than opening a browser.

### Resource restraint

- Keep build concurrency conservative: default to no Gradle parallel build and at most two workers unless the repository already requires less.
- Do not run several heavyweight dependency/build operations concurrently.
- Use explicit timeouts for commands that could hang.
- Do not leave Java, Node, Gradle, server, or watcher processes running.
- If a prerequisite is missing, document it and provide the owner a command; do not install it globally.

### Human test gate

You may compile and perform non-GUI checks so you do not hand over obviously broken work. You must still leave the **final full build, client launch, world creation, visual inspection, and gameplay acceptance test** to the owner.

Create all of the following:

- `tools/BUILD_AND_EXPORT.ps1` — checks prerequisites, runs the complete local build/export, and exits.
- `tools/RUN_AUTOMATED_TESTS.ps1` — runs the repository’s safe test suite and exits; any server-based test must be owner-triggered and clearly labeled.
- `tools/PREPARE_MANUAL_INSTANCE.ps1` — prepares or exports files for a launcher without launching that launcher.
- `docs/MANUAL_TEST_HANDOFF.md` — exact setup, launch, fresh-world, multiplayer, and progression test instructions.
- `docs/MANUAL_TEST_RESULTS_TEMPLATE.md` — a compact template for the owner to return results, logs, versions, and failed steps.
- `tools/PUBLISH_TO_GITHUB.ps1` — only when publication cannot be completed noninteractively due to missing authentication.

When implementation and safe validation are complete, **stop at this gate**. Do not try to take over the owner’s desktop to finish the test.

## Product identity that must not drift

This project is a modern behavioral reconstruction and improvement of the ideas that made early SevTech: Ages compelling. It must feel like its own game inside Minecraft rather than a kitchen-sink pack with locks.

Non-negotiable rules:

- Progression is causal: the player develops a capability because it solves a limitation they have already experienced.
- The world unfolds with knowledge. Future items, recipes, machines, structures, manuals, overlays, and advancement branches should normally be absent rather than shown behind locks.
- Default terrain remains recognizably vanilla. Do not install a broad biome or terrain replacement in this prototype.
- Ordinary ecology remains mostly vanilla. Do not add ambient fantasy-mob catalogs.
- Difficulty comes from vulnerability, preparation, tactical vanilla-focused encounters, infrastructure, and meaningful consequences—not thirst, wetness, weather exposure, random elite affixes, or giant health multipliers.
- Temperature is allowed; thirst, wetness, drying clothing, wind-chill chores, and spawn hunger are not.
- The player begins with normal hunger, but effortless vanilla food shortcuts are reduced.
- Food, fire, temporary shelter, and surviving early nights come before normal wood/stone/furnace progression.
- The opening must have a tactile **Vintage Story / early SevTech feel**: loose materials, shaping stone, cordage and hafting, physical fire preparation, carcass processing, clay forming, pit firing, charcoal, and gradual heat control. Do not recreate proprietary assets or code; reproduce the design qualities through original implementation and properly licensed dependencies.
- Primitive crafting must feel materially different from vanilla, not like ordinary recipes with higher costs. The player should interact with processes and workstations that explain what is happening.
- Beds are difficult. A bedroll may set spawn but must not skip night. Proper night skipping is earned through settlement progression. Found or stolen village beds must not bypass this.
- Villages are societies with ownership, witnessed crime, reputation, hospitality, contracts, consequences, and redemption. They are not free loot structures.
- The passive story is discovered through ruins, archaeology, artifacts, journal entries, and revisiting locations; it is not a linear quest campaign.
- Shared civilization progression must be multiplayer-safe. Personal optional expertise may improve quality of life but must never gate the main age path.
- Create is expected to be part of the eventual mechanical age because its physical machinery is valuable, but it must be integrated in capability slices and hidden before its age.
- Modern, electrical, information, atomic, space, and postgame eras must eventually be as deep as the primitive and mechanical eras.
- No ordinary jetpacks, elytra access, creative flight, angel-ring equivalents, or unrestricted flight before true endgame.
- The campaign culminates in one functional civilization-scale megaproject, followed by a trackable “forever world” Continuance Era.
- Mods are admitted for a unique persistent purpose, not because they are popular.
- Smaller, obscure, experimental, or lesser-known mods should be actively researched and used when they provide a precise mechanic better than a large mainstream mod.
- “Crazy” content is welcome when authored into the causal world: giant factories, mechanical trains, village infrastructure, defensive artillery, dangerous industrial systems, ancient machines, orbital construction, unusual science, and massive world projects. Random content soup is not welcome.

## Research requirements

Research current information before choosing dependencies. Use official project pages, official documentation, source repositories, release metadata, Modrinth APIs, CurseForge project/file pages, and NeoForge documentation. Do not rely on stale memory, listicles, or unsupported assumptions.

For every considered mod, record:

- exact project and source URLs;
- exact tested Minecraft version, loader, and file/version;
- current release date and maturity;
- license and redistribution implications;
- direct and transitive dependencies;
- unique gameplay purpose;
- first reveal stage and later relevance;
- configuration and datapack/API control;
- information-hiding surface;
- loot, worldgen, trade, machine, fake-player, and multiplayer leak risks;
- performance/maintenance concerns;
- decision: installed, prototype-only, watchlist, rejected, or replaced by custom code;
- concise reason for the decision.

Create or update `docs/MOD_CANDIDATES.md` and add `docs/COOL_MOD_SCOUTING.md`.

### Cool-mod scouting mandate

Scout at least **30 credible 1.21.1 NeoForge candidates** across the complete planned game, with at least **15 that are comparatively small, lesser-known, focused, or unusual**. Do not install all of them. Curate them by purpose and identify the best possible “wow moment” each could enable.

Use these as research seeds, not automatic selections:

- Early/primitive: Charcoal Pit 4, TFC Better Stone Tools, Flint Required, Butchercraft, Butchercraft: Tannery, Fisherman’s Trap, Farmer’s Delight, Cold Sweat.
- Society/discovery: Thief, Unsuspicious Block, MoreJS, carefully selected vanilla-style structure tools.
- Mechanical: Create, Create: New Industry, a carefully audited rail expansion, and other narrow Create addons.
- Industrial/electrical: Modern Industrialization, Immersive Engineering, Create: New Age, Electrodynamics, focused chemistry or pollution systems.
- Information/control: Applied Energistics 2, CC:Tweaked or another programmable control system, only where it solves an authored complexity problem.
- Defense/trials: Create Big Cannons or another physical infrastructure-defense system, only in a later authored context.
- Atomic/future: NuclearCraft Neoteric or Neohaul, selected only after comparison with the chosen industrial backbone.
- Space: Ad Astra, Stellaris, or a smaller/custom alternative; defer selection unless testing is clearly conclusive.
- Difficulty: In Control! plus custom age-aware logic, rather than a generic mob-level mod.

Prefer a narrow mod that owns one memorable mechanic over a large mod that duplicates six systems. Reject any candidate whose content cannot be reliably staged or whose irrelevant systems cannot be disabled.

## Prototype dependency strategy

The prototype should use a **small but meaningful set** of runtime mods. Aim for roughly 8–15 gameplay/foundation dependencies, excluding libraries, rather than assembling the future full pack.

Strong prototype candidates to validate include:

- Packwiz.
- KubeJS and LootJS where their current 1.21.1 APIs are suitable.
- EMI, with pre-age Create/future content hidden rather than merely marked unavailable.
- One staging authority selected through a bounded architecture comparison: AStages, ProgressiveStages, or custom-only `sbb_core` state.
- Cold Sweat, configured for temperature only and ordinary-world restraint.
- Farmer’s Delight as a cooking/workstation substrate, with rewritten recipes.
- Butchercraft for deliberate animal processing.
- Fisherman’s Trap for an early repeatable food route.
- Thief as a possible witnessed-crime/reputation foundation.
- Charcoal Pit 4 as a strong lesser-known candidate for charcoal, kiln, and early metallurgy mechanics.
- One—not multiple—stone/knapping candidate if it can be controlled cleanly.
- Patchouli or a small custom journal prototype.
- Create installed as a deliberately hidden future-content test, even though the mechanical age is not playable yet.
- In Control! only if it is needed to prove the first age-aware vanilla-mob difficulty transition.

Do not keep a broken or uncontrollable dependency just because it appeared in this list. Replace it with a smaller custom implementation when that produces a cleaner prototype.

## Bounded staging-authority decision

Do not spend the entire run producing three abandoned experiments. Perform a focused comparison of AStages, ProgressiveStages, and a custom-only approach against the exact needs of this slice:

- shared/server-authoritative civilization stage;
- personal optional knowledge;
- item visibility, acquisition, use, recipe and EMI hiding;
- bed and furnace interaction gating;
- loot/trade hooks;
- multiplayer transfer;
- restart/reconnect;
- fake-player/automation extension path;
- APIs, source quality, and current maintenance.

Record the evidence in an ADR. Select one provisional authority and implement it in the working prototype. Exactly one system owns canonical stage state. `sbb_core` may adapt to it, but must not maintain an unsynchronized competing database.

If no third-party option can be validated reliably, implement the narrow prototype state in `sbb_core`, make its limitations explicit, and keep the replacement boundary clean.

## Required prototype gameplay — Vintage Story / early SevTech fidelity gate

The opening is the product proof. Do not treat primitive survival as a thin tutorial before Create. A fresh survival world must support the following real loop, with server-authoritative restrictions and no trivial vanilla shortcut.

### 1. Read the land before crafting normally

- Spawn with normal hunger and ordinary health. Do not begin starving and do not grant a starter chest full of answers.
- Expose at least two viable early-food routes in every supported ordinary spawn region through a documented spawn-safety strategy.
- Let the player gather **loose stones or flint, fallen sticks/branches, plant fibers, tinder, clay, and forage** directly from the world.
- Punching a standing tree must not be the optimal opening and must not yield normal usable logs/planks without the required tool and process.
- Do not expose a normal crafting table, wooden tool ladder, stone pickaxe ladder, furnace, smoker, blast furnace, bed, shield, bucket, or early iron shortcut.

### 2. Shape and assemble primitive tools

The player must create a cutting edge through an original knapping/shaping interaction or a tightly controlled modded equivalent. A plain shaped recipe alone is not sufficient unless the surrounding physical workflow makes it convincing.

The minimum primitive chain is:

```text
loose stone/flint
→ shaped flake or tool head
→ plant fiber
→ cordage
→ hafted knife/cutting tool
→ primitive axe or digging tool
```

Requirements:

- Stone heads and fibers have visible, understandable purposes.
- Hafting is a real progression step, not decorative recipe padding.
- Primitive tools are useful but limited and do not instantly recreate the vanilla tool ladder.
- Initial log/wood processing uses a stump, chopping block, splitting surface, or equivalent deliberate interaction.
- Full planks and the normal crafting table remain locked until settlement capability justifies them.
- Repetitive interaction counts must be tuned: enough to teach material value, not enough to become click spam.

### 3. Make food acquisition deliberate

Support at least two complete and useful routes in the candidate build:

- primitive line, spear, basket, or fish trap;
- foraging from vanilla-compatible plants or rare wild crops;
- eggs or similarly modest scavenging;
- hunting followed by carcass processing.

Animals must not simply explode into ready steaks and leather. Use a carcass, corpse interaction, staged loot, or another controlled method requiring a cutting tool. A player who kills an animal without the means to process it should gain little or nothing useful. Fish may remain the simpler early protein so the opening is demanding without becoming spawn-dependent.

Do not add a complicated nutrition, thirst, wetness, spoilage, or weather-exposure simulator. Food difficulty comes from acquisition, preparation, and infrastructure.

### 4. Establish fire as the first transformative technology

The first hearth must require understandable components such as tinder, fuel, a prepared fire location, and a primitive ignition method.

- The first cooked meal occurs over a campfire, spit, hot stone, or similarly primitive hearth.
- The vanilla furnace remains unavailable or unable to advance progression.
- Fire immediately pays off through cooking, light, and local temperature support.
- Rain may physically extinguish an uncovered fire if the chosen implementation supports it cleanly, but there is no wetness/exposure meter and the player never has to dry clothing.
- Do not turn ignition into a random failure grind. A prepared player should be able to create fire reliably.

### 5. Survive real nights before earning sleep

- The player must survive early nights without ordinary night skipping.
- A rough bedroll may set spawn but cannot skip time.
- A found, stolen, or crafted vanilla bed cannot bypass the gate.
- Proper sleep requires a genuine settlement milestone involving processed textile/hide, a frame, and permanent shelter or hearth capability.
- Normal multiplayer sleep-percentage rules begin only after proper beds are legitimately unlocked.

Difficulty should come from low equipment, light scarcity, limited healing, and tactical vanilla mobs—not modded-creature spam or inflated health.

### 6. Establish repeatable food, fuel, and shelter

Before metallurgy, the player should be able to create a small sustainable camp or settlement:

- repeatable fishing, farming, hunting, or another food loop;
- modest storage;
- a protected hearth;
- fuel gathering and preparation;
- a bedroll;
- a more permanent shelter;
- at least one minor optional expertise reward that reduces friction after the player demonstrates understanding.

The player should feel the transition from “surviving today” to “this place can support me.”

### 7. Form clay and fire a physical pit kiln

This is a release gate for the intended feel.

- Gather clay through an authored early-world route.
- Shape at least two useful **unfired** objects, such as a vessel, storage pot, crucible, mold, or cooking component.
- Place or load them into a physical pit-kiln structure.
- Add appropriate fuel and covering material.
- Ignite the kiln and let it complete over meaningful time while the player can pursue other work.
- Produce visibly fired objects with practical value.
- The process must be understandable from world cues and the field journal without consulting another mod’s wiki.

Do not reduce this to `clay + fuel = pot` in a normal furnace GUI.

### 8. Establish charcoal and the first controlled heat tier

Implement or cleanly scaffold a physical charcoal pit, mound, kiln, or equivalent system that converts prepared wood into a higher-temperature fuel. This process must be necessary for the next heat/metallurgy step, not merely decorative.

The candidate prototype should, if technically reasonable without destabilizing the slice, include a small **first-metallurgy proof**:

```text
surface clue or recoverable copper-bearing material
→ crushing/preparation
→ fired vessel or crucible
→ charcoal heat
→ molten/processed copper
→ simple cast object or first metal component
```

Do not unlock a normal ore-to-ingot furnace path. If complete primitive metallurgy would overexpand this first run, implement the world clues, crucible/mold data model, tests, and one developer-verifiable end-to-end process, then label broader Age 1 metallurgy as the immediate next milestone.

### 9. Make villages a consequential alternative, not a shortcut

A village encounter must include:

- outsider status;
- protected beds, containers, crops, livestock, job sites, and structural property;
- a legitimate hospitality path requiring a modest gift or service that normally takes real preparation;
- witnessed theft or vandalism with clear reputation, trade, and golem consequences;
- a feasible restitution path;
- no free bypass of food, sleep, textiles, iron, furnaces, or settlement progression;
- multiplayer-safe attribution when one player steals and transfers property to another.

Do not use invisible unbreakable walls as the primary answer. Preserve Minecraft freedom while making crime an actual strategic choice.

### 10. Deliver discovery-driven story and future concealment

- Include one sparse multi-age ruin, archaeology location, or damaged mechanism.
- The first visit grants a small journal clue and an obvious unanswered function.
- Later mechanical, electrical, and computational capabilities should be planned to reveal additional layers at the same site.
- Install Create in the candidate runtime only when it can remain genuinely concealed: no accessible items, recipes, EMI entries, Ponder exposure, manuals, loot, or interactions before its stage.
- Prove one controlled civilization-stage change to vanilla-focused mob difficulty through composition, equipment, behavior, or infrastructure threat—not merely health multiplication.

### Shortcut audit

Create automated/static tests where possible and a manual checklist for all of these early bypasses:

- punching logs;
- crafting planks or a crafting table;
- vanilla wooden/stone tools;
- furnace, smoker, or blast furnace;
- village beds, crops, hay, chests, workstations, livestock, and iron golems;
- shipwreck, ruined portal, buried treasure, trial chamber, dungeon, mineshaft, archaeology, fishing, and mob loot;
- multiplayer transfer;
- tags or substitute recipes;
- EMI/recipe-book/manual/Ponder information leaks;
- Create deployers, fake players, hoppers, pipes, or automation where installed.

### Feel and pacing standard

The slice should be slow enough that the player builds a relationship with the first camp, tools, food source, and kiln, but not padded with identical clicks or idle waiting. Use the rule:

> Perform a manual process enough times to understand it; then provide batching, reliability, or a better method before bulk production begins.

The first proper bed should normally require surviving several nights, but seed luck must not decide whether the player can make progress. The opening should feel rough, physical, and mysterious while remaining readable and fair.
## Minimum `sbb_core` responsibilities

Implement only what is necessary for a solid foundation, but make it real and testable:

- project mod initialization and version reporting;
- civilization-stage access through the chosen authority;
- personal knowledge/expertise data boundary, even if only one optional prototype unlock exists;
- commands for stage inspection, controlled developer advancement, audit, and repair;
- bed-use gate and bedroll behavior;
- primitive-material acquisition and no-tree-punching boundary where datapacks/mod configuration are insufficient;
- knapping/shaping, cordage/hafting, and primitive wood-processing hooks or clean adapters;
- pit-kiln and charcoal-heat state/validation where third-party mechanics cannot meet the exact design;
- carcass-processing and early-food adapter hooks where needed;
- furnace or early heat-process gate;
- future-content interaction checks that third-party scripts cannot safely handle;
- village/reputation adapter hooks required by the prototype;
- custom advancement criteria needed for first meal, first night, kiln, village contact, and ruin discovery;
- one age-aware mob profile transition or bridge;
- a machine-readable progression manifest loader or a minimal but extensible first implementation;
- clear logs and explicit errors rather than silent fallbacks;
- saved-state versioning and restart safety;
- GameTests or integration tests for the critical gates.

A useful command surface would resemble:

```text
/sbb status
/sbb stage inspect
/sbb stage grant <stage>
/sbb audit
/sbb repair
/sbb registry unclassified
```

Developer commands must be permission-gated and must not become normal survival bypasses.

## Machine-readable progression policy

Turn `progression-spec/schema.example.yaml` into a real first schema and sample manifest for the vertical slice. At minimum, resources or capabilities must distinguish:

- reveal stage;
- obtain stage;
- use stage;
- automation stage;
- loot policy;
- trade policy;
- multiplayer transfer policy;
- information/EMI policy;
- fallback behavior for unclassified content.

The long-term rule is fail-closed. For the prototype, do not accidentally block every library/internal object in the registry; define an explicit classification boundary and produce an actionable unclassified-content report.

## Advancements and journal

Use advancement-style progression, not a conventional checklist quest book.

Create a compact first tree with authored language such as:

- Read the Land
- A Cutting Edge
- Food from the Water
- The First Cooked Meal
- The Hungry Night
- A Place to Return To
- Stranger at the Gate
- Fire in the Earth
- A Home, Not a Hole
- Echoes Beneath the Soil

Requirements:

- Hide future branches until relevant.
- Shared civilization milestones must synchronize correctly in multiplayer.
- Personal optional expertise must remain separate and nonmandatory.
- Add at least one optional expertise reward that improves a minor quality-of-life mechanic without advancing the age—for example clearer fish-trap state, faster batch servicing, or a better kiln indicator.
- The journal starts sparse and gains entries through discovery.
- Do not tell players to read individual mod wikis to progress.

## Villages and multiplayer correctness

The prototype must be designed for dedicated multiplayer, not merely tested in single-player.

Define explicitly:

- world/civilization-shared state;
- personal stage or knowledge state;
- personal versus group village reputation;
- witness attribution;
- what happens when one player steals and hands the item to another;
- join-in-progress behavior;
- sleep percentage after proper beds unlock;
- how discoveries enter a shared archive;
- administrator recovery commands.

Do not permanently ruin a world because one player accidentally breaks a crop. Consequences must scale, be legible, and support restitution. Serious repeated violence can remain severe.

## Mob difficulty direction

Implement only a small proof in this slice, but document the full philosophy:

- Mostly vanilla mobs throughout the Overworld.
- Age progression changes composition, equipment, tactical roles, local events, and threats to current infrastructure.
- Modest stat adjustments are allowed, but health-sponge scaling is not the primary lever.
- The challenge advances with civilization stage, not simply total world age.
- Join-in-progress players need protection from immediate unfair late-era encounters.
- Rare custom mobs or bosses are allowed only in authored lore-critical places or later off-world environments.

Add a test/dev toggle that proves the system can transition from the early profile to a later profile without restarting the world.

## “Crazy but purposeful” future design

Add a document named `docs/WOW_MOMENTS.md` that maps memorable future experiences to causal needs and candidate mechanics. Include at least these categories:

- a Create-powered settlement growing from waterwheels into rail-connected industry;
- village contracts that culminate in electrifying or defending a settlement;
- a factory whose power, heat, pollution, or safety failures create real emergencies;
- mechanical or rail logistics that remain relevant after digital systems arrive;
- large defensive infrastructure such as physically loaded artillery used in authored trials;
- ancient ruins that accept mechanical power, then electricity, then computation in successive ages;
- programmable control used because the factory has become too complicated to manage manually;
- atomic systems that require real thermal, material, and waste-management design;
- orbital construction and off-world supply chains with permanent economic purposes;
- the Continuance Engine and a postgame of measurable world wonders, engineering records, exploration collections, settlement networks, and combat trials.

Every wow moment must state: prior problem, earned capability, immediate reward, long-term reuse, possible mod/custom implementation, and leak risk.

## Repository and build structure

Keep or evolve the repository toward this shape:

```text
AGENTS.md
README.md
NEXT_ACTIONS.md
PROJECT_STATE.yml
core/sbb_core/                 # Java 21 NeoForge project
pack/                          # Packwiz project and configs/scripts
progression-spec/              # Schema and vertical-slice manifests
site/                          # GitHub Pages source
docs/
  decisions/
  MOD_CANDIDATES.md
  COOL_MOD_SCOUTING.md
  WOW_MOMENTS.md
  PROTOTYPE_GUIDE.md
  TEST_MATRIX.md
  IMPLEMENTATION_STATUS.md
.github/workflows/
  ci.yml
  pages.yml
  release.yml                 # only if secure and useful
```

Use Gradle Wrapper and pin important versions. Do not require globally installed Gradle. Use Packwiz metadata rather than committing third-party mod JARs unless a license and distribution audit explicitly permits it.

## Reproducible artifacts

Produce practical artifacts appropriate to the dependency ecosystem:

- a Packwiz pack;
- a client-import artifact such as `.mrpack` when licensing/provider metadata permits;
- a server pack or deterministic server-installer script;
- the built `sbb_core` JAR;
- changelog and installation instructions;
- checksum file.

Do not claim an artifact is installable unless you actually generated and inspected it. If a platform export cannot include a dependency due distribution restrictions, create the cleanest compliant alternative and document the exact installer behavior.

## Validation and owner-run testing requirements

Do not use “the files exist” as the definition of working, but respect the computer-use boundary.

### Safe checks Codex may run now

Codex may run bounded, noninteractive checks that do not launch Minecraft or a persistent server:

1. Java/Gradle source compilation and resource processing.
2. Unit tests that do not start a game client or persistent game server.
3. Compilation of GameTest sources and validation that test registration/resources are present.
4. Packwiz metadata validation, refresh/check operations, and deterministic export preparation.
5. Schema, JSON, YAML, datapack, recipe, tag, advancement, and manifest validation.
6. Static progression-policy and unclassified-content reports.
7. Markdown-link checks.
8. Local static GitHub Pages build.
9. Git status, secret scanning, and accidental absolute-path checks.
10. If GitHub is already authenticated noninteractively, CI/Pages configuration and terminal-only publication checks.

Use conservative build settings and terminate all child processes.

### Checks Codex must prepare but not run

Generate working tests/scripts for the owner to run after this session:

- full `gradlew build` and export;
- NeoForge GameTests or equivalent server-based integration tests;
- a temporary dedicated-server start/stop/restart smoke test;
- client launch and fresh-world visual/playability test;
- multiplayer test with two players or two accounts where available;
- manual validation of EMI, Ponder, journal, tooltips, animations, sounds, GUI layout, and primitive-process clarity.

At minimum the generated automated/integration suite must cover:

- loose-material and no-tree-punching rules;
- primitive cutting-tool construction;
- carcass/food gate;
- campfire first-meal path;
- bedroll spawn setting;
- proper-bed night-skip gate;
- furnace/heat gate;
- pit-kiln state and completion;
- charcoal/heat-tier rule;
- stage save/reload;
- future-item access denial and information-hiding checks where automatable;
- one stage transition;
- one village protection/reputation hook;
- one multiplayer transfer policy;
- one age-aware vanilla-mob profile transition.

### Required handoff documents

`docs/MANUAL_TEST_HANDOFF.md` must include:

- exact prerequisites;
- exact build command and expected artifacts;
- exact launcher-import/preparation steps without Codex launching anything;
- a fresh-world test route matching every required prototype gameplay step;
- approximate expected pacing ranges, clearly labeled as tuning targets;
- expected advancement/journal entries;
- village cooperation, theft, restitution, and multiplayer checks;
- commands for collecting `latest.log`, crash reports, GameTest output, and build reports;
- how to reset a test world cleanly;
- pass/fail criteria;
- known limitations and untested claims.

`tools/BUILD_AND_EXPORT.ps1` must be safe to inspect before running, must not install global software, and must stop on errors. `tools/PREPARE_MANUAL_INSTANCE.ps1` may prepare an instance directory or export artifact but must never launch a launcher or client.

Do not claim the candidate is gameplay-verified until the owner returns the manual results. Label the state accurately as **compiled/validated candidate awaiting owner acceptance** when that is the truth.
## GitHub repository and Pages publication

Use only noninteractive terminal access and never open a browser or authentication UI.

1. Run `gh auth status` without triggering authentication.
2. If already authenticated, detect the account with `gh api user --jq .login` and continue with terminal-only GitHub operations.
3. If not authenticated, do **not** run `gh auth login`, do not open a device page, and do not pause the entire implementation. Complete local work and generate `tools/PUBLISH_TO_GITHUB.ps1` plus exact owner instructions.
4. Inspect existing remotes and repositories before creating anything.
5. Default repository name: `sevtech-but-better`.
6. The user wants a public GitHub project and Pages site. If authenticated, create the repository as **public** unless an existing related repository dictates otherwise.
7. If a repository with that name already exists and belongs to the authenticated user:
   - use it only if it is empty or clearly this project;
   - do not overwrite unrelated work;
   - if it conflicts, use `sevtech-but-better-prototype` and document why.
8. Preserve the working-title/non-affiliation disclaimer.
9. Do not invent a project license. Maintain the dependency-license register.
10. Make logical commits and push `main` when safe.
11. Do **not** publish a final `v0.0.1-prealpha` gameplay release before owner acceptance. You may prepare an unpublished draft release or local release bundle and document the exact publish command.
12. GitHub Pages may be deployed before gameplay acceptance, but it must label the build honestly as a development prototype awaiting manual test.
### GitHub Pages site

Create a finished, responsive site under `site/` and deploy it with GitHub Actions.

Visual direction:

- It should feel like one civilization moving from a rough field journal through mechanical drafting, electrical schematics, and stellar engineering.
- Avoid a generic documentation template or obvious AI-generated purple SaaS page.
- Use self-created CSS shapes, textures, diagrams, or SVGs; do not copy Mojang, SevTech, or third-party mod assets without permission.
- Strong desktop and mobile layout, accessible contrast, reduced-motion support, semantic HTML, and fast loading.

Required page content:

- project thesis and non-affiliation notice;
- current playable prototype status;
- causal progression chain;
- interactive or visually clear age timeline;
- “why this mod exists” philosophy;
- selected prototype mods and lesser-known-mod spotlight;
- first vertical-slice features;
- mob and village philosophy;
- Continuance Engine and forever-world concept;
- roadmap and live implementation status;
- links to repository, issues, documentation, release, client/server installation, and checksums.

Use a current GitHub Pages Actions workflow with least-privilege permissions. Configure Pages to deploy from Actions, push, wait for deployment, and verify the resulting URL.

## GitHub project hygiene

Add or validate:

- `.gitignore` for Java/Gradle/Minecraft/run artifacts and secrets;
- issue templates for bugs, progression leaks, mod proposals, and design proposals;
- pull-request template requiring purpose, stage, leak surfaces, tests, and persistent relevance;
- labels if practical: `progression-leak`, `mod-candidate`, `multiplayer`, `worldgen`, `village`, `mob-difficulty`, `prototype`, `blocked`;
- dependency/license register;
- contribution notes appropriate for a very early public project;
- changelog;
- architecture decision records;
- no secrets or local absolute paths in commits.

## Scope control

Do not attempt to implement Age 1–5 gameplay now. Instead:

- make the opening slice real;
- make future systems visible in architecture and curated research;
- install Create only if it can remain concealed and not destabilize the slice;
- add future mods to the audit/watchlist rather than the runtime pack unless they are necessary to test a critical boundary;
- prefer replacing one unreliable dependency over spending the entire run repairing an incompatible stack;
- do not reduce the project to only documentation when a practical implementation is possible.

## Failure and blocker policy

Bias toward action and reasonable assumptions. Do not ask broad planning questions.

Do not stop the whole task for missing GitHub authentication. Complete all local work and leave a publication script.

Only stop an affected workstream for:

- an irreversible conflict with an unrelated existing repository;
- a license/distribution barrier that requires the owner’s explicit permission;
- a toolchain defect that remains after a concrete fallback was attempted;
- a missing prerequisite that cannot be supplied project-locally without violating the computer-use boundary.

Even when blocked, complete all unaffected local work, record exact evidence and commands, and leave the repository in a coherent state. Never claim a feature, test, page, release, or server works unless verified.

## Definition of done for this run

The Codex portion is complete only when all applicable items are true:

- The repository contains a concise root `AGENTS.md` preserving the project constitution and the no-GUI/no-PC-control boundary.
- `sbb_core` compiles on Java 21 with pinned NeoForge/Minecraft dependencies, or any precise external compile blocker is documented with evidence.
- The Packwiz project resolves and validates without committing unauthorized third-party JARs.
- The opening materially implements the Vintage Story / early SevTech design: loose materials, shaped/hafted primitive tools, deliberate food, fire, non-skippable early nights, physical pottery/pit firing, charcoal/heat progression, and strict vanilla-shortcut controls.
- A deterministic build/export path exists for client and server candidates.
- Proper beds, furnaces, villages, and future Create content cannot trivially bypass the intended opening according to implemented policy and available static/unit validation.
- At least one optional expertise reward is implemented.
- At least one stage-aware vanilla-mob difficulty transition is implemented or fully test-ready.
- Critical unit/static checks that do not launch Minecraft pass.
- GameTests/integration tests compile and have an owner-run command, even though Codex does not execute the game/server session.
- `tools/BUILD_AND_EXPORT.ps1`, `tools/RUN_AUTOMATED_TESTS.ps1`, and `tools/PREPARE_MANUAL_INSTANCE.ps1` exist and are safe to inspect.
- `docs/MANUAL_TEST_HANDOFF.md` and `docs/MANUAL_TEST_RESULTS_TEMPLATE.md` exist and cover fresh-world and multiplayer acceptance.
- The mod audit contains fresh, sourced research and at least 30 candidates, including at least 15 focused/lesser-known candidates.
- `COOL_MOD_SCOUTING.md` and `WOW_MOMENTS.md` exist and preserve the project’s ambition without installing everything.
- If GitHub CLI was already authenticated, the public repository and Pages site are pushed/deployed through terminal-only commands; otherwise, a safe publication script and exact instructions exist.
- The Pages site accurately says the prototype is awaiting owner gameplay acceptance until those results are received.
- No public final gameplay release is claimed or tagged prematurely.
- Documentation matches implementation.
- No GUI program was launched, no desktop control was used, no unrelated process was touched, and no system-wide changes were made.
- Final working tree is clean, apart from deliberately documented generated artifacts.

The final state of this run is a **build-ready, safely handed-off prototype candidate**, not a falsely claimed fully playtested release.
## Final response

At completion, give a concise but specific engineering handoff containing:

- local repository path;
- GitHub repository and Pages URLs if terminal-only publication succeeded;
- otherwise the exact publication script/command the owner should run;
- exact features implemented;
- installed runtime mods and why each was admitted;
- notable smaller/lesser-known candidates found for later;
- selected staging authority and evidence;
- safe compile/static-validation results;
- exact files/artifacts produced;
- the one command the owner should run first;
- the manual client-test route and pass criteria;
- honest untested areas and residual gaps;
- exact next milestone after the owner reports results.

Do not launch anything after writing the handoff. Do not end with a plan-only response. Begin by reading the repository and environment, then implement within the stated computer-use boundary.
