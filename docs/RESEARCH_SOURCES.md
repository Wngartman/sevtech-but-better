# Research Sources and Evidence Limits

**Query date:** 2026-08-29

**Target filter:** Minecraft `1.21.1` + loader `neoforge`

This research uses only project-controlled or ecosystem-primary sources: official project pages, Modrinth's official API/version records, official documentation, and project source repositories. No listicle, repost, community compatibility claim, or remembered version number is treated as evidence.

## Evidence protocol

For each counted candidate:

1. Resolve the official Modrinth project record.
2. Query the official version list with both target filters.
3. Select the newest matching file by `date_published` for the research comparison, while separately preserving any older version intentionally pinned by the runtime pack.
4. Record exact version ID, version number, file name, UTC publish time, author-selected version channel, published license label and declared dependency edges.
5. Follow the project's published `source_url` when present.
6. Treat project descriptions/docs/source as capability evidence only; treat runtime behavior as unknown until SBB tests the exact locked stack.

The official API endpoints used were the Modrinth v2 project and version endpoints documented by [Modrinth](https://docs.modrinth.com/api/). Exact version IDs below remain auditable even when the project later publishes a newer file.

## Platform and packaging

- [NeoForge 1.21.1 getting-started documentation](https://docs.neoforged.net/docs/1.21.1/gettingstarted/)
- [NeoForge GameTest documentation](https://docs.neoforged.net/docs/1.21.1/misc/gametest)
- [NeoForge advancements documentation](https://docs.neoforged.net/docs/1.21.1/resources/server/advancements)
- [NeoForge saved-data documentation](https://docs.neoforged.net/docs/1.21.1/datastorage/saveddata)
- [Packwiz documentation](https://packwiz.infra.link/)
- [Packwiz source](https://github.com/packwiz/packwiz)
- [Modrinth API documentation](https://docs.modrinth.com/api/)

## Exact runtime evidence

These links correspond to the candidate runtime lock rather than “latest available” research:

| Component | Exact official record | Official source |
|---|---|---|
| EMI | [version `5sIPA1To`](https://api.modrinth.com/v2/version/5sIPA1To) · [project](https://modrinth.com/mod/emi) | [GitHub](https://github.com/emilyploszaj/emi) |
| ProgressiveStages | [version `KxB8xxEe`](https://api.modrinth.com/v2/version/KxB8xxEe) · [project](https://modrinth.com/mod/progressivestages) | [tag `v3.0.3`](https://github.com/EnVisione/ProgressiveStages/tree/v3.0.3) |
| Architectury API | [version `1IiqEQGl`](https://api.modrinth.com/v2/version/1IiqEQGl) · [project](https://modrinth.com/mod/architectury-api) | [GitHub](https://github.com/architectury/architectury-api) |
| FTB Library | [CurseForge API file `8569579`](https://www.curseforge.com/api/v1/mods/404465/files/8569579) · [official Maven JAR](https://maven.ftb.dev/releases/dev/ftb/mods/ftb-library-neoforge/2101.1.35/ftb-library-neoforge-2101.1.35.jar) | [tag `v2101.1.35`](https://github.com/FTBTeam/FTB-Library/tree/v2101.1.35) |
| FTB Teams | [CurseForge API file `8724782`](https://www.curseforge.com/api/v1/mods/404468/files/8724782) · [official Maven JAR](https://maven.ftb.dev/releases/dev/ftb/mods/ftb-teams-neoforge/2101.1.11/ftb-teams-neoforge-2101.1.11.jar) | [tag `v2101.1.11`](https://github.com/FTBTeam/FTB-Teams/tree/v2101.1.11) |
| FTB Quests | [CurseForge API file `8730556`](https://www.curseforge.com/api/v1/mods/289412/files/8730556) · [official Maven JAR](https://maven.ftb.dev/releases/dev/ftb/mods/ftb-quests-neoforge/2101.1.34/ftb-quests-neoforge-2101.1.34.jar) | [tag `v2101.1.34`](https://github.com/FTBTeam/FTB-Quests/tree/v2101.1.34) |
| FerriteCore | [version `x7kQWVju`](https://api.modrinth.com/v2/version/x7kQWVju) · [project](https://modrinth.com/mod/ferrite-core) | [GitHub](https://github.com/malte0811/FerriteCore) |
| KubeJS build 368 | [version `F2nzeC19`](https://api.modrinth.com/v2/version/F2nzeC19) · [project](https://modrinth.com/mod/kubejs) | [GitHub](https://github.com/KubeJS-Mods/KubeJS) |
| Rhino build 85 | [version `cQ4POTah`](https://api.modrinth.com/v2/version/cQ4POTah) · [project](https://modrinth.com/mod/rhino) | [GitHub](https://github.com/KubeJS-Mods/Rhino) |
| LootJS | [version `5AZDyUSn`](https://api.modrinth.com/v2/version/5AZDyUSn) · [project](https://modrinth.com/mod/lootjs) | [GitHub](https://github.com/AlmostReliable/lootjs) |
| Patchouli | [version `BIogJv2D`](https://api.modrinth.com/v2/version/BIogJv2D) · [project](https://modrinth.com/mod/patchouli) | [GitHub](https://github.com/VazkiiMods/Patchouli) |
| Jade | [version `eYz2YBGT`](https://api.modrinth.com/v2/version/eYz2YBGT) · [project](https://modrinth.com/mod/jade) | [GitHub](https://github.com/Snownee/Jade) |
| Better Advancements (removed from runtime) | [version `FjTYILOi`](https://api.modrinth.com/v2/version/FjTYILOi) · [project](https://modrinth.com/mod/better-advancements) | [GitHub](https://github.com/way2muchnoise/BetterAdvancements) |
| ModernFix | [version `VsJnrw8k`](https://api.modrinth.com/v2/version/VsJnrw8k) · [project](https://modrinth.com/mod/modernfix) | [GitHub](https://github.com/embeddedt/ModernFix) |
| Butchercraft | [version `zv719GLo`](https://api.modrinth.com/v2/version/zv719GLo) · [project `MT2Xm0ih`](https://modrinth.com/mod/butchercraft) | [GitHub](https://github.com/Lance5057/Butchercraft) |
| Butchercraft: Tannery | [provider version `gvBK4DPJ`](https://api.modrinth.com/v2/version/gvBK4DPJ) · [project `pJIcKIfo`](https://modrinth.com/mod/butchercraft-tannery) | [GitHub](https://github.com/Trollmonkey/butchercraft_tannery); provider `1.0.3`, embedded metadata `1.0.2` |

The runtime lock intentionally pins KubeJS build 368, whose official version metadata requires only Rhino. Research-latest build 374 adds Better Advanced Tooltips as another required dependency; this is why “newest available” and “selected runtime” are recorded separately.

## Progression-authority primary evidence

### AStages 2.5.2 for 1.21.1

- [Exact Modrinth version](https://api.modrinth.com/v2/version/chHxj2J2)
- [Release tag/source tree](https://github.com/Alessandro-Casale/AStages/tree/b791390c130c84d324012efe667b31a6e576849c)
- [1.21.1/NeoForge build properties](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/gradle.properties#L7-L40)
- [Server saved stages](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/capability/ServerStageData.java#L33-L140)
- [Player/server stage union](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/api/holder/AHolder.java#L34-L99)
- [Fake-player exclusions in item/inventory enforcement](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/hook/restriction/ItemServerEvents.java#L177-L272)
- [Furnace owner resolution](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/mixin/recipe/minecraft/AAbstractFurnaceBlockEntity.java#L27-L44)
- [Vanilla crafter owner resolution](https://github.com/Alessandro-Casale/AStages/blob/b791390c130c84d324012efe667b31a6e576849c/src/main/java/com/alessandro/astages/infrastructure/mixin/recipe/minecraft/ACrafterBlock.java#L24-L36)

### ProgressiveStages 3.0.3

- [Exact Modrinth version](https://api.modrinth.com/v2/version/KxB8xxEe)
- [Release tag/source tree](https://github.com/EnVisione/ProgressiveStages/tree/b867c2ef4590aca5c449341df364022cd3de45ad)
- [Project overview and declared server authority](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/README.md#L1-L7)
- [Team stage persistence model](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/common/data/TeamStageData.java#L10-L150)
- [Public stage API](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/common/api/ProgressiveStagesAPI.java#L27-L135)
- [Loot enforcement](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/server/enforcement/LootEnforcer.java#L17-L25)
- [Trade hiding and server denial](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/server/enforcement/TradeEnforcer.java#L20-L35)
- [Generic automated-craft hook and nearest-player behavior](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/common/api/ProgressiveStagesAPI.java#L421-L478)
- [Declared automation-compatibility gaps](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/src/main/java/com/enviouse/progressivestages/compat/AutomationCompatNotes.java#L12-L42)
- [Official testing handbook and unfilled release-evidence template](https://github.com/EnVisione/ProgressiveStages/blob/b867c2ef4590aca5c449341df364022cd3de45ad/TESTING.md#L392-L461)

The comparison conclusion and replacement boundary are in [ADR-0002](decisions/ADR-0002-progression-authority-spike.md).

## Exact candidate index

Each version link below is an official API record. Project/source URLs are repeated in [DEPENDENCY_LICENSES.md](DEPENDENCY_LICENSES.md), where license and dependency implications can be read without widening this table.

### Foundation and survival

| Candidate | Exact version record | Project source |
|---|---|---|
| AStages | [`chHxj2J2`](https://api.modrinth.com/v2/version/chHxj2J2) | [source](https://github.com/Alessandro-Casale/AStages) |
| ProgressiveStages | [`KxB8xxEe`](https://api.modrinth.com/v2/version/KxB8xxEe) | [source](https://github.com/EnVisione/ProgressiveStages) |
| KubeJS research-latest | [`Fw7O9eLd`](https://api.modrinth.com/v2/version/Fw7O9eLd) | [source](https://github.com/KubeJS-Mods/KubeJS) |
| LootJS | [`5AZDyUSn`](https://api.modrinth.com/v2/version/5AZDyUSn) | [source](https://github.com/AlmostReliable/lootjs) |
| EMI | [`5sIPA1To`](https://api.modrinth.com/v2/version/5sIPA1To) | [source](https://github.com/emilyploszaj/emi) |
| Patchouli | [`BIogJv2D`](https://api.modrinth.com/v2/version/BIogJv2D) | [source](https://github.com/VazkiiMods/Patchouli) |
| Better Advancements | [`FjTYILOi`](https://api.modrinth.com/v2/version/FjTYILOi) | [source](https://github.com/way2muchnoise/BetterAdvancements) |
| Jade | [`eYz2YBGT`](https://api.modrinth.com/v2/version/eYz2YBGT) | [source](https://github.com/Snownee/Jade) |
| FerriteCore | [`x7kQWVju`](https://api.modrinth.com/v2/version/x7kQWVju) | [source](https://github.com/malte0811/FerriteCore) |
| ModernFix | [`VsJnrw8k`](https://api.modrinth.com/v2/version/VsJnrw8k) | [source](https://github.com/embeddedt/ModernFix) |
| Cold Sweat | [`a4MuLEBd`](https://api.modrinth.com/v2/version/a4MuLEBd) | [source](https://github.com/Momo-Softworks/Cold-Sweat) |
| Farmer's Delight | [`wpkbWnVh`](https://api.modrinth.com/v2/version/wpkbWnVh) | [source](https://github.com/vectorwing/FarmersDelight) |
| Butchercraft | [`zv719GLo`](https://api.modrinth.com/v2/version/zv719GLo) | [source](https://github.com/Lance5057/Butchercraft) |
| Butchercraft: Tannery | [`gvBK4DPJ`](https://api.modrinth.com/v2/version/gvBK4DPJ) | [source](https://github.com/Trollmonkey/butchercraft_tannery) |
| Simple Knapping | [`LYGihTdT`](https://api.modrinth.com/v2/version/LYGihTdT) | [source](https://github.com/winnetrie83/SimpleKnapping) |
| No Tree Punching Remastered | [`iblEwsh6`](https://api.modrinth.com/v2/version/iblEwsh6) | [source](https://github.com/WoodIsDaniel/No-Tree-Punching-Remastered) |
| Treeliable | [`TbKMMarc`](https://api.modrinth.com/v2/version/TbKMMarc) | [source](https://github.com/evanbones/Treeliable) |
| HT's TreeChop | [`iLXWmfax`](https://api.modrinth.com/v2/version/iLXWmfax) | [source](https://github.com/hammertater/treechop) |
| Butchery | [`NBMGfhOg`](https://api.modrinth.com/v2/version/NBMGfhOg) | No source URL published in project metadata. |
| This Rocks! (Forge port) | [`9WI0UM3H`](https://api.modrinth.com/v2/version/9WI0UM3H) | [source](https://github.com/Mrbysco/ThisRocksForge) |
| Ground Elements World 2 | [`J9t2EBZr`](https://api.modrinth.com/v2/version/J9t2EBZr) | No source URL published in project metadata. |
| Passable Foliage | [`VoxaYvtZ`](https://api.modrinth.com/v2/version/VoxaYvtZ) | [source](https://github.com/Snownee/PassableFoliage) |
| Falling Leaves (NeoForge/Forge) | [`PVzaPLSv`](https://api.modrinth.com/v2/version/PVzaPLSv) | [source](https://github.com/Cheaterpaul/fallingleaves) |
| Herd Instinct | [`O5Ddijp5`](https://api.modrinth.com/v2/version/O5Ddijp5) | [source](https://github.com/JakobJohann/HerdInstinct); required [YACL `7TVdVtxF`](https://api.modrinth.com/v2/version/7TVdVtxF) |
| Flint Required | [`73JYL48A`](https://api.modrinth.com/v2/version/73JYL48A) | No source URL published in project metadata. |
| Thief | [`Zhr0tVOO`](https://api.modrinth.com/v2/version/Zhr0tVOO) | [source](https://github.com/mortuusars/Thief) |
| Unsuspicious Block | [`6COX56h1`](https://api.modrinth.com/v2/version/6COX56h1) | [source](https://github.com/meteoritel/unsuspicious-block) |
| MoreJS | [`kyNrtsUY`](https://api.modrinth.com/v2/version/kyNrtsUY) | [source](https://github.com/AlmostReliable/morejs) |
| Moderner Beta | [`rHx449jF`](https://api.modrinth.com/v2/version/rHx449jF) | [source](https://codeberg.org/Nostalgica-Reverie/moderner-beta) |
| AstikorCarts Redux | [`JtPCk233`](https://api.modrinth.com/v2/version/JtPCk233) | [source](https://github.com/jusipat/astikor-carts-redux) |
| Small Ships | [`6poGZvvr`](https://api.modrinth.com/v2/version/6poGZvvr) | No source URL published in project metadata. |
| Exposure | [`KZR7AUbh`](https://api.modrinth.com/v2/version/KZR7AUbh) | [source](https://github.com/mortuusars/Exposure) |
| Scannable | [`7MQ9BaZJ`](https://api.modrinth.com/v2/version/7MQ9BaZJ) | [source](https://github.com/MightyPirates/Scannable) |

### Mechanical, industrial, information, atomic, space, and encounters

| Candidate | Exact version record | Project source |
|---|---|---|
| Create | [`UjX6dr61`](https://api.modrinth.com/v2/version/UjX6dr61) | [source](https://github.com/Creators-of-Create/Create) |
| Create Big Cannons | [`bOiDu0LS`](https://api.modrinth.com/v2/version/bOiDu0LS) | [source](https://github.com/Cannoneers-of-Create/CreateBigCannons) |
| Create: New Age | [`IwtuwMZy`](https://api.modrinth.com/v2/version/IwtuwMZy) | [source](https://gitlab.com/antarcticgardens/create-new-age) |
| Create: Connected | [`klOWKza5`](https://api.modrinth.com/v2/version/klOWKza5) | [source](https://github.com/hlysine/create_connected) |
| Create Crafts & Additions | [`zlC557Yg`](https://api.modrinth.com/v2/version/zlC557Yg) | [source](https://github.com/mrh0/createaddition) |
| Modern Industrialization | [`E1nD4PKl`](https://api.modrinth.com/v2/version/E1nD4PKl) | [source](https://github.com/AztechMC/Modern-Industrialization) |
| Applied Energistics 2 | [`kfyIqgJ6`](https://api.modrinth.com/v2/version/kfyIqgJ6) | [source](https://github.com/AppliedEnergistics/Applied-Energistics-2) |
| Immersive Engineering | [`uNRARSH2`](https://api.modrinth.com/v2/version/uNRARSH2) | [source](https://github.com/BluSunrize/ImmersiveEngineering) |
| PneumaticCraft: Repressurized | [`TNzeuLH3`](https://api.modrinth.com/v2/version/TNzeuLH3) | [source](https://github.com/TeamPneumatic/pnc-repressurized) |
| Electrodynamics | [`81LJg5IE`](https://api.modrinth.com/v2/version/81LJg5IE) | [source](https://github.com/aurilisdev/Electrodynamics) |
| Nuclear Science | [`8oiAzveW`](https://api.modrinth.com/v2/version/8oiAzveW) | [source](https://github.com/aurilisdev/Nuclear-Science) |
| Mekanism | [`5KzzycBT`](https://api.modrinth.com/v2/version/5KzzycBT) | [source](https://github.com/mekanism/Mekanism) |
| CC:Tweaked | [`1ewzHZYg`](https://api.modrinth.com/v2/version/1ewzHZYg) | [source](https://github.com/cc-tweaked/CC-Tweaked) |
| Advanced Peripherals | [`Awt8eCuo`](https://api.modrinth.com/v2/version/Awt8eCuo) | [source](https://github.com/Seniorendi/AdvancedPeripherals) |
| Integrated Dynamics | [`5YwKima6`](https://api.modrinth.com/v2/version/5YwKima6) | [source](https://github.com/CyclopsMC/IntegratedDynamics) |
| NuclearCraft Neoteric | [`dtYZ2m95`](https://api.modrinth.com/v2/version/dtYZ2m95) | [source](https://github.com/igentuman/NuclearCraft-Neoteric) |
| NuclearCraft Neohaul | [`TBpRjpDn`](https://api.modrinth.com/v2/version/TBpRjpDn) | [source](https://github.com/nathanrreed/Nuclearcraft-Neohaul) |
| Ad Astra | [`seYfdjdQ`](https://api.modrinth.com/v2/version/seYfdjdQ) | [source](https://github.com/terrarium-earth/Ad-Astra) |
| Stellaris | [`5BraaKfR`](https://api.modrinth.com/v2/version/5BraaKfR) | [source](https://github.com/st0x0ef/stellaris) |
| In Control! | [`gsy3YqYj`](https://api.modrinth.com/v2/version/gsy3YqYj) | [source](https://github.com/McJtyMods/InControl) |
| Project - New Wind | [`BCOkjqQz`](https://api.modrinth.com/v2/version/BCOkjqQz) | No source URL published in project metadata. |

## Official documentation used for capability boundaries

- [KubeJS documentation](https://kubejs.com/)
- [KubeJS 1.21 update notes](https://kubejs.com/wiki/other/major-updates/7.0)
- [LootJS documentation](https://docs.almostreliable.com/lootjs/)
- [MoreJS documentation](https://docs.almostreliable.com/morejs/)
- [Patchouli documentation](https://vazkiimods.github.io/Patchouli/)
- [Cold Sweat wiki](https://github.com/Momo-Softworks/Cold-Sweat/wiki)
- [Farmer's Delight wiki](https://github.com/vectorwing/FarmersDelight/wiki)
- [Moderner Beta documentation](https://moderner.nostalgica.net/docs)
- [Create wiki](https://wiki.createmod.net/)
- [Applied Energistics 2 guide](https://guide.appliedenergistics.org/)
- [PneumaticCraft wiki](https://github.com/TeamPneumatic/pnc-repressurized/wiki)
- [Aurilis Electrodynamics/Nuclear Science wiki](https://wiki.aurilis.dev/)
- [CC:Tweaked documentation](https://tweaked.cc/)
- [Advanced Peripherals documentation](https://docs.advanced-peripherals.de/latest/)
- [Integrated Dynamics wiki](https://github.com/CyclopsMC/IntegratedDynamics/wiki)
- [Ad Astra wiki](https://ad-astra.terrarium.wiki/)
- [Stellaris documentation](https://st0x0ef.github.io/stellaris/)
- [In Control! 1.20+ documentation](https://mcjty.eu/docs/mods/control-mods/control-mods-20)

## Unresolved leads and why they are not counted

- [Charcoal Pit 4 source](https://github.com/EnderiumSmith/CharcoalPit4): the source declares 1.21.1/NeoForge and `All Rights Reserved`, but no GitHub release was present and source metadata was inconsistent. No exact official distribution file was counted.
- TFC Better Stone Tools: exact official source/project/file unresolved without ambiguity.
- [Fisherman's Trap CurseForge project](https://www.curseforge.com/minecraft/mc-mods/fishermans-trap): retained as a lead, but exact source, license, dependencies and current target file were not independently established.
- Create: New Industry: exact official project/file matching the supplied name unresolved without ambiguity.

## Freshness and evidence limits

- Metadata was queried on 2026-08-29. A project can publish, delete, reclassify or replace files afterward; re-run the audit before any pin/update/release.
- Publish dates are Modrinth UTC timestamps. `release`, `beta`, and `alpha` are author-selected channels, not an independent quality grade.
- Project license labels are reproduced exactly. They are not a substitute for reading the license text, and no missing/custom license has been guessed.
- Declared dependencies can omit bundled, reflective, platform-external or documentation-only requirements. The generated Packwiz lock/export is the dependency graph of record.
- Source inspection was deep only for the progression-authority decision. Other candidates have metadata/docs/source links but have not received line-by-line security or compatibility review.
- No third-party candidate was treated as compatible because a file exists. The only actual pack pins are listed under “Exact runtime evidence,” and even those remain awaiting owner client/dedicated-multiplayer gameplay acceptance.
- No GUI, client, server, or browser automation was used for this research. Runtime, visuals, Ponder/EMI/Jade behavior, multiplayer transfer, worldgen and performance claims not backed by tests remain `UNKNOWN`.
