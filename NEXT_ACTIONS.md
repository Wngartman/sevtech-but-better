# Next Actions

The `0.0.3-prealpha` Stone Age source candidate has passed the bounded automated/build suite, exact-source 15/15 GameTests at `84b5b81`, and a limited r5 developer client smoke. It has not passed a pristine command-free route, the 50-seed matrix, exported dedicated-server/two-player testing, or owner gameplay acceptance. Do not begin Age 1 or describe the candidate as playable or milestone-complete before those gates close.

## 1. Reproduce the candidate

From the repository root, the owner's first command is:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1 -Online
Get-Content .\dist\SHA256SUMS.txt
```

The deterministic export must produce exactly the MRPACK, server ZIP, first-party `sbb_core` JAR, and sums file named in [`docs/MANUAL_TEST_HANDOFF_v0.0.3.md`](docs/MANUAL_TEST_HANDOFF_v0.0.3.md). The current candidate hashes are:

- MRPACK: `b289b0353d5793b82c0f2757523058f61e9f074ea637afd0f77cde0cfb645dac`
- server ZIP: `48ecc88df310f270ac9b8d63cd3e666e42722b49b9e1327b3e38c3d2f98c73b4`
- `sbb_core` JAR: `ca18ea599f97611bff3a9b45553e2db4ac26d0d7e5d5d43329ddc0ab088aa50b`
- sums file: `8860669b97da3c275abb0cfab7f04c36de857067f6323f972e46bc9315555689`

The exact clean source snapshot validated 574 tracked source files, 89 deterministic generated quest files, 72 bypass assertions, 80 indexed pack files, 17 provider pins, and zero bundled third-party JARs.

## 2. Preserve the evidence boundary

The r5 developer smoke used a fresh Prism import and proved:

- 18 stage definitions and 8 quest chapters/61 nodes loaded;
- the initial EMI index contained exactly the quest book, stick, loose stone, and plant fiber, with no water, lava, or milk leak;
- picking up a natural world-generated loose stone projected `sbb:awakened` and `sbb:stone_knowledge` and refreshed EMI to exactly six entries after 120 ms;
- a same-JVM rejoin retained the completed quest and exact six-entry index after a 48 ms reload;
- two disconnects and a normal quit completed cleanly; and
- Normal difficulty and every distributed control/default were restored before the persistence check.

This was not a pristine acceptance run. A zombie killed the player before progression while GUI automation was being calibrated, and temporary control bindings and Peaceful difficulty were used afterward before being fully restored. The engineering GameTest run passed 15/15 at the exact source snapshot; `owner_gametest_run` remains `false`.

## 3. Run the owner acceptance route

Follow [`docs/MANUAL_TEST_HANDOFF_v0.0.3.md`](docs/MANUAL_TEST_HANDOFF_v0.0.3.md) in order:

1. Import the untouched MRPACK into a fresh, uniquely named Prism instance using r6 or later; do not clone or repair r3, r4, or r5.
2. Scan both `latest.log` and `debug.log`, verify the exact clean-instance controls, and repeat the opening quest/EMI/discovery/rejoin seam without calibration changes or a pre-progression death.
3. Run the 50-seed spawn audit and the named biome/resource starts.
4. Complete the full command-free Stone Age route through the first cast copper object and Copper Dawn.
5. Challenge acquisition, information, transfer, persistence, village, loot, and automation paths in the bypass matrix.
6. Run the exported dedicated-server restart and two-player/team/late-join tests.
7. Test Butchercraft/Tannery species carcasses, rendering, duplication, recipes, restart, and multiplayer handoff while preserving the provider `1.0.3` versus embedded `1.0.2` warning.
8. Return screenshots, both runtime logs, checksums, timings, and reproducible evidence without account identifiers.

## 4. Triage returned evidence

Fix in this order:

1. data loss, corruption, duplication, crashes, or authoritative-state divergence;
2. ordinary progression bypasses and future-information/action leaks;
3. deadlocks, unrecoverable processes, or restart/join failures;
4. unclear physical state, inaccessible UI, and misleading feedback;
5. measured pacing and presentation defects.

Keep each failing world and log until a minimal reproducer and regression check exist.

## 5. Accept or reject the milestone

Only after the returned matrix passes:

- preserve the final commit and artifact identity with the returned runtime evidence;
- tune from measured survival runs rather than target guesses;
- capture the complete live registry classification;
- update public status from “awaiting owner gameplay acceptance”; and
- decide the public name and repository license before any release publication.

Keep pull request #1 in draft. Do not merge, tag, publish a release, deploy Pages, publish to CurseForge, or accept a server EULA as part of this handoff.
