# Information Gating

## Principle

Future content should be absent until the player has the knowledge and capability to act on it. Concealment is presentation; `sbb_core` server decisions remain enforcement.

## Canonical flow

```text
physical event
→ sbb_core validates cause and commits milestone
→ revisioned world state
→ ProgressiveStages access token projection
→ FTB Quests / EMI / Patchouli / Jade client view
```

Reversing this flow is a bug. A quest, UI button, client cache, recipe viewer, advancement toast, or ProgressiveStages token may never create canonical civilization evidence.

## Surfaces and current status

| Surface | Intended gate | `0.0.4` evidence boundary |
|---|---|---|
| FTB Quests | Hidden dependency graph driven by first-party provider evidence. | Source contains 5 chapters and exactly 12 required quests. An untouched fresh client using the pre-cleanup runtime-evidence core showed exactly one root and the Read the Ground prose at the isolated default GUI scale; exact-final-output repetition, full layout, other scales, live completion, save/rejoin, and persistence are unverified. |
| ProgressiveStages | Token-specific item, block, recipe, loot, trade, structure, and viewer rules. | Source contains 13 TOMLs: 12 earned access tokens plus `sbb:controlled_heat_future`; current-source GameTests and pre-cleanup disposable dedicated fresh/restart/reload cycles load all 13. Refreshed-output dedicated repetition, live earned projection, broad enforcement, route persistence, and multiplayer sync are unverified. |
| EMI | Locked entries fully absent, not greyed or tooltip-leaked. | Static snapshots pass at 4/4/5/6/7/8/27/29/34/34/36/37/37 from spawn through woodcraft, with 67 only under the never-granted future lock. The current slice tops out at 37. Twenty-four equivalent/incidental items are permanently viewer-hidden but usable. The third clean world caught a fifth-entry Blood leak; an untouched fresh client using the pre-cleanup runtime-evidence core proved exactly stick, flint, cobblestone splitter, and FTB Quest book with Blood absent. Refreshed-output repetition, search/uses/favorites, later live reload, and persistence remain open. |
| Patchouli | Secret advancement-locked field notes. | Static book contract checked; client config can weaken presentation and must never be trusted as enforcement. |
| Jade/tooltips | Current process state only; no hidden IDs or future outputs. | Live testing exposed ProgressiveStages' Jade `stage_lock` and `stage_lock_entity` integration as a duplicate enforcement blocker. Pack-owned `config/jade/plugins.json` now sets both `false`; Jade remains presentation only. Fresh exact-final-output retest is pending. |
| Vanilla recipe book | Exact early recipes absent until authored replacement. | KubeJS source and validator cover named IDs; live recipe reload/alternate provenance unverified. |
| Fishing food option | Must be hand-craftable after twine without leaking a crafting table. | Corrected primitive fishing rod is shapeless in a 2×2 grid using two sticks plus two Primitive Start twine. Fresh command-free exact-final-output retest is pending. |
| Loot/fishing/archaeology | Replace named early bypass outputs without clearing whole pools. | LootJS rules are static candidates; owner must inspect actual rolls. |
| Butchery / disabled Tannery dependency | Butchercraft carcass/meat-hook surfaces only after knife knowledge. Tannery is pinned but all recipes are disabled; it has no granted route ownership. | Butchercraft Blood was caught as a fifth spawn entry and was absent in the untouched fresh-client retest using the pre-cleanup runtime-evidence core. Refreshed-output repetition, recipes, drops, hooks, live AI-overlap suppression, duplication, route restart, and multiplayer remain unverified. The Tannery provider `1.0.3` / embedded `1.0.2` mismatch remains explicit; any hide-processing route requires separate admission/live testing. |
| Trades/villages | Thief owns low-level stealing/witness/reputation; later offers and consequences match lawful access. | Thief is selected in source, but real-village behavior, restart, attribution, and restitution are unverified. Later contracts are out of scope. |
| Transfers/automation | Obtain/possess/use decisions preserve items and deny unknown principals. | Player-inventory quarantine is source-wired but not owner-executed; external hoppers, pipes, fake players, and modded storage are not comprehensively intercepted. |
| Worldgen/structures | Only admitted primitive provider worldgen appears; later story/technology stays absent. | Old SBB primitive and sealed-hearth worldgen is removed in the working tree. This Rocks distribution and proof of runtime absence for retired features remain unverified. |

## Required bypass matrix

Mark a row passed only after both disclosure and use are challenged in a live instance.

| Category | Acquisition and information paths to test |
|---|---|
| Primitive materials | Commands, creative handoff, death drops, item entities, village/structure loot, alternate tags, carried-in stacks. |
| Wood | Bare-hand logs, modded/substitute axes, explosions/pistons/fire, silk touch, structure logs, logs→planks, alternate saw/cutter recipes. |
| Tools | Vanilla wooden/stone tools, alternate materials, villager loot/trades, damaged loot, tool tags, dispensers/fake players. |
| Food | Vanilla ready food, campfire/smoker/furnace recipes, fishing, passive-mob loot, village crops/hay/chests, thrown stacks, hunting duplicates. |
| Fire/heat | Found campfires, village fires, fire charges/flint-and-steel, furnace/smoker/blast furnace, lava, alternate heat recipes. |
| Sleep | Every bed color and village/found/stolen bed; the first night must not be skipped. Bedroll is out of scope and must not leak. |
| Future heat/technology | Pottery, charcoal, copper, permanent hearth, proper bed, furnace/smoker/blast furnace, raw/finished metals, bucket/shield/iron, and later provider content must remain absent. |
| Loot/story | Structure chests, archaeology, fishing, trial chambers, and later story clues must not bypass or clutter the first-tree route. |
| UI | EMI search/uses/recipes/favorites, vanilla recipe book, FTB Quests dependency reveal, advancement tab/toast, Patchouli index/search, Jade, tooltips. |
| Transfer | Direct handoff, chest, hopper, drop/pickup, death, bundle/container item, ender storage, full quarantine, reconnect, team leave/join. |
| Automation | Vanilla crafter, hopper chains, dispenser, fake player, and—only after future admission—pipes, Create deployers/contraptions, AE2 networks. |

Absent systems such as Create, external pipes, and AE2 are `N/A (not admitted)`, not `PASS`. Butchercraft is admitted and requires live rows. Tannery is only a pinned disabled dependency; its recipes remain disabled and a future hide-processing route requires a separate admission decision and live rows.

## Failure behavior

- Denial must be server-authoritative and give one clear, rate-limited reason.
- Items must not disappear. A denied player-held stack should move intact to quarantine when possible; a full destination must preserve the stack while preventing use.
- Unknown or unclassified critical content fails closed. Non-critical report-only fallback must be visible in audit evidence.
- Client state corrects to the server revision after login, team change, resource reload, and reconnect.
- A stale UI may temporarily show less information; it must never allow a gated action.

## Acceptance evidence

Return screenshots of the same search before and after each legitimate token transition, relevant `latest.log`/`debug.log` excerpts, validator output, and a save that reproduces the transition. The current v0.0.4 packet contains four reviewed pre-fix/failure images from the third world. A later untouched fresh-client retest using the pre-cleanup runtime-evidence core proved the exact-four spawn surface, Blood absence, one root, and Read the Ground prose. A fifth reviewed image records one pre-final-snow-refresh command-off bamboo-jungle/jungle startup, but no exact-final-output information-surface/transition packet, save/rejoin, multiplayer, or owner-acceptance proof exists. The v0.0.3 r5 packet is historical and does not validate the rebuilt quest, stage, or provider graph.
