# Start safety report — v0.0.3

Recorded 2026-08-29 before live-polish runtime work.

## Repository boundary

| Check | Recorded value | Result |
|---|---|---|
| Canonical repository | `D:\SevTech But Better\sevtech-but-better-codex-ready-v2` | PASS |
| Working branch | `milestone/stone-age-v0.0.2` | PASS |
| Accepted starting commit | `feb8855c95928858faff0d81fe79c96017fe6eda` | PASS |
| Local rollback ref | `backup/stone-age-v0.0.2-feb8855` -> accepted commit | PASS |
| Draft pull request | `Wngartman/sevtech-but-better#1`, open and draft | PASS |
| PR base/head | `main` <- `milestone/stone-age-v0.0.2` | PASS |

The rollback ref is local-only and must not be pushed. No reset, clean, history rewrite, merge, tag, release, Pages deployment, or CurseForge publication is authorized by this milestone.

## Preserved owner files

The following untracked files were present at the start and are treated as owner-authored input, not candidate source:

- `Codex-SevTech-But-Better-v0.0.3-Live-Polish-Prompt.md`
- `START_HERE.md`

They remain outside commits. The five supplied v0.0.2 screenshots were copied into `docs/live-feedback/v0.0.2/` as evidence; the originals were not modified.

## Runtime isolation

- Only a newly named disposable SBB v0.0.3 launcher instance and disposable worlds may be changed.
- Existing Prism instances, owner worlds, accounts, unrelated applications, and unrelated launcher windows are out of scope.
- GameTest/server work uses project-local `build/` state, bounded processes, Java 21, no public listener, and no EULA acceptance.
- Third-party probe JARs may exist only in ignored disposable research/build caches. They are never committed or silently admitted to the shipping Packwiz manifest.
- No Windows, driver, firewall, router, registry, global package, or authentication change is permitted.

## Evidence labels

This milestone uses `STATIC`, `COMPILED`, `SERVER-RUN`, `CLIENT-RUN`, `MULTIPLAYER-RUN`, and `OWNER-UNVERIFIED`. A lower label never implies a higher one. Commands in a diagnostic world do not count as a command-free survival completion.

## Stop conditions

Stop rather than promote the candidate if a clean import cannot resolve exact providers, startup produces a progression/data-pack/model error, the five-minute smoke gate fails, a process cannot be bounded, an unrelated instance would need modification, or owner authorization would be required for a new external/system action.
