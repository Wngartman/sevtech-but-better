# Progression specification

`stone-age-v0.0.2.json` is the current canonical v0.0.4 progression generator
input. `tools/generate_stone_age_content.py` deterministically projects this
manifest into the first-hour FTB Quests, hidden milestone advancements,
ProgressiveStages rules, and bounded EMI visibility shipped by the pack.

The former v0.0.1 classification and late-age policy contract has been retired.
Its schema, vertical-slice policy, prototype registry snapshot, validator, and
unit tests described systems that are no longer the active v0.0.4 contract and
must not be cited as release evidence.

Check that committed generated outputs still match the canonical manifest:

```powershell
python .\tools\generate_stone_age_content.py --check
```

Regenerate the outputs intentionally after editing the manifest:

```powershell
python .\tools\generate_stone_age_content.py
```

Run the current dependency-free static progression validator:

```powershell
python .\tools\validate_stone_age.py --report .\build\reports\progression\stone-age.json
```

These checks validate authored and generated static content. They do not replace
owner GameTests, client presentation checks, save/reload checks, multiplayer
checks, or fresh-world runtime acceptance.
