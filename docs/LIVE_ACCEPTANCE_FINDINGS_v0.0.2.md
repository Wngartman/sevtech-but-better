# Live acceptance findings — v0.0.2

These are owner-observed client defects in the v0.0.2 candidate. The five screenshots under `docs/live-feedback/v0.0.2/` are the evidence source. They prove the defect existed. Bounded r3-r5 developer evidence below distinguishes observed v0.0.3 behavior from the owner acceptance that still remains.

| Evidence | Observed defect | Root cause found in v0.0.3 work | v0.0.3 disposition | Required acceptance |
|---|---|---|---|---|
| `01-space-keybind-conflict.png` | Jump/Space is red because FTB Quests Recenter GUI also defaults to Space. | The pack shipped no supported clean-profile key defaults. | Default Options + Balm are exact-pinned; r4/r5 fresh imports showed Space for Jump, Recenter unbound, and Open Quests on Right Bracket. r5 temporary automation changes were fully restored. | Existing-profile preservation and owner Controls acceptance remain. |
| `02-awakened-empty-handed-writing.png` | The opening quest exposes `Problem:`, `Action:`, and `Unlock:` implementation prose; its task shows the wheat fallback glyph. | Generated copy was manifest-shaped, and advancement tasks had no explicit icon. | Natural prose rendered in r3, and explicit objective icons rendered in bounded r3/r5 client evidence. | Inspect at GUI scales 1–4 and grant owner visual acceptance. |
| `03-fallen-wood-writing.png` | Fallen Wood repeats the same template and uses the wheat fallback despite a relevant quest icon. | Same generator/task-icon defect. | The generator-wide fix gives all 61 tasks explicit icons; r5 proved the stone task completion/reveal path, not the Fallen Wood completed state. | Complete the resource step and inspect both incomplete/completed states. |
| `04-quest-graph-spaghetti.png` | One 61-node chapter produces crossings, unreadable scale, exposed future silhouettes, and many `?` task glyphs. | Every node lived in one chapter; dependency visibility used FTB defaults; task icons were implicit. | Bounded r3-r5 evidence shows the eight-chapter opening graph, dependency reveal, and persisted completed stone node. | Fresh-team lock-path tests, every chapter, and GUI scales 1–4 remain. |
| `05-loose-stone-model.png` | A dropped loose stone renders as an upright cobblestone card and its selection footprint reads like a full block. | The item inherited a generated vanilla cobblestone icon instead of the low block geometry. | r5 naturally generated and picked up an east-facing loose stone; its low pebble item appeared in the hotbar/EMI. This is limited behavior evidence, not model/outline acceptance. | Representative world/item render, outline, lighting, rotation, and reload screenshots remain. |

## Additional findings discovered during reproduction

- Sixteen legacy milestone advancements still carried public display/toast metadata, while the generated FTB task triggers were intentionally display-less.
- Patchouli enabled its own toasts and advancement tab, and eleven entries referenced those legacy public milestones.
- ProgressiveStages shipped a 17-value partial config against a 150-value 3.0.3 schema, causing correction at startup; access-stage descriptions/tooltips could leak internal names.
- Three Settlement recipes were permanently removed from the recipe viewer even though ProgressiveStages can hide and reveal them dynamically.
- Jungle starts lacked the intended branch-biome route, general vegetation did not award canonical fiber, and the spawn fallback was too sparse for a hard opening requirement.
- The plant-fiber inventory model reused wheat seeds; the bedroll referenced a model-special renderer as if it were a texture.

Those findings are covered by source fixes, automated checks, and the bounded developer observations above. r5 was not a pristine acceptance route because automation calibration included one zombie death and temporary settings that were later restored. Every row therefore remains `OWNER-UNVERIFIED`; the authoritative evidence boundary is `LIVE_TEST_REPORT_v0.0.3.md`.
