# Packwiz pack

This directory is the Minecraft 1.21.1 / NeoForge 21.1.249 Packwiz source for the `0.0.4-prealpha` Primitive Foundation candidate. Third-party JARs are not committed or bundled; provider metadata supplies files at installation time.

> [!IMPORTANT]
> Exact-current automation passes 122/122 (core 47 across 16 suites, pack 70, GameTests 5). The stale 22-test v0.0.1 later-age progression-spec contract is retired and excluded. Deterministic outputs must be identified from the repository-root `dist/SHA256SUMS.txt`; artifact hashes are intentionally not embedded in this indexed file. Exact-output live route, 20 starts, multiplayer, and owner acceptance remain open. Existing v0.0.3 and pre-final-refresh runtime evidence is historical.

## Binding ownership rule

Implement generic mechanics in this order: focused mod; mod plus config/datapack/KubeJS; mod plus thin `sbb_core` adapter; custom only when no suitable focused mod exists. `sbb_core` remains the sole civilization/milestone authority and owns state, evidence, stage projection, reconciliation, story, diagnostics, migrations, leak protection, and unique gaps—not duplicate primitive content.

## Primitive providers selected in source

| Provider | Exact version | Authoritative role | Pack/SBB seam |
|---|---|---|---|
| This Rocks! (Forge) | `1.8.0` | Natural ground rocks and fallen sticks | Compact selection-shape mixins, narrowed configured/placed worldgen, evidence mapping, and a target that admits air or thin snow at the provider's native heightmap cell; provider `SimpleBlockFeature`/`canSurvive` placement authority remains intact |
| Simple Knapping | `1.1.0` | Physical tool-head shaping | Admitted flint type, count-one patterns, and stage-aware active pattern gate |
| Primitive Start | `1.0.0` | Plant fiber, twine, flint knife, flint hatchet | Shortcut recipes replaced by canonical knapping/hafting seams; vegetation/evidence bridge |
| Build Your Campfire | `2.2.0+1.21.1-neoforge` | Physical first campfire and primitive ignition | Shortcut recipes removed; provenance/ignition evidence observed |
| HT's TreeChop | `0.19.3` | Standing-tree felling | Canonical hatchet whitelist, one-charge durability/evidence bridge |
| Butchercraft | `2.6.5` | Species carcasses, hooks, cuts, butchery | Primitive data recipes and evidence bridge |
| Butchercraft: Tannery | provider `1.0.3`, embedded `1.0.2` | Pinned disabled dependency only | All recipes disabled; version mismatch remains explicit; any hide-processing route requires separate admission and live testing |
| Friendly or Not | `1.0.4` | Adult cow/pig retaliation | Species filter; duplicate Butchercraft angry goals narrowly suppressed |
| Thief | `1.2.4` | Low-level stealing, witness, and vanilla reputation | `sbb_core` retains civilization-scale interpretation only |

Every interaction above remains integrated-runtime unverified. See [`../docs/MOD_FIRST_AUDIT_v0.0.4.md`](../docs/MOD_FIRST_AUDIT_v0.0.4.md).

## Foundation stack

- EMI `1.1.24+1.21.1+neoforge` — recipe/item viewer.
- Default Options `21.1.8+neoforge-1.21.1` and Balm `21.0.65+neoforge-1.21.1` — clean-instance defaults.
- ProgressiveStages `3.0.3` — rebuildable access-token/enforcement/viewer projection, never civilization authority.
- Architectury API `13.0.11+neoforge`, FTB Library `2101.1.35`, FTB Teams `2101.1.11`, and FTB Quests `2101.1.34` — quest UI/team stack and libraries.
- FerriteCore `7.0.3-neoforge` and ModernFix `5.27.20+mc1.21.1` — runtime foundation.
- Rhino `2101.2.7-build.85+Rhino-1.21`, KubeJS `2101.7.2-build.368`, and LootJS `1.21.1-3.7.0+neoforge` — narrow data/recipe/loot integration.
- Jade `15.10.6+neoforge` and Patchouli `1.21.1-93-neoforge` — presentation surfaces.
- The pack owns `config/jade/plugins.json`; ProgressiveStages `stage_lock` and `stage_lock_entity` are both `false` after live testing exposed that integration as a duplicate enforcement blocker. Jade remains presentation only; fresh exact-export route retest is pending.

Exact provider identity, hashes, environments, and purposes belong in `runtime-mods.lock.json`; exact license/dependency posture belongs in [`../docs/DEPENDENCY_LICENSES.md`](../docs/DEPENDENCY_LICENSES.md).

## Current opening data

- FTB Quests: 5 chapters, exactly 12 required quests.
- ProgressiveStages: 13 definitions, consisting of 12 earned access tokens plus never-granted `sbb:controlled_heat_future`.
- Hidden evidence advancements: 14 because forage, fish, and hunt converge on one Choose a Meal quest.
- Boundary: natural ground materials through the first felled tree only.
- Static EMI counts: spawn/awakened 4, stone 5, edge 6, knife 7, fiber 8, twine 27, food 29, firecraft/cooking 34, night 36, hatchet/woodcraft 37, and never-granted future 67. The current slice tops out at 37.
- Twenty-four equivalent/incidental items are permanently viewer-hidden but remain usable.
- Four source fluids—water, lava, milk, and Butchercraft Blood—are viewer-hidden without gameplay fluid locks. An untouched fresh client using the pre-cleanup runtime-evidence core proved the corrected exact-four opening surface with Blood absent; exact-export information-surface repetition remains open.
- Six bounded Butchercraft yield tables replace provider stock extremes.
- The asset scan passes the six required 16×16 provider item textures with zero partial-alpha pixels; live rendering is unverified.

Pottery, charcoal, copper, permanent hearths, proper beds, settlement systems, and later Stone Age content must remain absent from the opening quests and information surface.

## Pack-owned adapters

- `sbb_opening_recipe_gates.js` removes vanilla/future shortcuts, Primitive Start shortcut tool recipes, Simple Knapping duplicate tools/fiber, and Build Your Campfire shortcut recipes. It joins Simple Knapping heads to Primitive Start tools.
- Datapacks narrow This Rocks generation, configure Simple Knapping material/pattern behavior, and supply primitive Butchercraft hook recipes.
- The bounded oak-stick Overworld gap fallback continues to place the provider-owned `rocks:oak_stick` feature and excludes every provider-owned stick biome plus oceans; its exact blacklist includes the cherry-grove, dark-forest, and mangrove-swamp conventional tags.
- ProgressiveStages owns declarative visibility/enforcement beneath canonical SBB milestones.
- Client information must be sparse and monotonic. The third clean world exposed `butchercraft:blood_fluid` as a fifth spawn entry and stopped; an untouched fresh client using the pre-cleanup runtime-evidence core then proved exactly stick, flint, cobblestone splitter, and FTB Quest book with Blood absent. Exact-final-output repetition, later live reveal, refresh, and persistence remain unverified.
- Deleted SBB items/blocks must not remain in registries, creative tabs, EMI, recipes, loot, or worldgen. Source deletion is not runtime proof.
- The primitive fishing rod is a shapeless true-2×2 hand craft using two sticks plus two `primitivestart:twine`; the corrected food-route option awaits fresh exact-export live retest.

## Validation boundary

Run repository tools from the project root. The online suite and GameTests currently pass; reruns must retain the exact source identity:

```powershell
python .\tools\validate_kubejs_scripts.py
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\RUN_AUTOMATED_TESTS.ps1 -Online
```

Automated validation uses isolated copies/caches and must prove it did not mutate the source pack. A passing export, GameTest, dedicated cycle, or untouched-spawn client check is not full gameplay acceptance. Exact-current automation passes 122/122. The prior 139,072-byte `FE484C…` core predates the final snow-target refresh and is historical only. The exact `LYGihTdT` Simple Knapping seam uses a dedicated-only cancellable `HEAD` mixin; its disposable cycles and untouched-client checks used the earlier pre-cleanup `740C47…` runtime JAR. Exact-final-output client/dedicated evidence, the command-free route, 20 starts, route save/reload, multiplayer, and the complete visual matrix are pending.

The final deterministic exports above pass structural inspection: 24 client entries, 21 server entries, 92 pack-owned files, no bundled third-party JARs, `eula=false`, and no server execution. They are not imported/live-tested or owner-accepted, and no merge, tag, release, CurseForge publication, or EULA acceptance is authorized by this file.
