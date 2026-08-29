# ADR-0001: Platform

- **Status:** Accepted
- **Date:** 2026-08-29

## Decision

Target Minecraft 1.21.1 on NeoForge for the initial project and v1.0 development line.

Use Packwiz for the modpack manifest and exports.

## Rationale

- The required staging, scripting, survival, technology, worldgen, and space candidates have meaningful 1.21.1 NeoForge coverage.
- One frozen version reduces recipe, registry, worldgen, and migration churn.
- NeoForge provides the APIs required for a custom core, data-driven resources, GameTests, and dedicated-server behavior.
- Packwiz supports source-controlled metadata and reproducible exports.

## Consequences

- Newer Minecraft features are not a reason to migrate during active age development.
- Every dependency is pinned and updated deliberately.
- A future port is a separate project phase after v1.0 stability, not a rolling target.
