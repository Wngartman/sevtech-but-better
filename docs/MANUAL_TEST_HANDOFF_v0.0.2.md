# 0.0.2-prealpha Manual Test Handoff

**Candidate state:** built and statically validated at source/artifact commit `bcc827d`; owner gameplay acceptance pending

**Do not claim:** client launch, gameplay, multiplayer, persistence, performance, or visual acceptance before this handoff returns

Use a disposable launcher profile and fresh worlds. Do not copy this candidate over a valued world or production server.

## 1. First build

From the repository root with Java 21, Python 3.11+, and PowerShell 7.4+:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
```

The recorded `0.0.2-prealpha` outputs are:

- `dist/SevTech-But-Better-0.0.2-prealpha.mrpack` — SHA-256 `b5aec7cf6774ed2be0de61a4df654574a093ebdb6be3ba6104832c23895839e1`
- `dist/SevTech-But-Better-0.0.2-prealpha-server.zip` — SHA-256 `50703e63fe4094e3a61ce005106dacfca75fdd3514e7db6099c1cd8d7434c406`
- `dist/sbb_core-0.0.2-prealpha.jar` — SHA-256 `17ac63d719b60a9a7947e5fbcd9e3da861b55278b0c1cbe7434211e5706b5115`
- `dist/SHA256SUMS.txt` — SHA-256 `756fc54f153780f1142c96bbc38c569a12703006824f301382683fba54e24ef3`

The deterministic double-build and canonical artifact inspection passed. The canonical `.mrpack`, server ZIP, and core JAR contain zero third-party JARs; third-party files remain provider references. Packwiz's temporary diagnostic Modrinth export could not natively reference the three CurseForge-identified FTB Maven files, so it embedded and exact-hash-verified those three files in scratch only. That scratch diagnostic is not a canonical artifact. The build command did not launch Minecraft, run a server/GameTest, or accept the EULA. If a reproduction differs in name or hash, stop and reconcile the source and pipeline; do not rename an old artifact and call it `0.0.2`.

Then prepare the disposable instance through the repository’s current preparation script:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\PREPARE_MANUAL_INSTANCE.ps1
```

Record the exact command output and generated path. Do not manually add, remove, or update Butchercraft, Tannery, XMod Compat, Better Advancements, Create, or any held mod; test only the exact final lock.

## 2. Preflight evidence

Before creating a world:

1. Verify every file against `dist/SHA256SUMS.txt`.
2. Record `git rev-parse HEAD`, `java -version`, launcher/version, memory allocation, OS/CPU/GPU, and test mode.
3. Capture the launcher’s installed-mod list. It must match the final 15 locked third-party entries plus `sbb_core` and loader/runtime components.
4. Confirm FTB Quests is the progression UI; Better Advancements and XMod Compat are absent.
5. Confirm Butchercraft `2.6.5` and Tannery’s provider `1.0.3` file are present. Record that Tannery reports embedded mod version `1.0.2`; a different observation is an identity failure to investigate, not a documentation value to silently normalize.
6. Launch once and keep `logs/latest.log`. Missing dependencies, datapack errors, KubeJS/LootJS errors, FTB Quests errors, or ProgressiveStages parse errors are blockers.

## 3. Twenty-minute route

Create a fresh default-world preset with a recorded seed. Use survival difficulty selected for the test, no starter chest, and no commands except diagnostics after the timed segment.

| Time | Attempt | Record |
|---:|---|---|
| 0–3 | Open the delivered physical FTB quest book; inspect FTB Quests, then find loose stone/flint, fallen wood, and fiber. | Book presence, spawn class, distance, node visibility, unclear first action. |
| 3–7 | Shape a sharp flake on the physical knapping candidate. | Hits/actions, state changes, loss/duplication, model clarity. |
| 7–12 | Make cordage and a hafted knife; begin the hatchet path. | Recipe visibility, alternate bypasses, durability. |
| 10–17 | Complete fishing, forage, or first-party hunting; build the authored hearth. | Route, geography, hunger/health, any ready-food shortcut. |
| 15–20 | Cook and eat the authored meal; prepare for the first complete night. | Exact item IDs, milestone/toast/quest/token order, elapsed time. |

At 20 minutes capture FTB Quests, EMI searches for one current and one future item, inventory, hunger/health, location, and the node reached. Continuing beyond 20 minutes is expected; this slice measures discoverability and pacing.

In a disposable copy after the timed capture, destroy or otherwise lose only the physical quest book. Open FTB Quests and press its configured **Emergency Items** button. Verify that one `ftbquests:book` is returned, the button observes its 300-tick cooldown, and repeated use does not duplicate books. This is the command-free recovery route; there is no promised crafting recipe.

## 4. Fifty-seed spawn audit

The read-only operator command `/sbb audit spawn` is compiled and can run from an in-game operator or as `sbb audit spawn` in a headless dedicated-server console. It audits the recorded world spawn within radius 24, emits exactly one machine-readable line beginning `SPAWN_AUDIT seed=... spawn=... radius=24 ... finite_food=yes/no pass=yes/no`, and does not load extra chunks. The 50-world matrix below **was not run by Codex**.

Use fresh default Modern Vanilla worlds. Run the command before altering the spawn area, copy the complete line, then close the disposable world. Fill five accepted seeds in each category; if an attempted seed belongs in a category whose five slots are already full, retain it as supplemental evidence and keep sampling until all 50 named slots are filled.

| Spawn category | Required slots | Classification note |
|---|---|---|
| Plains / meadow | `PL-1` … `PL-5` | Open grassland or meadow-dominant spawn. |
| Forest / taiga | `FO-1` … `FO-5` | Temperate forest, birch/dark forest, old growth, or taiga-dominant spawn. |
| Snowy | `SN-1` … `SN-5` | Snow-covered or frozen spawn context. |
| Desert | `DE-1` … `DE-5` | Desert-dominant spawn; do not merge badlands. |
| Badlands | `BA-1` … `BA-5` | Any badlands variant at spawn. |
| Swamp / mangrove | `SW-1` … `SW-5` | Swamp or mangrove-dominant spawn. |
| Shore | `SH-1` … `SH-5` | Mainland beach, stony shore, or river/ocean edge. |
| Island / ocean | `IS-1` … `IS-5` | Isolated island or ocean-constrained opening. |
| Mountain / high altitude | `MO-1` … `MO-5` | Mountain, peak, windswept, or materially elevated spawn. |
| Mixed / other | `MX-1` … `MX-5` | Mixed boundary or ordinary category not represented above; describe it. |

For every slot, require `finite_food=yes` and `pass=yes`; either `no` is a blocker and needs its world save. The fallback tuft’s source contract guarantees 2 fiber plus 2 wild roots whose use remains knife-gated. When a fallback tuft is present, verify those exact contents and that it does not grant ready food or bypass knife knowledge. This command is a bounded spawn-resource audit, not proof of discoverability, route timing, rendering, pickup behavior, or long-term seed balance.

Record all 50 raw lines and the category summary in [Manual Test Results](MANUAL_TEST_RESULTS_v0.0.2.md#fifty-seed-spawn-audit).

## 5. Full route

Continue the same world unless a blocker requires a clean reproduction.

### Survival and home

1. Survive one complete Overworld night without sleeping, logout, or dimension escape. Late login/reconnect must not award it.
2. Try every vanilla bed color, especially a village bed; proper sleep must fail.
3. Construct/use the bedroll. It must set respawn without advancing time. Verify with a controlled death.
4. Complete the hatchet, size-scaled felling, first-tree, working-stump, and billet/bark/firewood chain. Record notch persistence, canopy handling, drops, durability, and chunk reload.
5. Build woven storage, shelter, and hearth under cover. Confirm the validation is forgiving about architecture but not satisfied by an exposed campfire.

At commit `bcc827d`, the full Java 21 build passed with 81 JUnit tests across 21 suites and no failures, errors, or skips. Repository, generated-content, policy, pack-content, online-provider, deterministic double-build, and artifact-inspection checks also passed. Twelve GameTests compile-register but were not executed. Treat every physical path in this route as a compiled/static candidate until the tested artifact proves its live interaction, persistence, models, causality, and multiplayer behavior.

### Pottery and settlement

6. Make stone tools and use grind/crush work.
7. Gather clay at water, form an unfired vessel, build/load/fire a pit kiln, and recover a fired vessel.
8. During firing, remove heat/enclosure, unload the chunk, restart, and break a loaded kiln on separate disposable attempts. Progress must pause predictably and inputs must return without duplication.
9. Have a second player observe the kiln: precise Kiln Sense must remain personal to the responsible actor.
10. Cook a batch meal, preserve food, and establish one sustainable route.
11. Attempt the proper bed before and after its exact requirements. A found or stolen bed cannot supply authored proof.

### Charcoal and Copper Dawn

12. Build a charcoal pit/mound and complete one sealed burn/cooldown.
13. Build the high-heat kiln without using vanilla furnace/smoker/blast-furnace shortcuts.
14. Find copper through the intended surface/prospecting path, prepare it with prior stone tools, and fire a crucible plus mold.
15. Cast the first copper proof, then complete Copper Dawn only after settlement stability and proper-bed proof.
16. Verify the world has only the first Age 1 access token. Controlled Heat, iron, furnaces, shields, buckets, later ores, and future quests remain hidden/denied.

### Story branches

17. Test village contact, gift, witnessed taking, and restitution as bounded story candidates. Record trade/golem behavior rather than assuming it.
18. In a separate disposable diagnostic pass, locate or generate enough terrain to exercise the sparse `sbb_core:sealed_hearth_marker` candidate (configured at one attempt per 192 chunks). Confirm only a small ruined-hearth block pile appears, persists across reload, drops no loot when broken, and records its exact coordinates into the using player’s observation plus the shared archive on interaction. Also test selected vanilla ruin/archaeology clues and late join. Do not interpret this as a full ruin complex or as proven world generation until observed.

## 6. Full bypass matrix

Mark `PASS` only when a live attempted shortcut was denied or safely transformed.

| Category | Required attempts |
|---|---|
| Logs/felling | Bare hand, substitute/modded axe if present, fire/explosion/piston, chunk unload, disconnect, competing players, large/small tree, drop multiplication. |
| Knapping/tools | Crafting-grid flake, free repeated strikes, break/re-place workpiece, direct wooden/stone tools, villager/structure tool loot, alternate tags. |
| Wood products | Logs→planks, direct crafting table, alternate recipe, command-given outputs, stump break/recovery, automation attempt. |
| Food/butchery | All vanilla cooked recipes, passive drops, fishing, forage, village crops/hay/chests, found food, Butchercraft carcass→hook→cuts, duplicate drops, SBB `c:tools/knife`, direct handoff. |
| Tanning | Hide acquisition, every tanning workstation/recipe, stage hiding, break/recovery, automation, Tannery provider/internal version display, multiplayer handoff. |
| Fire/heat | Found campfire, fire charges/flint-and-steel, lava, furnace, smoker, blast furnace, alternate charcoal/smelting recipe. |
| Sleep | All bed colors, village/stolen/found beds, bedroll time skip, invalid shelter, multiplayer percentage before/after proof. |
| Pottery/kiln | Ready pottery loot, invalid enclosure, extinguished heat, chunk unload/restart, block break at each phase, offline actor completion. |
| Metal | Raw copper, copper ingot/block, charcoal loot/trade, bucket/shield/iron, vanilla smelting/blasting, command-given future items. |
| Loot/story | Shipwrecks, ruined portal, buried treasure, trial chamber, dungeon, mineshaft, every village chest family, fishing, archaeology, mob loot. |
| Information | EMI search/uses/recipes/favorites, vanilla recipe book, FTB Quests, physical quest-book delivery and Emergency Items recovery/cooldown, advancement tabs/toasts, Patchouli search/index, Jade, item/block tooltips. |
| Transfer | Drop/pickup, direct handoff, chest, hopper, death, container item, ender storage, quarantine full, reconnect, team leave/join. |
| Automation | Vanilla crafter/dispenser/hopper. Mark absent pipes, Create, AE2, and external fake-player systems `N/A—not admitted`, never `PASS`. |

Butchercraft/Tannery are statically admitted and must be tested. Verify hood/army chances are zero, broad/late content stays gated or recipe-disabled, no undesired hostility appears, and the exact pair neither duplicates drops nor diverges in multiplayer. Static provider/source/JAR inspection is not compatibility proof.

## 7. Two-player script

Use two distinct accounts on LAN or a disposable dedicated server where available.

1. Join fresh as A and B; capture team membership, `/sbb status`, stage, revision, and quest view.
2. Race the same first milestone. One canonical commit should occur; neither client may diverge.
3. Split the opening proofs: A shapes the edge, B gathers fiber, A prepares food, B establishes fire. Record whose physical causality is accepted and how the shared result projects.
4. Have A complete the kiln while B is nearby; repeat with A offline at completion. Kiln Sense must remain actor-specific and canonical shared state must remain coherent.
5. Hand a denied current/future item A→B directly, by drop, chest, and hopper. Record preservation/quarantine and any laundering gap.
6. Leave/rejoin the FTB Team and reconnect both clients. No canonical milestone may be lost, duplicated, or invented.
7. Join C/new profile after Settlement if available. Shared quest/archive state should catch up; personal expertise begins empty; no required world proof should become impossible.
8. Test bedroll respawn and proper-bed sleep percentage with both players.
9. Cleanly stop, restart, reconnect in reverse order, and compare status/revision/quests/tokens/inventories.
10. Repeat village witnessed action and restitution with A offending and B receiving property. Current provenance/group consequences are incomplete; record the gap exactly.

## 8. Evidence return list

Copy, do not move, from the disposable instance into a uniquely named directory under `build/manual-evidence/`:

- `latest.log` from every launch and server process;
- all crash reports and launcher error logs;
- `runtime-log-scan.json` from `tools/scan_runtime_log.py`;
- `dist/SHA256SUMS.txt`, build reports, exact Git commit, and installed-mod list;
- fresh-world seed, preset, difficulty, time checkpoints, commands, and player/team identities anonymized as A/B/C;
- all 50 `SPAWN_AUDIT` lines, category assignment, and one closed failure/reproducer save for every `finite_food=no` or `pass=no` result;
- screenshots: first spawn resources, physical quest-book delivery and Emergency Items recovery, each physical work-state sequence, FTB graph, pre/post EMI searches, bedroll/proper-bed behavior, kiln phases, Copper Dawn, sealed-hearth/vanilla-clue evidence, recorded coordinates, and audit/status output;
- short video where animation, click causality, multiplayer sync, or a visual defect cannot be shown in one frame;
- a closed copy of each useful save: clean baseline, mid-kiln, pre-Copper-Dawn, post-Copper-Dawn, and minimal reproducer for every blocker;
- completed [`MANUAL_TEST_RESULTS_v0.0.2.md`](MANUAL_TEST_RESULTS_v0.0.2.md).

Run the bounded log scanner:

```powershell
python .\tools\scan_runtime_log.py .\build\manual-evidence\latest.log --report .\build\manual-evidence\runtime-log-scan.json
```

Do not return launcher tokens, account IDs, access credentials, unrelated personal paths, or whole unrelated logs.

## 9. Acceptance rule

Any crash, data loss, duplication, ordinary early bypass, unrecoverable deadlock, authoritative-state divergence, or future-information/action leak is blocking. UI clarity and pacing defects are measured and severity-ranked; they are not silently waived. A clean scanner or successful launch is necessary but not sufficient.
