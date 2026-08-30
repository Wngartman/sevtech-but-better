# Focused and Unusual Mod Scouting

**Snapshot:** 2026-08-29

This file protects the project's ambition without turning the pack into a content catalog. It spotlights exact 1.21.1 NeoForge candidates whose value can be described as one memorable mechanic. The complete 44-candidate evidence and risk register is in [MOD_CANDIDATES.md](MOD_CANDIDATES.md); exact license/dependency data is in [DEPENDENCY_LICENSES.md](DEPENDENCY_LICENSES.md).

None of these rows is admitted merely for being interesting. Every candidate still needs isolation, complete hiding/leak tests, dedicated-server evidence, performance measurements, and a long-term reuse plan.

> [!NOTE]
> Primitive-provider dispositions in this research snapshot are superseded by the binding [v0.0.4 mod-first audit](MOD_FIRST_AUDIT_v0.0.4.md). The broader research catalog remains useful for future ages.

## Highest-value focused spikes

| Candidate | The one thing it could own | Best authored moment | Hard admission gate | Current decision |
|---|---|---|---|---|
| [Butchercraft `2.6.5`](https://modrinth.com/mod/butchercraft/version/zv719GLo) | Physical carcass processing instead of instant steak/leather drops. | A poorly prepared hunt yields little; later knowledge and tools turn the same animal into food, hide, bone and preserved supplies. | Prove all vanilla/modded animal drops, village ownership, knife use, dispensers/fake players, decay and multiplayer handoff. Profile carcass entities. | Provider-referenced; isolated native server route and integrated stack load passed, complete owner runtime gate open. |
| [Butchercraft: Tannery provider `1.0.3`](https://modrinth.com/mod/butchercraft-tannery/version/gvBK4DPJ) | A focused hide-to-leather process with later material reuse. | The first hide that seemed like survival waste eventually becomes belts, seals and protective equipment. | Test exact data control, automation, timing, and provider `1.0.3` versus embedded `1.0.2`; review NC/SA redistribution. | Provider-referenced with Butchercraft; isolated data route and integrated stack load passed, complete owner runtime gate open. |
| [Thief `1.2.4`](https://modrinth.com/mod/thief/version/Zhr0tVOO) | Witnessed village crime grounded in vanilla reputation. | One player steals a village heirloom, hands it to a teammate, and the group chooses return, compensation or outlaw economy. | Prove stolen-origin persistence, indirect/hopper theft, modded containers, witness attribution, laundering, restitution and admin recovery. | Strong social foundation candidate; custom proof remains authority. |
| [Unsuspicious Block `1.5.2`](https://modrinth.com/mod/unsuspicious-block/version/6COX56h1) | Archaeology plus recorded probabilities, locations and excavation history. | A suspicious ruin becomes a field record, then reveals new evidence when revisited with mechanical power and computation. | Audit generated loot/structures, duplicate/unique clues, archive ownership, data size and datapack/API control. | High-interest discovery spike. |
| [AstikorCarts Redux `1.2.4`](https://modrinth.com/mod/astikorcarts-redux/version/JtPCk233) | Horse-powered carts and plows as pre-rail logistics. | Wagon roads remain the last-mile supply link between farms, villages and a later rail depot. | Prove claimed cargo, hoppers, riding/desync, entity/chunk cost, recipes and rail-era continued value. | Focused settlement/logistics watchlist. |
| [Scannable `1.8.0`](https://modrinth.com/mod/scannable/version/7MQ9BaZJ) | A configurable, tangible diagnostic scanner. | After learning electrical signals, the player traces a failed buried cable instead of using an omniscient early overlay. | Per-stage module/range/target control; deny ore/structure spoilers; profile block searches and network payloads. | Focused information-age watchlist. |
| [Exposure `1.9.18`](https://modrinth.com/mod/exposure/version/KZR7AUbh) | Deliberate photography as persistent evidence. | A photograph certifies a restored ruin, functional wonder or rare natural discovery in the shared archive. | Privacy and generated-media size limits, server transfer, copying/forgery policy, recipes and durable image migration. | Unusual archive/postgame watchlist. |

## Mechanical, defense, and grid specialists

| Candidate | The one thing it could own | Best authored moment | Hard admission gate | Current decision |
|---|---|---|---|---|
| [Create Big Cannons `5.11.7`](https://modrinth.com/mod/create-big-cannons/version/bOiDu0LS) | Crew-served physical artillery for authored defenses. | A warned settlement trial forces players to manufacture ammunition, load a cannon physically and protect its supply line. | Contain block damage/griefing; stage every munition/material/Ponder entry; test contraption loading, friendly fire, projectile and chunk cost. | Late narrow watchlist; never ambient progression. |
| [Create: New Age `1.2.0`](https://modrinth.com/mod/create-new-age/version/IwtuwMZy) | A kinetic-to-electric discovery bridge. | The first dynamo lights a remote building, then immediately exposes transmission and control limits that justify Age 3. | Prevent conversion loops; remove duplicated machines; stage all Ponder/EMI content; compare directly with a tiny custom motor/generator. | Compare, do not stack automatically. |
| [Create Crafts & Additions `1.7.0`](https://modrinth.com/mod/createaddition/version/zlC557Yg) | Reusing mechanical infrastructure under an electric grid. | During drought, a regional grid drives the old watermill's shaft instead of making the workshop obsolete. | Prove conversion efficiency/loop safety, wire overlap, beta stability and exact feature disablement. | Compare with New Age/custom; select at most one bridge. |
| [Create: Connected `1.3.2`](https://modrinth.com/mod/create-connected/version/klOWKza5) | One missing Create connection or safety component. | A single carefully chosen clutch/transfer component makes a machine interlock readable to players. | Use an explicit feature allowlist. Reject any convenience block that removes spatial design or duplicates another system. Review AGPL obligations. | Reject as a bundle; reconsider one proven gap. |
| [Electrodynamics `1.0.14`](https://modrinth.com/mod/electrodynamics/version/81LJg5IE) | Physical electrical generation/distribution with visible failure modes. | Players diagnose an overloaded line, isolate a section and restore a village rather than replacing one magic power block. | Test the complete Voltaic stack, custom license, grids, conversions, worldgen, machines and performance against MI/IE. | Future Age 3 comparison. |
| [Nuclear Science `0.8.12`](https://modrinth.com/mod/nuclear-science/version/8oiAzveW) | Focused nuclear physics atop an electrical grid. | A reactor is commissioned only after heat removal, material compatibility and waste storage all pass. | Evaluate only with Electrodynamics/Voltaic; no duplicate atomic stack; prove radiation, waste, chunk unload and meltdown recovery. | Future atomic comparison. |

## Knowledge and control specialists

| Candidate | The one thing it could own | Best authored moment | Hard admission gate | Current decision |
|---|---|---|---|---|
| [ProgressiveStages `3.0.3`](https://modrinth.com/mod/progressivestages/version/KxB8xxEe) | A declarative access-token/enforcement/viewer projection under `sbb_core`. | One civilization transition projects shared tokens, reveals the next FTB quest branch and hides future EMI recipes. | Owner tests must prove the complete token route, later-stage EMI, dedicated restart and multiplayer teams; unattended automation, pipes and AE2 remain uncovered. It cannot become a second civilization authority. | Installed narrowly; r5 proved the opening natural-stone projection/reveal/rejoin seam, while full acceptance remains open. |
| [MoreJS `0.16.0`](https://modrinth.com/mod/morejs/version/kyNrtsUY) | One missing KubeJS hook for trades or structures. | Repairing a village bridge changes legitimate offers through a small, manifest-generated adapter. | Admit only for an identified missing event; prove event order, server authority, reload and modded implementation coverage. | Focused glue watchlist. |
| [Advanced Peripherals `0.8.0a`](https://modrinth.com/mod/advancedperipherals/version/Awt8eCuo) | One safe sensor/peripheral beyond base CC:Tweaked. | A program isolates a failing reactor loop using earned measurements, not omniscient world introspection. | Alpha-on-alpha stack; audit each peripheral for remote inventory/entity/dimension leakage and fake-player actions. | Reject the bundle; evaluate one peripheral only. |
| [Integrated Dynamics `1.35.0-1981`](https://modrinth.com/mod/integrated-dynamics/version/5YwKima6) | Visual in-world logic for players who do not want general-purpose code. | A visible logic network proves a factory interlock and can be inspected by teammates. | Compare directly with CC:Tweaked; audit inventory introspection, network evaluation cost, manuals/menus and stage hiding. | Information-age alternative, not an addon to CC by default. |

## Atomic and space alternatives

| Candidate | The one thing it could own | Best authored moment | Hard admission gate | Current decision |
|---|---|---|---|---|
| [NuclearCraft Neoteric `1.3.0-beta8`](https://modrinth.com/mod/nuclearcraft-neoteric/version/dtYZ2m95) | Geometry/coolant/material-driven reactor engineering. | The reactor's layout, coolant and waste route matter more than crafting a controller. | Very fresh beta; prove multiblock ticking, recipe/data control, radiation persistence, waste economy and migration. | Compare for Age 4; select one atomic substrate. |
| [NuclearCraft Neohaul `0.10.10`](https://modrinth.com/mod/nuclearcraft-neohaul/version/TBpRjpDn) | A modern port of NuclearCraft Overhaul's design depth. | A simulator-informed reactor produces a byproduct later reused in off-world manufacturing. | Required ZeroCore/TerraBlender and many optional integrations enlarge worldgen/save surface; compare directly with Neoteric. | Compare for Age 4; never install both. |
| [Stellaris `1.4.25`](https://modrinth.com/mod/stellaris/version/5BraaKfR) | An alternate spaceflight/dimension substrate. | Every destination exports a process or condition the civilization uses permanently, not one colored ore. | Full planet/worldgen/mob/vehicle/resource/multiplayer audit; NC/SA and embedded-library distribution review. | Deferred head-to-head with Ad Astra/custom. |

## Tactical and world-shape studies

| Candidate | The one thing it could own | Best authored moment | Hard admission gate | Current decision |
|---|---|---|---|---|
| [In Control! `10.2.7`](https://modrinth.com/mod/in-control/version/gsy3YqYj) | Data-authored vanilla-mob composition/equipment profiles. | Industrial-era attackers pressure substations and transport while remaining recognizably vanilla. | Custom civilization/event context, deterministic rule conflict handling, loot/mob-farm audit, reload transitions and stress profiling. | Leading later encounter-rules candidate. |
| [Project - New Wind `1.1.3`](https://modrinth.com/mod/project-new-wind/version/BCOkjqQz) | Tactical survival and vanilla-mob behavior ideas. | Enemies coordinate around terrain and objectives without health-sponge scaling. | No source URL in official metadata; exact config, hooks, performance and multiplayer behavior are unknown. Broad survival changes conflict with the constitution. | Study ideas only; reject dependency by default. |
| [Moderner Beta `5.0.0-alpha.3`](https://modrinth.com/mod/moderner-beta/version/rHx449jF) | Historical research for a legacy-terrain alternative, now outside scope. | If policy ever changed, a Beta-like continent would still need every authored ruin, village system, and future resource path proven. | Full seed matrix for structures/resources/spawn guarantees, async generation, migration, and dedicated server. | Rejected from the supported roadmap by ADR-0007; retained here only as scouting evidence. |
| [Small Ships `2.0.0-b2.1`](https://modrinth.com/mod/small-ships/version/6poGZvvr) | Coastal passenger/cargo transport before rail. | A legal maritime trade route keeps an island village economically relevant. | Old beta and no source URL in metadata; prove cargo ownership/transfer, entities/chunks, combat and desync. | Low-confidence watchlist. |

## Unresolved owner-provided leads

These do not count toward the verified-candidate total. They remain visible so a later pass can resolve them without inventing facts.

- **Charcoal Pit 4:** the [source repository](https://github.com/EnderiumSmith/CharcoalPit4) declares 1.21.1 NeoForge and `All Rights Reserved`, but no GitHub release was present and version/template metadata was inconsistent. Locate the exact official distribution file before testing its kiln/charcoal/early-metallurgy value.
- **TFC Better Stone Tools:** exact official project/source/file unresolved.
- **Fisherman's Trap:** the CurseForge lead exists, but exact source, license, dependencies and file were not independently resolved in this pass.
- **Create: New Industry:** exact target project/file unresolved without ambiguity; do not substitute a similarly named addon.

## Scout rule

A “cool” mod earns a spike only when its one-sentence purpose remains true after deleting every unrelated feature. If the memorable moment depends on enabling the whole mod, exposing future information, or duplicating the selected backbone, the better implementation is a smaller custom mechanic or no dependency.
