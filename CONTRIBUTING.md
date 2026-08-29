# Contributing

The project is at the `0.0.1-prealpha` owner-acceptance gate. Contributions should fix a reproduced opening-slice defect, strengthen validation, or improve a directly relevant design/research record—not add unrelated mods.

No repository-wide reuse license has been selected. Opening a pull request does not grant permission to copy third-party assets or binaries; contributors must have the right to submit every changed file.

## Required proposal information

Every gameplay proposal must state:

- Existing player problem.
- Capability introduced.
- Immediate reward.
- Long-term role.
- Entry stage.
- Earlier systems reused.
- Potential progression and information leaks.
- Multiplayer implications.
- Why an existing selected system cannot already solve it.
- Tests required.

## Rejection reasons

A proposal may be rejected when it:

- Exists mainly because a mod is popular.
- Duplicates an existing capability.
- Adds uncontrolled mobs, terrain, loot, or recipes.
- Produces a one-use chapter or dimension.
- Replaces difficulty with health inflation or maintenance bars.
- Grants early flight or invalidates transport infrastructure.
- Cannot be staged or tested reliably.
- Has no causal reason in the progression.

## Pull requests

Pull requests should be small, explain their progression effect, include tests where applicable, and update the relevant design document or decision record.

Run these before requesting review:

```powershell
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\RUN_AUTOMATED_TESTS.ps1
pwsh -NoProfile -ExecutionPolicy Bypass -File .\tools\BUILD_AND_EXPORT.ps1
```

Minecraft-backed GameTests and manual client evidence must be labeled separately from safe static/unit checks.
