# v0.0.3 manual test handoff

**State:** draft owner-acceptance procedure for `0.0.3-prealpha`. Automated/build validation, exact-source 15/15 GameTests, and a limited r5 developer smoke passed; the pristine smoke, full route, targeted matrices, multiplayer, and owner acceptance remain open. Artifact names and hashes must be taken from `dist/SHA256SUMS.txt`; do not reuse any superseded r3 or r4 hash.

Use only a new disposable Prism instance and new disposable worlds. Name the owner instance uniquely with r6 or later. Do not clone, repair, or overwrite the preserved r3, r4, or r5 developer instances, another launcher instance, or any owner save.

## 1. Build and verify

From the repository root:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
Get-Content .\dist\SHA256SUMS.txt
```

The first command runs the automated tests, Java build, deterministic double export, online provider validation, and artifact inspection. It must pass before importing. The build must produce exactly:

- `dist/SevTech-But-Better-0.0.3-prealpha.mrpack`
- `dist/SevTech-But-Better-0.0.3-prealpha-server.zip`
- `dist/sbb_core-0.0.3-prealpha.jar`
- `dist/SHA256SUMS.txt`

Verify the three artifacts against the sums file. Do not rename or substitute an earlier artifact. The current candidate identity is:

| File | SHA-256 |
|---|---|
| `SevTech-But-Better-0.0.3-prealpha.mrpack` | `b289b0353d5793b82c0f2757523058f61e9f074ea637afd0f77cde0cfb645dac` |
| `SevTech-But-Better-0.0.3-prealpha-server.zip` | `48ecc88df310f270ac9b8d63cd3e666e42722b49b9e1327b3e38c3d2f98c73b4` |
| `sbb_core-0.0.3-prealpha.jar` | `ca18ea599f97611bff3a9b45553e2db4ac26d0d7e5d5d43329ddc0ab088aa50b` |
| `SHA256SUMS.txt` | `8860669b97da3c275abb0cfab7f04c36de857067f6323f972e46bc9315555689` |

The exact clean source snapshot at `84b5b81` passed 574 tracked source files, 89 deterministic generated quest files, 72 bypass assertions, 80 indexed pack files, and 15/15 GameTests. That was an engineering run; `owner_gametest_run` remains `false`.

## 2. Limited developer-smoke baseline

The fresh r5 Prism import established a narrow comparison baseline:

- 18 stage definitions and 8 FTB Quests chapters/61 nodes loaded.
- Before progression, EMI showed exactly the quest book, stick, loose stone, and plant fiber; water, lava, and milk were absent.
- Picking up a natural world-generated loose stone projected `sbb:awakened` and `sbb:stone_knowledge`, completed the opening quest, and refreshed EMI to exactly six entries after 120 ms without relogging.
- Saving to title and rejoining the same world in the same JVM retained the completed quest and exact six-entry index; the rejoin reload took 48 ms.
- Normal difficulty and the distributed controls/defaults were fully restored before persistence testing. Two disconnects and the final normal quit were clean.

Do not treat r5 as pristine or owner acceptance. A zombie killed the player before progression while GUI automation was being calibrated. Temporary control bindings and Peaceful difficulty were then used to complete the bounded diagnostic path before being fully restored. The owner route below must repeat the seam without those interventions.

## 3. Fresh-client smoke gate

Import the MRPACK as a uniquely named instance such as `SBB-v0.0.3-Owner-Acceptance-20260830-r6`. Before creating a world:

1. Confirm the provider downloads resolve and the instance contains the pinned mod set plus the new core JAR.
2. Launch to the main menu, close once, and scan the log:

```powershell
python .\tools\scan_runtime_log.py '<r6-or-later-instance>\minecraft\logs\latest.log' '<r6-or-later-instance>\minecraft\logs\debug.log'
```

3. Relaunch and inspect Controls. Space must be Jump only; Right Bracket must open FTB Quests; Recenter and the colliding FTB editor/navigation actions must be unbound; no movement or core-action duplicate may remain.
4. Create a fresh Survival, Normal, commands-disabled world with the seed recorded.
5. Open FTB Quests using Right Bracket, the physical book, and the inventory button. Only current/root content may be inspectable. Capture the graph and prose.
6. Open inventory/EMI before collecting anything. The intended visible allowlist is the quest book, vanilla stick, loose stone, and plant fiber. Record every extra visible entry; do not dismiss decorative or modded leaks.
7. Confirm nearby stone, legitimate fallen wood, and natural vegetation fiber. Bare-hand log progress must remain exactly zero.
8. Collect a natural world-generated loose stone for direct comparison with r5. The quest must update immediately, `sbb:awakened` and `sbb:stone_knowledge` must project, and EMI must show exactly six entries without relogging. Test branch/stick and fiber equivalence separately afterward.
9. Save and quit to the title screen, wait for EMI teardown, and scan both `latest.log` and `debug.log`. Rejoin the same world in the same client process, verify the completed quest and exact six-entry EMI index, then save/quit a second time and scan both logs again.

Any failure stops the full route and requires a new source build and a new instance name.

## 4. Full command-free route

In a fresh acceptance world, do not use creative mode, progression commands, starter chests, a wiki, or copied items. Record wall-clock time, deaths, resource distance, repeated actions, idle waits, confusion, quest visibility, and EMI screenshots at each row.

| Route | Required proof |
|---|---|
| Read land and gather | Stone, branch/stick, and vegetation fiber are legible and obtainable. |
| Shape edge | World knapping is discoverable, bounded, and cannot be replaced by a grid recipe. |
| Cordage, knife, food | Only known recipes appear; one legitimate water, forage, or hunt route converges. |
| Hearth and meal | Two branches + fiber + loose stone craft the protected hearth; two branches + cordage craft the firestarter; no post-felling product is required. Cook and eat the authored output. |
| First full night | Survive a continuous Overworld night without sleep/logout/dimension escape. The bedroll must remain hidden/unusable until this completes. |
| Return point and wood | Bedroll sets respawn but never skips time. Fell/process a real tree; record time, strikes, tool damage, drops, model feedback, and reload behavior. |
| Camp and stone tools | Woven storage, sheltered hearth, handstone, adze, and hammer are causal and usable. |
| Clay and pottery | Gather clay, form a vessel, build the exact earth-walled pit kiln, pause/restart it, and recover fired pottery without loss/duplication. |
| Stable settlement | Establish renewable food and the authored proper bed; village/found beds cannot bypass it. |
| Charcoal and prospecting | Complete a sealed charcoal process, high-heat kiln, and intended copper discovery/preparation without furnace or raw-copper shortcuts. |
| Copper Dawn | Fire crucible and mold, cast the first copper object, and reveal only Age 1. Later heat, iron, Create, electricity, and future chapters remain hidden. |

## 5. Required targeted matrices

These remain separate from one successful route:

- Jungle, snowy, sparse/desert-edge, village, swamp/mangrove, coast, and applicable highland starts.
- Every vanilla tree shape, especially jungle, dark oak, and mangrove; built-log protection; two-player contribution.
- Butchercraft/Tannery native species carcass, hook, cuts, hide, scrape, tan, restart, and duplicate-drop checks.
- Village property with/without witness, crops, claimed bed, livestock, trade/golem response, hospitality/restitution, restart, and per-player attribution.
- Kiln and charcoal invalid enclosure/heat, rain if applicable, break, unload, restart, and offline completion.
- Copper concealment, structure/loot/trade/fishing/archaeology surfaces, direct transfer, chest/hopper/death, and command-given diagnostic items.
- Fifty fresh seeds with category, distances to stone/branch/fiber/food/clay, and every exception preserved.
- Exported dedicated server, restart, two players, late join, FTB Team sharing, personal expertise, no duplicate rewards, immediate quest/EMI reconciliation, and transfer resistance.

Use commands only in separate named diagnostic worlds. A diagnostic result never counts as the command-free route.

## 6. Evidence return

Copy evidence into one uniquely named folder under `build/manual-evidence/`; do not commit account identifiers or unrelated logs. Include:

- exact commit, artifact sums, provider/mod list, Java/launcher versions, and instance name;
- `latest.log`, `debug.log`, KubeJS logs, crash reports, scanner JSON, server logs, and restart logs;
- seed, world settings, timings, deaths, action counts, distances, and workarounds considered;
- screenshots for Controls, every quest chapter, initial/major-stage EMI, ground resources/outlines, authored assets, process states, and Copper Dawn;
- two-player identities anonymized as A/B/C and before/after state comparisons.

## 7. Acceptance rule

Owner acceptance remains required after every engineering gate passes. Keep the pull request draft. Do not merge, tag, publish a release, deploy Pages, publish to CurseForge, or accept a server EULA on the owner's behalf.
