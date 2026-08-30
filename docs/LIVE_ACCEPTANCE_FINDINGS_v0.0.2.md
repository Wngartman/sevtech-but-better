# Live acceptance findings — v0.0.2

These are owner-observed client defects in the v0.0.2 candidate. The five screenshots under `docs/live-feedback/v0.0.2/` are the evidence source. They prove the defect existed; they do not prove a v0.0.3 fix.

| Evidence | Observed defect | Root cause found in v0.0.3 work | v0.0.3 disposition | Required acceptance |
|---|---|---|---|---|
| `01-space-keybind-conflict.png` | Jump/Space is red because FTB Quests Recenter GUI also defaults to Space. | The pack shipped no supported clean-profile key defaults. | Default Options + Balm are exact-pinned; new profiles set Jump to Space, Recenter unbound, and Open Quests to Right Bracket. | Fresh import plus existing-profile preservation check in Controls. |
| `02-awakened-empty-handed-writing.png` | The opening quest exposes `Problem:`, `Action:`, and `Unlock:` implementation prose; its task shows the wheat fallback glyph. | Generated copy was manifest-shaped, and advancement tasks had no explicit icon. | Natural prose generation and an explicit task icon matching each quest objective. | Inspect the opened quest at normal GUI scales and confirm no fallback icon. |
| `03-fallen-wood-writing.png` | Fallen Wood repeats the same template and uses the wheat fallback despite a relevant quest icon. | Same generator/task-icon defect. | Same generator-wide fix; all 61 task icons are explicit. | Complete the resource step and inspect both incomplete/completed states. |
| `04-quest-graph-spaghetti.png` | One 61-node chapter produces crossings, unreadable scale, exposed future silhouettes, and many `?` task glyphs. | Every node lived in one chapter; dependency visibility used FTB defaults; task icons were implicit. | Eight short chapters, at most 16 nodes each, dependency-complete node hiding, details hiding, invisible story nodes, and explicit task icons. | Fresh-team visibility test, left/right-click lock test, and screenshots at GUI scales 1–4. |
| `05-loose-stone-model.png` | A dropped loose stone renders as an upright cobblestone card and its selection footprint reads like a full block. | The item inherited a generated vanilla cobblestone icon instead of the low block geometry. | Dropped item now inherits the <=3/16-high pebble model; block facing and selection state are persistent. | World/item render and outline screenshot in the clean client. |

## Additional findings discovered during reproduction

- Sixteen legacy milestone advancements still carried public display/toast metadata, while the generated FTB task triggers were intentionally display-less.
- Patchouli enabled its own toasts and advancement tab, and eleven entries referenced those legacy public milestones.
- ProgressiveStages shipped a 17-value partial config against a 150-value 3.0.3 schema, causing correction at startup; access-stage descriptions/tooltips could leak internal names.
- Three Settlement recipes were permanently removed from the recipe viewer even though ProgressiveStages can hide and reveal them dynamically.
- Jungle starts lacked the intended branch-biome route, general vegetation did not award canonical fiber, and the spawn fallback was too sparse for a hard opening requirement.
- The plant-fiber inventory model reused wheat seeds; the bedroll referenced a model-special renderer as if it were a texture.

Those findings are covered by source fixes and automated checks, but each player-visible result remains `OWNER-UNVERIFIED` until the v0.0.3 clean-client evidence is recorded in `LIVE_TEST_REPORT_v0.0.3.md`.
