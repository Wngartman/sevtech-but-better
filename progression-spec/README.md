# Progression specification

This directory is the machine-validated cross-layer contract for the Hungry
Night vertical slice. JSON syntax is used intentionally because JSON is a strict
subset of YAML 1.2; the `.yaml` files remain readable without a YAML dependency.

- `schema.yaml` is the real Draft 2020-12 schema. It requires independent
  reveal, obtain, use, automation, loot, trade, multiplayer-transfer,
  information, and fallback policies for every resource.
- `vertical-slice.yaml` defines the stage DAG, capabilities, regulated
  resources, acquisition edges, world rules, policy gates, classification
  boundary, and implemented/future boundary.
- `registry-snapshot.prototype.yaml` is an explicitly incomplete declared
  snapshot. It is not represented as runtime registry evidence.
- `policy_validation.py` performs dependency-free schema checks, cycle checks,
  static reachability/bypass checks, gate-surface checks, and an actionable
  unclassified report.
- `tests/test_policy.py` mutates edges to prove early-reachability failures and
  covers the opening, save, future-hiding, village, transfer, mob,
  structure-loot, shield, bucket, and iron gates.

The civilization authority is `sbb_core` Overworld `SavedData`. Personal
records, including optional `KILN_SENSE`, are per-player records inside that
same canonical level data—not NeoForge player attachments. Optional expertise
only reveals exact kiln progress and cannot advance civilization.

The implemented coarse runtime ends at Settlement. The first successful pit
firing is the explicit settlement-carpentry boundary. Planks/table and the
proper-bed recipe become obtainable there; proper-bed sleep additionally needs
charcoal heat, and using it earns Home, Not a Hole. Village discovery remains a
required parallel slice branch before the ruin path, but does not gate the bed.

`sbb_core:copper_proof` is optional Age 0 foreshadowing. It never transitions
the prototype to Age 1. `age_1.controlled_heat` and
`age_2.mechanical_power` are marked `future_unimplemented`, use deliberately
non-runtime `sbb_future:*` triggers, and every architectural acquisition edge
at those stages is also marked `future_unimplemented`. Validation fails if an
ordinary edge promotes beyond implemented Settlement.

## Classification boundary

Every player-facing Minecraft, SBB Core, or KubeJS item/block/recipe/loot/
trade/structure/entity/information/automation surface must map to a resource.
Unknown content inside that boundary is report-and-deny. Non-player framework
namespaces have narrow written exceptions; their displayed underlying content
is still classified. The declared snapshot remains `ACTION_REQUIRED` until an
owner runs a real world and exports the full runtime capture:

```text
/sbb registry unclassified --export <world>/sbb-audit/registry-snapshot.json
```

Static validation is safe and does not launch Minecraft:

```powershell
python .\progression-spec\policy_validation.py --report .\build\reports\progression\unclassified.json
python -m unittest discover -s .\progression-spec\tests -p 'test_*.py' -v
```

The prototype snapshot returning zero findings is not a release pass while
`complete_runtime_capture` is false. Owner GameTests, client concealment tests,
dedicated-server restart tests, and multiplayer transfer tests remain separate
acceptance evidence.
