# Stone Age v0.0.3 execution plan

Status: active live-rebuild milestone. Owner gameplay acceptance is not granted.

## Frozen starting point

- Working branch: `milestone/stone-age-v0.0.2`
- Accepted baseline: `feb8855c95928858faff0d81fe79c96017fe6eda`
- Local rollback reference: `backup/stone-age-v0.0.2-feb8855`
- Draft pull request: `#1`
- Owner evidence: five screenshots preserved under `docs/live-feedback/v0.0.2/`

## Ordered gates

1. **Startup and controls** — clean-import key defaults, no critical conflicts, no script/data/mod startup errors.
2. **Quest and discovery UX** — natural prose, readable chapters, genuinely hidden future nodes, nearly empty opening EMI.
3. **Mod-first ownership** — live-probe focused candidates; replace generic custom systems only when the replacement passes the exact pack contract.
4. **Opening reliability and presentation** — jungle and cross-biome materials, tag-equivalent branches/fiber, low ground models, aligned shapes, final textures and translations.
5. **Causal route and enforcement** — live stage refresh, bypass snapshots, species-aware butchery, physical processes, restart-safe progression.
6. **Runtime proof** — run GameTests, clean-client smoke, targeted worlds, 50-seed audit, full survival-to-copper route, and the strongest safe two-player/dedicated-server test available.
7. **Publication handoff** — deterministic artifacts, clean logs, reconciled reports, green CI, updated draft PR. No merge, tag, release, Pages deployment, or CurseForge publication.

## Current evidence snapshot

- Source candidate `84b5b81` generates 89 deterministic quest files, loads 18 ProgressiveStages definitions, and passes the repository suite plus 15/15 exact-source GameTests.
- Final-client candidate MRPACK `b289b0353d5793b82c0f2757523058f61e9f074ea637afd0f77cde0cfb645dac` imported cleanly in r5. Before pickup, EMI showed exactly stick, guidebook, loose stone, and plant fiber, with no water, lava, or milk.
- Natural east-facing loose-stone pickup projected `awakened` plus `stone_knowledge`, completed the quest, and reloaded EMI in 120 ms to exactly six entries by adding loose flint and sharp flake. Same-JVM rejoin preserved the completed quest and six entries with a 48 ms reload; two disconnects and final exit were clean.
- r5 is limited developer smoke, not a pristine route or owner acceptance. The player died to a zombie during automation calibration; temporary controls and Peaceful difficulty were used, then fully restored with Normal difficulty before rejoin and exit.
- The full command-free Copper Dawn route, targeted biome/process/adversarial worlds, 50-seed matrix, exported dedicated restart, two-player reconciliation, complete visual matrix, and owner acceptance remain unverified.

## Independent workstreams

- Mod ownership, licenses, provider identities, and isolated probe design.
- FTB Quests layout/visibility/prose, key defaults, and information gating.
- Assets, voxel shapes, starter-resource availability, and visual evidence.
- Root integration, runtime harness, live testing, final decisions, and PR evidence.

## Evidence rule

Every decision is labeled `STATIC`, `COMPILED`, `SERVER-RUN`, `CLIENT-RUN`, `MULTIPLAYER-RUN`, or `OWNER-UNVERIFIED`. A failed higher gate blocks lower-priority atmosphere/world-identity work. This file is updated as evidence changes; it is not a substitute for `LIVE_TEST_REPORT_v0.0.3.md`.
