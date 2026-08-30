# Implementation Status

**Candidate:** `0.0.3-prealpha — Stone and Flame live polish`<br>
**Snapshot:** 2026-08-30<br>
**State:** automated suite, 15/15 GameTests, and the bounded r5 opening/reveal/rejoin client smoke passed; full-route and owner acceptance remain pending

This page separates implemented source, evidence already collected, and unrun acceptance work. A passing build, isolated mod probe, or earlier client run is not evidence that the final export passed the complete gameplay matrix.

## Implemented in the current candidate

- Java 21 / NeoForge 21.1.249 `sbb_core` remains the server-owned authority for civilization stage, heat tier, milestones, archive, mob profile, and personal expertise/reputation records.
- The generated Stone Age presentation has 8 chapters and 61 quests: 36 required, 14 optional, 6 mastery, and 5 invisible story nodes. Ordinary dependent quests hide until startable, task icons are explicit, and all 61 legacy milestone advancements are presentation-hidden to avoid duplicate advancement/quest UI.
- Eighteen ProgressiveStages definitions now live in the mod's native config path: 17 earned access tokens and one never-granted future lock. Bundled showcase stages are excluded, EMI lock presentation is configured, and settlement recipe visibility is stage-owned instead of permanently removed by KubeJS.
- Opening gathering uses canonical branch/fiber tags, broader biome coverage, and a bounded non-destructive spawn fallback. Loose resources save/render orientation, loose stone has a low three-dimensional model, and the bedroll uses a three-dimensional wool-and-strap model.
- Six opening-item proxies were replaced with original 16×16 RGBA textures: plant fiber, sharp flake, hafted knife, cordage, unfired vessel, and fired vessel.
- Default Options 21.1.8 plus Balm 21.0.65 seed conflict-free first-run controls without overwriting later player changes: Space is Jump, FTB Quests Recenter is unbound, and Open Quests is Right Bracket.
- Patchouli 93 and Butchercraft 2.6.5 use exact known config schemas. Narrow reference-only resource adapters cover confirmed upstream Butchercraft model gaps without bundling or copying third-party textures.
- Runtime-log validation fails on config correction, model/texture load failures, showcase-stage fallback, nonzero KubeJS failed-recipe counts, and fatal KubeJS contexts. The firestarter recipe now uses the valid `equipment` crafting-book category discovered by the second clean-client run.
- The exact runtime lock contains 17 provider-referenced files. No third-party JAR is committed or bundled in the exported artifacts.

## Evidence collected

- `RUN_AUTOMATED_TESTS.ps1 -Online` passed after the authored-stage, firestarter, EMI-fluid, and runtime-scanner fixes: 89 deterministic generated files, 61 quests, 18 stage definitions, 61 hidden advancements, 72 bypass assertions, 17 provider files, and 80 indexed pack files.
- The same run passed 22 progression tests, 51 pack/Stone Age/butchery tests, online-provider validation, and the Java/Gradle build.
- Fifteen of fifteen GameTests passed on the current core source, including runtime ground-resource orientation, opening branch/fiber guarantees, stage projection, and the tested persistence contracts. The headless runtime loaded all 18 stage definitions.
- Clean-client r3 proved the rebuilt opening quest graph and prose, but failed its key-default, initial-EMI, and disconnect gates. Fresh r4 proved the corrected controls and quest access, then exposed water, lava, and milk in the otherwise-correct opening EMI index. Fresh r5 proved the fluid fix with exactly four initial entries, then a natural loose-stone pickup granted awakened + stone knowledge and refreshed EMI live to exactly six. The same client JVM saved, rejoined, preserved quest/stage/six-entry visibility, disconnected twice without the old logout race, and exited normally. Because automation suffered a pre-progression zombie death and temporarily changed controls/difficulty before restoring them, r5 is limited developer smoke rather than pristine survival or owner acceptance.
- Candidate artifact construction and inspection passed with 17 client provider references, 14 server provider references, and zero bundled third-party JARs. A clean detached snapshot containing the reconciled documentation/evidence reproduced the frozen `dist/SHA256SUMS.txt` bytes, passed 15/15 GameTests, and passed the milestone branch CI gate.
- Isolated exact-version probes established conditional mod-first findings: HT TreeChop can provide shared persisted multi-hit felling but needs a thin SBB adapter; Thief exposes usable crime events but still needs real-village/integrated acceptance; Butchercraft/Tannery produced a native cow carcass and exercised the scrape/tan route but still needs progression and multiplayer acceptance. These results did not change the shipping ownership manifest.

## Required before Phase 5 acceptance

- Repeat the opening in a new pristine owner r6-or-later import; r5 already proves the bounded developer path but does not replace owner acceptance.
- Repeat r3's inventory-button and physical-journal access under owner acceptance, then complete the genuinely unrun surfaces: every GUI scale/chapter, branch/fiber proximity and rendering, bare-hand tree denial, the full translation/model/texture matrix, and later-stage reveal behavior.
- Run the 50-seed Modern Vanilla spawn/resource matrix.
- Complete a command-free survival route through first cast copper and the Age 1 handoff.
- Launch the exported dedicated server and verify save/restart persistence and join-in-progress.
- Complete the two-player shared-progression, resource, sleep, handoff, village-crime, and restitution matrix.
- Exercise targeted biome, village, tree-felling, kiln, copper, loot, structure, automation, and out-of-order/adversarial paths.
- Review the UI at GUI scales 1–4 and complete the remaining asset/particle/proxy audit.

## Known implementation boundaries

- Stolen-item provenance, group-laundering attribution, comprehensive hopper/pipe/mod-machine/fake-player interception, village price/regional gossip, and a generated multi-age ruin complex are not implemented end to end.
- The live registry remains incomplete and report-only outside named critical shortcuts.
- The sparse sealed-hearth story site still lacks the required generation, discovery, rendering, and persistence matrix.
- r5 fresh-client evidence proves the standard fluid-hiding tag, one natural first-resource stage transition, immediate four-to-six EMI reveal, and same-JVM persistence/rejoin. No claim extends to later reveals, the full client accessibility matrix, a no-death route, or survival-to-copper pacing.
- Tannery's provider version is `1.0.3`, while its embedded mod metadata reports `1.0.2`.

The current evidence and remaining manual route belong in [LIVE_TEST_REPORT_v0.0.3.md](LIVE_TEST_REPORT_v0.0.3.md) and [MANUAL_TEST_HANDOFF_v0.0.3.md](MANUAL_TEST_HANDOFF_v0.0.3.md). Until those gates pass, keep the pull request draft and do not merge, tag, release, deploy Pages, publish to CurseForge, or accept a server EULA on behalf of the owner.
