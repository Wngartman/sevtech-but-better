# v0.0.4 live-feedback evidence

The first deliberately reviewed in-world packet is from the third clean integrated-client attempt, world `SBB v0.0.4 Acceptance Clean`, started 2026-08-30 at 08:32 local time. The instance used the interim `sbb_core` SHA-256 `C130A46389AA93D69F44707E1624A80C066441A3E49C662C88BBAC2806A451B5`. Captures are the full 2560x1361 Minecraft window; GUI scale remained at the isolated instance default.

- `01-third-clean-world-untouched-spawn.png` — the world entered successfully with an empty hotbar and a provider ground rock immediately visible.
- `02-third-clean-world-single-root-quest.png` — FTB Quests exposed one root node and no locked or optional placeholders.
- `03-read-the-ground-quest-detail.png` — the root directs the physical ground-rock/flint interaction and exposes no reward shortcut.
- `04-spawn-emi-blood-leak-before-fix.png` — untouched inventory/EMI exposed five entries instead of the generated four-item opening surface; the extra red entry was live-hover identified as Butchercraft `Blood` (`butchercraft:blood_fluid`). This is failure evidence, not acceptance evidence.

The route stopped immediately at that EMI leak. The world was saved and exited without collecting items. The source-fluid presentation tag now hides `butchercraft:blood_fluid`. A later untouched fresh survival client using the pre-cleanup 147,537-byte runtime-evidence core JAR, SHA-256 `740C47EFE283976274A9CE2DB46C27D3F8EC866E3901A0D656EDC667173FCD59`, proved exactly four entries—stick, flint, cobblestone splitter, and FTB Quest book—with Blood absent. That retest also verified one FTB root and the Read the Ground prose. The 139,072-byte FE484C core was built later and used for the fifth capture, but it now predates the finalized snow-target data; the first four images remain historical pre-fix/failure evidence and do not claim a rerun for that build.

## Exact-current startup evidence

- `05-exact-current-jungle-start-commands-off.png` — 2,142,937 bytes, SHA-256 `82EB5961C17134573BFAF0D4C36433000F5078966850415B6886564AF9773C32`. World `SBB v0.0.4 Final Acceptance 5` used the exact FE484C core plus all 24 provider pins, Survival, Normal difficulty, Allow Commands visibly off, and the accepted modded-data warning. The clean F2 capture shows the pristine empty hotbar in a fresh dense bamboo-jungle/jungle start after the OSK overlay was closed.

The pre-final-snow-refresh FE484C session ran for about 21 minutes and saved/exited cleanly. Synthetic keyboard/mouse paths could change UI and camera state but could not move the player: F3 XYZ remained exactly `0.698 / 95.000000 / 1.434`. The movement control was restored to `S` before quit. This is reviewed historical startup/setup evidence only—1/20 starts—not current-output proof, a material-availability check, completed route, snowy-start proof, full visual review, or owner acceptance.

Before this packet, the first integrated crash ultimately required moving `ButchercraftGoalPolicy` completely outside the defined mixin package to `dev.sbb.core.compat`. The second clean-world attempt crashed at 08:27:37 on `FriendlyOrNotSpeciesMixin`'s non-private static helper and was repaired through `dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy`. `MixinStructureTest` source-scans every `*Mixin.java` for non-private helpers. Exact-current automation now passes 122/122 (47 core across 16 suites, 70 pack, 5 GameTests); the stale 22-test v0.0.1 later-age contract is retired and excluded. The reviewed FE484C jungle-start capture predates the final snow-target refresh and therefore remains bounded historical client evidence rather than exact-current-output proof.

The bounded earlier client-menu evidence remains in `build/reports/pack/client-menu-runtime-log.json`: 179 lines scanned, zero findings. The Simple Knapping crash is resolved against exact pin `LYGihTdT` by a dedicated-only cancellable `HEAD` mixin; pre-cleanup disposable fresh/restart/reload cycles passed on the documented runtime-evidence core. Neither those server cycles, the pre-cleanup spawn retest, nor the fifth pre-final-snow-refresh startup image proves an exact-final-output full route or visual acceptance.

Place only deliberately reviewed evidence here. Remove account names, access tokens, server addresses, chat content, local absolute paths, and unrelated applications before committing. Each evidence set should identify the exact source/artifact hash, instance/world label, test step, GUI scale, result, and corresponding sanitized log excerpt.

Historical v0.0.2/v0.0.3 images do not validate the Primitive Foundation rebuild.
