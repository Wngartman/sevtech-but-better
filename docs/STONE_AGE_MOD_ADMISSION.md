# Stone Age Mod Admission

> [!CAUTION]
> **Historical v0.0.3 snapshot:** the accepted-pin table below predates the Primitive Foundation rebuild. Use the [v0.0.4 mod-first audit](MOD_FIRST_AUDIT_v0.0.4.md) and current runtime lock source for ownership. v0.0.4 exact-current automation passes 122/122 with 24 provider pins/116 indexed sources and 386 release-candidate repository files. Final outputs are core `FB145F…`, MRPACK `A6EB09…`, server ZIP `69B389…`, and manifest `F84981…`; the canonical fresh meadow client startup/basic UI/two-reload smoke passes, with 0/12 quests and a 1/20 meadow-only current matrix. The exact server ZIP is unexecuted and the full route remains open; prior forest/jungle evidence is historical and not counted.

**Target:** Minecraft `1.21.1`, NeoForge `21.1.249`

**Runtime lock:** [`pack/runtime-mods.lock.json`](../pack/runtime-mods.lock.json)
**State:** historical pin ledger only; current v0.0.4 ownership is documented elsewhere, with partial client evidence and no final runtime acceptance

Availability for the target loader is not compatibility proof. The table records the exact files currently referenced by Packwiz; third-party JARs are not committed or bundled.

## Accepted runtime pins

| Component | Exact pin · provider identity | Purpose and authority boundary |
|---|---|---|
| EMI | `1.1.24+1.21.1+neoforge` · Modrinth `fRiHVvU7/5sIPA1To` | Client recipe/item viewer. Limited r5 evidence proves the exact four-entry opening index, live six-entry stone reveal, and same-JVM persistence; complete later-stage/plugin coverage remains unverified. |
| ProgressiveStages | `3.0.3` · Modrinth `rY4mdP4Q/KxB8xxEe` | Rebuildable access-token and enforcement/viewer projection. It cannot originate civilization progress. |
| Architectury API | `13.0.11+neoforge` · Modrinth `lhGA9TYQ/1IiqEQGl` | Required runtime API for the FTB stack. |
| FTB Library | `2101.1.35` · CurseForge project/file `404465/8569579` | Required FTB shared library. Official FTB Maven JAR is independently hashed in the lock. |
| FTB Teams | `2101.1.11` · CurseForge `404468/8724782` | Shared identity for projected tokens and quest presentation; not civilization authority. |
| FTB Quests | `2101.1.34` · CurseForge `289412/8730556` | Canonical quest/progression-map UI. Advancement tasks observe first-party evidence. |
| FerriteCore | `7.0.3-neoforge` · Modrinth `uXXizFIs/x7kQWVju` | Memory foundation; no gameplay authority. |
| Rhino | `2101.2.7-build.85+Rhino-1.21` · Modrinth `sk9knFPE/cQ4POTah` | Required runtime for the selected KubeJS build. |
| KubeJS | `2101.7.2-build.368` · Modrinth `umyGl7zF/F2nzeC19` | Narrow exact-recipe/viewer adapter. Build 368 avoids the extra required tooltip dependency introduced by the later researched build. |
| LootJS | `1.21.1-3.7.0+neoforge` · Modrinth `fJFETWDN/5AZDyUSn` | Exact loot adapters. Installed both sides so integrated single-player can run server rules; r5 proves stack loading, while actual loot behavior remains open. |
| Jade | `15.10.6+neoforge` · Modrinth `nvQzSEkH/eYz2YBGT` | In-world process feedback and information-leak test surface. |
| Patchouli | `1.21.1-93-neoforge` · Modrinth `nU0bVIaL/BIogJv2D` | Sparse advancement-locked field journal; presentation only. |
| ModernFix | `5.27.20+mc1.21.1` · Modrinth `nmDcB62a/VsJnrw8k` | Load-time/memory foundation; no progression content. |
| Butchercraft | [`2.6.5`](https://modrinth.com/mod/butchercraft/version/zv719GLo) · Modrinth `MT2Xm0ih/zv719GLo` · `butchercraft-2.6.5.jar` | Narrow physical carcass and meat-hook seam beneath `sbb_core` authority. Broad/late content is gated or recipe-disabled; owner runtime/multiplayer acceptance required. |
| Butchercraft: Tannery | provider [`1.0.3`](https://modrinth.com/mod/butchercraft-tannery/version/gvBK4DPJ) · Modrinth `pJIcKIfo/gvBK4DPJ` · `butchercrafttannery-1.0.3.jar` | Narrow tanning seam; requires Butchercraft `>=2.6.4`. Embedded mod metadata says `1.0.2`; owner must verify identity and compatibility. |

FTB Quests’ exact JAR declares FTB XMod Compat optional. It is deliberately omitted. Better Advancements was removed so FTB Quests is the single progression-map UI.

## Explicit acceptance gap: butchery

Butchercraft and Butchercraft: Tannery are **provider-referenced with an isolated native server route proven**, not integrated-runtime accepted:

- Butchercraft’s exact file is 1,981,194 bytes, SHA-1 `6e58dfdf94c997ba288dd12460d2746852147eba`, SHA-512 `85d761f865e39d80a1746f1e75d26da75bc7ff5f3b647555877adadd65acbd75f4577d731208a72bd7846796e0bde515e1612f824d034a96d3c26d43bba572ee`.
- Tannery’s exact file is 65,934 bytes, SHA-1 `e4d0f093d12db6e51f0d6e1276013ae6a30b1dda`, SHA-512 `c1714811900a724a171f17fa5040fc1fb6dcbefc8536f050de8ecdca2a7de590871bb269e4ddaaa1f6a1afb7b74d6f540ca35514c6dd2e725484e301ac1c200c`.
- Both publish `CC-BY-NC-SA-4.0`; provider references are used and no redistribution permission is inferred beyond those terms.
- Tannery’s Modrinth version is `1.0.3`, but `META-INF/neoforge.mods.toml` says `1.0.2`. This mismatch is preserved, not normalized away.
- The pack narrows their purpose to carcass, meat-hook, and tanning seams; hood/army chances are configured to zero, broad or late recipes are gated/disabled, and the SBB primitive knife is admitted through `c:tools/knife`.

The limited r5 client proves that both files load together in the integrated stack, but it does not exercise their gameplay seam. Carcass-to-hook flow, tanning, progression/EMI exposure, duplicate-drop resistance, restart, multiplayer/team synchronization, and absence of undesired hostility remain blocking owner gates.

## Required Stone Age candidate spike ledger

Official Modrinth project/version metadata was refreshed on 2026-08-29. The table below began as an availability ledger; six exact candidates later received isolated server-runtime probes recorded in [`MOD_FIRST_AUDIT_v0.0.3.md`](MOD_FIRST_AUDIT_v0.0.3.md). No held candidate was silently admitted to the shipping lock. `sbb_core` remains selected where alternatives overlap the first-party authority/physical chain or still lack the required integrated client, restart, staging, attribution, or multiplayer proof.

| Candidate | Exact official 1.21.1 NeoForge evidence | License / dependency / source boundary | Stone Age disposition |
|---|---|---|---|
| Simple Knapping | [`1.1.0`, `LYGihTdT`](https://modrinth.com/mod/simple-knapping/version/LYGihTdT), `simpleknapping-1.1.0.jar`, 2026-08-09 release | `LicenseRef-All-Rights-Reserved`; no dependency declared; [source](https://github.com/winnetrie83/SimpleKnapping), but the current default branch documents a newer target and exact 1.21.1 source-tag correspondence is unresolved. | **Not admitted; custom knapping selected.** Its editable per-world progression/recipe manager, tree restriction, loot/trade replacement, and 5×5 UI overlap canonical rules and need a separate authority/information audit. |
| No Tree Punching Remastered | [`1.1-1.21.1`, `iblEwsh6`](https://modrinth.com/mod/no-tree-punching-remastered/version/iblEwsh6), `notreepunchingremastered-1.1.jar`, 2026-06-18 release | `GPL-3.0-only`; no dependency declared; [source](https://github.com/WoodIsDaniel/No-Tree-Punching-Remastered). | **Not admitted; first-party opening selected.** Its rocks/worldgen, flint and copper tools, vessel, wood-splitting, and vanilla recipe removal duplicate several SBB seams. |
| Treeliable | [`1.1.1-1.21.1-neoforge`, `TbKMMarc`](https://modrinth.com/mod/treeliable/version/TbKMMarc), `treeliable-neoforge-1.21.1-1.1.1.jar`, 2026-08-26 release | `MIT`; optional Cloth Config; [source](https://github.com/evanbones/Treeliable). | **Not admitted; custom felling selected.** Size scaling overlaps, while notch persistence, authored drops, large/custom trees, concurrent players, and automation still need SBB-specific proof. |
| HT's TreeChop | [`0.19.3`, `iLXWmfax`](https://modrinth.com/mod/treechop/version/iLXWmfax), `TreeChop-1.21.1-neoforge-0.19.3.jar`, 2025-03-02 release | `MIT`; no dependency declared; [source](https://github.com/hammertater/treechop). | **Not admitted; custom felling selected.** It is a strong comparison for repeated/size-scaled chops, but its generic tree detection, tool compatibility, shared chopping, fake-player settings, and modded-tree behavior are not an authority/persistence fit without runtime tests. |
| Butchery | [`5.2`, `NBMGfhOg`](https://modrinth.com/mod/butchery/version/NBMGfhOg), `butchery-5.2-neoforge-1.21.1.jar`, 2026-07-29 release | `LicenseRef-All-Rights-Reserved`; no dependency or source URL published in official metadata. | **Rejected in favor of narrow Butchercraft.** The approximately 13.9 MB file advertises corpses, blood, skin racks, salt, rotisserie, mincer, sausage maker, grinder, many mobs, and broad foods; static metadata cannot isolate the small carcass/hook/tanning contract. |
| This Rocks! (Forge port) | [`1.8.0`, `9WI0UM3H`](https://modrinth.com/mod/this-rocks-forge/version/9WI0UM3H), `ThisRocks-1.21-1.8.0.jar`, 2024-06-22 release; provider metadata includes 1.21.1/NeoForge | `MIT`; no dependency declared; [source](https://github.com/Mrbysco/ThisRocksForge). | **Not admitted; custom ground resources selected.** Rocks/twigs overlap SBB, while shells, starfish, pinecones, geysers, extra drops, and worldgen add unrelated leak and balance surfaces. |
| Ground Elements World 2 | [`0.1.5`, `J9t2EBZr`](https://modrinth.com/mod/gew2/version/J9t2EBZr), `gew2-0.1.5-neoforge-1.21_1.21.1.jar`, 2025-09-01 alpha | `GPL-3.0-only`; no dependency or source URL published in official metadata. | **Not admitted; custom ground resources selected.** The alpha pebble/twig worldgen overlaps the implemented bounded seeding path and cannot be source-audited. |
| Passable Foliage | [`9.2.0+neoforge`, `VoxaYvtZ`](https://modrinth.com/mod/passable-foliage/version/VoxaYvtZ), `PassableFoliage-1.21.1-NeoForge-9.2.0.jar`, 2026-08-07 release | `MIT`; requires [Kiwi](https://modrinth.com/mod/kiwi), optional Cloth Config; [source](https://github.com/Snownee/PassableFoliage). | **Held.** Exact target availability exists, but entity collision, fall damage, riding, mob navigation, tree work, client/server behavior, and the added Kiwi chain have no SBB runtime acceptance. |
| Falling Leaves (NeoForge/Forge) | [`1.21.1-2.5.1`, `PVzaPLSv`](https://modrinth.com/mod/fallingleavesforge/version/PVzaPLSv), `fallingleaves-1.21.1-2.5.1.jar`, 2025-02-26 release | `LGPL-3.0-only`; client-only, no dependency declared; [source](https://github.com/Cheaterpaul/fallingleaves). | **Held.** Exact target availability exists, but particles, visibility/readability, accessibility, performance, resource packs, and dense/custom canopies have no owner visual/runtime evidence. |
| Herd Instinct | [`1.1.0-1.21.1`, `O5Ddijp5`](https://modrinth.com/mod/herd-instinct/version/O5Ddijp5), provider file `herdinstinct-neoforge-1.0.0.jar`, 2026-07-16 release | `MIT`; requires [YACL `3.8.2+1.21.1-neoforge`](https://modrinth.com/mod/yacl/version/7TVdVtxF); [source](https://github.com/JakobJohann/HerdInstinct). | **Optional lead, not admitted.** Reactive livestock is already first-party; herd fan-out radius, pathfinding cost, attack attribution, penned animals, multiplayer, and the provider-version/filename mismatch require a focused runtime spike. |

Butchercraft’s narrow static admission is not a live victory over Butchery. It is the smaller, source-visible integration selected for owner testing; the comparison remains provisional until carcass, hook, tanning, duplicate-drop, hostility, and multiplayer gates pass.

## Held or rejected for this milestone

| Component | Disposition | Reason |
|---|---|---|
| Better Advancements | Removed | Competes with FTB Quests for progression presentation. |
| FTB XMod Compat | Omitted optional | Not required by the selected PS/FTB integrations. |
| Cold Sweat | Held | Temperature-only configuration and removal of weather-chore behavior are not proven live. |
| Farmer’s Delight | Held | Recipes, food, village loot/trades, knives, and automation require complete concealment audit. |
| Create | Watchlisted | Ponder, EMI, recipes, contraptions, deployers, mobile inventories, fake players, loot, and transfer concealment are unproven. |
| AStages | Rejected as authority | Attribution/fake-player and ownerless-machine fallbacks do not meet the fail-closed contract. |
| Legacy terrain replacements | Removed from scope | See [ADR-0007](decisions/ADR-0007-remove-legacy-terrain-preset.md). |

Every other researched candidate remains outside the runtime. Full official-source evidence, licenses, dependency edges, and limitations remain in [Dependency Licenses](DEPENDENCY_LICENSES.md), [Mod Candidates](MOD_CANDIDATES.md), and [Research Sources](RESEARCH_SOURCES.md).

## Admission gate

The exact 15-file stack still needs clean-client, integrated-server, dedicated-server, two-player, restart, resource-reload, UI, memory, and information-leak evidence. A successful static lock check proves identity and source-pack integrity only.
