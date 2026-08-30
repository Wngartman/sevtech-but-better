from __future__ import annotations

import json
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile
from pathlib import Path


REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

from validate_pack import expected_side, validate_pack  # noqa: E402
from build_artifacts import CLIENT_NAME, SERVER_NAME, build as build_artifacts  # noqa: E402
from inspect_artifacts import inspect as inspect_artifacts  # noqa: E402
from scan_runtime_log import scan_paths as scan_runtime_logs  # noqa: E402
from validate_kubejs_scripts import GRAMMAR_NAME, validate_paths as validate_kubejs_paths, validate_source  # noqa: E402


class PackPolicyTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.pack = REPO / "pack"

    def test_full_offline_pack_validation(self) -> None:
        errors, summary = validate_pack(REPO)
        self.assertEqual([], errors)
        self.assertEqual("PASS", summary["status"])
        self.assertEqual(15, summary["pinned_mod_files"])

    def test_progression_stack_has_one_authority_and_exact_provider_refs(self) -> None:
        lock = json.loads((self.pack / "runtime-mods.lock.json").read_text(encoding="utf-8"))
        self.assertEqual(
            {
                "civilization_authority": "sbb_core",
                "access_token_store": "progressivestages",
                "quest_ui": "ftb_quests",
                "team_identity": "ftb_teams",
                "runtime_status": "static_integration_only_owner_client_and_multiplayer_acceptance_required",
            },
            lock["progression_contract"],
        )
        mods = {mod["slug"]: mod for mod in lock["mods"]}
        self.assertNotIn("better-advancements", mods)
        self.assertNotIn("ftb-xmod-compat", mods)
        expected_ftb = {
            "ftb-library": ("404465", "8569579", "2101.1.35", ["lhGA9TYQ"]),
            "ftb-teams": ("404468", "8724782", "2101.1.11", ["lhGA9TYQ", "404465"]),
            "ftb-quests": ("289412", "8730556", "2101.1.34", ["lhGA9TYQ", "404465", "404468"]),
        }
        for slug, (project_id, file_id, version, dependencies) in expected_ftb.items():
            mod = mods[slug]
            self.assertEqual("curseforge", mod["provider"])
            self.assertEqual((project_id, file_id, version), (mod["project_id"], mod["version_id"], mod["version"]))
            self.assertEqual(dependencies, mod["dependencies"])
            self.assertTrue(mod["url"].startswith("https://maven.ftb.dev/releases/"))
            self.assertEqual(mod["sha512"], mod["jar_metadata_evidence"]["sha512_verified"])
            self.assertEqual([], mod["jar_metadata_evidence"]["nested_jars"])
            metadata = (self.pack / f"mods/{slug}.pw.toml").read_text(encoding="utf-8")
            self.assertIn(f"project-id = {project_id}", metadata)
            self.assertIn(f"file-id = {file_id}", metadata)

    def test_progressivestages_config_projects_tokens_into_ftb_ui_and_emi(self) -> None:
        import tomllib

        with (self.pack / "config/progressivestages/progressivestages.toml").open("rb") as stream:
            config = tomllib.load(stream)
        self.assertEqual("ftb_teams", config["general"]["team_mode"])
        self.assertTrue(config["integration"]["ftbteams"]["enabled"])
        self.assertTrue(config["integration"]["ftbquests"]["enabled"])
        self.assertFalse(config["integration"]["ftbquests"]["team_mode"])
        self.assertTrue(config["emi"]["enabled"])
        self.assertFalse(config["emi"]["show_locked_recipes"])
        self.assertFalse(config["client"]["show_inventory_button"])

    def test_environment_to_packwiz_side_mapping(self) -> None:
        self.assertEqual("client", expected_side({"client": "required", "server": "unsupported"}))
        self.assertEqual("server", expected_side({"client": "unsupported", "server": "required"}))
        self.assertEqual("both", expected_side({"client": "required", "server": "required"}))

    def test_lootjs_is_deliberately_installed_for_integrated_server(self) -> None:
        lock = json.loads((self.pack / "runtime-mods.lock.json").read_text(encoding="utf-8"))
        lootjs = next(mod for mod in lock["mods"] if mod["slug"] == "lootjs")
        self.assertEqual({"client": "unsupported", "server": "required"}, lootjs["provider_environment"])
        self.assertEqual({"client": "required", "server": "required"}, lootjs["pack_environment"])
        self.assertEqual(lootjs["sha512"], lootjs["jar_metadata_evidence"]["sha512_verified"])
        self.assertEqual({"BOTH"}, set(lootjs["jar_metadata_evidence"]["declared_dependency_sides"].values()))
        self.assertEqual("static_metadata_only_owner_client_test_required", lootjs["jar_metadata_evidence"]["runtime_status"])
        self.assertIn('side = "both"', (self.pack / "mods/lootjs.pw.toml").read_text(encoding="utf-8"))

    def test_pack_source_has_no_bundled_third_party_jars(self) -> None:
        binaries = [path for path in self.pack.rglob("*") if path.suffix.lower() in {".jar", ".exe", ".zip"}]
        self.assertEqual([], binaries)

    def test_all_pack_scripts_parse_with_conservative_rhino_grammar(self) -> None:
        diagnostics, script_count = validate_kubejs_paths([self.pack / "kubejs"], display_root=REPO)
        self.assertEqual(5, script_count)
        self.assertEqual([], diagnostics)
        for path in (self.pack / "kubejs").rglob("*.js"):
            source = path.read_text(encoding="utf-8")
            for forbidden in ("=>", "const ", "let ", "...", "?.", "??", "Object.entries"):
                self.assertNotIn(forbidden, source, f"{path.name}: {forbidden}")

    def test_rhino_parser_rejects_modern_or_ambiguous_constructs(self) -> None:
        rejected = {
            "arrow": "ServerEvents.recipes(function (event) { [1].forEach(value => event.remove(value)); });",
            "property_shorthand": "var value = 1; var object = { value };",
            "method_shorthand": "var object = { run() { return 1; } };",
            "destructuring": "var [first, second] = values;",
            "destructuring_assignment": "[first, second] = values;",
            "const": "const value = 1;",
            "template": "var value = `future ${stage}`;",
            "automatic_semicolon": "var value = 1\nvalue++;",
        }
        for label, source in rejected.items():
            with self.subTest(label=label):
                self.assertTrue(validate_source(source, f"{label}.js"))
        accepted = (
            "LootJS.modifiers(function (event) { "
            "var rule = { id: 'minecraft:test', enabled: true }; "
            "event.addTableModifier(/^minecraft:chests\\//).removeLoot(rule.id); "
            "});"
        )
        self.assertEqual([], validate_source(accepted, "accepted.js"))

    def test_runtime_log_scanner_covers_all_blocking_categories(self) -> None:
        fatal_lines = "\n".join((
            "[ERROR] [KubeJS Server Script] SyntaxError: invalid assignment",
            "[sbb_core/ERROR] Rejected progression manifest sbb_core:vertical_slice",
            "BOUNDARY_UNLISTED: minecraft:test_item",
            "[FTB Quests] Failed to load quest file",
            "Failed to load datapacks, cannot proceed with server load",
        ))
        clean_lines = "\n".join((
            "[INFO] KubeJS: Loaded 5/5 server scripts in 0.2 s",
            "Civilization authority=custom:sbb_core stage=prologue revision=0",
            "Registry classification totals: boundary-unlisted=0 outside-boundary=4 future-denied=0",
        ))
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            fatal = root / "fatal.log"
            clean = root / "clean.log"
            fatal.write_text(fatal_lines + "\n", encoding="utf-8")
            clean.write_text(clean_lines + "\n", encoding="utf-8")
            findings, input_errors, _ = scan_runtime_logs([fatal])
            self.assertEqual([], input_errors)
            self.assertEqual({"kubejs", "stage", "registry", "ftb_quests", "datapack"}, {item.category for item in findings})
            findings, input_errors, scanned_lines = scan_runtime_logs([clean])
            self.assertEqual([], findings)
            self.assertEqual([], input_errors)
            self.assertEqual(3, scanned_lines)

    def test_runtime_log_scanner_cli_fails_without_echoing_log_content(self) -> None:
        private_detail = "PRIVATE_DETAIL_SHOULD_NOT_BE_ECHOED"
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            fatal = root / "latest.log"
            report = root / "report.json"
            fatal.write_text(
                f"[ERROR] [KubeJS Server Script] SyntaxError: {private_detail}\n",
                encoding="utf-8",
            )
            result = subprocess.run(
                [sys.executable, str(REPO / "tools/scan_runtime_log.py"), str(fatal), "--report", str(report)],
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                text=True,
                check=False,
                timeout=30,
            )
            self.assertEqual(1, result.returncode)
            self.assertNotIn(private_detail, result.stdout + result.stderr)
            scan_report = json.loads(report.read_text(encoding="utf-8"))
            self.assertEqual("FAIL", scan_report["status"])
            self.assertEqual("KUBEJS_FATAL_CONTEXT", scan_report["findings"][0]["code"])

    def test_rhino_and_supplied_log_gates_are_wired_into_release_paths(self) -> None:
        automated = (REPO / "tools/RUN_AUTOMATED_TESTS.ps1").read_text(encoding="utf-8")
        export = (REPO / "tools/BUILD_AND_EXPORT.ps1").read_text(encoding="utf-8")
        ci = (REPO / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        for script in (automated, export):
            self.assertIn("validate_kubejs_scripts.py", script)
            self.assertIn("scan_runtime_log.py", script)
            self.assertIn("RuntimeLog", script)
        self.assertIn("validate_kubejs_scripts.py", ci)
        self.assertIn("scan_runtime_log.py", ci)
        self.assertIn("runtime-clean.txt", ci)
        errors, summary = validate_pack(REPO)
        self.assertEqual([], errors)
        self.assertEqual(GRAMMAR_NAME, summary["kubejs_grammar"])
        self.assertEqual(5, summary["kubejs_script_files"])

    def test_settlement_outputs_have_authored_replacements(self) -> None:
        script = (self.pack / "kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
        for recipe in (
            "sbb:settlement_oak_planks",
            "sbb:settlement_crafting_table",
            "sbb:settlement_proper_bed",
        ):
            self.assertIn(recipe, script)
        for ingredient in (
            "sbb_core:treated_hide",
            "sbb_core:cordage",
            "sbb_core:fired_vessel",
            "minecraft:oak_planks",
        ):
            self.assertIn(ingredient, script)
        self.assertIn("'HHH'", script)
        self.assertIn("'CVC'", script)
        self.assertIn("'PPP'", script)
        self.assertNotIn("sbb_core:bedroll", script)
        self.assertIn("sbb_core:wood_billet", script)

    def test_vanilla_ready_food_recipes_do_not_compete_with_owned_outputs(self) -> None:
        script = (self.pack / "kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
        for food in ("cod", "salmon", "beef", "porkchop"):
            self.assertIn(f"minecraft:cooked_{food}", script)
            self.assertIn(f"minecraft:cooked_{food}_from_smoking", script)
            self.assertIn(f"minecraft:cooked_{food}_from_campfire_cooking", script)
        first_meal = json.loads((self.pack / "kubejs/assets/sbb/patchouli_books/field_journal/en_us/entries/first_meal.json").read_text(encoding="utf-8"))
        self.assertEqual("sbb_core:prepared_fish", first_meal["icon"])

    def test_protected_campfire_is_core_owned_and_survives_pack_removal(self) -> None:
        script = (self.pack / "kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
        self.assertIn("'minecraft:campfire'", script)
        self.assertNotIn("sbb_core:protected_campfire", script)
        recipe = json.loads((REPO / "core/sbb_core/src/main/resources/data/sbb_core/recipe/protected_campfire.json").read_text(encoding="utf-8"))
        ingredients = {ingredient["item"] for ingredient in recipe["ingredients"]}
        self.assertEqual(
            {"minecraft:stick", "sbb_core:wood_billet", "sbb_core:plant_fiber", "sbb_core:loose_stone"},
            ingredients,
        )

    def test_structure_loot_adapter_is_narrow_and_preserves_pools(self) -> None:
        script = (self.pack / "kubejs/server_scripts/sbb_structure_loot_gates.js").read_text(encoding="utf-8")
        self.assertNotIn(".clear(", script)
        self.assertNotIn("Ingredient.all", script)
        for marker in (
            "shipwreck", "ruined_portal", "buried_treasure", "trial_chambers",
            "simple_dungeon", "abandoned_mineshaft", "village_armorer", "village_butcher",
            "village_desert_house", "village_plains_house", "village_savanna_house",
            "village_snowy_house", "village_taiga_house", "village_weaponsmith",
            "LootType.ARCHAEOLOGY", "LootType.FISHING",
        ):
            self.assertIn(marker, script)
        self.assertIn("replaceLoot", script)
        for ready_food in ("minecraft:bread", "minecraft:baked_potato", "minecraft:cooked_chicken", "minecraft:cooked_cod"):
            self.assertIn(ready_food, script)

    def test_patchouli_entries_are_secret_and_core_advancement_locked(self) -> None:
        entries = self.pack / "kubejs/assets/sbb/patchouli_books/field_journal/en_us/entries"
        for path in entries.glob("*.json"):
            entry = json.loads(path.read_text(encoding="utf-8"))
            self.assertIs(entry["secret"], True, path.name)
            self.assertTrue(entry["advancement"].startswith("sbb_core:"), path.name)
        book = json.loads((self.pack / "kubejs/data/sbb/patchouli_books/field_journal/book.json").read_text(encoding="utf-8"))
        self.assertIs(book["use_resource_pack"], True)
        self.assertIs(book["dont_generate_book"], True)
        self.assertEqual("sbb_core:field_journal", book["custom_book_item"])

    def test_gradle_entry_points_are_project_local_and_gametest_is_owner_only(self) -> None:
        for name in ("RUN_AUTOMATED_TESTS.ps1", "BUILD_AND_EXPORT.ps1", "OWNER_RUN_GAMETESTS.ps1"):
            script = (REPO / "tools" / name).read_text(encoding="utf-8")
            self.assertIn("GRADLE_USER_HOME", script, name)
            self.assertIn(".gradle-user-home", script, name)
            self.assertIn("Assert-JavaMajorVersion", script, name)
        gametest = (REPO / "tools/OWNER_RUN_GAMETESTS.ps1").read_text(encoding="utf-8")
        self.assertIn("runGameTestServer", gametest)
        self.assertNotIn("'gameTestServer'", gametest)
        for required in ("RUN_AUTOMATED_TESTS.ps1", "BUILD_AND_EXPORT.ps1"):
            self.assertNotIn("runGameTestServer", (REPO / "tools" / required).read_text(encoding="utf-8"), required)

    def test_public_tool_prerequisites_and_repository_gate_are_explicit(self) -> None:
        public_scripts = (
            "Bootstrap-Packwiz.ps1",
            "RUN_AUTOMATED_TESTS.ps1",
            "BUILD_AND_EXPORT.ps1",
            "PREPARE_MANUAL_INSTANCE.ps1",
            "OWNER_INSTALL_SERVER.ps1",
            "OWNER_RUN_GAMETESTS.ps1",
            "OWNER_RUN_SERVER_SMOKE.ps1",
        )
        for name in public_scripts:
            script = (REPO / "tools" / name).read_text(encoding="utf-8")
            self.assertIn("[version]'7.4.0'", script, name)
        for name in ("RUN_AUTOMATED_TESTS.ps1", "BUILD_AND_EXPORT.ps1", "PREPARE_MANUAL_INSTANCE.ps1"):
            script = (REPO / "tools" / name).read_text(encoding="utf-8")
            self.assertIn("sys.version_info >= (3, 11)", script, name)
        automated = (REPO / "tools/RUN_AUTOMATED_TESTS.ps1").read_text(encoding="utf-8")
        self.assertIn("validate_repository.py", automated)
        for marker in ("validate_site.py", 'shutil.which("node")', '"--check"', "MARKDOWN_LINK", "SECRET_PATTERNS", "WINDOWS_ABSOLUTE", "EXPECTED_WRAPPER_SHA256"):
            self.assertIn(marker, (REPO / "tools/validate_repository.py").read_text(encoding="utf-8"))
        self.assertIn("validate_kubejs_paths", (REPO / "tools/validate_repository.py").read_text(encoding="utf-8"))

    def test_packwiz_validation_is_real_isolated_and_non_mutating(self) -> None:
        automated = (REPO / "tools/RUN_AUTOMATED_TESTS.ps1").read_text(encoding="utf-8")
        for marker in (
            ".packwiz-validation-", "Get-PackSourceFingerprint", "Assert-FingerprintEqual",
            "'refresh'", "'modrinth', 'export'", "validate_packwiz_export.py",
        ):
            self.assertIn(marker, automated)
        self.assertNotIn("'--help'", automated)

    def test_export_promotion_is_directory_atomic_and_hash_verified(self) -> None:
        script = (REPO / "tools/BUILD_AND_EXPORT.ps1").read_text(encoding="utf-8")
        for marker in (
            "$distBackup", "verified-staging-inspection.json",
            "Move-Item -LiteralPath $first -Destination $dist",
            "Final dist hash differs from the verified staging build",
            "failed-promotion", "previous-dist",
        ):
            self.assertIn(marker, script)
        self.assertNotIn("'--output', $dist", script)

    def test_owner_server_smoke_is_marker_bound_and_proves_persistence(self) -> None:
        installer = (REPO / "tools/OWNER_INSTALL_SERVER.ps1").read_text(encoding="utf-8")
        smoke = (REPO / "tools/OWNER_RUN_SERVER_SMOKE.ps1").read_text(encoding="utf-8")
        for marker in ("sevtech-but-better-managed-server", "first_party_core", ".sbb-server-instance.json"):
            self.assertIn(marker, installer)
            self.assertIn(marker, smoke)
        for marker in (
            "AllowManagedInstanceMutation", "Assert-JavaMajorVersion",
            "Initializing sbb_core", "sbb stage grant settlement", "save-all flush",
            "Civilization authority=custom:sbb_core stage=prologue",
            "Civilization authority=custom:sbb_core stage=settlement",
            "Invoke-SbbServerCycle -Cycle 1", "Invoke-SbbServerCycle -Cycle 2",
            "StandardInput.Close()",
        ):
            self.assertIn(marker, smoke)

    @unittest.skipUnless(shutil.which("pwsh"), "PowerShell 7 is unavailable")
    def test_owner_server_smoke_refuses_an_arbitrary_target_before_launch(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            target = Path(temporary)
            sentinel = target / "launched.txt"
            (target / "run.bat").write_text(f"@echo launched>{sentinel}\n", encoding="utf-8")
            (target / "eula.txt").write_text("eula=true\n", encoding="utf-8")
            result = subprocess.run(
                [
                    shutil.which("pwsh") or "pwsh", "-NoLogo", "-NoProfile", "-File",
                    str(REPO / "tools/OWNER_RUN_SERVER_SMOKE.ps1"),
                    "-ServerDirectory", str(target), "-AllowManagedInstanceMutation",
                ],
                stdout=subprocess.PIPE,
                stderr=subprocess.PIPE,
                text=True,
                check=False,
                timeout=30,
            )
            self.assertNotEqual(0, result.returncode)
            self.assertFalse(sentinel.exists(), "arbitrary target run.bat was executed")

    def test_artifact_inspector_detects_pack_owned_byte_tampering(self) -> None:
        def alter_member(path: Path, member_name: str) -> None:
            replacement = path.with_suffix(path.suffix + ".replacement")
            with zipfile.ZipFile(path) as source:
                members = [(info, source.read(info.filename)) for info in source.infolist()]
            with zipfile.ZipFile(replacement, "w") as target:
                for info, data in members:
                    if info.filename == member_name:
                        data += b"\n# tampered\n"
                    target.writestr(info, data)
            replacement.replace(path)

        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            core = root / "core.jar"
            core.write_bytes(b"synthetic first-party core")
            dist = root / "dist"
            build_artifacts(REPO, core, dist)
            errors, _ = inspect_artifacts(REPO, dist)
            self.assertEqual([], errors)

            alter_member(dist / CLIENT_NAME, "overrides/config/patchouli-client.toml")
            errors, _ = inspect_artifacts(REPO, dist)
            self.assertTrue(any("client pack-owned bytes mismatch" in error for error in errors))

            build_artifacts(REPO, core, dist)
            alter_member(dist / SERVER_NAME, "config/patchouli-client.toml")
            errors, _ = inspect_artifacts(REPO, dist)
            self.assertTrue(any("server pack-owned bytes mismatch" in error for error in errors))

            build_artifacts(REPO, core, dist)
            alter_member(dist / SERVER_NAME, "OWNER_RUN_SERVER_SMOKE.ps1")
            errors, _ = inspect_artifacts(REPO, dist)
            self.assertTrue(any("server owner-tool bytes mismatch" in error for error in errors))

    def test_server_artifact_is_identical_for_lf_and_crlf_owner_tools(self) -> None:
        tool_names = (
            "OWNER_INSTALL_SERVER.ps1",
            "OWNER_RUN_SERVER_SMOKE.ps1",
            "Invoke-BoundedProcess.ps1",
        )
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            core = root / "core.jar"
            core.write_bytes(b"synthetic first-party core")
            server_bytes: list[bytes] = []
            for label, newline in (("lf", "\n"), ("crlf", "\r\n")):
                variant_repo = root / label
                shutil.copytree(REPO / "pack", variant_repo / "pack")
                variant_tools = variant_repo / "tools"
                variant_tools.mkdir(parents=True)
                for name in tool_names:
                    source = (REPO / "tools" / name).read_text(encoding="utf-8-sig")
                    normalized = source.replace("\r\n", "\n").replace("\r", "\n")
                    (variant_tools / name).write_bytes(normalized.replace("\n", newline).encode("utf-8"))
                output = root / f"dist-{label}"
                build_artifacts(variant_repo, core, output)
                errors, _ = inspect_artifacts(variant_repo, output)
                self.assertEqual([], errors, label)
                server_path = output / SERVER_NAME
                server_bytes.append(server_path.read_bytes())
                with zipfile.ZipFile(server_path) as archive:
                    for name in tool_names:
                        embedded = archive.read(name)
                        self.assertIn(b"\r\n", embedded, name)
                        self.assertNotIn(b"\n", embedded.replace(b"\r\n", b""), name)
                        self.assertNotIn(b"\r", embedded.replace(b"\r\n", b""), name)
            self.assertEqual(server_bytes[0], server_bytes[1])


if __name__ == "__main__":
    unittest.main()
