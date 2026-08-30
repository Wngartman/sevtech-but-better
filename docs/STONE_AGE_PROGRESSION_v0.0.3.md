# Stone Age progression — v0.0.3

The machine-readable authority remains `progression-spec/stone-age-v0.0.2.json`; its filename and deterministic quest IDs stay stable across this polish milestone. `sbb_core` is the sole civilization authority. FTB Quests presents evidence and narrative, FTB Teams supplies team identity, and ProgressiveStages projects replaceable access tokens for enforcement and EMI hiding.

## Player route

| Chapter | Nodes | Required arc |
|---|---:|---|
| Before the First Fire | 16 | Read nearby ground resources, shape a first edge, make cordage and a knife, secure food, and prepare fire. |
| The First Night | 4 | Cook, survive the unslept opening night, and establish a return point. |
| Wood and Shelter | 10 | Haft an axe, fell and process a tree, make stone-working tools, storage, and a covered hearth. |
| Clay and Hearthcraft | 6 | Find clay, form vessels, pit-fire them, and make batch cooking durable. |
| A Place to Live | 5 | Preserve food, work hides, store supplies, sustain the table, and earn reliable sleep. |
| Charcoal and Copper | 9 | Build sealed charcoal heat, prospect, crush stone, form crucible/mold, cast copper, and reveal Age 1. |
| Ways of Knowing | 6 | Optional practice branches deepen knapping, fire, tool, kiln, ore, and pottery knowledge without gating the main route. |
| Echoes | 5 | Invisible discovery-led village and buried-history stories; these do not advertise themselves before their world evidence exists. |

Total: 61 quests across eight chapters, with no chapter larger than 16 nodes.

## Visibility contract

- Ordinary chapters use FTB Quests' supported `hide_quest_until_deps_complete` and `hide_quest_details_until_startable` fields.
- A future node must have no drawable button and no inspectable details until its direct dependency condition is satisfied; hiding details alone is insufficient because alternate click paths exist.
- Story quests are individually `invisible` and hide dependent lines. The story chapter is not permanently hidden, so discoveries may reveal it normally.
- Every advancement task supplies its own objective icon. Its trigger advancement stays display-less, preventing the wheat fallback glyph and a second advancement/toast tree.
- Dependency lines remain available only between buttons that are actually drawn. Cross-chapter links cannot leak a future button in the active panel.

## Access and EMI contract

Seventeen ProgressiveStages definitions mirror physical knowledge states from Awakened through Age 1 Dawn, plus one hidden future controlled-heat state. All access stages are hidden, use generic lock text, suppress stage descriptions/tooltips, and cannot become a second progression authority.

Microstage locks cover both items and their relevant recipes. Settlement-owned plank, crafting-table, and proper-bed recipes live in Settlement's `locked_ids`; they are not permanently removed by KubeJS. ProgressiveStages may therefore hide them before knowledge, reload EMI after reconciliation, reveal them without a restart, and hide them again if revoked.

The complete 3.0.3 configuration is pinned at 150 scalar values. It disables the inventory map button, stage-name tooltips/highlights, locked-recipe display, and creative-bypass popup while retaining a project-isolated development bypass for diagnostic worlds. A startup correction warning is a release failure.

## Causal spine

1. Visible loose resources solve empty hands.
2. A shaped edge makes binding and a hafted knife possible.
3. Prepared food and deliberate fire solve immediate hunger.
4. Surviving the first night makes a return point meaningful.
5. A hafted axe and staged felling turn one tree into distinct useful materials.
6. Covered heat and stone-working tools support clay and durable vessels.
7. Preserved food, hidework, storage, and sustainable supply turn camp into home and permit normal sleep.
8. Sealed low-oxygen fire creates charcoal; hotter controlled heat exposes the copper problem.
9. Prospecting, crushing, crucible, mold, and casting produce the first copper object.
10. The physical copper proof projects Age 1 Dawn. No Age 1 content is implemented by this milestone.

## Bypass boundary

Vanilla recipe shortcuts, ready-food smelting/campfires, structure/village loot, premature beds, broad tags, unknown transfer principals, and out-of-order possession are denied or replaced at their owning boundary. Receiving a legitimate branch or fiber through a real inventory transfer may record the same physical observation as gathering it; unrelated rods/plants cannot. The static policy suite currently contains 72 explicit bypass assertions, but automation/fake-player and two-player coverage remains subject to the live report.

## Evidence boundary

Generation determinism, schema/graph checks, 61 hidden task-trigger advancements, stage files, and policy assertions are `STATIC`. Real NeoForge GameTests cover server authority and reconciliation as recorded in `LIVE_TEST_REPORT_v0.0.3.md`. Fresh-client r5 evidence covers only the opening quest presentation, exact initial-four EMI boundary, natural stone pickup, immediate six-entry reveal, same-save persistence, and clean disconnect behavior. GUI-scale layout, the complete command-free route, multiplayer/restart matrices, and owner acceptance remain unverified; this document does not promote bounded smoke evidence into full gameplay acceptance.
