# Owner Manual Test Handoff

> [!CAUTION]
> **Historical and superseded:** this handoff targets `0.0.1-prealpha`. Do not run it against the current candidate. Use [0.0.2-prealpha Manual Test Handoff](MANUAL_TEST_HANDOFF_v0.0.2.md).

## Acceptance state

The repository is a compiled and statically validated `0.0.1-prealpha` candidate. Codex did not launch Minecraft, start a server, run the NeoForge GameTest server, accept the EULA, operate a launcher, or perform visual/gameplay acceptance. The owner must complete this document before any gameplay-verified release claim.

Use [`MANUAL_TEST_RESULTS_TEMPLATE.md`](MANUAL_TEST_RESULTS_TEMPLATE.md) for the result.

## 1. Reproduce the candidate

Prerequisites and client/server preparation are in [`INSTALLATION.md`](INSTALLATION.md). Begin at the repository root:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
```

Pass when the command exits zero, reports deterministic export PASS, and `dist/` contains exactly the MRPACK, server ZIP, first-party JAR, and checksum file. Preserve `build/logs` and `build/reports` on failure.

## 2. Run the owner-only GameTest harness

This starts a bounded NeoForge GameTest server; it is intentionally separate from safe automation:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\OWNER_RUN_GAMETESTS.ps1
```

The compiled harness has three methods: a grouped shortcut/meal/forage policy contract, an invalid-structure kiln pause, and denied-stack preservation. These are policy/process assertions in a GameTest runtime, not full world-interaction, restart, or two-player tests. Pass only if the process exits zero and the log reports all registered tests successful.

## 3. Create a clean client test

Import the `.mrpack` into a new launcher profile without reusing a valued instance. Confirm:

- Minecraft 1.21.1, NeoForge 21.1.249, Java 21;
- `sbb_core` reports `0.0.1-prealpha`;
- all nine pinned third-party files resolve, including LootJS in the client profile;
- no unexpected mod, resource pack, prior config, or world is present.

Create a default-terrain survival world with cheats off and no bonus chest. Record seed, allocated memory, launcher name/version, and the full mod list. A launch to title screen is a smoke result, not gameplay acceptance.

## 4. Fresh-world route

Times below are **tuning targets**, not verified promises. Geography and a village/archaeology search are recorded separately. If a skilled fresh run routinely earns proper sleep after one night, record a pacing failure even if the mechanics function.

### Read the Land — target 0–10 minutes

1. Verify normal health/hunger and no answer-filled starter inventory.
2. Sneak-use empty hand on grass/dirt-family ground, sand/red sand, gravel, exposed stone, leaves, a dead bush, and snow above forageable soil where available.
3. Confirm every successful forage consumes or transforms the source block; there is no infinite free interaction.
4. Confirm temperate, dry/desert, and snow-adjacent routes provide finite fiber/roots; record any ordinary spawn region with no practical food plus material route.
5. Punch a standing log. It must not drop a usable log or advance the ordinary wood ladder.

Expected: **Read the Land** appears. Roots are modest food; fish/hunting are distinct useful routes, not mandatory seed luck.

### A Cutting Edge — target 5–20 minutes

1. Use loose flint against natural Overworld stone. Empty-air use must explain the required surface.
2. Confirm two controlled strikes make one sharp flake and do not accept an unrelated surface.
3. Make cordage, a hafted knife, and a primitive axe in the 2x2 inventory grid.
4. Sneak-use the primitive axe on a log to create a processing stump. Three deliberate stump cuts should yield two billets and bark.
5. Try all wooden/stone tool recipes, substitute plank tags, transferred tools, structure loot, and village trades. They must remain unavailable/unusable throughout the implemented Settlement slice.

Expected: **A Cutting Edge**. The flake, cordage, hafting, and stump each have a legible purpose; interaction counts teach without click spam.

### Food and the protected hearth — target 10–35 minutes

Complete at least two routes:

- Place a fish trap adjacent to water; verify roughly 60 seconds of valid ticking per catch and that progress survives a chunk unload/reload.
- Forage roots from a finite surface.
- Kill a supported passive animal; it must not drop ready steak/leather. Process its carcass with a sharp flake or knife.

Then:

1. Confirm the protected campfire recipe is exactly one stick, one wood billet, one plant fiber, and one loose stone in a 2x2 shapeless grid.
2. Before crafting and placing that hearth, use a supplied SBB cooked item or a found/village campfire. It must not award the first-meal milestone.
3. Place the authored hearth, verify light and local Hearth Warmth, and cook cod or processed meat.
4. Cod must resolve to `sbb_core:prepared_fish`; processed meat to `sbb_core:cooked_meat`. Vanilla cooked-food recipes must not race or substitute.
5. Eat the authored meal, then inspect the advancement and journal.

Expected: **Food from the Water** when servicing a trap and **The First Cooked Meal** only after cutting edge + crafted/placed hearth + consumption.

### The Hungry Night and bedroll — target first full night; 20–50 minutes

1. Be present continuously from nightfall to dawn in the Overworld. Do not sleep or log out.
2. Attempt every color of vanilla bed, especially a village bed. Night skip must fail.
3. Confirm late login, dimension change, or logout/rejoin does not falsely count a survived full night.
4. Craft/use a bedroll. It must set respawn, not advance time. Die safely and confirm respawn at the bedroll position.

Expected: **The Hungry Night**, then **A Place to Return To**. Multiplayer sleep percentage remains irrelevant while proper beds are locked.

### Fire in the Earth — target 45–100 minutes

1. Obtain clay by working dirt beside water with loose stone.
2. Form both an unfired vessel and unfired crucible.
3. Place the pit-kiln block above a lit campfire with four horizontal earth/clay/mud walls.
4. Confirm invalid enclosure or extinguished heat pauses without consuming progress.
5. Start each ceramic firing; test chunk unload/reload and a client/world restart mid-cycle. Break one loaded kiln and verify all recoverable input is returned intact.
6. Finish a firing and verify the acting player learns personal **Kiln Sense** (precise progress) while another player does not. No civilization stage may be granted by that expertise.
7. Fire wood billets into charcoal. Proper bed use must still fail before the charcoal heat milestone.

Expected: **Fire in the Earth**, then **Banked Heat**. Completing cutting edge + first meal + full night + bedroll + first pit firing advances the shared world to Settlement; charcoal is still required for proper sleep.

### A Home, Not a Hole — tuning target two to four nights; 60–120 minutes

1. At Settlement, craft the authored billet-to-plank route and crafting table. Confirm ordinary log-to-plank recipes remain absent.
2. Craft the proper bed from three bedrolls and the plank frame.
3. Before charcoal, use must fail. After charcoal, use should follow normal multiplayer sleep-percentage rules and award **A Home, Not a Hole**.
4. A found/stolen bed must never satisfy the crafting/hearth proof by itself.

Fail pacing if this is routinely trivial after a single night, if three bedrolls feel like repeated filler, or if the permanent-hearth/shelter requirement is not readable.

### Village proof — geography recorded separately

1. Contact a villager and a witnessed village bell. Record **Stranger at the Gate**.
2. Offer one fired vessel or the documented prepared-food/charcoal gift quantity. Confirm a personal reputation change.
3. With a visible witness, use/break a bed, crop, hay bale, chest/barrel, workstation, and harm livestock. Confirm attribution, legible consequence, and no unrelated teammate penalty.
4. Offer restitution at the same village bell; confirm proportional recovery and persistence after reconnect.
5. Attempt theft through hopper/container transfer and hand the item to player two. Record whether origin/receiver/group laundering is actually enforced.
6. Test golem response, trade refusal/pricing, and unwitnessed actions.

The last three behaviors are deliberately adversarial: the prototype contains hooks and policy models, not a complete ownership/provenance/contracts implementation. Report each gap rather than inferring success from reputation storage.

### Ruin and copper foreshadowing

1. Use a decorated pot, suspicious sand/gravel, or chiseled stone bricks in a plausible ruin/archaeology context. Confirm **Echoes Beneath the Soil** enters the shared archive and replays to a late joiner.
2. After charcoal, load raw copper only with charcoal and the reusable fired crucible. Recover the copper bead and confirm the crucible remains.
3. Run `/sbb stage inspect`: the world must remain **Settlement**. Copper proof must not unlock Metallurgy, furnaces, buckets, shields, iron, or Age 1.

The archaeology hook is not a custom generated multi-age structure. Raw-copper acquisition and the clue's world context are acceptance/tuning gaps.

## 5. Bypass matrix

Try each path, not just recipes:

- bare log and substitute/modded axe behavior;
- planks, crafting table, every wooden/stone tool;
- furnace, smoker, blast furnace;
- shield, empty and filled entity/fluid buckets, every early iron form/tool/armor;
- village beds, crops, hay, chests, workstations, livestock, golem drops, trades, and thrown food;
- shipwreck map/supply/treasure, ruined portal, buried treasure, trial chamber, dungeon, mineshaft, every village house chest, archaeology, fishing, and mob loot;
- death drops, hoppers, containers, commands, multiplayer handoff, full quarantine storage;
- EMI, recipe book, Patchouli, Jade, tooltips, advancements, and search/uses/recipes for hidden items.

Denied transferred/looted items should move intact to personal ender-storage quarantine when a slot is free. With storage full, they must remain preserved but unusable and produce one clear warning. Static structure replacement is intentionally active for the entire candidate; post-stage loot restoration is not implemented.

Create, deployers, pipes, contraptions, and external fake players are absent. Treat them as future admission tests, not passed runtime surfaces.

## 6. Mob profile and joiner protection

As an operator:

```text
/sbb mobprofile test early
/sbb mobprofile test settlement
/sbb mobprofile test off
```

Verify the normal shared transition changes newly spawned vanilla zombies from the early profile to a modest organized-equipment chance at Settlement, without health-sponge scaling or fantasy-mob catalogs. A newly joined player should have a bounded local grace period from newly equipped threats. Confirm reconnect behavior, radius, duration, and that the toggle works without restart.

## 7. Two-player and restart matrix

With two clients/accounts where available:

1. Race the same milestone; stage/revision must remain atomic.
2. Have different players supply hearth, meal, bedroll, kiln, and village actions; shared milestones must synchronize.
3. Confirm Kiln Sense stays personal and optional.
4. Transfer every denied item directly and through a chest/hopper; no deletion or duplication.
5. Join an already-Settlement world with a new player; shared advancements/archive replay, personal expertise starts empty, and local mob grace applies.
6. Stop cleanly, restart, reconnect, and rerun `/sbb status`, `/sbb stage inspect`, `/sbb audit`, and `/sbb registry unclassified`.
7. Test `/sbb repair` only on a disposable copy. Operator `/sbb stage grant` is recovery/test-only and must never be needed for normal Settlement progression.

## 8. Evidence collection

Copy, do not move, evidence out of the disposable instance:

```powershell
New-Item -ItemType Directory -Force .\build\manual-evidence | Out-Null
Copy-Item -LiteralPath '<INSTANCE>\logs\latest.log' -Destination .\build\manual-evidence\latest.log
Copy-Item -LiteralPath '<INSTANCE>\crash-reports' -Destination .\build\manual-evidence\crash-reports -Recurse -ErrorAction SilentlyContinue
Copy-Item -LiteralPath .\build\logs\owner-gametest.stdout.log -Destination .\build\manual-evidence\owner-gametest.stdout.log -ErrorAction SilentlyContinue
python .\tools\scan_runtime_log.py .\build\manual-evidence\latest.log --report .\build\manual-evidence\runtime-log-scan.json
```

The scanner must exit zero. It flags fatal KubeJS/LootJS script-load,
stage/manifest, registry, FTB Quests, and datapack markers without printing the
arbitrary source log line. It supplements rather than replaces the positive
startup, mod identity, command, and gameplay checks above.

Also return the seed, exact artifact SHA-256 values, mod list, launcher/Java versions, timings, commands used, screenshots/video where presentation matters, and [`MANUAL_TEST_RESULTS_TEMPLATE.md`](MANUAL_TEST_RESULTS_TEMPLATE.md).

To reset, create a new disposable world/profile. If the failed world is valuable as evidence, close the client/server and move its world directory into a uniquely named project-local `build/manual-world-archives/` folder; do not delete or overwrite it.

## 9. Pass/fail gate

Pass requires:

- client launch and fresh default world without missing dependencies or data errors;
- understandable complete opening chain with at least two viable food routes;
- no critical acquisition/use/transfer/information shortcut in the listed matrix;
- bedroll and proper-bed semantics correct in solo and multiplayer;
- kiln, shared state, personal expertise, reputation, and archive survive restart;
- copper remains foreshadowing and Settlement is the highest normal stage;
- mob transition remains tactical and joiner-safe;
- no crash, data loss, duplication, silent deletion, stuck persistent process, or unexplained world corruption.

Any data loss/crash or ordinary path to a gated capability is a blocking failure. UI/pacing defects are recorded with severity and measured timings; they are not silently waived.

## Known unverified or incomplete areas

- Three GameTest-runtime methods compile but do not constitute a world-interaction/restart/multiplayer suite.
- The live registry snapshot is incomplete and runtime unclassified handling remains report-first; named critical gates are direct defense-in-depth.
- Dynamic EMI/viewer restoration after Settlement is not implemented; settlement recipes are intentionally hidden for the whole candidate.
- Village ownership, contracts, trade/golem behavior, stolen-item provenance, and group laundering are bounded hooks/policies, not a finished society simulation.
- Structure loot replacement is static across the candidate and must be generated/inspected manually.
- The ruin is a shared discovery hook on vanilla archaeology/ruin blocks, not a generated custom structure.
- Hearth Warmth is a local marker effect, not a complete biome/altitude temperature simulation.
- Default terrain is the only target; spawn safety across ordinary temperate/dry/snow surfaces is policy-covered but not world-seed verified.
- Visuals, models, animation, sound, recipe clarity, Patchouli/EMI/Jade behavior, performance, dedicated server, join grace, and all two-player behavior await owner evidence.
