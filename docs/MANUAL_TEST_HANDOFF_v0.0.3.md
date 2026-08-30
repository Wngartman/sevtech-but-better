# v0.0.3 manual test handoff

**State:** draft acceptance procedure for `0.0.3-prealpha`. Artifact names and hashes must be taken from the final `dist/SHA256SUMS.txt`; do not reuse the superseded r3 hashes.

Use only a new disposable Prism instance and new disposable worlds. Do not overwrite `SBB-v0.0.3-Live-Verification-20260829-r3`, another launcher instance, or any owner save.

## 1. Build and verify

From the repository root:

```powershell
pwsh -NoLogo -NoProfile -File .\tools\RUN_AUTOMATED_TESTS.ps1 -Online
pwsh -NoLogo -NoProfile -File .\tools\BUILD_AND_EXPORT.ps1
Get-Content .\dist\SHA256SUMS.txt
```

The first command must pass before importing. The build must produce exactly:

- `dist/SevTech-But-Better-0.0.3-prealpha.mrpack`
- `dist/SevTech-But-Better-0.0.3-prealpha-server.zip`
- `dist/sbb_core-0.0.3-prealpha.jar`
- `dist/SHA256SUMS.txt`

Verify the three artifacts against the sums file. Do not rename an earlier artifact.

## 2. Fresh-client smoke gate

Import the MRPACK as a uniquely named instance such as `SBB-v0.0.3-Live-Verification-20260829-r4`. Before creating a world:

1. Confirm the provider downloads resolve and the instance contains the pinned mod set plus the new core JAR.
2. Launch to the main menu, close once, and scan the log:

```powershell
python .\tools\scan_runtime_log.py '<r4-instance>\minecraft\logs\latest.log'
```

3. Relaunch and inspect Controls. Space must be Jump only; Right Bracket must open FTB Quests; Recenter and the colliding FTB editor/navigation actions must be unbound; no movement or core-action duplicate may remain.
4. Create a fresh Survival, Normal, commands-disabled world with the seed recorded.
5. Open FTB Quests using Right Bracket, the physical book, and the inventory button. Only current/root content may be inspectable. Capture the graph and prose.
6. Open inventory/EMI before collecting anything. The intended visible allowlist is the quest book, vanilla stick, loose stone, and plant fiber. Record every extra visible entry; do not dismiss decorative or modded leaks.
7. Confirm nearby stone, legitimate fallen wood, and natural vegetation fiber. Bare-hand log progress must remain exactly zero.
8. Collect one opening resource. Its quest must update immediately and the newly earned family must appear in EMI without relogging.
9. Save and quit to the title screen, wait for EMI teardown, and run the log scanner. Rejoin the same world in the same client process, then save/quit a second time and scan again.

Any failure stops the full route and requires a new source build and a new instance name.

## 3. Full command-free route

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

## 4. Required targeted matrices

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

## 5. Evidence return

Copy evidence into one uniquely named folder under `build/manual-evidence/`; do not commit account identifiers or unrelated logs. Include:

- exact commit, artifact sums, provider/mod list, Java/launcher versions, and instance name;
- `latest.log`, KubeJS logs, crash reports, scanner JSON, server logs, and restart logs;
- seed, world settings, timings, deaths, action counts, distances, and workarounds considered;
- screenshots for Controls, every quest chapter, initial/major-stage EMI, ground resources/outlines, authored assets, process states, and Copper Dawn;
- two-player identities anonymized as A/B/C and before/after state comparisons.

## 6. Acceptance rule

Owner acceptance remains required after every engineering gate passes. Keep the pull request draft. Do not merge, tag, publish a release, deploy Pages, publish to CurseForge, or accept a server EULA on the owner's behalf.
