# Mod-First Audit — v0.0.4 Primitive Foundation

**Evidence level:** source-tree review plus online automated and headless GameTest validation on 2026-08-30<br>
**Baseline:** `acf4c2746549dcb8a40bb59bbb9dc4570ebec45a`<br>
**Acceptance:** not granted; exact-current automation and final deterministic build/inspection pass, and the canonical client has only a bounded 1/20 meadow startup/basic-UI/two-reload smoke with 0/12 quests. Earlier dedicated evidence used pre-refresh builds; the exact server ZIP, Jade/fishing/food/deadfall/snow gameplay, full route, and higher gates remain open

## Binding architecture decision

Generic gameplay mechanics are implemented in this order:

1. focused mod;
2. focused mod plus configuration, datapack, or KubeJS;
3. focused mod plus a thin `sbb_core` adapter; and
4. custom code only when no suitable focused mod exists.

`sbb_core` owns shared civilization state, cross-mod evidence, access-token projection, team/rejoin reconciliation, story state, diagnostics, migrations, leak protection, and truly unique gaps. It does not keep a player-facing fallback for a selected provider.

## Selected primitive owners

| Capability | Authoritative provider | Retained SBB seam | Current unresolved gate |
|---|---|---|---|
| Natural ground rocks and fallen sticks | This Rocks! (Forge) `1.8.0` | Compact selection-shape mixins, provider-ID/evidence mapping, configured/placed overrides, and an Overworld target that admits air or thin snow at the native `MOTION_BLOCKING_NO_LEAVES` cell. Vanilla `SimpleBlockFeature` still calls provider `canSurvive` there and replaces the snow. There are zero custom `canSurvive`/snow handlers or policies. | No provider density switch; `gravel_rock` requires literal gravel. The target does not change Nether behavior, density/biome ownership, air-above-snow survival/model offset, or snow preservation. Twenty-start, snowy-chunk placement, targeted-biome availability, pickup, collision, and visual fit are unverified. |
| Physical tool-head shaping | Simple Knapping `1.1.0`, exact pin `LYGihTdT` | Active-pattern stage gate, flint-type datapack override using `rocks:cobblestone_splitter`, count-one knife-blade recipe override, and dedicated-only cancellable `HEAD` network mixin | Pre-cleanup disposable dedicated fresh/restart/reload cycles pass. Exact-export repetition, provider per-world SavedData overlay, physical guide/pattern reveal, player persistence, and multiplayer behavior remain unverified. |
| Plant fiber, twine, primitive knife, primitive hatchet | Primitive Start `1.0.0` | Recipe rewrites, extra vegetation recognition, evidence observation, and stage projection | In-world vegetation coverage, alternate handles, tool behavior, recipe discoverability, and visual fit are unverified. |
| First campfire | Build Your Campfire `2.2.0+1.21.1-neoforge` | Four-firewood provenance and ignition milestone observer; shortcut recipes removed | Dual-flint ignition uses provider RNG (8/27 success per attempt, with a 1/9 main-flint consumption branch). Construction, feedback, rain, cooking, and survival feel are unverified. |
| Standing-tree felling | HT's TreeChop `0.19.3` | Canonical-hatchet whitelist/config plus start/finish evidence and exactly-one durability-charge bridge | The intended 20–40 second feel, actual durability, jungle/player-built trees, save/reload, and two-client cooperation are unverified. |
| Species carcasses and butchery | Butchercraft `2.6.5` | Canonical knife/data-recipe/evidence bridges | Integrated drops, no-duplication behavior, every species route, rendering, restart, and multiplayer handoff are unverified. |
| Pinned disabled dependency | Butchercraft: Tannery provider `1.0.3` | No mechanic; all recipes disabled | Embedded mod metadata reports `1.0.2`. No current or future ownership/admission is granted; any hide-processing route requires separate admission and live testing. |
| Livestock retaliation | Friendly or Not `1.0.4` | Species mixin limits it to adult cows/pigs through `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`; a second narrow redirect uses `dev.sbb.core.compat.ButchercraftGoalPolicy` to suppress only Butchercraft's `AngryAnimalTargetGoal` and `AngryAnimalAttackGoal` while preserving its clothing/carcass/hook behavior | The second clean-world attempt crashed at 08:27:37 on a non-private `FriendlyOrNotSpeciesMixin` helper; the compat-policy extraction repaired that structure. Provider still lacks the desired adult/max-reactor/per-species force controls, and live AI/damage/knockback/disengagement/multiplayer attribution remain unverified. |
| Low-level stealing, witness, and vanilla reputation | Thief `1.2.4` | Civilization-scale narrative/metastate interpretation only | Real-village theft/witness behavior, restart, restitution, multiplayer attribution, and proof that no duplicate SBB handler remains active are unverified. |

## Foundation services

| Service | Owner | Boundary |
|---|---|---|
| Civilization and milestone authority | `sbb_core` | Sole server-authoritative state; quest completion cannot grant access by itself. |
| Access projection and viewer enforcement | ProgressiveStages `3.0.3` | Rebuildable projection from persisted SBB milestones, not authority. |
| Quest presentation | FTB Quests `2101.1.34` | Five chapters and 12 required quests; evidence-backed UI only. |
| Team identity | FTB Teams `2101.1.11` | Shared token/team identity beneath SBB reconciliation. |
| Recipe/item viewer | EMI `1.1.24+1.21.1+neoforge` | Static snapshots are sparse and monotonic. The canonical fresh meadow smoke repeated the corrected exact-four Page 1 of 1 surface with Blood absent before and after reload. Later live transitions and progression persistence remain unverified. |
| In-world overlay | Jade `15.10.6+neoforge` | Presentation only. Pack-owned `config/jade/plugins.json` disables ProgressiveStages `stage_lock` and `stage_lock_entity` after live testing exposed that duplicate enforcement path as a blocker. Fresh exact-export retest remains pending. |
| Fishing food option | Vanilla fishing rod with Primitive Start inputs | Pack recipe is now a shapeless true-2×2 hand craft using two sticks plus two twine. The command-free food-route retest remains pending. |
| Narrow data integration | KubeJS/LootJS | Recipe, loot, datapack, and viewer seams only; neither is progression authority. |

## Ownership consequences

The current working tree removes or retires SBB ground-resource blocks/worldgen, custom fiber/cordage, custom knapping surface and tool heads, custom first-hour knife/hatchet/firestarter, custom campfire/hearth path, custom felling blocks/scanner, generic carcass, custom livestock retaliation, and low-level village-law engine. The detailed source inventory is in [PRIMITIVE_DELETION_REPORT_v0.0.4.md](PRIMITIVE_DELETION_REPORT_v0.0.4.md).

Dormant persisted legacy schema remains for migration compatibility: mob-profile override, player expertise/reputation/join-grace, and crime/restitution records still serialize/deserialize and retain low-level model/service APIs. Normal gameplay events, the spawn director, and transfer policy do not activate those retired behaviors. Permission-2 `/sbb repair` may inspect or normalize retained legacy tombstone state—including pit-kiln/charcoal/copper tombstones implied by loaded legacy heat—but does not project current access tokens or create a normal gameplay route. Treat this as migration/retirement debt, not active later-age gameplay or a fallback mechanic.

Exact-current automation passes 122/122: core 47 across 16 suites, pack 70, and GameTests 5; the stale 22-test v0.0.1 later-age progression-spec contract is retired and excluded. Exact provider metadata covers 24 pins/116 indexed sources, and repository validation covers 386 release-candidate files. Final inspected outputs are core `FB145F…`, MRPACK `A6EB09…`, server ZIP `69B389…`, and manifest `F84981…`. The canonical MRPACK passed fresh isolated import, 29-mod Survival/Normal/commands-off meadow startup at `-2.5 / 110 / 6.5`, exact-four EMI/Read the Ground rendering, and two basic save/reloads. It ran about 3m39 in-world over about 5m02 wall time and completed 0/12 quests. The matrix is 1/20 meadow startup/basic UI only; the exact server ZIP is unexecuted, and no completed provider gameplay route, multiplayer, progression persistence, full visual matrix, migration, or owner acceptance is implied.

## Rejected overlap policy

- No permanent Primitive Start + No Tree Punching Remastered overlap is admitted.
- No second ground-resource, knapping, fiber/twine, campfire, felling, carcass, retaliation, or crime engine remains as a live fallback.
- Visual improvement should override the selected registry item's resource, not introduce a duplicate item solely for appearance.
- Pottery, charcoal, copper, permanent hearths, proper beds, rituals, and later settlement mechanics remain outside v0.0.4.
