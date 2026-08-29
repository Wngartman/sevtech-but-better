#!/usr/bin/env python3
"""Dependency-free schema, reachability, bypass, and classification validation."""

from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path
from typing import Any, Iterable


REQUIRED_GATE_SURFACES = {
    "no_tree_punching": {"block_break", "block_drop", "tags", "substitute_recipes", "fake_player"},
    "primitive_chain": {"loose_spawn", "knapping", "cordage", "hafting", "logs", "planks", "crafting_table", "wooden_tools", "stone_tools"},
    "carcass_food": {"entity_death", "animal_loot", "carcass_interaction", "village_livestock", "cooking"},
    "protected_fire": {"construction", "ignition", "rain", "exposure", "cooking", "transfer"},
    "bedroll_and_bed": {"bedroll_use", "bed_use", "village_bed", "spawn_point", "night_skip", "multiplayer_sleep_percentage"},
    "furnace_heat": {"crafting", "use", "village_workstation", "structure", "loot", "trade", "transfer", "hopper", "fake_player", "information"},
    "early_iron_utilities": {"mining", "smelting", "crafting", "shield_use", "bucket_use", "fluid_pickup", "entity_pickup", "loot", "structure", "archaeology", "fishing", "trade", "transfer", "container", "hopper", "fake_player", "information"},
    "pit_kiln_charcoal": {"structure", "load", "ignition", "thermal_state", "chunk_unload", "save_reload", "completion", "charcoal_recipe"},
    "save_policy": {"schema_version", "save", "load", "migration", "corrupt_data", "restart", "repair_command"},
    "future_hiding": {"registry", "recipe", "tags", "emi", "recipe_book", "patchouli", "jade", "tooltip", "manual", "ponder", "loot", "trade", "structure", "interaction", "automation", "fake_player"},
    "structure_loot_bypass": {"shipwreck", "ruined_portal", "buried_treasure", "trial_chamber", "dungeon", "mineshaft", "village_chests", "archaeology", "fishing", "container_transfer", "stage_restoration"},
    "stage_transition": {"criterion", "atomic_commit", "network_sync", "reconnect", "join_in_progress", "dev_toggle"},
    "village_reputation": {"beds", "crops", "hay", "chests", "workstations", "livestock", "golem", "witness", "trade", "gift", "restitution", "group_laundering"},
    "multiplayer_transfer": {"drop", "pickup", "container", "hopper", "pipe", "fake_player", "death", "reconnect", "stolen_provenance"},
    "mob_profile": {"civilization_stage", "spawn_composition", "equipment", "tactical_role", "infrastructure_threat", "joiner_grace", "health_multiplier"},
}

POLICY_FIELDS = (
    "reveal_policy",
    "obtain_policy",
    "use_policy",
    "automation_policy",
    "loot_policy",
    "trade_policy",
    "multiplayer_transfer_policy",
    "information_policy",
    "fallback_policy",
)

EXPECTED_RUNTIME_BOUNDARIES = {
    "no_tree_punching": ("external fake-player break adapters are not wired",),
    "furnace_heat": ("hopper and external fake-player paths are not wired",),
    "early_iron_utilities": ("external storage, hopper, and fake-player paths are not wired",),
    "future_hiding": ("live EMI stage refresh and post-stage reveal are not implemented",),
    "stage_transition": ("generated multi-age ruin is future_unimplemented",),
    "village_reputation": (
        "villager interaction refusal and nearby witnessed-crime golem targeting are source-wired but not executed",
        "no villager price modifier, stolen item provenance, or group laundering adapter exists",
    ),
    "multiplayer_transfer": (
        "TransferPolicy is unit-tested only; no item provenance, group laundering, hopper, pipe, or fake-player transfer adapter exists",
    ),
}


def load_json_yaml(path: Path) -> Any:
    """Load JSON syntax. JSON is a strict subset of YAML 1.2."""
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"{path}: not valid JSON-compatible YAML: {exc}") from exc


def _resolve_ref(root_schema: dict[str, Any], ref: str) -> dict[str, Any]:
    if not ref.startswith("#/"):
        raise ValueError(f"only local JSON Schema refs are supported: {ref}")
    value: Any = root_schema
    for part in ref[2:].split("/"):
        value = value[part.replace("~1", "/").replace("~0", "~")]
    if not isinstance(value, dict):
        raise ValueError(f"schema ref does not resolve to an object: {ref}")
    return value


def _matches_type(instance: Any, expected: str) -> bool:
    if expected == "object":
        return isinstance(instance, dict)
    if expected == "array":
        return isinstance(instance, list)
    if expected == "string":
        return isinstance(instance, str)
    if expected == "integer":
        return isinstance(instance, int) and not isinstance(instance, bool)
    if expected == "number":
        return isinstance(instance, (int, float)) and not isinstance(instance, bool)
    if expected == "boolean":
        return isinstance(instance, bool)
    if expected == "null":
        return instance is None
    return False


def validate_schema(instance: Any, schema: dict[str, Any]) -> list[str]:
    """Validate the JSON Schema vocabulary used by schema.yaml."""
    errors: list[str] = []

    def visit(value: Any, rule: dict[str, Any], path: str) -> None:
        if "$ref" in rule:
            visit(value, _resolve_ref(schema, rule["$ref"]), path)
            return

        expected = rule.get("type")
        if expected is not None:
            allowed = expected if isinstance(expected, list) else [expected]
            if not any(_matches_type(value, candidate) for candidate in allowed):
                errors.append(f"{path}: expected type {allowed}, got {type(value).__name__}")
                return
        if "const" in rule and value != rule["const"]:
            errors.append(f"{path}: expected constant {rule['const']!r}, got {value!r}")
        if "enum" in rule and value not in rule["enum"]:
            errors.append(f"{path}: {value!r} is not one of {rule['enum']!r}")
        if isinstance(value, str):
            if len(value) < rule.get("minLength", 0):
                errors.append(f"{path}: string is shorter than minLength")
            if "pattern" in rule and re.search(rule["pattern"], value) is None:
                errors.append(f"{path}: {value!r} does not match {rule['pattern']!r}")
        if isinstance(value, (int, float)) and not isinstance(value, bool):
            if "minimum" in rule and value < rule["minimum"]:
                errors.append(f"{path}: {value} is less than minimum {rule['minimum']}")
        if isinstance(value, list):
            if len(value) < rule.get("minItems", 0):
                errors.append(f"{path}: array has fewer than {rule['minItems']} items")
            if rule.get("uniqueItems"):
                serialized = [json.dumps(item, sort_keys=True) for item in value]
                if len(serialized) != len(set(serialized)):
                    errors.append(f"{path}: array items are not unique")
            if isinstance(rule.get("items"), dict):
                for index, item in enumerate(value):
                    visit(item, rule["items"], f"{path}[{index}]")
        if isinstance(value, dict):
            if len(value) < rule.get("minProperties", 0):
                errors.append(f"{path}: object has fewer than {rule['minProperties']} properties")
            for required in rule.get("required", []):
                if required not in value:
                    errors.append(f"{path}: missing required property {required!r}")
            properties = rule.get("properties", {})
            for key, child in value.items():
                if key in properties:
                    visit(child, properties[key], f"{path}.{key}")
                else:
                    additional = rule.get("additionalProperties", True)
                    if additional is False:
                        errors.append(f"{path}: unexpected property {key!r}")
                    elif isinstance(additional, dict):
                        visit(child, additional, f"{path}.{key}")

    visit(instance, schema, "$")
    return errors


def _duplicates(values: Iterable[str]) -> set[str]:
    seen: set[str] = set()
    duplicates: set[str] = set()
    for value in values:
        if value in seen:
            duplicates.add(value)
        seen.add(value)
    return duplicates


def stage_graph(manifest: dict[str, Any]) -> tuple[dict[str, set[str]], list[str]]:
    parents = {stage["id"]: set(stage["parents"]) for stage in manifest["stages"]}
    errors: list[str] = []
    for stage, direct_parents in parents.items():
        for parent in direct_parents:
            if parent not in parents:
                errors.append(f"stage {stage} references missing parent {parent}")
    visiting: set[str] = set()
    visited: set[str] = set()

    def walk(stage: str, path: list[str]) -> None:
        if stage in visiting:
            errors.append("stage cycle: " + " -> ".join(path + [stage]))
            return
        if stage in visited or stage not in parents:
            return
        visiting.add(stage)
        for parent in parents[stage]:
            walk(parent, path + [stage])
        visiting.remove(stage)
        visited.add(stage)

    for stage in parents:
        walk(stage, [])
    return parents, errors


def is_at_or_after(stage: str, required: str, parents: dict[str, set[str]]) -> bool:
    if stage == required:
        return True
    pending = list(parents.get(stage, ()))
    visited: set[str] = set()
    while pending:
        candidate = pending.pop()
        if candidate == required:
            return True
        if candidate not in visited:
            visited.add(candidate)
            pending.extend(parents.get(candidate, ()))
    return False


def validate_semantics(manifest: dict[str, Any]) -> list[str]:
    errors: list[str] = []
    stages = {entry["id"]: entry for entry in manifest["stages"]}
    resources = {entry["id"]: entry for entry in manifest["resources"]}
    capabilities = {entry["id"]: entry for entry in manifest["capabilities"]}
    gates = {entry["id"]: entry for entry in manifest["policy_gates"]}
    parents, graph_errors = stage_graph(manifest)
    errors.extend(graph_errors)

    for label, values in (
        ("stage", [entry["id"] for entry in manifest["stages"]]),
        ("resource", [entry["id"] for entry in manifest["resources"]]),
        ("capability", [entry["id"] for entry in manifest["capabilities"]]),
        ("policy gate", [entry["id"] for entry in manifest["policy_gates"]]),
        ("acquisition edge", [entry["id"] for entry in manifest["acquisition_edges"]]),
    ):
        for duplicate in sorted(_duplicates(values)):
            errors.append(f"duplicate {label} id: {duplicate}")

    if manifest["authority"]["civilization"]["owner"] != "sbb_core":
        errors.append("canonical civilization authority must be sbb_core")
    if manifest["authority"]["civilization"]["scope"] != "level_saved_data":
        errors.append("civilization stage must be level-scoped saved data")
    if manifest["authority"]["personal_expertise"]["scope"] != "level_saved_data_player_records":
        errors.append("personal expertise must be explicit per-player records in canonical level saved data")

    for stage in manifest["stages"]:
        if stage["scope"] == "personal_expertise" and not stage.get("optional", False):
            errors.append(f"personal expertise stage must be optional: {stage['id']}")
        for capability_id in stage["grants_capabilities"]:
            if capability_id not in capabilities:
                errors.append(f"stage {stage['id']} grants unknown capability {capability_id}")
            elif capabilities[capability_id]["grant_stage"] != stage["id"]:
                errors.append(f"capability {capability_id} grant_stage disagrees with stage {stage['id']}")

    future_stages = {stage["id"] for stage in manifest["stages"] if stage.get("implementation_status") == "future_unimplemented"}
    expected_future_stages = {"age_1.controlled_heat", "age_2.mechanical_power"}
    if future_stages != expected_future_stages:
        errors.append(f"future stage boundary mismatch: {sorted(future_stages ^ expected_future_stages)}")
    for stage_id in future_stages:
        if not stages[stage_id]["transition"]["trigger"].startswith("sbb_future:"):
            errors.append(f"future stage {stage_id} has an implemented-looking transition trigger")
    copper = stages.get("age_0.copper_foreshadowing")
    if not copper or not copper.get("optional") or copper["transition"]["trigger"] != "sbb_core:copper_proof":
        errors.append("copper proof must remain optional settlement foreshadowing")

    for capability in manifest["capabilities"]:
        if capability["grant_stage"] not in stages:
            errors.append(f"capability {capability['id']} references missing stage {capability['grant_stage']}")
        if capability["scope"] == "personal_expertise" and capability["mandatory"]:
            errors.append(f"personal expertise capability cannot be mandatory: {capability['id']}")

    for resource in manifest["resources"]:
        for field in POLICY_FIELDS:
            if field not in resource:
                errors.append(f"resource {resource['id']} missing {field}")
        stage_fields = (
            "reveal_policy", "obtain_policy", "use_policy", "automation_policy",
            "loot_policy", "trade_policy", "multiplayer_transfer_policy", "information_policy",
        )
        for field in stage_fields:
            stage = resource[field]["stage"]
            if stage not in stages:
                errors.append(f"resource {resource['id']} {field} references missing stage {stage}")
        chain = [resource[field]["stage"] for field in ("reveal_policy", "obtain_policy", "use_policy", "automation_policy")]
        for earlier, later in zip(chain, chain[1:]):
            if not is_at_or_after(later, earlier, parents):
                errors.append(f"resource {resource['id']} has noncausal policy order: {earlier} -> {later}")
        if resource["multiplayer_transfer_policy"]["before_stage"] not in {"reject_and_return", "quarantine"}:
            errors.append(f"resource {resource['id']} transfer fallback is not recoverable")
        if resource["information_policy"]["before_stage"] != "hide_all_surfaces":
            errors.append(f"resource {resource['id']} information is not hidden before reveal")

    for edge in manifest["acquisition_edges"]:
        minimum = edge["minimum_stage"]
        if minimum not in stages:
            errors.append(f"edge {edge['id']} references missing stage {minimum}")
            continue
        if minimum in future_stages and edge.get("implementation_status") != "future_unimplemented":
            errors.append(f"FUTURE_PROMOTION {edge['id']} is an ordinary edge beyond implemented settlement")
        if edge["process"] not in capabilities:
            errors.append(f"edge {edge['id']} references unknown process capability {edge['process']}")
        for resource_id in edge["inputs"]:
            if resource_id not in resources:
                errors.append(f"edge {edge['id']} references missing input {resource_id}")
                continue
            required = resources[resource_id]["obtain_policy"]["stage"]
            if not is_at_or_after(minimum, required, parents):
                errors.append(f"edge {edge['id']} consumes {resource_id} at {minimum} before obtainable at {required}")
        for resource_id in edge["outputs"]:
            if resource_id not in resources:
                errors.append(f"edge {edge['id']} references missing output {resource_id}")
                continue
            required = resources[resource_id]["obtain_policy"]["stage"]
            if not is_at_or_after(minimum, required, parents):
                errors.append(f"EARLY_REACHABILITY {edge['id']} outputs {resource_id} at {minimum} before {required}")

    required_gate_ids = set(manifest["validation"]["required_gate_ids"])
    expected_gate_ids = set(REQUIRED_GATE_SURFACES)
    if required_gate_ids != expected_gate_ids:
        errors.append(f"required_gate_ids mismatch: missing={sorted(expected_gate_ids-required_gate_ids)}, extra={sorted(required_gate_ids-expected_gate_ids)}")
    for gate_id, required_surfaces in REQUIRED_GATE_SURFACES.items():
        if gate_id not in gates:
            errors.append(f"missing required policy gate: {gate_id}")
            continue
        actual = set(gates[gate_id]["surfaces"])
        missing = required_surfaces - actual
        if missing:
            errors.append(f"policy gate {gate_id} missing surfaces: {sorted(missing)}")
        for resource_id in gates[gate_id]["resources"]:
            if resource_id not in resources:
                errors.append(f"policy gate {gate_id} references missing resource {resource_id}")

    for gate_id, expected_fragments in EXPECTED_RUNTIME_BOUNDARIES.items():
        if gate_id not in gates:
            continue
        manual_evidence = " ".join(gates[gate_id]["manual_checks"])
        for fragment in expected_fragments:
            if fragment not in manual_evidence:
                errors.append(f"policy gate {gate_id} is missing runtime-boundary disclosure: {fragment}")

    for gate_id in ("village_reputation", "multiplayer_transfer"):
        if gate_id in gates and "manifest_contract_only" not in gates[gate_id]["automated_checks"]:
            errors.append(f"policy gate {gate_id} must label its unwired surfaces as manifest_contract_only")

    ruin_edge = next((edge for edge in manifest["acquisition_edges"] if edge["id"] == "sbb:discover_ruin"), None)
    if not ruin_edge or ruin_edge.get("implementation_status") != "future_unimplemented":
        errors.append("generated multi-age ruin edge must remain future_unimplemented in 0.0.1")

    create = resources.get("sbb:future_create")
    if not create or create["classification"] != "forbidden_until_audit":
        errors.append("Create must remain forbidden_until_audit in this runtime slice")
    elif create["information_policy"]["before_stage"] != "hide_all_surfaces":
        errors.append("Create future information is not fail-closed")

    expertise = capabilities.get("sbb:kiln_state_clarity")
    if not expertise or expertise["scope"] != "personal_expertise" or expertise["mandatory"]:
        errors.append("optional kiln-sense expertise boundary is missing")

    mob_rules = [rule for rule in manifest["world_rules"] if rule["id"] == "sbb:mob_profile"]
    if len(mob_rules) != 1 or len(mob_rules[0]["values"]) < 2:
        errors.append("mob profile requires at least two civilization-stage values")
    elif not mob_rules[0]["dev_toggle"].startswith("/sbb mobprofile test"):
        errors.append("mob profile transition lacks explicit developer toggle")

    return errors


def classification_report(manifest: dict[str, Any], snapshot: dict[str, Any]) -> dict[str, Any]:
    resources = {resource["id"] for resource in manifest["resources"]}
    included = set(manifest["classification_boundary"]["included_namespaces"])
    exceptions = {entry["namespace"] for entry in manifest["classification_boundary"]["non_player_namespace_exceptions"]}
    findings: list[dict[str, Any]] = []
    for entry in snapshot.get("entries", []):
        policy = entry.get("policy_resource")
        if entry.get("player_facing"):
            if not policy or policy not in resources:
                inside = entry.get("namespace") in included
                findings.append({
                    "id": entry.get("id"),
                    "kind": entry.get("kind"),
                    "namespace": entry.get("namespace"),
                    "severity": "error" if inside else "warning",
                    "action": "Add a manifest resource classification or a narrowly justified non-player exception.",
                })
        else:
            if entry.get("namespace") not in exceptions or not entry.get("ignore_reason"):
                findings.append({
                    "id": entry.get("id"),
                    "kind": entry.get("kind"),
                    "namespace": entry.get("namespace"),
                    "severity": "warning",
                    "action": "Add a namespace exception with an explicit non-player-facing reason, or classify the entry.",
                })
    blocking = sum(1 for finding in findings if finding["severity"] == "error")
    actions: list[dict[str, str]] = []
    if not snapshot.get("complete_runtime_capture", False):
        actions.append({
            "code": "RUNTIME_REGISTRY_CAPTURE_REQUIRED",
            "action": snapshot.get("capture_command", "/sbb registry unclassified --export <path>"),
            "reason": snapshot.get("limitation", "Prototype snapshot is incomplete."),
        })
    if findings:
        actions.append({
            "code": "CLASSIFY_FINDINGS",
            "action": "Resolve every error before export; review warnings and record exact exceptions.",
            "reason": "New player-facing content crossed the classification boundary.",
        })
    return {
        "schema_version": 1,
        "manifest_id": manifest["manifest_id"],
        "snapshot_kind": snapshot.get("snapshot_kind"),
        "runtime_capture_complete": bool(snapshot.get("complete_runtime_capture")),
        "status": "FAIL" if blocking else ("ACTION_REQUIRED" if actions else "PASS"),
        "blocking_count": blocking,
        "finding_count": len(findings),
        "findings": findings,
        "actions": actions,
    }


def declared_runtime_boundaries(manifest: dict[str, Any]) -> list[str]:
    """Return explicit non-runtime and source-wired-but-unexecuted evidence labels."""
    return [
        check
        for gate in manifest["policy_gates"]
        for check in gate["manual_checks"]
        if check.startswith(("runtime_gap:", "runtime_present_unverified:"))
    ]


def validate_all(manifest_path: Path, schema_path: Path, snapshot_path: Path) -> tuple[dict[str, Any], list[str], dict[str, Any]]:
    schema = load_json_yaml(schema_path)
    manifest = load_json_yaml(manifest_path)
    snapshot = load_json_yaml(snapshot_path)
    errors = validate_schema(manifest, schema)
    if not errors:
        errors.extend(validate_semantics(manifest))
    report = classification_report(manifest, snapshot)
    if report["blocking_count"]:
        errors.append(f"classification report has {report['blocking_count']} blocking finding(s)")
    return manifest, errors, report


def main(argv: list[str] | None = None) -> int:
    here = Path(__file__).resolve().parent
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, default=here / "vertical-slice.yaml")
    parser.add_argument("--schema", type=Path, default=here / "schema.yaml")
    parser.add_argument("--registry-snapshot", type=Path, default=here / "registry-snapshot.prototype.yaml")
    parser.add_argument("--report", type=Path)
    parser.add_argument("--strict-runtime-capture", action="store_true")
    args = parser.parse_args(argv)
    try:
        manifest, errors, report = validate_all(args.manifest, args.schema, args.registry_snapshot)
    except ValueError as exc:
        print(f"ERROR: {exc}", file=sys.stderr)
        return 2
    if args.strict_runtime_capture and not report["runtime_capture_complete"]:
        errors.append("strict runtime capture requested, but snapshot is declared_prototype")
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    boundaries = declared_runtime_boundaries(manifest)
    print(f"Validated {args.manifest.name}: schema, DAG, declared policy gates, reachability, and classification boundary PASS")
    print(f"Runtime evidence boundary: {len(boundaries)} explicit gap/unexecuted marker(s); manifest validation is not runtime proof")
    print(f"Unclassified report: {report['status']} ({report['finding_count']} findings; runtime capture complete={report['runtime_capture_complete']})")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
