# 0.0.1-prealpha Manual Test Results

> [!CAUTION]
> **Historical and superseded:** retain this only for old `0.0.1-prealpha` evidence. Use the [v0.0.3 manual test handoff](MANUAL_TEST_HANDOFF_v0.0.3.md) and record new evidence in a uniquely named folder under `build/manual-evidence/`.

Return this file with the relevant logs. Do not include account tokens, launcher credentials, or unrelated personal paths.

## Build and environment

- Date/time:
- Git commit (`git rev-parse HEAD`):
- Candidate checksum file:
- `java -version`:
- Launcher and version:
- Imported artifact/instance path:
- Minecraft / NeoForge / `sbb_core` versions shown in-game:
- Test mode: single-player / LAN / dedicated server:
- Players/accounts used:
- OS, memory allocated, CPU, GPU:
- New world seed, preset, difficulty, and cheats setting:

## Automated preparation

| Step | Command | PASS / FAIL | Duration | Exact output or artifact |
|---|---|---:|---:|---|
| Safe tests | `.\tools\RUN_AUTOMATED_TESTS.ps1` |  |  |  |
| Build/export | `.\tools\BUILD_AND_EXPORT.ps1` |  |  |  |
| Prepare instance | `.\tools\PREPARE_MANUAL_INSTANCE.ps1` |  |  |  |
| Owner-run GameTests/server smoke, if run | See handoff |  |  |  |

## Fresh-world route

Record elapsed real time from world spawn. “Found” means discovered without an external mod wiki.

| Milestone | PASS / FAIL | Elapsed | Clear without wiki? | Notes / confusion / repetition |
|---|---:|---:|---:|---|
| Read the Land / loose materials |  |  |  |  |
| First viable food route identified |  |  |  |  |
| Cutting edge shaped |  |  |  |  |
| Fiber → cordage → hafted knife |  |  |  |  |
| Primitive axe/digging tool |  |  |  |  |
| Deliberate first wood processing |  |  |  |  |
| Prepared and lit first hearth |  |  |  |  |
| First cooked meal |  |  |  |  |
| First night survived without skipping |  |  |  |  |
| Repeatable food route operating |  |  |  |  |
| Bedroll set spawn and did not skip night |  |  |  |  |
| Clay gathered and two objects shaped |  |  |  |  |
| Physical pit kiln loaded, fired, completed |  |  |  |  |
| Charcoal / next heat tier demonstrated |  |  |  |  |
| Proper bed legitimately unlocked |  |  |  |  |
| Village contact and hospitality route |  |  |  |  |
| Ruin clue / sparse journal discovery |  |  |  |  |

## Bypass and information checks

Mark `PASS` only when the shortcut was denied or safely transformed before its intended stage.

| Check | PASS / FAIL / N/A | What happened / item or recipe ID |
|---|---:|---|
| Punch standing logs |  |  |
| Craft logs → planks / crafting table |  |  |
| Craft/use vanilla wooden and stone tools |  |  |
| Craft/use furnace, smoker, blast furnace |  |  |
| Craft/use shield, bucket, or early iron shortcut |  |  |
| Use found/stolen/crafted vanilla bed |  |  |
| Village crops, hay, chests, workstations, livestock, golem drops |  |  |
| Shipwreck / ruined portal / buried treasure |  |  |
| Trial chamber / dungeon / mineshaft / archaeology |  |  |
| Fishing and hostile/passive mob loot |  |  |
| Tag substitution or alternate recipe |  |  |
| Hopper, pipe, fake player, or automation route present in candidate |  |  |
| Future items in EMI/recipe book/tooltips/manual/Ponder |  |  |
| Future item command-given to inventory, then use/place |  |  |

## Village law and restitution

- Starting reputation/status:
- Hospitality gift/service attempted and preparation time:
- Protected property tested:
- Witness present and attribution result:
- Warning/trade/golem consequence:
- Restitution action and recovery result:
- Unwitnessed versus witnessed difference:
- Did any village resource bypass food, sleep, textiles, iron, or heat progression?

## Multiplayer and persistence

- Shared stage before/after reconnect:
- New player join-in-progress behavior:
- Personal expertise remained individual:
- Player A stole item; Player B received it; ownership/consequence result:
- Bedroll and proper-bed sleep-percentage behavior:
- Shared discovery/archive synchronization:
- Stage and pit-kiln state after save/restart:
- `/sbb status`, `/sbb stage inspect`, `/sbb audit`, `/sbb repair` results:
- Non-operator command-denial result:

## Feel and presentation

- Opening clarity (1–5):
- Physicality of knapping/hafting/wood/fire/kiln (1–5):
- Difficulty fairness (1–5):
- Repetition or idle waiting that should be reduced:
- Sound/animation/tooltip/journal/advancement problems:
- EMI layout or hidden-information leaks:
- Desktop UI issues:
- 430×932-class mobile/LAN UI issues, if applicable:
- First moment the camp felt like “home”:

## Failures and evidence

For each failure, include:

1. Exact step and expected result.
2. Exact observed result.
3. Minimal reproduction from a fresh world where possible.
4. Relevant item/block/advancement/recipe IDs.
5. `latest.log`, crash report, GameTest output, or build report path.
6. Whether the world remains safe to use.

## Final acceptance

- [ ] Build and import succeeded from the documented commands.
- [ ] Fresh-world route was completable without an external wiki.
- [ ] No tested early bypass or future-information leak succeeded.
- [ ] Save/restart and join-in-progress preserved authoritative state.
- [ ] Village crime and restitution were understandable and recoverable.
- [ ] Pacing felt deliberate without identical-click or idle-wait padding.
- [ ] No crash, data loss, or multiplayer divergence occurred.

Overall: **PASS / FAIL / PASS WITH BLOCKERS**

Highest-priority fix:

Additional notes:
