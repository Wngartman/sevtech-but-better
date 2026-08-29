# Packwiz pack

This is the real pinned Minecraft 1.21.1 / NeoForge 21.1.249 Packwiz project
for the `0.0.2-prealpha` source pack. Third-party JARs are never committed or bundled; Packwiz
metadata and exported manifests reference provider URLs, sizes, and hashes.

## Admitted runtime

- EMI `1.1.24+1.21.1+neoforge`: client recipe/item viewer.
- ProgressiveStages `3.0.3`: non-canonical access-token and enforcement/viewer projection.
- FTB Quests `2101.1.34`: canonical progression-map UI; FTB Teams `2101.1.11`
  supplies shared token identity, with FTB Library `2101.1.35` and Architectury
  `13.0.11` as exact required libraries.
- Jade `15.10.6+neoforge`: primitive-process presentation.
- Patchouli `1.21.1-93-neoforge`: sparse advancement-locked field journal.
- FerriteCore `7.0.3-neoforge` and ModernFix `5.27.20+mc1.21.1`: foundation.
- KubeJS `2101.7.2-build.368` and Rhino
  `2101.2.7-build.85+Rhino-1.21`: exact recipe/viewer adapters.
- LootJS `1.21.1-3.7.0+neoforge`: animal and named structure-loot adapters.

The thirteen exact metadata files, provider project/file IDs, hashes, licenses,
provider/pack environments, dependency edges, purposes, and redistribution notes
are frozen in `runtime-mods.lock.json`. KubeJS build 368 was selected because
its required dependency is Rhino; newer build 374 adds an unnecessary required
UI dependency.

Modrinth declares LootJS client-unsupported/server-required, but an `.mrpack`
client-unsupported file is omitted from integrated singleplayer. The pack
therefore deliberately installs the exact locked LootJS JAR on both sides.
Static inspection of its matching-SHA512 `META-INF/neoforge.mods.toml` found
NeoForge, Minecraft, and KubeJS dependency sides `BOTH`. That is metadata
evidence, not client-runtime proof; integrated-server startup and loot behavior
remain an owner acceptance gate.

Create is not installed. Concealment has not been proven across EMI, Ponder,
tooltips, recipes, loot, interactions, deployers, contraptions, and fake-player
paths, so Create remains watchlisted. Farmer's Delight and Cold Sweat remain
deferred until their relevant policy/config surfaces have executable evidence.

`sbb_core` remains the only civilization and physical-milestone authority.
ProgressiveStages stores only rebuildable access tokens projected from that
authority; FTB Quests presents the authored map, and FTB Teams supplies shared
token identity. Better Advancements was removed so there is one canonical
progression UI. XMod Compat is omitted because FTB Quests declares it optional
and this exact stack does not require it. Source/config/metadata checks establish
the wiring only: client launch, live EMI refresh, quest-to-token behavior,
restart, reconnect, and two-player team behavior still require owner acceptance.

## Pack-owned adapters

- Exact vanilla plank/table, tool, campfire, furnace, charcoal, bed, shield,
  bucket, iron-form, and ready-food recipe IDs are removed. Core's
  `sbb_core:protected_campfire` and authored food recipes are not removed.
- Settlement recipes reintroduce oak planks from worked billets, the normal
  table from those planks, and a proper bed from three bedrolls plus a plank
  frame. Core rejects premature outputs/uses; charcoal heat is the bed-use gate.
- LootJS replaces only named bypass outputs in shipwreck, ruined portal, buried
  treasure, trial chamber, dungeon, mineshaft, all known village chest tables,
  archaeology, and fishing rolls. It never clears a whole pool. Village crop,
  hay, chest crime, deliberate trades, and post-stage restoration remain owner
  tests; the current defense is static for this pre-alpha.
- EMI startup hiding is static. Authored settlement recipes remain hidden even
  after unlock until a tested stage-aware client bridge exists. The journal is
  the discovery surface meanwhile; core remains the authority.
- Patchouli entries are secret and locked to exact core advancements. A client
  can disable Patchouli advancement locking, so presentation is never trusted
  as enforcement. The book definition uses Patchouli's official custom-book
  contract (`dont_generate_book: true` plus
  `custom_book_item: sbb_core:field_journal`) so Patchouli does not generate a
  duplicate item. Owner client testing must still prove that the custom item
  opens the book on Patchouli 1.21.1-93. Contract reference:
  <https://vazkiimods.github.io/Patchouli/docs/reference/book-json/>.

## KubeJS load gate

Every pack-owned JavaScript file is parsed before validation or export by
`tools/validate_kubejs_scripts.py`. The pinned Rhino mod is not a standalone
command-line parser: loading it directly would require the Minecraft, NeoForge,
and KubeJS runtime classpath that this safe gate is forbidden to launch. The
project therefore uses a dependency-free recursive-descent parser for the
deliberately smaller `sbb-rhino-es5-subset-v1` grammar. It accepts the classic
syntax used by these adapters and rejects modern or ambiguity-prone constructs
even where another JavaScript engine might accept them.

Pack scripts must use `var`, classic `function` callbacks, explicit
`key: value` object properties, simple identifier parameters, and explicit
semicolons. Arrow functions, destructuring, object/method shorthand,
`const`/`let`, templates, spread/rest, optional chaining, nullish coalescing,
classes/modules/async syntax, exponentiation, and trailing commas are release
errors. Node's `--check` is not treated as Rhino compatibility evidence.

`tools/scan_runtime_log.py` scans only owner-supplied logs and fails on bounded,
named fatal markers for KubeJS/LootJS script loading, SBB stage/manifest state,
registry classification/loading, FTB Quests, and datapacks. It reports marker
IDs and line numbers without echoing arbitrary log content. A clean scan is not
proof that the client or server started correctly; required positive startup
and gameplay evidence remains in the manual handoff.

## Toolchain, validation, and export

Packwiz is pinned to commit
`dfd8b68a4796c763e25bad50265ea1f1233e24f1`, Actions run `28793198419`,
artifact `8109648450`. `tools/Bootstrap-Packwiz.ps1` prefers the official
GitHub artifact API, falls back to nightly.link, verifies the archive and EXE
SHA-256 values in `tools/packwiz-toolchain.lock.json`, and writes only to the
ignored `tools/.bin`. Actions retention can expire both URLs; the exact IDs and
hashes are the durable provenance record.

Automated validation copies the pack into a unique ignored build directory,
runs a real Packwiz `refresh` and `modrinth export` there with isolated cache
and config paths, inspects all provider references and pack-owned bytes, then
proves the source pack was unchanged. Packwiz is never run as a source-mutating
check in the working pack.

From the repository root:

```powershell
python .\tools\validate_kubejs_scripts.py
.\tools\RUN_AUTOMATED_TESTS.ps1
.\tools\RUN_AUTOMATED_TESTS.ps1 -Online
.\tools\RUN_AUTOMATED_TESTS.ps1 -RuntimeLog .\build\manual-evidence\latest.log
.\tools\BUILD_AND_EXPORT.ps1
.\tools\PREPARE_MANUAL_INSTANCE.ps1
python .\tools\scan_runtime_log.py .\build\manual-evidence\latest.log --report .\build\reports\pack\manual-runtime-log.json
```

The scripts require PowerShell 7.4 or newer and Python 3.11 or newer. The core
build additionally requires Java 21. They fail early when those prerequisites
are absent.

All Packwiz and Gradle caches are repository-local. Export is built twice,
hash-compared, and inspected before a whole-directory rename promotes one
verified build. An existing `dist` is renamed as a rollback unit; individual
new files are never mixed into it. The repository-wide artifact toolchain and
first-party core are still versioned `0.0.1-prealpha`; this integration changes
the Packwiz source version only. Until that coordinated release bump happens,
the existing export tools continue to name outputs:

- `dist/SevTech-But-Better-0.0.1-prealpha.mrpack`
- `dist/SevTech-But-Better-0.0.1-prealpha-server.zip`
- `dist/sbb_core-0.0.1-prealpha.jar`
- `dist/SHA256SUMS.txt`

The `.mrpack` is Modrinth format v1 with provider references and pack-owned
overrides. The server ZIP contains provider references, verified installer
metadata, pack-owned files, and only the first-party core JAR. Required build,
test, export, and manual-preparation scripts never launch Minecraft, run a
server, or accept the EULA. `OWNER_*` scripts are deliberately separate: only
the owner may download/install a server, run GameTests, or run a bounded server
smoke after independently accepting the EULA. Server preparation writes an SBB
managed-instance marker bound to the exact core hash. Smoke refuses arbitrary
targets and requires an explicit mutation switch, then observes the SBB core
identity and ready marker. On a fresh disposable world, cycle one grants the
controlled `settlement` test stage and flushes the save; cycle two proves that
exact SBB state survived a fresh process before the second clean stop.
