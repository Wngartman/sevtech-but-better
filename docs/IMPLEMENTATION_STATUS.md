# Implementation Status

> [!CAUTION]
> **Historical and superseded:** this records the bounded `0.0.1-prealpha` snapshot. It is not current implementation status. See [Known Limitations — 0.0.2](KNOWN_LIMITATIONS_v0.0.2.md) and the [0.0.2 results template](MANUAL_TEST_RESULTS_v0.0.2.md).

**Candidate:** `0.0.1-prealpha — The Hungry Night`<br>
**Snapshot:** 2026-08-29<br>
**State:** compiled candidate awaiting owner gameplay acceptance

This page separates implemented code from checks that have actually run. A successful Java build or static policy check is not a Minecraft gameplay result.

## Implemented in the candidate

- Java 21 / NeoForge 21.1.249 `sbb_core` with one Overworld `SavedData` authority for the shared civilization stage, heat tier, milestones, archive, mob profile, and per-player expertise/reputation records.
- Finite world gathering, stone/flint shaping, cordage and hafting, primitive wood processing, fish trap, carcass processing, protected first hearth, bedroll, physical pit kiln, charcoal and copper-heat proofs, proper-bed gate, village witness/restitution state, reputation-based villager interaction warning/refusal hooks, nearby golem anger/restitution-calming hooks, selected-vanilla-block archaeology discovery, and one stage-aware vanilla-zombie equipment transition.
- Permission-gated status, stage, audit, repair, registry, and mob-profile commands.
- Packwiz metadata for eight gameplay/foundation mods plus Rhino; KubeJS, LootJS, EMI, Patchouli, Jade, and advancement/config adapters; deliberate opening recipe/loot restrictions and static EMI exclusions.
- Machine-readable progression schema/manifest, declared registry snapshot, unclassified report, deterministic client/server export, local Packwiz bootstrap, and artifact inspection.
- Responsive static project site, pinned GitHub Actions workflows, issue/PR templates, dependency/license register, and owner-only GameTest/server/manual acceptance scripts.

## Verified without launching Minecraft

- `sbb_core` compiled and its latest isolated JUnit run completed 45 tests with zero failures, errors, or skips.
- Three NeoForge GameTest methods compile and package with the empty test structure. They have **not** been executed because they start a Minecraft test server.
- Progression validation completed 22 tests and pack/adapter validation completed 17 tests, all passing.
- Online metadata validation matched all nine locked Modrinth files to Minecraft 1.21.1 and NeoForge, and the Packwiz index contains 27 owned/provider metadata entries.
- The repository scan covered 281 source files and passed local Markdown links, secret patterns, machine-specific path checks, site structure, Node syntax, and the pinned Gradle wrapper/distribution hashes.
- Deterministic double-build and artifact inspection passed: nine client provider references, seven server provider references, all 18 pack-owned files and three embedded owner tools matched byte-for-byte, zero third-party JARs were bundled, and no EULA or claimed Minecraft/server execution state was present. The canonical artifacts also byte-matched the independent clean-checkout Windows CI build.
- The declared registry snapshot has zero current findings but remains `ACTION_REQUIRED` because only a live owner-run world can capture the complete runtime registry.

## Not implemented in `0.0.1`

- Stolen-item provenance on item stacks, runtime `TransferPolicy` calls, and group-laundering attribution. The existing transfer policy is a pure unit-tested design hook only.
- Interception of external storage, hopper, pipe, mod-machine, or fake-player transfers. Player inventory classification/quarantine does not prove those paths closed.
- Villager price modification or regional trade/gossip consequences. Reputation-based interaction warning/refusal and nearby golem anger/calm are source-wired, narrower hooks.
- A full generated custom multi-age ruin. This historical snapshot’s discovery hook recognizes selected vanilla ruin/archaeology blocks; current `0.0.2` source adds only a sparse, runtime-unverified sealed-hearth block pile.
- Live stage-driven EMI refresh or post-stage reveal. The current KubeJS viewer exclusions run statically at startup.

## Implemented but not runtime verified

- Client launch, resource rendering, sounds, tooltips, static EMI/Patchouli/Jade presentation, advancement visibility, or the feel and pacing of primitive interactions.
- Fresh-world spawn safety across seeds/biomes, structure and village bypasses in generated worlds, restart persistence, integrated-server behavior, or a real dedicated-server lifecycle.
- Two-player synchronization, player handoff/quarantine behavior, join-in-progress grace, sleep percentage, live village witness attribution, villager refusal, or golem response.
- GameTests, full runtime registry capture, dynamic post-stage recipe/loot restoration, or compatibility of the provider-marked beta/client files.

The exact owner route, evidence locations, pass criteria, and known limitations are in [MANUAL_TEST_HANDOFF.md](MANUAL_TEST_HANDOFF.md). Do not publish a final gameplay release or tag until those results are returned and reviewed.
