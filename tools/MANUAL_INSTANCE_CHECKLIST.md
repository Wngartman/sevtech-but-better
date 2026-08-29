# 0.0.1-prealpha manual acceptance

Import `SevTech-But-Better-0.0.1-prealpha.mrpack` into a clean, disposable
launcher profile. Do not reuse a valued world. Record exact evidence in the
repository manual-results template; a launch alone is not acceptance.

## Client and information boundary

- Confirm the title screen reaches Minecraft 1.21.1 / NeoForge 21.1.249 with
  exactly the pinned provider files and `sbb_core-0.0.1-prealpha.jar`.
- In a new singleplayer world, confirm the deliberately both-side LootJS file
  loads and the integrated server applies the named structure/animal loot
  gates; repeat those gates on the dedicated-server profile. Static JAR
  metadata is not runtime compatibility evidence.
- Search EMI at a new world for planks/table, proper bed, furnace family,
  shield, buckets, iron forms, and future-age entries. Record every visible
  result/uses/recipes. Static KubeJS hiding does not prove dynamic restoration.
- Confirm Patchouli shows no advancement-locked future entry. Toggle no client
  bypass settings; separately record that disabling advancement locks is a
  known client-only presentation weakness and not an authority bypass.
- Confirm the first-meal journal uses the SBB prepared-fish icon and that core
  state/advancements, not Patchouli, determine completion.
- Supply the captured `latest.log` (and `debug.log` when available) to
  `python .\tools\scan_runtime_log.py <LOG>`. Any KubeJS/LootJS, stage/manifest,
  registry, FTB Quests, or datapack finding is blocking; a clean scan does not
  replace the positive startup and gameplay checks.

## Opening causal chain

- Fresh spawn: verify loose stone/flint/fiber/sticks are obtainable, bare-hand
  log drops are denied, and the primitive cutting/wood-stump chain has no full
  plank or normal crafting-table shortcut.
- Verify the prepared hearth is exactly one stick + wood billet + plant fiber +
  loose stone in a 2x2 shapeless grid. Vanilla campfire recipes must be absent.
- Cook cod/salmon and processed carcass meat. Only `sbb_core:prepared_fish` and
  `sbb_core:cooked_meat` may result; vanilla cooked-food recipes must not race.
- Verify bedroll sets spawn without skipping night. Complete a first pit firing;
  then craft planks/table and the proper bed from three bedrolls plus planks.
- Before charcoal heat, proper-bed sleep must fail. After charcoal heat, it may
  complete Home, Not a Hole; village discovery must not gate that bed flow.
- Interrupt pit firing with rain/enclosure break, chunk unload, save/reload, and
  restart. Validate thermal state, cooldown, output, and personal Kiln Sense.

## Bypass matrix

- Try shield, empty/filled/mob buckets, raw/ingot/nugget/block iron, furnace
  family, wooden/stone tools, and charcoal via crafting, mining, loot, trades,
  containers, hoppers, death drops, and a second-player transfer.
- Generate shipwreck map/supply/treasure, ruined portal, buried treasure, trial
  chamber, simple dungeon, abandoned mineshaft, archaeology, and fishing loot.
  Confirm only named bypass outputs are replaced and ordinary exploration loot
  remains. Post-stage restoration is blocking until a stage-aware adapter is
  implemented and owner-tested.
- Test village beds, workstations, livestock, chests, witness attribution,
  restitution, group laundering, golem response, and reconnect persistence.
- Exercise early and settlement mob-profile developer toggles. Validate
  composition/equipment/roles and joiner grace without health-sponge scaling.

## Multiplayer and recovery

- With two players, race a shared milestone, disconnect/rejoin, add a late
  joiner, and verify atomic stage sync plus personal Kiln Sense isolation.
- Run status/audit/repair/unclassified commands as an authorized operator and
  capture the full runtime registry report. Export remains blocked for any
  unclassified player-facing entry inside the declared boundary.

## Dedicated-server restart acceptance

- Extract the server preparation ZIP, then deliberately run
  `OWNER_INSTALL_SERVER.ps1 -InstanceDirectory <new-empty-path> -InstallNeoForge`.
  Confirm it refuses an existing target and that the managed-instance marker's
  first-party core SHA-256 matches `server-manifest.json`.
- Review and accept Mojang's EULA independently if appropriate; none of the SBB
  scripts writes that acceptance. Then run `OWNER_RUN_SERVER_SMOKE.ps1` against
  only that disposable managed target with `-AllowManagedInstanceMutation`.
- Use only a fresh disposable prologue world: cycle 1 verifies that precondition,
  grants the controlled test stage `settlement`, runs `save-all flush`, and
  stops. Cycle 2 must query `sbb stage inspect` from a fresh process and prove
  the settlement state survived before stopping again. Capture both cycle logs.
  Pointing the smoke script at an arbitrary, progressed, or valued server must
  fail before it performs the mutation.
