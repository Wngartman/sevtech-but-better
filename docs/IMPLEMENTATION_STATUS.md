# Implementation Status

**Candidate:** `0.0.3-prealpha — Stone and Flame live polish`<br>
**Snapshot:** 2026-08-29<br>
**State:** automated suite passed; final clean-client `r3` smoke and milestone acceptance pending

This page separates implemented source, evidence already collected, and unrun acceptance work. A passing build, isolated mod probe, or earlier client run is not evidence that the final export passed the complete gameplay matrix.

## Implemented in the current candidate

- Java 21 / NeoForge 21.1.249 `sbb_core` remains the server-owned authority for civilization stage, heat tier, milestones, archive, mob profile, and personal expertise/reputation records.
- The generated Stone Age presentation has 8 chapters and 61 quests: 36 required, 14 optional, 6 mastery, and 5 invisible story nodes. Ordinary dependent quests hide until startable, task icons are explicit, and all 61 legacy milestone advancements are presentation-hidden to avoid duplicate advancement/quest UI.
- Seventeen canonical ProgressiveStages definitions now live in the mod's native config path. Bundled showcase stages are excluded, EMI lock presentation is configured, and settlement recipe visibility is stage-owned instead of permanently removed by KubeJS.
- Opening gathering uses canonical branch/fiber tags, broader biome coverage, and a bounded non-destructive spawn fallback. Loose resources save/render orientation, loose stone has a low three-dimensional model, and the bedroll uses a three-dimensional wool-and-strap model.
- Six opening-item proxies were replaced with original 16×16 RGBA textures: plant fiber, sharp flake, hafted knife, cordage, unfired vessel, and fired vessel.
- Default Options 21.1.8 plus Balm 21.0.65 seed conflict-free first-run controls without overwriting later player changes: Space is Jump, FTB Quests Recenter is unbound, and Open Quests is Right Bracket.
- Patchouli 93 and Butchercraft 2.6.5 use exact known config schemas. Narrow reference-only resource adapters cover confirmed upstream Butchercraft model gaps without bundling or copying third-party textures.
- Runtime-log validation fails on config correction, model/texture load failures, showcase-stage fallback, nonzero KubeJS failed-recipe counts, and fatal KubeJS contexts. The firestarter recipe now uses the valid `equipment` crafting-book category discovered by the second clean-client run.
- The exact runtime lock contains 17 provider-referenced files. No third-party JAR is committed or bundled in the exported artifacts.

## Evidence collected

- `RUN_AUTOMATED_TESTS.ps1 -Online` passed after the authored-stage and firestarter fixes: 566 source files, 88 deterministic generated files, 61 quests, 17 stages, 61 hidden advancements, 52 bypass assertions, 17 provider files, and 78 indexed pack files.
- The same run passed 22 progression tests, 47 pack/Stone Age tests, online-provider validation, and the Java/Gradle build.
- Fifteen of fifteen GameTests passed on the preceding source snapshot, including runtime ground-resource orientation and opening branch/fiber guarantees. Because config placement and the firestarter recipe changed afterward, the final post-fix GameTest rerun remains pending.
- A clean imported `r2` client passed the pre-world log gate, loaded a disposable survival world, loaded 17 stage definitions, cached 17 stages, and loaded 8 quest chapters/61 quests. The run was stopped after the log scanner exposed the invalid firestarter category; that defect is fixed in source and exports, but the final `r3` run has not yet passed.
- Deterministic double-build and artifact inspection passed with 17 client provider references, 14 server provider references, and zero bundled third-party JARs:
  - `SevTech-But-Better-0.0.3-prealpha.mrpack`: `ea6d22484d1ce882f6b9ee29dc7b0f0fa26a1693bc36789df62de97d16b1d288`
  - `SevTech-But-Better-0.0.3-prealpha-server.zip`: `6e39d0c3d5da05cfed8cb9218ebd39c709c6e51400d8faec473ea2405263e464`
  - `sbb_core-0.0.3-prealpha.jar`: `1082aa61672fa5f672a1f7b29b2b43a47c587542f7fd39bbcae70c499c7c89d3`
- Isolated exact-version probes established conditional mod-first findings: HT TreeChop can provide shared persisted multi-hit felling but needs a thin SBB adapter; Thief exposes usable crime events but still needs real-village/integrated acceptance; Butchercraft/Tannery produced a native cow carcass and exercised the scrape/tan route but still needs progression and multiplayer acceptance. These results did not change the shipping ownership manifest.

## Required before Phase 5 acceptance

- Pass the final clean imported-client `r3` startup/world log scan after the firestarter fix.
- Verify clean-instance controls, inventory-button/Right-Bracket/physical-journal quest access, quest visibility/prose, initial EMI disclosure, resource rendering, first-resource updates, bare-hand tree denial, translations, models, textures, and toast behavior.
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
- The final live EMI refresh/reveal path and full client accessibility matrix are not yet accepted.
- Tannery's provider version is `1.0.3`, while its embedded mod metadata reports `1.0.2`.

The current evidence and remaining manual route belong in [LIVE_TEST_REPORT_v0.0.3.md](LIVE_TEST_REPORT_v0.0.3.md) and [MANUAL_TEST_HANDOFF_v0.0.3.md](MANUAL_TEST_HANDOFF_v0.0.3.md). Until those gates pass, keep the pull request draft and do not merge, tag, release, deploy Pages, publish to CurseForge, or accept a server EULA on behalf of the owner.
