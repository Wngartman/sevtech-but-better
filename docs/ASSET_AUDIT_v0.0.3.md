# Asset audit — v0.0.3

Status: static current-tree inventory; live visual acceptance is open

Snapshot: source candidate `84b5b81` plus the intended current-milestone six-item original texture set

Inspected: 2026-08-30

## Classification

- **Accepted external asset**: referenced from Minecraft or an admitted dependency at runtime; not copied into this repository. “Accepted” here means ownership/provenance is acceptable, not that its presentation has passed gameplay.
- **Original final**: original SBB asset with completed live visual acceptance. There are **none** at this snapshot.
- **Original needs revision**: SBB-authored geometry or texture exists, but owner gameplay/rendering acceptance is incomplete.
- **Missing**: the intended presentation has no dedicated asset/renderer.
- **Placeholder**: a temporary proxy to another asset communicates type but not final identity.
- **Removed**: intentionally absent from the active design.

Static JSON validity, compilation, or a registered GameTest does not prove what a player sees. The 0.0.3 visual gate requires an owner-run client/world pass at representative camera angles, lighting, biomes, GUI scales, and multiplayer state.

The current milestone tree contains 72 JSON resources plus six bundled PNGs: 58 models (20 block and 38 item), six original 16×16 RGBA item textures, no OGG/MCMETA file, and six non-Minecraft item-texture references. Thirteen block models contain SBB-authored element geometry; seven block models are vanilla-parent proxies. The item set comprises 26 vanilla-texture proxies, six original-texture models, five models inheriting SBB block models, and the authored bedroll geometry. `LICENSE-NOTICE.md` grants no repository-wide reuse license, so “tracked SBB-authored JSON geometry,” “current SBB asset candidate,” and “Minecraft texture proxy” are the accurate ownership labels; this audit does not grant reuse rights.

## Ownership summary

| Surface | Current owner | Asset status | Static evidence | Required live decision |
|---|---|---|---|---|
| Ground resource geometry and interaction | `sbb_core` | **Original needs revision** | `GroundResourceBlock` defines non-colliding, facing-aware profiles; committed blockstates rotate models north/east/south/west. | Confirm outline matches visible geometry, pickup target is forgiving without a full-block footprint, random facing is visible after save/reload, no z-fighting, and each object reads at ordinary FOV. |
| Ground resource textures | Minecraft resource references | **Accepted external asset / placeholder presentation** | Loose stone uses cobblestone, flint uses deepslate, clay uses clay, branch uses stripped oak, and tuft uses short grass. No copied Minecraft PNGs exist. | Decide which proxies are visually coherent enough to retain; replace only where object identity is ambiguous. |
| Opening item icons | Mostly Minecraft resource references | **Placeholder** | 26 item models still point to vanilla item textures; five inherit SBB block models. | Check inventory identity at small GUI scale, EMI, held views, drops, and color-blind/low-contrast cases. |
| Fiber, edge, knife, cordage, and vessel icons | `sbb_core`, intended current-milestone candidates | **Original needs revision** | Six models point at bundled 16×16 RGBA textures: plant fiber `9a6d4710…9286c`, sharp flake `55c9eb9d…35f32`, hafted knife `1c03c31a…40e3ee`, cordage `32a7a6f6…bdee5e`, unfired vessel `f0586ea4…7dd9`, and fired vessel `ff8c6e79…df7d2b` (SHA-256). The targeted namespace/signature/dimension/RGBA regression test passes for all six. | Static presence and format tests do not prove in-client rendering. Retain as original candidates pending owner inventory/hand/drop/EMI/quest-icon visual acceptance. |
| Bedroll | `sbb_core` | **Original needs revision** | The committed item model is a three-element rolled white-wool form with two brown-wool straps; it references Minecraft textures. It has no placed block/entity model. | Confirm first-person/third-person/item-frame/drop transforms and that players understand it sets spawn but cannot skip night. |
| Carcass and hook presentation | `sbb_core` item plus admitted Butchercraft/Tannery dependency | **Missing SBB carcass presentation / accepted external native assets, runtime-unverified** | SBB carcass is a flat `rabbit_hide` proxy and has no entity renderer. Butchercraft supplies native meat-hook/carcass renderers and species assets through its JAR, while the pack also defines a generic SBB hook recipe/loot route. No third-party art is copied here. | Establish one owner in live play. Verify native species rendering, hanging orientation, processing animation/state, duplicate drops, Tannery hide replacement, multiplayer sync, and resource reload; remove the generic proxy route if the native path wins. |
| Sounds | Minecraft sound events | **Accepted external asset / placeholder sound design** | No `sounds.json` or custom audio files exist. Ground pickup, knapping, felling, stump work, ignition, grinding, kiln/vessel, and hearth feedback call vanilla sound events. | Check audibility, repetition, attenuation, multiplayer duplication, semantic match, and whether any signature action needs original sound. |
| Particles | none dedicated | **Missing** | No SBB particle registration, particle JSON, texture, or `ParticleTypes` emission was found. Block model `particle` keys only select break/inventory particles from referenced textures. | Decide whether knapping chips, felling progress, hearth failure/success, kiln state, or ground pickup needs restrained feedback. Avoid particles that leak hidden state. |
| Story/quest imagery | FTB Quests/Patchouli plus item icons | **Placeholder / accepted external framework assets** | The current SBB asset namespace contains no quest illustrations or journal images. Quest icons therefore depend on item/block icons and admitted UI frameworks. | Verify every visible quest icon, locked silhouette, journal page, missing-texture fallback, and information-hiding state in the real client. |
| Tooltips and translations | `sbb_core` language JSON plus framework UI | **Original needs revision** | `assets/sbb_core/lang/en_us.json` names items/blocks and includes bedroll/carcass/interaction feedback; no alternate locale exists. | Check clipping, action-bar timing, controller/keyboard instructions, consistency with FTB Quests, and that text does not expose locked future systems. |

## Ground resources

The ground resources are blocks, not item entities. This is a deliberate current-tree ownership choice: placement and generated state persist as ordinary block state, while an empty-hand use gives the configured item(s), removes the block, plays the vanilla pickup sound, and records milestones server-side.

| Object | Authored model / outline | Texture source | Pickup route | Audit status |
|---|---|---|---|---|
| Loose stone | Three small boxes: `[2,0,3→7,2,8]`, `[8,0,7→14,3,13]`, `[5,0,11→9,2,15]`; matching three-element JSON; item inherits the block model | Minecraft cobblestone | One `sbb_core:loose_stone` | **Original needs revision**; r5 proved natural east-facing generation, pickup, and low item presentation in hotbar/EMI, but representative outline/render/lighting/rotation and world-object reload acceptance remain required. |
| Loose flint | Two shallow boxes, 1–2 pixels tall; two-element JSON | Minecraft deepslate | One `sbb_core:loose_flint` | **Original needs revision / placeholder texture**; distinguishability from loose stone is a live gate. |
| Fallen branch | One narrow `14×2×2` horizontal box; one-element JSON rotates with facing | Minecraft stripped-oak log | Two vanilla sticks | **Original needs revision**; shape is bounded rather than full-width, but scale, end-grain, rotation, and “branch not beam” readability need gameplay review. |
| Fiber tuft | `10×9×10` selection profile; crossed two-plane cutout model rotates with facing | Minecraft short grass | Two `sbb_core:plant_fiber` plus two `sbb_core:wild_roots` | **Original needs revision / placeholder texture**; must remain recognizable across biome grass tints and must not masquerade as ordinary grass. |
| Clay lump | Two small boxes, 2–3 pixels tall; two-element JSON | Minecraft clay | Two vanilla clay balls | **Original needs revision / placeholder texture**; confirm wet-bank visibility without looking like a full clay block. |

Committed worldgen configured features use four equally weighted facing states for all five objects, and the blockstates rotate the corresponding model. Commit `949411e` adds GameTest coverage for facing placement/reload. This audit ran no tests. The current headless rerun recorded SBB Core 0.0.3-prealpha, loaded 18 stage definitions, and passed all 15 required GameTests with no config-correction warning. The invalid sixteenth stage-sync mock was removed because a GameTest mock player cannot negotiate ProgressiveStages client payloads. That clean headless result proves the exercised server contracts, not client rendering.

The limited r5 client smoke naturally encountered an east-facing worldgen loose stone, picked it up, and displayed the low pebble item in the hotbar, quest UI, and exact six-entry EMI view after the live stage reload. This is useful behavior evidence, but not asset acceptance: the run included an automation-calibration death and temporary settings that were later restored, and it did not exercise the representative lighting, rotation, outline, GUI-scale, held/drop, or multiplayer matrix.

### Fiber and biome route

`fiber_tuft` is added at `vegetal_decoration` to `#sbb_core:fiber_tufts`; that tag currently includes all `#minecraft:is_overworld` biomes. Its placed feature applies count `2`, rarity chance `2`, in-square placement, `MOTION_BLOCKING_NO_LEAVES`, survival filtering, and biome filtering. The spawn safety seeder also attempts one recoverable tuft near shared spawn and only scans already-loaded spawn chunks. Static implications:

- the route is broad rather than biome-authored;
- the same green short-grass proxy is exposed to snow, sand, badlands, shore, mountain, swamp, and forest palettes;
- the tuft yields both fiber and roots, so its visual language must plausibly communicate a harvestable mixed plant;
- the 50-seed spawn audit and representative-biome visual pass remain required before acceptance.

## Other custom geometry

| Group | Current implementation | Status and risk |
|---|---|---|
| Knapping surface | Three staged SBB-authored low stone models using deepslate texture; Java outline is `12×2×12` | **Original needs revision.** Confirm stage transitions, held percussor alignment, hit feedback, multiplayer update, and that the model never exposes a future pattern. |
| Felling log | Four stage models using oak/stripped-oak textures; vanilla wood-hit feedback | **Original needs revision.** Confirm direction, notch readability, partial-work persistence, custom log palettes, drops, and cooperative-player feedback. |
| Processing stump | Three cut-state models with state-specific outlines and stripped-oak texture | **Original needs revision.** Confirm cuts are legible without looking like missing geometry and that hit target changes do not frustrate interaction. |
| Bedroll item | Rolled three-element model using white/brown wool | **Original needs revision.** There is intentionally no proper-bed/night-skip implication in code, but the art has no placed-world state. |
| Fish trap, woven basket, pit kiln, high-heat kiln, sealed hearth marker | Custom model JSON assembled from Minecraft texture references | **Original needs revision / proxy textures.** Shapes and textures are static candidates only; capacity/state readability, collision, world blending, and interaction faces require live review. |

## Proxy item register

These are deliberate current placeholders, not final original art:

| Vanilla visual proxy | SBB items using it |
|---|---|
| Paper/book/stick | bark; field journal; firestarter, firewood, wood billet |
| Flint/stone tools | handstone, loose flint; primitive axe, stone adze, stone hammer |
| Clay/brick/flower pot | unfired crucible, unfired mold; casting mold; fired crucible |
| Copper | copper sample; copper bead and prepared copper |
| Food | prepared/roasted roots; prepared fish; raw cut meat; cooked meat and dried meat |
| Hide | carcass and treated hide |

The block-item models for loose stone, fish trap, pit kiln, high-heat kiln, and woven basket reuse their SBB block model rather than a flat vanilla icon. This improves ownership consistency statically, but still needs GUI/held/drop inspection.

## Remaining live visual gates

1. Launch the exact owner candidate in a clean 1.21.1 NeoForge client and verify there are no missing-model purple/black cubes or missing translations.
2. Inspect loose stone, flint, branch, tuft, and clay at dawn/noon/night, rain/snow, four rotations, FOV extremes, and common shader-free graphics settings; compare selection outline to visible geometry.
3. Save, quit, reload, and revisit generated and player-placed ground resources. Verify facing and model state; then repeat with two players observing the same pickup.
4. Run representative biome and 50-seed spawn matrices. The compiled `/sbb audit spawn` contract is useful static instrumentation, not evidence that the worlds were run.
5. Verify every item in inventory, hotbar, ground drop, hand, item frame, EMI, FTB Quests, and Patchouli. Pay special attention to the remaining vanilla proxies and the six original-texture candidate icons.
6. Choose one carcass presentation. Exercise cow/pig/sheep/chicken/rabbit death, species hook, knife processing, Tannery scraping/tanning, duplicate-drop detection, reload, and multiplayer.
7. Review sound spam, distance, and duplicate playback; decide whether restrained custom particles or sounds materially improve feedback without leaking knowledge.
8. Capture screenshots for all accepted states before changing any status to **Original final**.

## Evidence limits

- Asset classification remains a static inventory. The limited r5 observations do not accept rendering, animation, sound, collision feel, spawn density, biome fit, or multiplayer synchronization.
- Snapshot source includes facing-aware ground models and a registered GameTest. The latest 15/15 headless run passed, and r5 supplies limited loose-stone/hotbar/quest/EMI images; the representative client visual matrix remains open.
- The six bundled PNG/model candidates have exact hashes and pass their targeted static regression test; live visual acceptance remains open.
- Third-party visual assets remain inside their provider JARs under their own licenses. This repository should reference those dependencies rather than copy their art.
