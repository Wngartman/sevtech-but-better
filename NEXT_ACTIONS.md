# Next Actions

The implementation handoff is at the owner acceptance gate. Do not begin Age 1 or publish a final gameplay release before this gate closes.

## 1. Build the exact candidate

From the repository root:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1
```

Compare the generated artifact names and hashes with `dist/SHA256SUMS.txt`. The script must exit without launching Minecraft or a server.

## 2. Run the owner-only integration gates

Follow [`docs/MANUAL_TEST_HANDOFF.md`](docs/MANUAL_TEST_HANDOFF.md) in order:

1. Run the NeoForge GameTests.
2. Import the client candidate without changing the source tree.
3. Complete the fresh-world Hungry Night route.
4. Attempt every listed village, structure, recipe, transfer, and information bypass.
5. Restart the world and test with a second player/account where available.

Record results in [`docs/MANUAL_TEST_RESULTS_TEMPLATE.md`](docs/MANUAL_TEST_RESULTS_TEMPLATE.md). Do not describe the candidate as gameplay-verified until those results are returned.

## 3. Triage acceptance findings

Fix P0 progression bypasses, data loss, crashes, and P1 information leaks before pacing or presentation work. Preserve the failing world/logs long enough to reproduce the root cause, then add a focused regression test.

## 4. Freeze the opening

When the fresh-world, restart, and multiplayer matrix passes:

- tune interaction counts and process times from measured play;
- capture a complete live registry classification report;
- update the implementation status and checksums;
- choose a cleared public project name and repository license;
- publish the first accepted prerelease from the already-built commit.

## 5. Begin the next milestone

Only after the opening exit gate passes, prototype **Age 1 controlled heat and prospecting**: surface clues, charcoal-dependent copper/tin work, reusable fired vessels, and a masonry-furnace boundary. Keep Create and later stacks absent until their information and automation surfaces pass the same adversarial test matrix.
