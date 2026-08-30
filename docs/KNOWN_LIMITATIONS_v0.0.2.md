# Known Limitations — 0.0.2-prealpha

**Snapshot:** 2026-08-29

**Meaning:** known evidence gaps and bounded implementation limits; not an accepted gameplay release

## Build and runtime evidence

- The coordinated `0.0.2-prealpha` build at source/artifact commit `bcc827d` passed bounded repository, generated-content, policy, pack-content, online-provider, Java 21, deterministic double-build, and artifact-inspection checks. The exact artifacts and hashes are recorded in [the manual handoff](MANUAL_TEST_HANDOFF_v0.0.2.md#1-first-build).
- The canonical `.mrpack`, server ZIP, and `sbb_core` JAR contain zero third-party JARs. Packwiz's scratch-only diagnostic Modrinth export could not natively reference the three CurseForge-identified FTB Maven files, so that diagnostic embedded and exact-hash-verified those three files only in scratch; it is not a canonical distribution artifact.
- No current evidence proves a clean client, integrated-server, or dedicated-server launch of the final 15-file locked stack.
- The JUnit result is 81 tests across 21 suites with no failures, errors, or skips. Twelve Minecraft GameTests compile-register; none was run.
- No owner gameplay, restart, performance, visual, or multiplayer result has been returned for this milestone.

## Generated progression

- The 61 quest nodes, 61 hidden advancements, 17 ProgressiveStages files, and FTB configuration are generated/static candidates. Static validation proves deterministic shape and references, not live task triggers.
- FTB Quests, FTB Teams, ProgressiveStages, and EMI integration is source/config verified only. Live token sync, team changes, quest refresh, reload, reconnect, and EMI cache invalidation are unverified.
- FTB Quests is configured to return one lost physical quest book through its **Emergency Items** UI with a 300-tick cooldown. Delivery, recovery, cooldown, and duplicate resistance are unverified in Minecraft; no crafting recipe is promised.
- `sbb:controlled_heat_future` is an intentional hidden placeholder, not implemented Age 1 gameplay.

## Physical systems: compiled, not runtime-accepted

- Knapping, felling, stump processing, handstone, stone hammer, fire ignition, food causality, shelter, woven storage, reactive livestock, copper casting, ground resources, and the sealed-hearth story site passed the final bounded build/static checks.
- Models, collision, animation, sound, drops, durability, break/recovery, chunk persistence, concurrent-player behavior, visual readability, and complete event causality for those paths are unverified in Minecraft.
- Their quest nodes and resource IDs describe intended contracts; generated JSON and a passing Java build do not make them runtime-complete.

## Food and butchery

- Butchercraft `2.6.5` and Butchercraft: Tannery’s provider `1.0.3` file are statically admitted for narrow carcass/meat-hook/tanning seams; neither has runtime compatibility evidence.
- Tannery embeds mod version `1.0.2`, which disagrees with the provider version. The mismatch may affect dependency displays, diagnostics, or compatibility logic and must be observed live.
- Complete passive-mob coverage, carcass rendering/interaction, hide depth, hook/tanning recovery, duplicate-drop resistance, decay, fake-player killing, broad recipe hiding, undesired hostility, and multiplayer handoff remain unverified.
- Both files publish `CC-BY-NC-SA-4.0`; they remain provider references and are not bundled by this repository.
- Exact structure/fishing/archaeology/village loot transformations are static LootJS candidates and require live roll inspection.

## Authority, transfers, and automation

- `sbb_core` is canonical, but the projected token stack has not been proven live across restart or team changes.
- Player-inventory quarantine does not establish complete interception of hoppers, pipes, modded storage, container items, fake players, or unattended machines.
- Group laundering and durable stolen-item provenance are not implemented end-to-end.
- Create, external pipes, AE2, deployers, contraptions, and third-party fake-player systems are absent. Their matrix result is `N/A—not admitted`, not passed.

## Villages and story

- Village identity/ownership, regional gossip, contracts, group consequences, trade-price changes, and stable restitution semantics are incomplete.
- Source-visible refusal/golem hooks are not owner-executed evidence.
- Source defines one sparse `sbb_core:sealed_hearth_marker` block-pile feature at one attempt per 192 chunks. It is not a multi-age ruin complex; generation, placement rate, rendering, no-loot behavior, interaction, exact-coordinate recording, persistence, and late-join archive replay are unverified.
- Selected vanilla ruin/archaeology clue hooks remain additional source candidates, not accepted story behavior.
- Late-join archive replay, duplicate clue prevention, and clue-location persistence remain unverified.

## Information hiding

- ProgressiveStages config requests complete EMI locked-entry hiding, but live initial hide and refresh are unverified.
- Patchouli advancement locking is presentation only and can be disabled client-side; enforcement cannot depend on it.
- Jade, tooltips, item names, creative/command-granted stacks, recipe book, FTB dependency lines, favorites, and third-party viewer plugins may disclose future content until tested.
- Runtime registry classification remains incomplete for future mods; admission requires an exact manifest and live audit.

## World and balance

- Only default Modern Vanilla terrain is in scope. The previously proposed legacy terrain preset was removed; see [ADR-0007](decisions/ADR-0007-remove-legacy-terrain-preset.md).
- No seed matrix proves accepted ground-resource and food availability across ordinary temperate, dry, snowy, forest, shore, and plains starts.
- The read-only `/sbb audit spawn` command is compiled and headless-console-compatible, but the required 50-world/10-category matrix has not been run. Its radius-24 report does not load extra chunks and cannot prove visual discoverability or route timing.
- The fallback tuft now has a source-level guarantee of 2 fiber and 2 knife-gated wild roots; placement, visibility, pickup, gating, and seed coverage remain unverified in Minecraft.
- All timings and interaction counts in [Balance Targets](STONE_AGE_BALANCE_TARGETS.md) are hypotheses.
- Mob profile transitions, equipment finalization, join grace, spawn safety, and performance still require live evidence.

## Publication constraints

- The public name remains uncleared and the repository-wide reuse license remains undecided.
- Third-party all-rights-reserved files are provider references only; no redistribution permission is invented.
- There is no accepted gameplay release. Pages and README status must continue to say “awaiting owner gameplay acceptance.”
