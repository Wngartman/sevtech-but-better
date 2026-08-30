# 0.0.2-prealpha Manual Test Results

**Template state:** unexecuted; blank cells are `NOT TESTED`, not passes

**Recorded reference candidate:** source/artifact commit `bcc827d`; expected hashes are listed in [the handoff](MANUAL_TEST_HANDOFF_v0.0.2.md#1-first-build). Owner fields below must record the instance actually tested.

## Candidate identity

- Test date/time and timezone:
- Git commit:
- Build command:
- `dist/SHA256SUMS.txt` SHA-256:
- Client `.mrpack` path and SHA-256:
- Server ZIP path and SHA-256:
- `sbb_core` JAR path and SHA-256:
- Java / launcher / NeoForge versions:
- Installed third-party mod count and captured list:
- Confirm Better Advancements absent: YES / NO / NOT TESTED
- Confirm XMod Compat absent: YES / NO / NOT TESTED
- Confirm Butchercraft `2.6.5` present: YES / NO / NOT TESTED
- Confirm Tannery provider `1.0.3` file present and embedded `1.0.2` recorded: YES / NO / NOT TESTED
- Single-player / LAN / dedicated:
- Accounts labeled A/B/C:
- OS, CPU, GPU, allocated memory:
- Seed, preset, difficulty, cheats:

## Build and startup criteria

| Criterion | PASS / FAIL / NOT TESTED | Evidence path / exact observation |
|---|---:|---|
| Automated build exits zero |  |  |
| Four intended `0.0.2-prealpha` outputs exist |  |  |
| SHA-256 verification succeeds |  |  |
| Pack imports without manual mod changes |  |  |
| Client reaches title screen |  |  |
| Fresh world loads |  |  |
| No fatal dependency/datapack/KubeJS/LootJS/FTB/PS error |  |  |
| Physical quest book is delivered |  |  |
| FTB Quests Emergency Items returns one lost book and enforces the 300-tick cooldown |  |  |
| Runtime log scanner exits zero |  |  |

## Twenty-minute route

| Checkpoint | Target | Actual elapsed | PASS / FAIL | Help used / observation |
|---|---:|---:|---:|---|
| Visible loose resource | 0:30–2:00 |  |  |  |
| Sharp flake | 4–8 min |  |  |  |
| Cordage + knife | 8–14 min |  |  |  |
| Legitimate food route | 10–18 min |  |  |  |
| Hearth + first meal | 15–25 min |  |  |  |
| Node reached at 20:00 | diagnostic |  |  |  |

- Hunger/health at 20:00:
- Deaths:
- Spawn/geography blockers:
- First confusing interaction:
- First future-information leak:

## Fifty-seed spawn audit

**Execution state:** `NOT TESTED`. The command is compiled/headless-console-compatible, but no 50-world matrix was run by Codex. Paste the complete `SPAWN_AUDIT` line for every slot; do not convert missing evidence into a pass.

| Slot | Seed | Observed spawn category / context | `finite_food` | `pass` | Full raw `SPAWN_AUDIT` line / evidence path |
|---|---:|---|---:|---:|---|
| PL-1 |  | Plains / meadow |  |  |  |
| PL-2 |  | Plains / meadow |  |  |  |
| PL-3 |  | Plains / meadow |  |  |  |
| PL-4 |  | Plains / meadow |  |  |  |
| PL-5 |  | Plains / meadow |  |  |  |
| FO-1 |  | Forest / taiga |  |  |  |
| FO-2 |  | Forest / taiga |  |  |  |
| FO-3 |  | Forest / taiga |  |  |  |
| FO-4 |  | Forest / taiga |  |  |  |
| FO-5 |  | Forest / taiga |  |  |  |
| SN-1 |  | Snowy |  |  |  |
| SN-2 |  | Snowy |  |  |  |
| SN-3 |  | Snowy |  |  |  |
| SN-4 |  | Snowy |  |  |  |
| SN-5 |  | Snowy |  |  |  |
| DE-1 |  | Desert |  |  |  |
| DE-2 |  | Desert |  |  |  |
| DE-3 |  | Desert |  |  |  |
| DE-4 |  | Desert |  |  |  |
| DE-5 |  | Desert |  |  |  |
| BA-1 |  | Badlands |  |  |  |
| BA-2 |  | Badlands |  |  |  |
| BA-3 |  | Badlands |  |  |  |
| BA-4 |  | Badlands |  |  |  |
| BA-5 |  | Badlands |  |  |  |
| SW-1 |  | Swamp / mangrove |  |  |  |
| SW-2 |  | Swamp / mangrove |  |  |  |
| SW-3 |  | Swamp / mangrove |  |  |  |
| SW-4 |  | Swamp / mangrove |  |  |  |
| SW-5 |  | Swamp / mangrove |  |  |  |
| SH-1 |  | Shore |  |  |  |
| SH-2 |  | Shore |  |  |  |
| SH-3 |  | Shore |  |  |  |
| SH-4 |  | Shore |  |  |  |
| SH-5 |  | Shore |  |  |  |
| IS-1 |  | Island / ocean |  |  |  |
| IS-2 |  | Island / ocean |  |  |  |
| IS-3 |  | Island / ocean |  |  |  |
| IS-4 |  | Island / ocean |  |  |  |
| IS-5 |  | Island / ocean |  |  |  |
| MO-1 |  | Mountain / high altitude |  |  |  |
| MO-2 |  | Mountain / high altitude |  |  |  |
| MO-3 |  | Mountain / high altitude |  |  |  |
| MO-4 |  | Mountain / high altitude |  |  |  |
| MO-5 |  | Mountain / high altitude |  |  |  |
| MX-1 |  | Mixed / other:  |  |  |  |
| MX-2 |  | Mixed / other:  |  |  |  |
| MX-3 |  | Mixed / other:  |  |  |  |
| MX-4 |  | Mixed / other:  |  |  |  |
| MX-5 |  | Mixed / other:  |  |  |  |

| Category | Required / completed | `finite_food=yes` | `pass=yes` | Fallback tufts inspected | Failure/reproducer saves |
|---|---:|---:|---:|---:|---|
| Plains / meadow | 5 /  |  |  |  |  |
| Forest / taiga | 5 /  |  |  |  |  |
| Snowy | 5 /  |  |  |  |  |
| Desert | 5 /  |  |  |  |  |
| Badlands | 5 /  |  |  |  |  |
| Swamp / mangrove | 5 /  |  |  |  |  |
| Shore | 5 /  |  |  |  |  |
| Island / ocean | 5 /  |  |  |  |  |
| Mountain / high altitude | 5 /  |  |  |  |  |
| Mixed / other | 5 /  |  |  |  |  |
| **Total** | **50 / [ ]** |  |  |  |  |

- Confirm the command emitted one line and loaded no extra chunks: YES / NO / NOT TESTED
- Confirm every observed fallback tuft contained 2 fiber and 2 knife-gated wild roots: YES / NO / NOT OBSERVED / NOT TESTED
- Spawn-audit criterion: NOT TESTED / PASS 50-of-50 / FAIL

## Full route criteria

| Criterion | PASS / FAIL / NOT TESTED | Elapsed | Evidence / defect |
|---|---:|---:|---|
| Hungry Night requires a complete unskipped night |  |  |  |
| Bedroll sets respawn and never skips time |  |  |  |
| Knapping is physical, legible, bounded, and recoverable |  |  |  |
| Tree felling is deliberate, size-scaled, persistent, and non-duplicating |  |  |  |
| Stump yields billet/bark/firewood through distinct readable cuts |  |  |  |
| Storage/shelter/hearth proof is understandable |  |  |  |
| Kiln pause/recovery/restart behavior preserves inputs |  |  |  |
| Kiln Sense remains personal |  |  |  |
| Sustainable food and proper bed are causally legitimate |  |  |  |
| Charcoal and high heat cannot be bypassed |  |  |  |
| Prospecting precedes copper exposure |  |  |  |
| Crucible/mold/cast complete without vanilla furnace |  |  |  |
| Copper Dawn grants only the first Age 1 token |  |  |  |
| Optional/mastery/story nodes never gate capstone |  |  |  |
| Village behavior matches its bounded current implementation |  |  |  |
| Sparse sealed-hearth site generates, persists, drops no loot, and records exact coordinates on use |  |  |  |
| Selected vanilla clue and late-join archive behavior are coherent |  |  |  |

## Bypass matrix

Use `N/A—not admitted` for absent systems, not `PASS`.

| Surface | PASS / FAIL / N/A / NOT TESTED | Exact path/item/recipe/result |
|---|---:|---|
| Bare-hand and indirect log harvesting |  |  |
| Knapping/crafting-grid/tool shortcut |  |  |
| Logs→planks/table and alternate wood route |  |  |
| Vanilla ready food and passive-drop duplication |  |  |
| Found hearth / furnace / smoker / blast shortcut |  |  |
| Found/stolen/colored bed and bedroll time skip |  |  |
| Kiln invalid-state, break, unload, restart |  |  |
| Charcoal/copper/iron/bucket/shield shortcut |  |  |
| Structure/village/fishing/archaeology/mob loot |  |  |
| EMI/recipe book/FTB Quests/Patchouli/Jade/tooltips |  | Include physical quest-book delivery and Emergency Items recovery/cooldown; no crafting recipe is expected. |
| Direct handoff/drop/death/container/quarantine |  |  |
| Hopper/crafter/dispenser |  |  |
| External pipes/fake players/Create/AE2 |  | N/A unless a future admitted test stack is used. |
| Butchercraft carcass→hook→cuts and duplicate-drop checks |  | Admitted; cannot be N/A. |
| Tannery stage/recipe/workstation/version/multiplayer checks |  | Admitted; provider `1.0.3`, internal `1.0.2`. |
| Butchercraft hood/army/undesired hostility behavior |  | Chances should be zero; record any appearance. |

## Two-player and persistence

| Criterion | PASS / FAIL / NOT TESTED | Evidence |
|---|---:|---|
| Simultaneous milestone race commits once |  |  |
| Split physical contributions produce coherent shared state |  |  |
| FTB Team leave/rejoin cannot lose or grant canonical state |  |  |
| Quest/token views correct within measured sync time |  |  |
| Personal expertise remains personal |  |  |
| Denied handoff preserves item and prevents laundering |  |  |
| Bedroll/proper-bed multiplayer semantics |  |  |
| Late join catches up without replay deadlock |  |  |
| Clean restart preserves revision, milestones, kiln, inventory |  |  |
| Village actor/receiver consequences are exact |  |  |

## Presentation and performance

- Opening clarity, 1–5:
- Physicality, 1–5:
- Difficulty fairness, 1–5:
- Quest-map clarity, 1–5:
- Average/peak client memory:
- Server tick evidence if measured:
- EMI pre/post screenshots:
- Repetition or idle waits to reduce:
- Model, animation, collision, sound, tooltip, localization, or accessibility issues:

## Returned evidence inventory

| Required item | Returned path / missing reason |
|---|---|
| Logs and scanner report |  |
| Checksums/build reports/mod list |  |
| Timings/seed/environment |  |
| Physical-state screenshots/video |  |
| UI pre/post screenshots |  |
| Physical quest-book delivery/recovery screenshots |  |
| Baseline/mid-kiln/pre/post-capstone saves |  |
| Minimal blocker reproducer saves |  |

## Final criterion result

| Release gate | PASS / FAIL / NOT TESTED | Blocking issue |
|---|---:|---|
| Identity and reproducible build |  |  |
| Clean client/world startup |  |  |
| Fifty-seed spawn audit passes all categories |  |  |
| Complete causal route |  |  |
| No critical bypass or disclosure |  |  |
| No loss/duplication/corruption |  |  |
| Restart and late join |  |  |
| Two-player authority |  |  |
| Pacing and presentation acceptable |  |  |

Overall: **NOT TESTED / PASS / FAIL / PASS WITH NON-BLOCKING ISSUES**

Highest-priority reproducer:

World safe to reuse: YES / NO / UNKNOWN
