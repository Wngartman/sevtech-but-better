# Next Actions

The `0.0.2-prealpha` Stone Age candidate is built and statically validated at commit `bcc827d`; it is now at the owner-acceptance gate. Do not begin Age 1 or describe gameplay as verified before that gate closes.

## 1. Preserve or reproduce the frozen candidate

From the repository root:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
```

The recorded `0.0.2-prealpha` client `.mrpack`, server ZIP, `sbb_core` JAR, and `dist/SHA256SUMS.txt` are listed with exact SHA-256 values in [the handoff](docs/MANUAL_TEST_HANDOFF_v0.0.2.md#1-first-build). The deterministic double-build and canonical artifact inspection passed, and the canonical artifacts contain zero third-party JARs. A build or static test must not be reported as a Minecraft launch.

## 2. Freeze identity before field testing

- Record the final Git commit and all artifact SHA-256 values.
- Confirm the final exact third-party pins match `pack/runtime-mods.lock.json`.
- Confirm Better Advancements, FTB XMod Compat, Create, and every held candidate are absent.
- Confirm the committed lock resolves Butchercraft `2.6.5` and Tannery’s provider `1.0.3` file without any manual substitution.
- Preserve the Tannery identity warning: the provider file says `1.0.3`, while its internal mod metadata says `1.0.2`.

## 3. Run the owner-only integration gates

Follow [`docs/MANUAL_TEST_HANDOFF_v0.0.2.md`](docs/MANUAL_TEST_HANDOFF_v0.0.2.md) in order:

1. Import the untouched client candidate and capture the exact mod list/log.
2. Run the 20-minute diagnostic route, including the physical quest book and its FTB Quests **Emergency Items** recovery button; do not expect a crafting recipe.
3. Run the 50-seed spawn audit.
4. Complete the full Stone Age → Copper Dawn route.
5. Challenge every acquisition, information, transfer, persistence, and automation path in the bypass matrix.
6. Run the two-player, team-change, late-join, and clean-restart script.
7. Explicitly test Butchercraft/Tannery drops, carcasses, rendering, duplication, recipes, workstations, multiplayer handoff, and internal-version reporting.
8. Return screenshots, logs, checksums, timings, and reproducible save copies.

Record every criterion in [`docs/MANUAL_TEST_RESULTS_v0.0.2.md`](docs/MANUAL_TEST_RESULTS_v0.0.2.md). Twelve GameTests compile-register in the final source snapshot; none is considered passed until an owner-run Minecraft GameTest server executes it.

## 4. Triage evidence

Fix in this order:

1. data loss, corruption, duplication, crashes, or authoritative-state divergence;
2. ordinary progression bypasses and future-information/action leaks;
3. deadlocks, unrecoverable processes, or restart/join failures;
4. unclear physical state, inaccessible UI, and misleading feedback;
5. measured pacing and presentation defects.

Keep each failing world/log until a minimal reproducer and regression check exist.

## 5. Accept or reject the milestone

Only after the returned matrix passes:

- preserve the recorded artifact identity and attach the returned runtime evidence;
- tune from measured runs rather than target guesses;
- capture the complete live registry classification;
- update public status from “awaiting owner gameplay acceptance”;
- decide the public name and repository license before release publication.

Static provider/JAR evidence admits the butchery stack for testing; it does not prove the two mods load together, render correctly, resist duplication, or integrate with SBB authority. Failure returns the stack to held status rather than being waived.
