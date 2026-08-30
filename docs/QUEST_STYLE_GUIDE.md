# Stone Age quest style guide — v0.0.3

FTB Quests is the player's field guide, not a mirror of the implementation. A quest should sound like advice from someone who understands the work and trusts the player to do it.

## Voice

- Use direct, natural English. Prefer concrete things the player can see or do: a loose stone, damp soil, a covered fire, a cooled vessel.
- Write at the player's level. Say “make cordage,” not “earn the binding capability.” Say “the village remembers,” not “the reputation projection updates.”
- Keep a restrained survival tone. Mystery may invite attention, but it must not obscure an ordinary control or required action.
- Never use `Problem:`, `Action:`, `Unlock:`, `Implementation:`, `Capability:`, `Token:`, or `Projection:` as player-facing headings.
- Never expose source slugs, stage IDs, mod names, registry IDs, internal events, or test vocabulary.

## Titles and descriptions

- Titles are normally two to five words and name the player's idea, discovery, or craft.
- A required quest uses up to three short paragraphs:
  1. the immediate situation or reason;
  2. the thing to do in plain language;
  3. the practical result or next possibility.
- Optional, mastery, and story quests use one concise paragraph unless a control truly needs its own final line.
- Do not promise a reward, route, species, biome, control, or mechanic that the shipped pack does not provide.
- Put a key, mouse, or GUI hint in one short final sentence only when the interaction is otherwise unclear.

## Terminology

- Use **quest book**, **quest**, **chapter**, and **discovery** for the player-facing guide.
- Use **hearth**, **bedroll**, **pit kiln**, **charcoal pit**, **handstone**, **crucible**, and **mold** consistently with their in-game names.
- A bedroll marks a return point and does not skip night. A proper bed allows sleep.
- The player finds signs of copper, prepares ore, melts copper, and casts an object. Avoid modern industrial language in the Stone Age.
- A villager action belongs to the actor who performed it. Do not imply team-wide guilt when the mechanic is player-specific.

## Visibility and layout

- An ordinary quest remains absent until its direct dependencies are complete. Its details remain hidden until it is startable.
- Story quests remain completely invisible until their authoritative discovery completes them.
- Keep optional branches beside the parent idea they extend. They must not become required through layout or completion rules.
- Keep chapters small enough to read at normal GUI scale. Avoid crossing lines, long jumps, decorative link objects, and walls of unknown nodes.
- Use the quest objective as both the node icon and task icon. A hidden future quest must not leak its topic through an icon.

## Editing and review

Player-facing copy is generated from `progression-spec/stone-age-v0.0.2.json` by `tools/generate_stone_age_content.py`. Edit the source, regenerate, and run `tools/validate_stone_age.py`; do not patch generated SNBT alone.

Before accepting copy:

1. read it aloud without the field names around it;
2. remove any sentence that explains the implementation instead of the experience;
3. verify every promised interaction in the live client;
4. inspect the actual quest screen at multiple GUI scales for clipping and unpleasant wrapping;
5. search all player-facing resources for banned headings, internal names, untranslated keys, spelling errors, and inconsistent terms.
