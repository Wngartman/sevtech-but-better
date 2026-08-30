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

| Surface | Intended gate | `0.0.3` evidence boundary |
|---|---|---|
| FTB Quests | Hidden/locked dependency graph driven by first-party advancement evidence. | The 61-node graph is generated and statically checked. Limited r5 client evidence shows the opening graph, natural loose-stone completion, and persisted completed state after same-JVM rejoin; every chapter and GUI scale remain unverified. |
| ProgressiveStages | Token-specific item, block, recipe, loot, trade, structure, and viewer rules. | Eighteen TOMLs are generated: 17 earned access tokens plus one never-granted future lock. Limited r5 evidence shows natural pickup projecting `awakened` and `stone_knowledge` and surviving rejoin; broad enforcement, dedicated restart, and multiplayer sync remain unverified. |
| EMI | Locked entries fully absent, not greyed or tooltip-leaked. | Limited r5 evidence shows exactly four opening entries with no water/lava/milk, a 120 ms live reload to exactly six after stone knowledge, and the same six after rejoin with a 48 ms reload. Later stages and complete plugin/search/uses coverage remain unverified. |
| Patchouli | Secret advancement-locked field notes. | Static book contract checked; client config can weaken presentation and must never be trusted as enforcement. |
| Jade/tooltips | Current process state only; no hidden IDs or future outputs. | Selected presentation surface; live provider/plugin behavior unverified. |
| Vanilla recipe book | Exact early recipes absent until authored replacement. | KubeJS source and validator cover named IDs; live recipe reload/alternate provenance unverified. |
| Loot/fishing/archaeology | Replace named early bypass outputs without clearing whole pools. | LootJS rules are static candidates; owner must inspect actual rolls. |
| Butchery/tanning | Butchercraft carcass/meat-hook/tanning surfaces only after knife knowledge; hide broad/late outputs. | Exact provider files and an isolated native server route are proven; integrated EMI, recipes, drops, hooks, hostility, duplication, restart, and multiplayer remain unverified. |
| Trades/villages | Offers and consequences match lawful access and reputation. | No complete trade-price/provenance/contracts system; do not claim concealment coverage. |
| Transfers/automation | Obtain/possess/use decisions preserve items and deny unknown principals. | Player-inventory quarantine is source-wired but not owner-executed; external hoppers, pipes, fake players, and modded storage are not comprehensively intercepted. |
| Worldgen/structures | Only intended foreshadowing appears. | One sparse `sbb_core:sealed_hearth_marker` block-pile feature exists in source at one attempt per 192 chunks, alongside selected vanilla clue hooks and static loot adapters. It is not a full ruin; generation, rendering, discovery, and persistence are unverified. |

## Required bypass matrix

Mark a row passed only after both disclosure and use are challenged in a live instance.

| Category | Acquisition and information paths to test |
|---|---|
| Primitive materials | Commands, creative handoff, death drops, item entities, village/structure loot, alternate tags, carried-in stacks. |
| Wood | Bare-hand logs, modded/substitute axes, explosions/pistons/fire, silk touch, structure logs, logs→planks, alternate saw/cutter recipes. |
| Tools | Vanilla wooden/stone tools, alternate materials, villager loot/trades, damaged loot, tool tags, dispensers/fake players. |
| Food | Vanilla ready food, campfire/smoker/furnace recipes, fishing, passive-mob loot, village crops/hay/chests, thrown stacks, hunting duplicates. |
| Fire/heat | Found campfires, village fires, fire charges/flint-and-steel, furnace/smoker/blast furnace, lava, alternate heat recipes. |
| Sleep | Every bed color, village/found/stolen beds, bed explosion dimensions, bedroll time skip, multiplayer sleep percentage. |
| Pottery/metal | Clay shortcuts, ready pottery loot, bricks, charcoal trades/loot, raw copper/ingots/blocks, vanilla furnace, blast/smelt recipes, bucket/shield/iron. |
| Loot/story | Every named structure chest, archaeology, fishing, trial chambers, ruin clue replay, late join, duplicate clue acquisition. |
| UI | EMI search/uses/recipes/favorites, vanilla recipe book, FTB Quests dependency reveal, advancement tab/toast, Patchouli index/search, Jade, tooltips. |
| Transfer | Direct handoff, chest, hopper, drop/pickup, death, bundle/container item, ender storage, full quarantine, reconnect, team leave/join. |
| Automation | Vanilla crafter, hopper chains, dispenser, fake player, and—only after future admission—pipes, Create deployers/contraptions, AE2 networks. |

Absent systems such as Create, external pipes, and AE2 are `N/A (not admitted)`, not `PASS`. Butchercraft/Tannery are admitted and require live rows; they may not be marked `N/A`.

## Failure behavior

- Denial must be server-authoritative and give one clear, rate-limited reason.
- Items must not disappear. A denied player-held stack should move intact to quarantine when possible; a full destination must preserve the stack while preventing use.
- Unknown or unclassified critical content fails closed. Non-critical report-only fallback must be visible in audit evidence.
- Client state corrects to the server revision after login, team change, resource reload, and reconnect.
- A stale UI may temporarily show less information; it must never allow a gated action.

## Acceptance evidence

Return screenshots of the same search before and after a legitimate token transition, relevant `latest.log` excerpts via the bounded scanner, command/audit output, and a save that can reproduce the transition. The limited r5 packet proves only the opening stone transition and same-JVM persistence; complete information hiding, later-stage refresh, dedicated restart, multiplayer behavior, and owner acceptance remain unverified.
