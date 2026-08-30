# Test Matrix — Historical 0.0.1 Snapshot

> [!CAUTION]
> **Historical and superseded:** the counts and surfaces below record the bounded `0.0.1-prealpha` snapshot, including its three compile-registered and unexecuted GameTests. They are not current `0.0.2` evidence. Use the [0.0.2 manual test handoff](MANUAL_TEST_HANDOFF_v0.0.2.md), [0.0.2 results template](MANUAL_TEST_RESULTS_v0.0.2.md), and the current `tools/RUN_AUTOMATED_TESTS.ps1`, `tools/validate_stone_age.py`, and `tools/validate_pack.py` outputs.

Status vocabulary:

- **Automated:** safe non-GUI check run by the repository scripts.
- **Compiled:** test code/resource registration is built, but the game-backed test was not executed.
- **Manual:** owner acceptance requires Minecraft, a launcher, or more than one player.
- **Open:** explicitly not yet proven.

| Surface | Automated evidence | GameTest / integration | Owner acceptance |
|---|---|---|---|
| Java 21 / NeoForge compile | Gradle `test`, `compileJava`, `processResources`, `build` | Three policy/process harness methods compile and register; not executed | Import and launch client |
| State versioning and stage transition | JUnit serialization/transition tests | No world save/reload GameTest | Restart world, inspect stage |
| Loose-material acquisition | Resource/static and pure forage-policy assertions | Desert/snow policy assertions only; no world interaction | Validate ordinary spawn routes |
| No tree punching | Policy/unit and script assertions | Direct-log policy assertion only | Break logs bare-handed and with primitive axe |
| Knapping and hafting | Recipe/resource and policy assertions | No world interaction GameTest | Confirm interaction clarity and click count |
| Carcass and food gate | Loot-script/static and policy tests | No entity/food GameTest | Kill/process/cook livestock; verify no free steaks |
| Fish trap / forage routes | State/process tests and resource checks | No ticking block-entity GameTest | Test availability in several ordinary biomes |
| Prepared campfire / first meal | Recipe and milestone-causality tests | Supplied-meal causality assertion only | Cook, eat, check advancement and warmth feedback |
| Bedroll | State and use-policy tests | No respawn GameTest | Set spawn; verify time does not skip; die/respawn |
| Proper bed | Manifest, recipe-removal, and use-policy tests | Pure stage/heat policy assertion only | Village bed denied early; settlement + charcoal bed works |
| Furnace/smoker/blast furnace | Manifest/script/policy tests | Pure access policy only | Try craft, loot, place, use, hopper, and transfer routes |
| Pit kiln and fired objects | JUnit state-machine tests | Process pauses without walls; no placed structure/save test | Fire vessel and crucible; interrupt/restart process |
| Charcoal / copper heat proof | State and recipe/resource checks | Pure policy assertion; copper does not open Age 1 | Make charcoal and copper bead with fired crucible |
| Crafting table/plank ladder | Manifest/script/recipe assertions | Pure crafting-table policy assertion | Try logs, substitute tags, village/structure acquisition |
| Shield/bucket/early iron | Manifest/script/policy assertions | Pure early-iron policy assertion | Loot, craft, transfer, and container attempts |
| Village law | JUnit reputation policy tests | No world witness/restitution GameTest | Contact, gift, theft, warning, restitution, recovery |
| Structure loot | Narrow LootJS/static rules | No generated-loot GameTest | Check every listed structure class in a fresh world |
| Multiplayer transfer | Transfer/quarantine unit tests | Single-player pure preservation assertion | Two accounts: handoff, container, death, reconnect |
| Inventory quarantine | Pure policy tests | Stack-preservation plan assertion; no inventory world test | Verify intact ender-storage recovery and full-storage warning |
| Information hiding | EMI/Patchouli/script/resource assertions | Not meaningful headlessly | Inspect EMI, recipe book, journal, Jade, tooltips, advancements |
| KubeJS/LootJS load gate | All pack scripts parse under the strict Rhino ES5 subset; supplied-log scanner marker fixtures cover KubeJS, stage, registry, FTB Quests, and datapacks | No game is launched by the gate | Scan captured logs, then confirm positive script counts and adapter behavior in-game |
| Optional expertise | Manifest/state unit tests | No player/world GameTest | Confirm precise kiln status only; no civilization advance |
| Mob profile transition | JUnit director tests | No entity-spawn GameTest | Toggle early/settlement; inspect tactical change and fairness |
| Join in progress | Data model tests | No connection GameTest | Join advanced world with a new player |
| Registry classification | Schema validator + prototype snapshot | Runtime `/sbb registry unclassified` | Capture complete live report and triage every entry |
| Pack metadata | Packwiz refresh/check/export checks | N/A | Launcher resolves every provider download |
| Client/server artifacts | Deterministic names, archive inspection, checksums | Owner-only disposable server smoke script/instructions | Client import and dedicated multiplayer |
| Pages site | HTML/CSS/JS/static/link checks | N/A | Visual desktop/mobile/accessibility review remains owner-side |

## Critical bypass checklist

The manual pass must explicitly try logs; planks; crafting table; wooden/stone tools; furnace variants; beds; shields; buckets; iron utilities; village beds, crops, hay, chests, workstations, livestock, and golems; shipwreck, ruined portal, buried treasure, trial chamber, dungeon, mineshaft, and archaeology loot; fishing and mob loot; tag/substitute recipes; multiplayer transfer; container/hopper paths; EMI, recipe book, Patchouli, Jade, and advancement disclosure.

Create, pipes, contraptions, and external fake-player systems are not installed in this runtime candidate. Their denial is an architecture boundary and future admission test, not a gameplay-verified claim.
