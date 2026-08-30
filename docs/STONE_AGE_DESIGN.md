# Stone Age Milestone Design

**Milestone:** `0.0.2-prealpha` · Age 0 — Stone and Flame

**Evidence snapshot:** 2026-08-29
**Acceptance state:** generated and statically validated candidate; no gameplay acceptance

## Purpose

The Stone Age should turn an empty-handed spawn into a reproducible settlement and one cast copper proof. Each required step solves a pressure the player has already encountered. Optional, mastery, and story branches add knowledge or convenience; they never gate Copper Dawn.

The authored graph is [`progression-spec/stone-age-v0.0.2.json`](../progression-spec/stone-age-v0.0.2.json). It generates 61 FTB Quests nodes and 17 ProgressiveStages access-stage definitions. Generation and schema checks prove deterministic structure, not that Minecraft loaded the files or that every referenced physical system works.

## Authority contract

- `sbb_core` is the only authority for physical milestones and civilization state.
- ProgressiveStages stores rebuildable access tokens projected from `sbb_core`; it cannot originate a milestone.
- FTB Teams identifies which players share projected tokens. It is not a second civilization database.
- FTB Quests is the canonical map and explanation surface. Advancement tasks observe first-party milestone evidence; quest completion is not authority.
- EMI, Patchouli, Jade, KubeJS, and LootJS are presentation or adapter surfaces. A hidden recipe or completed quest never substitutes for a server-side decision.

See [ADR-0006](decisions/ADR-0006-progression-authority-and-projection.md).

## Required capability chain

```text
Awakened
├─ read loose stone ─ shape an edge ─┐
├─ collect fallen wood ───────────────┼─ haft knife ─ choose one food route
└─ collect fiber ─ twist cordage ─────┘                └─ protected hearth
                                                               └─ cooked meal
                                                                   └─ Hungry Night
                                                                       └─ bedroll

edge + cordage + fallen wood
└─ hatchet ─ first tree ─ working stump ─ wood products
                                      ├─ woven storage
                                      ├─ hearth under cover
                                      └─ stone tools ─ grind/crush
                                                            └─ clay
                                                                └─ vessel
                                                                    └─ pit kiln
                                                                        └─ fired vessel
                                                                            ├─ batch food ─ preservation ─ sustainable food ─ proper bed
                                                                            └─ charcoal pit ─ charcoal ─ high heat ─ prospect ─ prepare copper
                                                                                                                  └─ crucible + mold ─ first metal

proper bed + first metal ─ Copper Dawn
```

The fishing, forage, and hunt nodes are authored alternatives. The player needs one legitimate route, not all three. Butchercraft `2.6.5` and Butchercraft: Tannery’s provider `1.0.3` file are statically admitted for narrow carcass, meat-hook, and tanning seams. This is not compatibility proof: client boot, drop replacement, rendering, duplication resistance, tanning, recipes, hostility, and multiplayer remain mandatory owner tests. Tannery’s embedded mod metadata reports `1.0.2`, a known mismatch with the provider version.

## Design invariants

1. Standing logs cannot be harvested bare-handed.
2. A sharp edge is shaped in-world before hafted tools exist.
3. Logs become specialized outputs through deliberate processing; vanilla instant planks cannot replace this teaching step.
4. At least two food routes should be viable in an ordinary region, while only one is mandatory.
5. The first meal requires an authored food plus a player-established hearth; found food or village fire must not award causality.
6. A bedroll sets respawn but cannot skip night. A proper bed requires a stable settlement and controlled heat.
7. Pottery, charcoal, high heat, prospecting, and casting are physical processes, not quest-button rewards.
8. Copper Dawn proves one reproducible chain. It must not expose iron, furnaces, Age 1 machinery, or the hidden Controlled Heat placeholder.
9. Optional expertise may improve information or handling, never advance civilization state.
10. Unknown acquisition, automation, or transfer principals fail closed in the design. Current runtime interception is narrower and is listed in [Known Limitations](KNOWN_LIMITATIONS_v0.0.2.md).

## Implementation evidence boundary

At source/artifact commit `bcc827d`, the Java 21 build passed with 81 JUnit tests across 21 suites and no failures, errors, or skips. Repository, Rhino, generated-content, progression-policy, pack-content, provider, deterministic double-build, and artifact-inspection checks also passed. The generated-content result covers 81 deterministic files, 61 quest nodes, 17 access stages, 61 hidden advancements, and 52 bypass assertions with no unresolved references. Twelve GameTests compile-register but were not executed.

The authority model, visible ground resources, physical knapping, size-scaled felling, stump processing, handstone, stone hammer, fire ignition, food evidence, shelter, woven storage, reactive livestock, copper casting, and sparse sealed-hearth story site are therefore **compiled/static candidates**, not accepted gameplay. The story site is one `sbb_core:sealed_hearth_marker` block pile configured at one attempt per 192 chunks, not a full ruin complex; its generation, rendering, interaction, coordinate recording, and reload behavior are unverified.

No current evidence proves:

- a clean client launch with the final 15 locked third-party files;
- that every one of the 61 nodes can complete through live events;
- physical-model clarity, timing, sound, collision, drops, or recovery;
- live FTB Quests → advancement → `sbb_core` → ProgressiveStages synchronization;
- live EMI refresh after token changes;
- restart, reconnect, or two-player consistency;
- a complete village, hunting, structure, or automation boundary.

The compiled read-only `/sbb audit spawn` command can report the current world-spawn radius without loading extra chunks, and the fallback tuft’s source contract now supplies 2 fiber plus 2 knife-gated wild roots. The required 50-world audit was not run; command compilation and fallback source shape are not seed, rendering, pickup, or route evidence.

## Exit gate

The milestone exits only when the owner returns the evidence packet required by [Manual Test Handoff](MANUAL_TEST_HANDOFF_v0.0.2.md), and every blocking criterion in [Manual Test Results](MANUAL_TEST_RESULTS_v0.0.2.md) is marked from observed behavior. Static validation alone cannot accept the milestone.
