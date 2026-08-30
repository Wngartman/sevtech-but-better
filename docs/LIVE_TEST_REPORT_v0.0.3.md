# v0.0.3 live test report

**Candidate status:** the bounded r5 fresh-client opening, live reveal, disconnect, and same-JVM rejoin smoke passed. The run was not a pristine acceptance playthrough, and the complete command-free survival route to Copper Dawn, the 50-seed matrix, dedicated server, and two-player acceptance have not passed. Do not describe this build as playable or milestone-complete.

## Evidence boundary

This report separates live observations from source or automated evidence:

- **LIVE PASS** means the behavior was observed in the named disposable Minecraft instance.
- **AUTOMATED PASS** means a repository, unit, GameTest, provider, or artifact check ran; it does not substitute for client play.
- **BLOCKED** means a live defect was reproduced and must be retested in a fresh build.
- **UNRUN** means no acceptance claim is made.

The disposable client evidence came from three independent imports:

- r3: `SBB-v0.0.3-Live-Verification-20260829-r3`, world `SBB-v0.0.3-Final-Smoke-20260829`, Survival/Normal/commands disabled/random seed;
- r4: `SBB-v0.0.3-Live-Verification-20260829-r4`, seed `202608290004`, Survival/Normal/commands and bonus chest disabled;
- r5: `SBB-v0.0.3-Live-Verification-20260830-r5`, world `SBB-v0.0.3-r5-Smoke-20260830`, seed `202608300005`, Survival/Normal/commands and bonus chest disabled, imported from MRPACK SHA-256 `b289b0353d5793b82c0f2757523058f61e9f074ea637afd0f77cde0cfb645dac`.

The failed r3/r4 instances are preserved as evidence. The later r4 diagnostic reopen was used only to identify leaked EMI stacks; it did not resume acceptance or convert r4 into a passing instance. The r5 world is preserved as limited developer smoke evidence. During pre-progression movement calibration a zombie killed the player; automation then temporarily used Peaceful difficulty and temporary movement/mouse bindings. The original Normal difficulty and all packaged controls/mouse settings were restored before the first save/quit, and their saved values were independently checked. This prevents calling r5 a pristine survival or owner-acceptance run, but it does not invalidate the command-free natural-resource pickup, stage transition, live EMI refresh, or persistence observations made afterward.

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

## r4 fresh-import smoke

| Check | Result | Exact observation |
|---|---|---|
| Exact fresh import | LIVE PASS | r4 was imported from the rebuilt MRPACK, not cloned from r3. Prelaunch inspection found no `options.txt` or saves, 18 authored stage TOMLs, no obsolete datapack stage path, 18 top-level JARs, and the pinned Minecraft 1.21.1 / NeoForge 21.1.249 stack. |
| Provider launch and authored content | LIVE PASS | The same client process reached the main menu and a fresh integrated-server world. ProgressiveStages loaded 18 definitions; FTB Quests loaded 8 chapters and 61 quests. |
| Clean key defaults | LIVE PASS | Controls showed Space for Jump, Right Bracket for Open Quests, Recenter unbound, Jade details on Keypad 3, 15 colliding FTB internal/editor actions unbound, and no red core-action conflict. Space jumped in-world and Right Bracket opened the quest UI. |
| Initial EMI | BLOCKED | Before any pickup, EMI showed exactly seven stacks: the intended quest book, stick, loose stone, and plant fiber plus source fluids water, lava, and milk. This failed the four-stack gate, so the route stopped. |
| First resource reveal | UNRUN | No resource pickup was accepted after the initial EMI failure. |
| Same-JVM save/rejoin | UNRUN | The smoke stopped at the EMI gate. r4 therefore supplies no rejoin or second-disconnect claim. |
| First disconnect | LIVE PASS, limited | The failed world was saved and returned to title cleanly. No post-disconnect ProgressiveStages/EMI reload failure appeared in that first-run log. |
| Runtime scanner re-evaluation | AUTOMATED PASS | After narrowing three benign TRACE/DEBUG signatures, the preserved first-run `latest.log` and `debug.log` scanned 4,696 lines with zero findings. The exclusions do not suppress config correction, Mixin application failure, recipe failure, missing model, or EMI bake errors. |
| Diagnostic identification | DIAGNOSTIC ONLY | A later controlled reopen hovered the three unexpected stacks and identified `minecraft:water`, `minecraft:lava`, and NeoForge/KubeJS source fluid `minecraft:milk`. The diagnostic was closed normally and is not acceptance evidence. |

## r4 screenshots

| File | SHA-256 | Meaning |
|---|---|---|
| `live-feedback/v0.0.3/keybind-jump-r4.png` | `8ec3c4a21b146e6c927a8eadd3d28214326bfff2c53cb9a06ae04361b0d4d6ae` | Space is the clean Jump binding. |
| `live-feedback/v0.0.3/keybind-quests-r4.png` | `a5f69ec4d04584604b935d5fbc362ac2bd4b685cf1aa0049cf5e191408ff444e` | Right Bracket is the clean Open Quests binding. |
| `live-feedback/v0.0.3/initial-emi-r4-blocker.png` | `aa796ac9662ad24223bf21626ffca0e42ef03bd6c210a33791331cad56ab2982` | The intended four entries plus water, lava, and milk; this is the r4 stop condition. |

## r5 fresh-import opening, reveal, and rejoin smoke

| Check | Result | Exact observation |
|---|---|---|
| Exact fresh import | LIVE PASS | Prism imported the final MRPACK into a uniquely named instance. Before launch there was no `options.txt` or save, the pack had 18 authored stage definitions, 18 top-level JARs, all 17 provider references matched their SHA-512 locks, and the core/config bytes matched the export. |
| Provider launch and authored content | LIVE PASS | One client JVM reached the main menu and a new integrated-server world. ProgressiveStages cached 18 definitions and FTB Quests loaded 8 chapters / 61 quests. |
| Packaged controls | LIVE PASS | Space jumped, Right Bracket opened FTB Quests, Recenter remained unbound, and the opening quest graph rendered. After the temporary automation changes, saved settings were restored to Normal, auto-jump off, sensitivity 100%, raw input on, Attack/Destroy Left Button, Back S, Jump Space, Quests Right Bracket, and Jade details Keypad 3. |
| Initial EMI | LIVE PASS | Before progression EMI showed exactly four entries: `minecraft:stick`, `ftbquests:book`, `sbb_core:loose_stone`, and `sbb_core:plant_fiber`. Water, lava, milk, and future content were absent. |
| Natural resource proof | LIVE PASS, limited | A read-only region scan found 337 loose stones in 2,281 decoded chunks. The picked block at `(96,71,-493)` faced east; the fallback seeder only creates north-facing stones, so this was naturally generated. It was collected through the normal right-click interaction with no command, creative mode, or file edit. |
| First-resource progression | LIVE PASS | The pickup completed `Read the Ground`, recorded `read_the_land`, and produced client stages exactly `[sbb:awakened, sbb:stone_knowledge]`. The quest toast appeared immediately and the next visible quest node was revealed. |
| Live EMI reveal | LIVE PASS | The in-world stage change triggered one successful 120 ms EMI reload. Locked types changed from 1,608 to 1,606 and 3,412 recipes baked. EMI then showed exactly six entries: the opening four plus loose flint and sharp flake; no relog was needed. |
| First disconnect | LIVE PASS | The world saved at Normal with restored settings. The integrated server stopped cleanly. No stage/reload/error/null/plugin/bake marker appeared after disconnect. |
| Same-JVM rejoin | LIVE PASS | The same client process reopened the same save. Stages persisted exactly as awakened + stone knowledge, the completed quest and loose-stone inventory persisted, and EMI rebuilt in 48 ms with 3,412 recipes and the same six entries. |
| Second disconnect and exit | LIVE PASS | The world saved and stopped a second time, then the client exited normally. No acceptance claim extends beyond this opening transition. |
| Final log/runtime audit | AUTOMATED PASS over live evidence | One client bootstrap contained exactly two integrated-server starts, joins, disconnect clears, lost connections, and server stops. The final scanner passed `latest.log` + `debug.log` across 5,578 lines with zero ERROR/FATAL lines. Each post-disconnect segment contained zero stage/EMI reload and zero fatal/null/plugin/bake markers. KubeJS finished with 5/5 server scripts, 3 recipes added, 397 removed, and 0 failed. Final log SHA-256 values are `b831bec9c5dd836a6c39efc7077a32e6e6b422db23287c4043cf2fc11d7e58a7` (`latest.log`) and `0f85b4ea6e3942b711c973554b4be7d4d0607c7d74eba71764039539af8ac9a2` (`debug.log`). |
| Pristine survival acceptance | UNRUN | The pre-progression death and temporary automation settings make r5 developer smoke, not a clean no-death owner route. No later Stone Age milestone was attempted. |

## r5 screenshots

| File | SHA-256 | Meaning |
|---|---|---|
| `live-feedback/v0.0.3/initial-quest-graph-r5.png` | `2243b1607a0fc165c3a00c8bf957b3f2e47512016d8034bc755be0a4215ace5b` | Fresh opening quest graph. |
| `live-feedback/v0.0.3/initial-emi-r5.png` | `9aa419d190c0bd820920b8cd08d0ff6f2be92712f4d04cecae565c88dc558b65` | Exact four-entry spawn index; r4's fluids are gone. |
| `live-feedback/v0.0.3/stone-knowledge-toast-r5.png` | `3b522c5ed296ca1bd308c270ba2689a4395ddfe9cfbc93b00ceeb97fac44406d` | Natural pickup and immediate Stone Knowledge toast. |
| `live-feedback/v0.0.3/revealed-emi-r5.png` | `59fd261b29bafb45f124c9a6af4316576fab587e887974fc6a3f1ea1e041b97c` | Exact six-entry in-session reveal. |
| `live-feedback/v0.0.3/completed-stone-quest-r5.png` | `7b3805df7e9cfae33f680dbfa3cc0ac0aa2c3f09d1bdec7075120beb4379023a` | Completed loose-stone quest and newly revealed direct successor. |
| `live-feedback/v0.0.3/rejoined-emi-r5.png` | `6d91858411ab910039f8d92056ca782009e89f6b7e82bfbb9e7b84a6009bf27e` | Same six-entry EMI index after same-JVM rejoin. |
| `live-feedback/v0.0.3/rejoined-quest-r5.png` | `56140f49e378fe8da02d1390aaf9f8938800a7948e14a4e2cf3c44af1a82ae75` | Completed quest state persisted after rejoin. |

## Source changes exercised by r5

- ProgressiveStages stages moved to its native `config/progressivestages/stages` loader path; 18 authored TOMLs now include a post-night `sbb:night_knowledge` token.
- The never-granted future stage owns `all:*`; exact current-slice carveouts leave only `ftbquests:book`, `minecraft:stick`, `sbb_core:loose_stone`, and `sbb_core:plant_fiber` visible at spawn.
- Deterministic configured-item snapshots cover spawn and every access stage. They remain bounded static contracts; r5 additionally proved the actual runtime registry index at spawn and after the first discovery/rejoin only.
- The bedroll is hidden until the full-night proof and checks that proof before changing respawn position.
- The first hearth and friction firestarter use gathered branches, fiber/cordage, and loose stone. They no longer require billet or firewood from the later felling route.
- Exact Patchouli and Butchercraft config schemas and narrow upstream missing-model adapters remove known correction/model warnings.
- The runtime scanner now blocks config correction, generated showcase stages, missing models, mixin application failures, nonzero failed recipes, and EMI reload/search failures while narrowly ignoring three known benign loader/debug diagnostics.
- The standard presentation-only `c:hidden_from_recipe_viewers` fluid tag now hides exactly water, lava, and milk. No ProgressiveStages fluid lock was added, because that would also alter buckets, flow, and submersion gameplay.
- The Packwiz-owned ProgressiveStages 3.0.3 config now ships in the exact CRLF form produced by that mod, with no custom leading comment. A regression test protects the clean-checkout/runtime byte contract.

## Acceptance matrix

| Required gate | State |
|---|---|
| Fresh r4 provider import and main-menu scan | LIVE PASS |
| Fresh r4 key defaults with zero core-action conflicts | LIVE PASS |
| Fresh r4 four-item initial EMI index | BLOCKED historical evidence: seven entries |
| Fresh r5 exact four-entry initial EMI index with no fluids | LIVE PASS |
| Natural loose-stone discovery causes immediate quest, stage, and EMI refresh | LIVE PASS, bounded to the first transition |
| Save/quit, same-JVM rejoin, persisted six-entry EMI and quest, second disconnect | LIVE PASS |
| Final source and documentation/evidence snapshot | AUTOMATED PASS: clean detached build/export, byte-identical artifacts, 15/15 GameTests, and final milestone-branch CI |
| Complete survival route through first cast copper object and Age 1 reveal | UNRUN |
| Jungle, snowy, sparse/desert-edge, village, butchery/tanning, every-tree-shape, kiln/charcoal restart, copper, and transfer worlds | UNRUN |
| Fifty-seed start matrix | UNRUN |
| Exported dedicated-server restart and two-player reconciliation | UNRUN |
| Owner visual/gameplay acceptance | REQUIRED |

## Disposition and next stop rule

r5 is retained as a passing bounded developer smoke with a non-pristine automation caveat. The next owner run must use a new r6-or-later uniquely named import and complete the command-free route rather than reuse r5. Any crash, startup correction, missing model/texture, core key conflict, initial EMI leak, relog-required reveal, disconnect error, route deadlock, data loss, duplication, or future-content bypass still stops that route. Preserve the failed log/world as a reproducer, fix the root cause, and import a new uniquely named instance; do not repair an acceptance instance in place.
