# v0.0.3 live test report

**Candidate status:** source fixes are under validation. The complete command-free survival route to Copper Dawn, the 50-seed matrix, and two-player acceptance have not passed. Do not describe this build as playable or milestone-complete.

## Evidence boundary

This report separates live observations from source or automated evidence:

- **LIVE PASS** means the behavior was observed in the named disposable Minecraft instance.
- **AUTOMATED PASS** means a repository, unit, GameTest, provider, or artifact check ran; it does not substitute for client play.
- **BLOCKED** means a live defect was reproduced and must be retested in a fresh build.
- **UNRUN** means no acceptance claim is made.

The current disposable client evidence came from:

- Prism instance: `SBB-v0.0.3-Live-Verification-20260829-r3`
- world: `SBB-v0.0.3-Final-Smoke-20260829`
- mode: Survival, Normal, commands disabled, random seed
- log: `minecraft/logs/latest.log` inside that isolated instance

The r3 world was saved and closed cleanly. It is retained as defect evidence and must not be mutated into the r4 acceptance instance.

## r3 five-minute smoke

| Check | Result | Exact observation |
|---|---|---|
| Provider resolution and launch | LIVE PASS | The pinned 1.21.1 NeoForge stack reached the main menu and a fresh integrated-server world. |
| Startup integration log | LIVE PASS before disconnect | KubeJS Startup and Client reported zero errors/warnings; Server reported 5/5 loaded scripts and 0 errors/warnings; 3 recipes were added, 397 removed, and 0 failed. Sixty-one quests loaded. No showcase-stage, config-correction, model-load, firestarter-category, or datapack blocker was present before logout. |
| Progression authority | LIVE PASS | ProgressiveStages loaded the authored stage files instead of generated showcase defaults. |
| Quest access | LIVE PASS | Right Bracket, the physical FTB quest book, and the inventory quest button each opened the canonical FTB Quests guide. |
| Quest presentation | LIVE PASS, limited | The opening graph and natural prose rendered; screenshots are listed below. GUI-scale 1–4 and every chapter remain UNRUN. |
| Clean key defaults | BLOCKED in r3 | Controls still exposed core conflicts inherited from incomplete distributed defaults. Source now unbinds the conflicting FTB editor/navigation actions and moves Jade details to Keypad 3; a fresh r4 import is required. |
| Initial EMI | BLOCKED in r3 | The opening index showed page 1 of 14 because ProgressiveStages hides only entries assigned to a lock. Source now uses the provider-native `all:*` future lock with a four-item spawn allowlist; r4 is required. |
| Logout/rejoin | BLOCKED in r3 | After save/quit, ProgressiveStages started an asynchronous EMI reload after EMI had cleared. One plugin failure and 1,963 search-bake null-level errors were recorded. A narrow client mixin now suppresses only the reload invoked by `ClientLockCache.clear()`; r4 save/quit and same-session rejoin/disconnect are required. |
| First resource updates quest and EMI live | UNRUN | r3 was stopped when its EMI and keybind blockers failed the smoke gate. |
| Ground resources and bare-hand tree behavior | UNRUN in this world | Covered only by prior server GameTests/source contracts, not this client route. |

## r3 screenshots

| File | SHA-256 | Meaning |
|---|---|---|
| `live-feedback/v0.0.3/opening-quest-graph-r3.png` | `96e83f16ef8db578f5a42508fe6e852736bb1819ff003b020db73ea660cbd828` | Limited positive quest-layout evidence. |
| `live-feedback/v0.0.3/gather-deadfall-prose-r3.png` | `cce5d075fcd9da9513a3be01deb84321ea06344cf099033e40b6af2f723c46f1` | Natural quest prose in the client. |
| `live-feedback/v0.0.3/initial-emi-r3-blocker.png` | `d16323df7d9ae94d40a1d0d424c61e3a051c740847f34afe46d32030570c0235` | Initial EMI was not nearly empty. |
| `live-feedback/v0.0.3/keybind-conflicts-r3-blocker.png` | `02b80bc00b639f87b7ac090db000e3ca5f40cc2d9e9f2ee8fa51d20edf5c72a2` | Distributed default-key conflicts remained. |

## Source fixes awaiting r4

- ProgressiveStages stages moved to its native `config/progressivestages/stages` loader path; 18 authored TOMLs now include a post-night `sbb:night_knowledge` token.
- The never-granted future stage owns `all:*`; exact current-slice carveouts leave only `ftbquests:book`, `minecraft:stick`, `sbb_core:loose_stone`, and `sbb_core:plant_fiber` visible at spawn.
- Deterministic configured-item snapshots cover spawn and every access stage. They are bounded static contracts; only the r4 client can prove the actual runtime registry index.
- The bedroll is hidden until the full-night proof and checks that proof before changing respawn position.
- The first hearth and friction firestarter use gathered branches, fiber/cordage, and loose stone. They no longer require billet or firewood from the later felling route.
- Exact Patchouli and Butchercraft config schemas and narrow upstream missing-model adapters remove known correction/model warnings.
- The runtime scanner now blocks config correction, generated showcase stages, missing models, mixin application failures, nonzero failed recipes, and EMI reload/search failures.

## Acceptance matrix

| Required gate | State |
|---|---|
| Fresh r4 provider import and main-menu scan | UNRUN |
| Fresh r4 key defaults with zero core-action conflicts | UNRUN |
| Fresh r4 four-item initial EMI index | UNRUN |
| In-world physical discovery causes immediate quest, stage, EMI, and tooltip refresh | UNRUN |
| Save/quit, wait, same-session rejoin, second disconnect without EMI reload failure | UNRUN |
| Final GameTests at the candidate source | PENDING RERUN |
| Complete survival route through first cast copper object and Age 1 reveal | UNRUN |
| Jungle, snowy, sparse/desert-edge, village, butchery/tanning, every-tree-shape, kiln/charcoal restart, copper, and transfer worlds | UNRUN |
| Fifty-seed start matrix | UNRUN |
| Exported dedicated-server restart and two-player reconciliation | UNRUN |
| Owner visual/gameplay acceptance | REQUIRED |

## Stop rule

Any r4 crash, startup correction, missing model/texture, core key conflict, initial EMI leak, relog-required reveal, disconnect error, route deadlock, data loss, duplication, or future-content bypass stops the route. Preserve its log/world as a reproducer, fix the root cause, and import a new uniquely named instance; do not repair the acceptance instance in place.
