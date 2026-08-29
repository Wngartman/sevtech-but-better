# Dependency and Candidate License Register

**Evidence snapshot:** 2026-08-29 (UTC metadata queried 2026-08-29)

**Target:** Minecraft 1.21.1, NeoForge

**Scope:** research candidates, not a declaration that every row is installed

This register records the license string and dependency edges published by each project's official Modrinth metadata for the newest file that declares both `1.21.1` and `neoforge` at the snapshot time. The version link is the exact evidence. A Modrinth channel such as `release` is the author's upload classification, not SBB compatibility or maturity evidence.

The repository does **not** have a project license yet. Nothing here grants a license to SBB, and SBB is not affiliated with the original SevTech project, Darkosto, DarkPacks, Mojang, Microsoft, or any listed mod author.

## Actual prototype runtime lock

This is the implemented Packwiz candidate, distinct from the “newest-file” research rows below. NeoForge is pinned to `21.1.249`. The lock has 13 third-party entries. Modrinth files use exact provider URLs/hashes; the three FTB files use official FTB Maven URLs, independently computed SHA-512 hashes, and exact CurseForge project/file IDs. No third-party JAR is committed or bundled.

| Runtime component | Exact official file | Side | License / dependency note | Why admitted |
|---|---|---|---|---|
| `sbb_core` | Repository-built project artifact | client + server | SBB repository license is still undecided; do not publish under an invented license. | Sole progression authority and prototype mechanics. |
| EMI | [`1.1.24+1.21.1+neoforge`](https://modrinth.com/mod/emi/version/5sIPA1To), `emi-1.1.24+1.21.1+neoforge.jar`, 2026-05-13 / release | client required; server omitted | `MIT`; no dependency declared by this version. | Recipe/information-hiding test surface. Gameplay behavior remains owner-test pending. |
| ProgressiveStages | [`3.0.3`](https://modrinth.com/mod/progressivestages/version/KxB8xxEe), `progressivestages-3.0.3.jar`, 2026-08-11 / release | client + server | `LicenseRef-All-Rights-Reserved`; no required dependency declared by the file. Optional integrations configured here: EMI, FTB Teams, FTB Quests. Provider download only. | Rebuildable access-token and enforcement/viewer projection; never civilization authority. |
| Architectury API | [`13.0.11+neoforge`](https://modrinth.com/mod/architectury-api/version/1IiqEQGl), `architectury-13.0.11-neoforge.jar`, 2026-07-31 / release | client + server | `LGPL-3.0-only`; selected as the exact common runtime required by the FTB JAR metadata. | Required FTB runtime library only. |
| FTB Library | [CurseForge file `8569579`](https://www.curseforge.com/minecraft/mc-mods/ftb-library-forge/files/8569579), `ftb-library-neoforge-2101.1.35.jar`, 2026-08-03 | client + server | JAR declares `All Rights Reserved`; requires Architectury `>=13.0.6`. Official Maven reference only; independently hashed, not bundled. | Required shared FTB library. |
| FTB Teams | [CurseForge file `8724782`](https://www.curseforge.com/minecraft/mc-mods/ftb-teams-forge/files/8724782), `ftb-teams-neoforge-2101.1.11.jar`, 2026-08-24 | client + server | JAR declares `All Rights Reserved`; requires Architectury `>=13.0.8` and FTB Library `>=2101.1.30`. Official Maven reference only. | Shared identity for projected access tokens; not civilization state. |
| FTB Quests | [CurseForge file `8730556`](https://www.curseforge.com/minecraft/mc-mods/ftb-quests-forge/files/8730556), `ftb-quests-neoforge-2101.1.34.jar`, 2026-08-25 | client + server | JAR declares `All Rights Reserved`; requires Architectury `>=13.0.8`, FTB Library `>=2101.1.35`, FTB Teams `>=2101.1.9`; XMod Compat `>=21.1.7` is optional and omitted. Official Maven reference only. | Canonical quest/progression-map UI, not authority. |
| FerriteCore | [`7.0.3-neoforge`](https://modrinth.com/mod/ferrite-core/version/x7kQWVju), `ferritecore-7.0.3-neoforge.jar`, 2026-01-25 / release | client + server | `MIT`; no dependency declared by this version; [source](https://github.com/malte0811/FerriteCore). | Narrow memory-usage foundation, not gameplay progression. |
| KubeJS | [`2101.7.2-build.368`](https://modrinth.com/mod/kubejs/version/F2nzeC19), `kubejs-neoforge-2101.7.2-build.368.jar`, 2026-05-13 / release | client + server | `LGPL-3.0-only`; requires Rhino. Build 368 is intentionally pinned instead of research-latest build 374, whose metadata newly requires Better Advanced Tooltips. | Narrow recipe-removal adapter only; it does not own stage state or gates. |
| Rhino | [`2101.2.7-build.85+Rhino-1.21`](https://modrinth.com/mod/rhino/version/cQ4POTah), `rhino-2101.2.7-build.85.jar`, 2026-06-08 / release | client + server | `MPL-2.0`; no dependency declared by this version; [source](https://github.com/KubeJS-Mods/Rhino). | Required runtime for the pinned KubeJS file. |
| LootJS | [`1.21.1-3.7.0+neoforge`](https://modrinth.com/mod/lootjs/version/5AZDyUSn), `lootjs-neoforge-1.21.1-3.7.0.jar`, 2026-04-29 / release | provider: server required/client unsupported; selected pack: both sides (deliberate static-metadata override; owner client test pending) | `LGPL-3.0-only`; requires KubeJS and therefore Rhino under the selected lock. | Exact animal-drop and structure-loot adapter; `sbb_core` remains authoritative for classification and transfer. |
| Patchouli | [`1.21.1-93-neoforge`](https://modrinth.com/mod/patchouli/version/BIogJv2D), `Patchouli-1.21.1-93-NEOFORGE.jar`, 2026-03-08 / release | client + server | `CC-BY-NC-SA-3.0`; no dependency declared by this version. | Sparse field-journal presentation prototype; not a state authority. |
| Jade | [`15.10.6+neoforge`](https://modrinth.com/mod/jade/version/eYz2YBGT), `Jade-1.21.1-NeoForge-15.10.6.jar`, 2026-08-06 / release | client + server | `CC-BY-NC-SA-4.0`; optional JEI; [source](https://github.com/Snownee/Jade). | Explicit in-world information/tooltip leak-test surface. |
| ModernFix | [`5.27.20+mc1.21.1`](https://modrinth.com/mod/modernfix/version/VsJnrw8k), `modernfix-neoforge-5.27.20+mc1.21.1.jar`, 2026-07-18 / release | client + server | `LGPL-3.0-only`; no dependency declared by this version; [source](https://github.com/embeddedt/ModernFix). | Performance/bug-fix foundation; no progression authority. |

The runtime list does **not** include AStages, Better Advancements, FTB XMod Compat, Create, Farmer's Delight, Cold Sweat, Butchercraft/Tannery, or any future-age gameplay candidate. ProgressiveStages is admitted only as a discardable projection beneath custom authority. Omission is deliberate, not an incompatibility verdict.

## Distribution rule

- Keep third-party JARs out of Git.
- Prefer Packwiz metadata that downloads from the author's platform page.
- Do not infer permission to bundle or mirror from source visibility, a permissive-looking label, or a platform download button.
- For `All Rights Reserved`, custom, noncommercial, or otherwise unfamiliar terms, default to provider download only until a release audit reads the actual license and platform distribution settings.
- For MIT/BSD/Apache/MPL/LGPL/GPL/AGPL/CC projects, preserve required notices and source/license obligations. A final artifact audit must still check whether the chosen export format may redistribute the file.
- This is an engineering register, not legal advice.

## How to read dependency data

`Direct` reproduces the selected Modrinth version's declared required, embedded, optional, or incompatible edges. `Known transitive` follows required/embedded edges one additional level when the API exposed a current exact 1.21.1 NeoForge version. “None declared” is not proof that the JAR is standalone; dependencies can be bundled, loaded reflectively, or documented outside Modrinth metadata. The final Packwiz lock/export is the dependency resolver of record.

When a row has direct requirements but no `Known transitive` clause, that one-level follow-up found no additional required/embedded edge in the target-filtered metadata. It is not a claim that deeper or runtime-discovered dependencies do not exist. Every exact file below was returned with both `1.21.1` in `game_versions` and `neoforge` in `loaders`; that is author/platform availability metadata, not an SBB launch result.

## Foundation and presentation

| Candidate | Exact 1.21.1 NeoForge file | Published / channel | Published license label | Declared dependency edges | Redistribution posture |
|---|---|---|---|---|---|
| [AStages](https://modrinth.com/mod/astages) · [source](https://github.com/Alessandro-Casale/AStages) | [`2.5.2-1.21.1`](https://modrinth.com/mod/astages/version/chHxj2J2), `astages-2.5.2-1.21.1.jar` | 2026-08-16 / release | `LicenseRef-All-Rights-Reserved` | Optional: KubeJS, In Control!, REI, JEI, Jade. | Do not bundle or mirror; provider download only unless the author grants otherwise. |
| [ProgressiveStages](https://modrinth.com/mod/progressivestages) · [source](https://github.com/EnVisione/ProgressiveStages) | [`3.0.3`](https://modrinth.com/mod/progressivestages/version/KxB8xxEe), `progressivestages-3.0.3.jar` | 2026-08-11 / release | `LicenseRef-All-Rights-Reserved` | None declared. | Do not bundle or mirror; provider download only unless the author grants otherwise. |
| [KubeJS](https://modrinth.com/mod/kubejs) · [source](https://github.com/KubeJS-Mods/KubeJS) | [`2101.7.2-build.374`](https://modrinth.com/mod/kubejs/version/Fw7O9eLd), `kubejs-neoforge-2101.7.2-build.374.jar` | 2026-08-23 / release | `LGPL-3.0-only` | Required: Better Advanced Tooltips, Rhino. | Copyleft notice/source obligations apply; prefer provider download. |
| [LootJS](https://modrinth.com/mod/lootjs) · [source](https://github.com/AlmostReliable/lootjs) | [`1.21.1-3.7.0+neoforge`](https://modrinth.com/mod/lootjs/version/5AZDyUSn), `lootjs-neoforge-1.21.1-3.7.0.jar` | 2026-04-29 / release | `LGPL-3.0-only` | Required: KubeJS. Known transitive: Better Advanced Tooltips, Rhino through KubeJS. | Copyleft notice/source obligations apply; prefer provider download. |
| [EMI](https://modrinth.com/mod/emi) · [source](https://github.com/emilyploszaj/emi) | [`1.1.24+1.21.1+neoforge`](https://modrinth.com/mod/emi/version/5sIPA1To), `emi-1.1.24+1.21.1+neoforge.jar` | 2026-05-13 / release | `MIT` | None declared. | License permits redistribution with notice; provider download remains preferred. |
| [Patchouli](https://modrinth.com/mod/patchouli) · [source](https://github.com/VazkiiMods/Patchouli) | [`1.21.1-93-neoforge`](https://modrinth.com/mod/patchouli/version/BIogJv2D), `Patchouli-1.21.1-93-NEOFORGE.jar` | 2026-03-08 / release | `CC-BY-NC-SA-3.0` | None declared. | Noncommercial/share-alike terms require deliberate review; do not bundle by default. |
| [Better Advancements](https://modrinth.com/mod/better-advancements) · [source](https://github.com/way2muchnoise/BetterAdvancements) | [`0.4.3.21`](https://modrinth.com/mod/better-advancements/version/FjTYILOi), `BetterAdvancements-NeoForge-1.21.1-0.4.3.21.jar` | 2024-10-27 / beta | `LicenseRef-Dont-Be-a-Jerk` | None declared. | Custom terms; provider download only pending text review. |

## Survival, society, discovery, and world

| Candidate | Exact 1.21.1 NeoForge file | Published / channel | Published license label | Declared dependency edges | Redistribution posture |
|---|---|---|---|---|---|
| [Cold Sweat](https://modrinth.com/mod/cold-sweat) · [source](https://github.com/Momo-Softworks/Cold-Sweat) | [`2.4.2`](https://modrinth.com/mod/cold-sweat/version/a4MuLEBd), `ColdSweat-2.4.2.jar` | 2026-06-22 / release | `GPL-3.0-or-later` | None declared. | GPL obligations apply; prefer provider download. |
| [Farmer's Delight](https://modrinth.com/mod/farmers-delight) · [source](https://github.com/vectorwing/FarmersDelight) | [`1.21.1-1.3.3`](https://modrinth.com/mod/farmers-delight/version/wpkbWnVh), `FarmersDelight-1.21.1-1.3.3.jar` | 2026-08-17 / release | `MIT` | None declared. | License permits redistribution with notice; provider download remains preferred. |
| [Butchercraft](https://modrinth.com/mod/butchercraft) · [source](https://github.com/Lance5057/Butchercraft) | [`2.6.5`](https://modrinth.com/mod/butchercraft/version/zv719GLo), `butchercraft-2.6.5.jar` | 2026-03-18 / release | `CC-BY-NC-SA-4.0` | None declared. | Noncommercial/share-alike terms require deliberate review; do not bundle by default. |
| [Butchercraft: Tannery](https://modrinth.com/mod/butchercraft-tannery) · [source](https://github.com/Trollmonkey/butchercraft_tannery) | [`1.0.3`](https://modrinth.com/mod/butchercraft-tannery/version/gvBK4DPJ), `butchercrafttannery-1.0.3.jar` | 2026-01-10 / release | `CC-BY-NC-SA-4.0` | None declared in metadata; functional relationship to Butchercraft is stated by the project. | Treat Butchercraft as a practical direct dependency until a pack test proves otherwise; do not bundle by default. |
| [Flint Required](https://modrinth.com/mod/flint-required) · source not published in project metadata | [`1.5.2`](https://modrinth.com/mod/flint-required/version/73JYL48A), `flintrequired-1.5.2.jar` | 2026-08-26 / release | `LicenseRef-All-Rights-Reserved` | Optional: JEI, KubeJS. | No source/license grant found in metadata; provider download only. |
| [Thief](https://modrinth.com/mod/thief) · [source](https://github.com/mortuusars/Thief) | [`1.2.4`](https://modrinth.com/mod/thief/version/Zhr0tVOO), `thief-neoforge-1.21.1-1.2.4.jar` | 2026-07-30 / release | `GPL-3.0-only` | None declared. | GPL obligations apply; prefer provider download. |
| [Unsuspicious Block](https://modrinth.com/mod/unsuspicious-block) · [source](https://github.com/meteoritel/unsuspicious-block) | [`1.5.2`](https://modrinth.com/mod/unsuspicious-block/version/6COX56h1), `unsuspiciousblock-neoforge-1.21.1-1.5.2.jar` | 2026-08-20 / release | `MIT` | None declared. | License permits redistribution with notice; provider download remains preferred. |
| [MoreJS](https://modrinth.com/mod/morejs) · [source](https://github.com/AlmostReliable/morejs) | [`1.21.1-0.16.0+neoforge`](https://modrinth.com/mod/morejs/version/kyNrtsUY), `morejs-neoforge-1.21.1-0.16.0.jar` | 2025-10-13 / release | `LGPL-3.0-only` | Required: KubeJS. Known transitive: Better Advanced Tooltips, Rhino through KubeJS. | Copyleft notice/source obligations apply; prefer provider download. |
| [Moderner Beta](https://modrinth.com/mod/moderner-beta) · [source](https://codeberg.org/Nostalgica-Reverie/moderner-beta) | [`5.0.0-alpha.3+1.21.1-neoforge`](https://modrinth.com/mod/moderner-beta/version/rHx449jF), `moderner-beta-neoforge-5.0.0-alpha.3+1.21.1.jar` | 2026-08-07 / alpha | `MIT` | None declared. | License permits redistribution with notice; alpha status and world-save implications dominate the gate. |
| [AstikorCarts Redux](https://modrinth.com/mod/astikorcarts-redux) · [source](https://github.com/jusipat/astikor-carts-redux) | [`1.2.4`](https://modrinth.com/mod/astikorcarts-redux/version/JtPCk233), `astikorcartsredux-1.2.4.jar` | 2026-08-06 / release | `MIT` | None declared. | License permits redistribution with notice; provider download remains preferred. |
| [Small Ships](https://modrinth.com/mod/small-ships) · source not published in project metadata | [`2.0.0-b2.1`](https://modrinth.com/mod/small-ships/version/6poGZvvr), `smallships-neoforge-1.21.1-2.0.0-b2.1.jar` | 2024-11-26 / beta | `LicenseRef-All-Rights-Reserved` | Embedded: Forge Config API Port. | Provider download only; embedded dependency must be represented accurately in notices/SBOM. |
| [Exposure](https://modrinth.com/mod/exposure) · [source](https://github.com/mortuusars/Exposure) | [`1.9.18`](https://modrinth.com/mod/exposure/version/KZR7AUbh), `exposure-neoforge-1.21.1-1.9.18.jar` | 2026-06-09 / release | `MIT` | Optional: JEI. | License permits redistribution with notice; provider download remains preferred. |
| [Scannable](https://modrinth.com/mod/scannable) · [source](https://github.com/MightyPirates/Scannable) | [`MC1.21.1-neoforge-1.8.0`](https://modrinth.com/mod/scannable/version/7MQ9BaZJ), `scannable-MC1.21.1-neoforge-1.8.0+d42c576.jar` | 2026-08-23 / release | `MIT` | Required: Architectury API. | Preserve MIT notices for both if bundled; provider download remains preferred. |

## Mechanical, industrial, information, and atomic

| Candidate | Exact 1.21.1 NeoForge file | Published / channel | Published license label | Declared dependency edges | Redistribution posture |
|---|---|---|---|---|---|
| [Create](https://modrinth.com/mod/create) · [source](https://github.com/Creators-of-Create/Create) | [`6.0.10+mc1.21.1`](https://modrinth.com/mod/create/version/UjX6dr61), `create-1.21.1-6.0.10.jar` | 2026-04-21 / release | `LicenseRef-Create-Mod-License` | None declared in this version metadata. | Custom license; provider download only until exact terms/export policy are reviewed. |
| [Create Big Cannons](https://modrinth.com/mod/create-big-cannons) · [source](https://github.com/Cannoneers-of-Create/CreateBigCannons) | [`5.11.7`](https://modrinth.com/mod/create-big-cannons/version/bOiDu0LS), `createbigcannons-5.11.7+mc.1.21.1.jar` | 2026-06-22 / release | `LicenseRef-Create-Big-Cannons-License` | Required: Ritchie's Projectile Library, Create. | Custom license; provider download only pending final audit of all three artifacts. |
| [Create: New Age](https://modrinth.com/mod/create-new-age) · [source](https://gitlab.com/antarcticgardens/create-new-age) | [`1.2.0+mc1.21.1`](https://modrinth.com/mod/create-new-age/version/IwtuwMZy), `create-new-age-1.2.0+neoforge-mc1.21.1.jar` | 2026-06-08 / release | `BSD-3-Clause` | Required: Create. | Preserve BSD notice; Create's custom license still governs its own JAR. |
| [Create: Connected](https://modrinth.com/mod/create-connected) · [source](https://github.com/hlysine/create_connected) | [`1.3.2-mc1.21.1`](https://modrinth.com/mod/create-connected/version/klOWKza5), `create_connected-1.3.2-mc1.21.1.jar` | 2026-06-22 / release | `AGPL-3.0-or-later` | Required: Create; optional: JEI. | Strong copyleft obligations require deliberate review; prefer provider download. |
| [Create Crafts & Additions](https://modrinth.com/mod/createaddition) · [source](https://github.com/mrh0/createaddition) | [`neoforge-1.21.1-1.7.0`](https://modrinth.com/mod/createaddition/version/zlC557Yg), `createaddition-1.7.0.jar` | 2026-08-16 / beta | `MIT` | Required: Create; optional: JEI. | Preserve MIT notice; Create's custom license still governs its own JAR. |
| [Modern Industrialization](https://modrinth.com/mod/modern-industrialization) · [source](https://github.com/AztechMC/Modern-Industrialization) | [`2.5.6`](https://modrinth.com/mod/modern-industrialization/version/E1nD4PKl), `Modern-Industrialization-2.5.6.jar` | 2026-08-07 / release | `MIT` | Required: GuideME; optional: EMI, JEI, REI, Jade. | Preserve MIT and GuideME notices; provider download remains preferred. |
| [Applied Energistics 2](https://modrinth.com/mod/ae2) · [source](https://github.com/AppliedEnergistics/Applied-Energistics-2) | [`19.2.17`](https://modrinth.com/mod/ae2/version/kfyIqgJ6), `appliedenergistics2-19.2.17.jar` | 2025-09-23 / release | `LicenseRef-Multiple` | Required: GuideME; optional: EMI, JEI, REI, Jade, WTHIT, The One Probe; incompatible project ID `tq47Uqpn` now resolves 404. | Read the repository's component licenses; do not reduce “Multiple” to one invented license. |
| [Immersive Engineering](https://modrinth.com/mod/immersiveengineering) · [source](https://github.com/BluSunrize/ImmersiveEngineering) | [`12.4.2-194`](https://modrinth.com/mod/immersiveengineering/version/uNRARSH2), `ImmersiveEngineering-1.21.1-12.4.2-194.jar` | 2025-07-05 / release | `LicenseRef-Custom` | None declared. | Custom terms; provider download only pending text review. |
| [PneumaticCraft: Repressurized](https://modrinth.com/mod/pneumaticcraft-repressurized) · [source](https://github.com/TeamPneumatic/pnc-repressurized) | [`8.2.23`](https://modrinth.com/mod/pneumaticcraft-repressurized/version/TNzeuLH3), `pneumaticcraft-repressurized-8.2.23+mc1.21.1.jar` | 2026-07-27 / release | `LGPL-2.1-only` | Optional: Patchouli. | Copyleft notice/source obligations apply; Patchouli's NC/SA terms apply separately if selected. |
| [Electrodynamics](https://modrinth.com/mod/electrodynamics) · [source](https://github.com/aurilisdev/Electrodynamics) | [`1.21.1-1.0.14`](https://modrinth.com/mod/electrodynamics/version/81LJg5IE), `electrodynamics-1.21.1-1.0.14.jar` | 2026-08-27 / release | `LicenseRef-AURILISDEV-LICENSE-1.0.2` | Required: Voltaic. | Custom terms for both artifacts; provider download only pending text review. |
| [Nuclear Science](https://modrinth.com/mod/nuclear-science) · [source](https://github.com/aurilisdev/Nuclear-Science) | [`1.21.1-0.8.12`](https://modrinth.com/mod/nuclear-science/version/8oiAzveW), `nuclearscience-1.21.1-0.8.12.jar` | 2026-08-26 / release | `LicenseRef-AURILISDEV-LICENSE-1.0.2` | Required: Voltaic, Electrodynamics. Known transitive: Voltaic through Electrodynamics. | Custom terms for the complete stack; provider download only pending text review. |
| [Mekanism](https://modrinth.com/mod/mekanism) · [source](https://github.com/mekanism/Mekanism) | [`10.7.19.85`](https://modrinth.com/mod/mekanism/version/5KzzycBT), `Mekanism-1.21.1-10.7.19.85.jar` | 2026-04-10 / release | `MIT` | No required edge declared. Optional: AE2, CC:Tweaked, Farmer's Delight, EMI, JEI, Jade, WTHIT, The One Probe, CraftTweaker, JEITweaker, Recipe Stages, Oh The Biomes We've Gone, Female Gender Mod. | Preserve MIT notice; optional integrations make the realized graph pack-specific. |
| [CC: Tweaked](https://modrinth.com/mod/cc-tweaked) · [source](https://github.com/cc-tweaked/CC-Tweaked) | [`1.120.2`](https://modrinth.com/mod/cc-tweaked/version/1ewzHZYg), `cc-tweaked-1.21.1-forge-1.120.2.jar` | 2026-08-08 / alpha | `LicenseRef-CCPL` | None declared. | Custom license and alpha channel; provider download only pending text review. |
| [Advanced Peripherals](https://modrinth.com/mod/advancedperipherals) · [source](https://github.com/Seniorendi/AdvancedPeripherals) | [`1.21.1-0.8.0a`](https://modrinth.com/mod/advancedperipherals/version/Awt8eCuo), `AdvancedPeripherals-1.21.1-0.8.0a.jar` | 2026-08-16 / alpha | `Apache-2.0` | Required: CC:Tweaked. | Preserve Apache notice; CC:Tweaked's custom license applies separately. |
| [Integrated Dynamics](https://modrinth.com/mod/integrated-dynamics) · [source](https://github.com/CyclopsMC/IntegratedDynamics) | [`1.21.1-1.35.0-1981`](https://modrinth.com/mod/integrated-dynamics/version/5YwKima6), `integrateddynamics-1.21.1-neoforge-1.35.0-1981.jar` | 2026-08-28 / beta | `MIT` | Required: Cyclops Core, Common Capabilities. Known transitive: Cyclops Core through Common Capabilities. | Preserve MIT notices; beta channel requires extra runtime evidence. |
| [NuclearCraft Neoteric](https://modrinth.com/mod/nuclearcraft-neoteric) · [source](https://github.com/igentuman/NuclearCraft-Neoteric) | [`1.3.0-beta8`](https://modrinth.com/mod/nuclearcraft-neoteric/version/dtYZ2m95), `NuclearCraft-1.21.1-1.3.0-beta8.jar` | 2026-08-28 / beta | `MIT` | None declared. | Preserve MIT notice; beta channel and rapid release cadence require save/performance testing. |
| [NuclearCraft Neohaul](https://modrinth.com/mod/nuclearcraft-neohaul) · [source](https://github.com/nathanrreed/Nuclearcraft-Neohaul) | [`0.10.10`](https://modrinth.com/mod/nuclearcraft-neohaul/version/TBpRjpDn), `nuclearcraftneohaul-1.21.1-0.10.10.jar` | 2026-07-28 / beta | `MIT` | Required: ZeroCore, TerraBlender. Optional: Fusion CTM, JEI, GuideME, Patchouli, Mekanism, Create, KubeJS, CraftTweaker, EMI, CC:Tweaked, Jade. | Preserve notices for the realized graph; beta and worldgen dependencies raise migration risk. |

## Space, encounter control, and unusual utility

| Candidate | Exact 1.21.1 NeoForge file | Published / channel | Published license label | Declared dependency edges | Redistribution posture |
|---|---|---|---|---|---|
| [Ad Astra](https://modrinth.com/mod/ad-astra) · [source](https://github.com/terrarium-earth/Ad-Astra) | [`1.16.19`](https://modrinth.com/mod/ad-astra/version/seYfdjdQ), `adastra-1.21.1-1.16.19-neoforge.jar` | 2026-08-29 / release | `LicenseRef-Terrarium-Licence` | Required: Common Storage Lib, Resourceful Lib, Resourceful Config; optional: Athena. | Custom license and same-day research pin; provider download only, with no stability inference. |
| [Stellaris](https://modrinth.com/mod/stellaris) · [source](https://github.com/st0x0ef/stellaris) | [`1.4.25`](https://modrinth.com/mod/stellaris/version/5BraaKfR), `stellaris-1.21-neoforge-1.4.25.jar` | 2026-07-09 / release | `CC-BY-NC-SA-4.0` | Embedded: Sky Aesthetics; required: Architectury API, Potentials. Known transitive: Architectury API through Potentials. | Noncommercial/share-alike terms and embedded code require deliberate review; do not bundle by default. |
| [In Control!](https://modrinth.com/mod/in-control) · [source](https://github.com/McJtyMods/InControl) | [`1.21-10.2.7`](https://modrinth.com/mod/in-control/version/gsy3YqYj), `incontrol-1.21-10.2.7.jar` | 2026-08-12 / beta | `MIT` | Optional: The Lost Cities. | Preserve MIT notice; optional integration is not part of SBB's expected graph. |
| [Project - New Wind](https://modrinth.com/mod/project-new-wind) · source not published in project metadata | [`1.1.3`](https://modrinth.com/mod/project-new-wind/version/BCOkjqQz), `newwind-1.1.3-mc1.21.1.jar` | 2026-06-30 / release | `CC-BY-SA-4.0` | None declared. | Source absence prevents source/API audit; share-alike/attribution terms require deliberate review. |

## Library edges observed in the candidate graph

These are not independent gameplay recommendations. They are recorded so a future export cannot silently omit or mis-license a library.

| Library | Published license label / source | Seen through |
|---|---|---|
| Better Advanced Tooltips | `MIT` · [source](https://github.com/latvian-dev/better-advanced-tooltips) | KubeJS |
| Rhino | `MPL-2.0` · [source](https://github.com/KubeJS-Mods/Rhino) | KubeJS |
| GuideME | `LicenseRef-Multiple-OSS-Licenses` · [source](https://github.com/AppliedEnergistics/GuideME) | MI, AE2, optional Neohaul |
| Ritchie's Projectile Library | `MIT` · [source](https://github.com/Wagers-of-Industrial-Warfare/RitchiesProjectileLib) | Create Big Cannons |
| Voltaic | `LicenseRef-AURILISDEV-LICENSE-1.0.2` · [source](https://github.com/aurilisdev/Voltaic) | Electrodynamics, Nuclear Science |
| Cyclops Core | `MIT` · [source](https://github.com/CyclopsMC/CyclopsCore) | Integrated Dynamics, transitively Common Capabilities |
| Common Capabilities | `MIT` · [source](https://github.com/CyclopsMC/CommonCapabilities) | Integrated Dynamics |
| ZeroCore | `LicenseRef-All-Rights-Reserved` · [source](https://github.com/ZeroNoRyouki/ZeroCore2) | NuclearCraft Neohaul |
| TerraBlender | `LGPL-3.0-only` · [source](https://github.com/Glitchfiend/TerraBlender) | NuclearCraft Neohaul |
| Common Storage Lib | `MIT` · [source](https://github.com/terrarium-earth/Common-Storage-Lib) | Ad Astra |
| Resourceful Lib | `MIT` · [source](https://github.com/Team-Resourceful/ResourcefulLib) | Ad Astra |
| Resourceful Config | `MIT` · [source](https://github.com/Team-Resourceful/Resourceful-Config) | Ad Astra |
| Architectury API | `LGPL-3.0-only` · [source](https://github.com/architectury/architectury) | Stellaris, Potentials, Scannable |
| Potentials | `MIT` · [source](https://github.com/Fej1Dev/Potentials) | Stellaris |
| Sky Aesthetics | `MIT` · source URL not repeated here; exact embedded artifact is declared by Stellaris metadata | Stellaris (embedded) |
| Forge Config API Port | `MPL-2.0` · [source](https://github.com/Fuzss/forgeconfigapiport) | Small Ships (embedded) |

## Release-audit checklist

Before any public client/server artifact:

1. Regenerate the exact Packwiz dependency graph and hashes.
2. Compare every selected version ID to this register; document intentional changes.
3. Read each selected project's actual license text and platform distribution setting.
4. Record all required and embedded libraries, including notices.
5. Confirm whether the artifact contains JARs, download metadata, or installer instructions.
6. Inspect the produced archive; a successful export command does not prove lawful redistribution.
7. Repeat after every dependency update.
