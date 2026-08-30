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

from validate_pack import expected_side, flatten_toml_scalars, validate_pack  # noqa: E402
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
        self.assertEqual(17, summary["pinned_mod_files"])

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
        self.assertFalse(config["emi"]["show_lock_icon"])
        self.assertFalse(config["emi"]["show_highlight"])
        self.assertFalse(config["emi"]["show_tooltip"])
        self.assertFalse(config["client"]["show_inventory_button"])
        self.assertEqual(150, len(flatten_toml_scalars(config)))

    def test_emi_source_fluids_are_hidden_without_gameplay_fluid_locks(self) -> None:
        hidden = json.loads(
            (
                self.pack
                / "kubejs/data/c/tags/fluid/hidden_from_recipe_viewers.json"
            ).read_text(encoding="utf-8")
        )
        self.assertEqual(
            {
                "replace": False,
                "values": ["minecraft:lava", "minecraft:milk", "minecraft:water"],
            },
            hidden,
        )
        for stage_path in (self.pack / "config/progressivestages/stages").glob("*.toml"):
            stage = stage_path.read_text(encoding="utf-8")
            self.assertNotIn("[fluids]", stage)

    def test_authored_stages_ship_in_the_native_config_loader_path(self) -> None:
        import tomllib

        stage_root = self.pack / "config/progressivestages/stages"
        stage_files = sorted(stage_root.glob("*.toml"))
        self.assertEqual(18, len(stage_files))
        self.assertFalse(
            (self.pack / "kubejs/data/sbb/progressivestages/stages").exists(),
            "datapack-only stages make ProgressiveStages generate 50 showcase defaults first",
        )
        stage_ids = set()
        for path in stage_files:
            with path.open("rb") as stream:
                stage = tomllib.load(stream)
            stage_id = stage["stage"]["id"]
            self.assertEqual(f"sbb:{path.stem}", stage_id)
            stage_ids.add(stage_id)
        self.assertEqual(18, len(stage_ids))

        index = (self.pack / "index.toml").read_text(encoding="utf-8")
        for path in stage_files:
            self.assertIn(f'file = "config/progressivestages/stages/{path.name}"', index)
        self.assertNotIn("kubejs/data/sbb/progressivestages/stages/", index)

        with (stage_root / "controlled_heat_future.toml").open("rb") as stream:
            future = tomllib.load(stream)
        self.assertIn("all:*", future["items"]["locked"])
        self.assertEqual(["mod:sbb_core"], future["unlocks"]["mods"])
        self.assertEqual(74, len(future["unlocks"]["items"]))
        for current_item in (
            "id:ftbquests:book",
            "id:minecraft:stick",
            "id:minecraft:oak_log",
            "id:minecraft:cod",
            "id:minecraft:dirt",
            "id:minecraft:clay",
            "id:minecraft:gravel",
            "id:minecraft:oak_planks",
            "id:minecraft:crafting_table",
        ):
            self.assertIn(current_item, future["unlocks"]["items"])

    def test_environment_to_packwiz_side_mapping(self) -> None:
        self.assertEqual("client", expected_side({"client": "required", "server": "unsupported"}))
        self.assertEqual("server", expected_side({"client": "unsupported", "server": "required"}))
        self.assertEqual("both", expected_side({"client": "required", "server": "required"}))

    def test_clean_instance_key_defaults_preserve_core_actions_without_conflicts(self) -> None:
        keybindings = (self.pack / "config/defaultoptions/keybindings.txt").read_text(encoding="utf-8").splitlines()
        self.assertEqual(
            [
                "key_key.jump:key.keyboard.space:",
                "key_key.ftbquests.gui.recenter:key.keyboard.unknown:",
                "key_key.ftbquests.quests:key.keyboard.right.bracket:",
                "key_key.jade.show_details:key.keyboard.keypad.3:",
                "key_key.ftbquests.gui.next_chapter:key.keyboard.unknown:",
                "key_key.ftbquests.gui.prev_chapter:key.keyboard.unknown:",
                "key_key.ftbquests.gui.search:key.keyboard.unknown:",
                "key_key.ftbquests.gui.player_prefs:key.keyboard.unknown:",
                "key_key.ftbquests.gui_editor.select_all:key.keyboard.unknown:",
                "key_key.ftbquests.gui_editor.select_none:key.keyboard.unknown:",
                "key_key.ftbquests.gui_editor.copy:key.keyboard.unknown:",
                "key_key.ftbquests.gui_editor.reload_theme:key.keyboard.unknown:",
                "key_key.ftbquests.gui_editor.reward_tables:key.keyboard.unknown:",
                "key_key.ftbquests.gui_quest_panel.edit_title:key.keyboard.unknown:",
                "key_key.ftbquests.gui_quest_panel.edit_subtitle:key.keyboard.unknown:",
                "key_key.ftbquests.gui_quest_panel.edit_desc:key.keyboard.unknown:",
                "key_key.ftbquests.gui_quest_panel.add_page_break:key.keyboard.unknown:",
                "key_key.ftbquests.gui_quest_panel.add_line:key.keyboard.unknown:",
                "key_key.ftbquests.gui_quest_panel.edit_quest_props:key.keyboard.unknown:",
            ],
            keybindings,
        )
        defaults = {
            line.split(":", 1)[0]: line.split(":")[1]
            for line in keybindings
        }
        self.assertEqual("key.keyboard.space", defaults["key_key.jump"])
        self.assertEqual("key.keyboard.right.bracket", defaults["key_key.ftbquests.quests"])
        self.assertEqual("key.keyboard.keypad.3", defaults["key_key.jade.show_details"])
        conflicting_shortcuts = {
            "key_key.ftbquests.gui.recenter",
            "key_key.ftbquests.gui.next_chapter",
            "key_key.ftbquests.gui.prev_chapter",
            "key_key.ftbquests.gui.search",
            "key_key.ftbquests.gui.player_prefs",
            "key_key.ftbquests.gui_editor.select_all",
            "key_key.ftbquests.gui_editor.select_none",
            "key_key.ftbquests.gui_editor.copy",
            "key_key.ftbquests.gui_editor.reload_theme",
            "key_key.ftbquests.gui_editor.reward_tables",
            "key_key.ftbquests.gui_quest_panel.edit_title",
            "key_key.ftbquests.gui_quest_panel.edit_subtitle",
            "key_key.ftbquests.gui_quest_panel.edit_desc",
            "key_key.ftbquests.gui_quest_panel.add_page_break",
            "key_key.ftbquests.gui_quest_panel.add_line",
            "key_key.ftbquests.gui_quest_panel.edit_quest_props",
        }
        self.assertEqual(
            {"key.keyboard.unknown"},
            {defaults[name] for name in conflicting_shortcuts},
        )
        lock = json.loads((self.pack / "runtime-mods.lock.json").read_text(encoding="utf-8"))
        mods = {mod["slug"]: mod for mod in lock["mods"]}
        self.assertEqual(["MBAkmtvl"], mods["default-options"]["dependencies"])
        self.assertEqual("client", expected_side(mods["default-options"]["pack_environment"]))
        self.assertEqual("client", expected_side(mods["balm"]["pack_environment"]))

    def test_firestarter_uses_a_valid_crafting_book_category(self) -> None:
        recipe = json.loads(
            (
                REPO
                / "core/sbb_core/src/main/resources/data/sbb_core/recipe/firestarter.json"
            ).read_text(encoding="utf-8")
        )
        self.assertEqual("minecraft:crafting_shapeless", recipe["type"])
        self.assertEqual("equipment", recipe["category"])

    def test_exact_version_client_configs_do_not_require_startup_correction(self) -> None:
        import tomllib

        progressive_stages_path = self.pack / "config/progressivestages/progressivestages.toml"
        progressive_stages_bytes = progressive_stages_path.read_bytes()
        self.assertTrue(progressive_stages_bytes.startswith(b"[general]\r\n"))
        self.assertEqual(
            progressive_stages_bytes.count(b"\n"),
            progressive_stages_bytes.count(b"\r\n"),
            "ProgressiveStages 3.0.3 rewrites this config with CRLF on Windows",
        )
        self.assertIn(
            "pack/config/progressivestages/progressivestages.toml text eol=crlf",
            (REPO / ".gitattributes").read_text(encoding="utf-8"),
        )

        patchouli_path = self.pack / "config/patchouli-client.toml"
        patchouli_source = patchouli_path.read_text(encoding="utf-8")
        with patchouli_path.open("rb") as stream:
            patchouli = tomllib.load(stream)
        self.assertEqual(
            {
                "disableAdvancementLocking": False,
                "noAdvancementBooks": [],
                "testingMode": False,
                "inventoryButtonBook": "sbb:field_journal",
                "useShiftForQuickLookup": False,
                "textOverflowMode": "RESIZE",
                "quickLookupTime": 10,
            },
            patchouli,
        )
        self.assertTrue(
            patchouli_source.startswith("#Set this to true to disable advancement locking for ALL books"),
            "Patchouli 93 rewrites non-schema comments and reports a startup correction",
        )

        butchercraft_path = self.pack / "config/butchercraft-common.toml"
        with butchercraft_path.open("rb") as stream:
            butchercraft = tomllib.load(stream)
        self.assertEqual(
            {
                "mobs": {"hoodChanceMultiplier": 0.0, "armyHoodChanceMultiplier": 0.0},
                "animals": {
                    "breeding_mulitplier": 0.1,
                    "age_multiplier": 4.0,
                    "nutrition_multiplier": 0.3,
                },
                "gear": {"armyHoodChanceMultiplier": 1000},
            },
            butchercraft,
        )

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
            "[KubeJS Server] Added 2 recipes, with 2 failed recipes in total",
            "[sbb_core/ERROR] Rejected progression manifest sbb_core:vertical_slice",
            "BOUNDARY_UNLISTED: minecraft:test_item",
            "[FTB Quests] Failed to load quest file",
            "Failed to load datapacks, cannot proceed with server load",
            "Configuration file config/example.toml is not correct. Correcting",
            "[ProgressiveStages] No stage files found, generating defaults...",
            "Exception loading blockstate definition: example:blockstates/missing.json",
            "Critical injection failure: Redirector failed injection check",
            "EMI caught an exception while baking search for ftbquests:book",
        ))
        clean_lines = "\n".join((
            "[INFO] KubeJS: Loaded 5/5 server scripts in 0.2 s",
            "Civilization authority=custom:sbb_core stage=prologue revision=0",
            "Registry classification totals: boundary-unlisted=0 outside-boundary=4 future-denied=0",
            "[KubeJS Server] Added 3 recipes, removed 397 recipes, with 0 failed recipes in total",
        ))
        with tempfile.TemporaryDirectory() as temporary:
            root = Path(temporary)
            fatal = root / "fatal.log"
            clean = root / "clean.log"
            fatal.write_text(fatal_lines + "\n", encoding="utf-8")
            clean.write_text(clean_lines + "\n", encoding="utf-8")
            findings, input_errors, _ = scan_runtime_logs([fatal])
            self.assertEqual([], input_errors)
            self.assertEqual(
                {"kubejs", "stage", "registry", "ftb_quests", "datapack", "config", "asset", "compat"},
                {item.category for item in findings},
            )
            self.assertIn("SHOWCASE_STAGE_FALLBACK", {item.code for item in findings})
            self.assertIn("KUBEJS_FAILED_RECIPE_COUNT", {item.code for item in findings})
            self.assertIn("MIXIN_APPLY_FAILURE", {item.code for item in findings})
            self.assertIn("RECIPE_VIEWER_RELOAD_FAILURE", {item.code for item in findings})
            findings, input_errors, scanned_lines = scan_runtime_logs([clean])
            self.assertEqual([], findings)
            self.assertEqual([], input_errors)
            self.assertEqual(4, scanned_lines)

    def test_runtime_log_scanner_ignores_benign_loader_and_debug_diagnostics(self) -> None:
        benign_lines = "\n".join((
            r"[29Aug2026 23:35:38.935] [main/TRACE] [net.neoforged.fml.loading.moddiscovery.locators.JarInJarDependencyLocator/]: Failed to load resource META-INF\jarjar\metadata.json from ftb-quests-neoforge-2101.1.34.jar, it does not contain dependency information.",
            r"[29Aug2026 23:35:38.935] [main/TRACE] [net.neoforged.fml.loading.moddiscovery.locators.JarInJarDependencyLocator/]: Failed to load resource META-INF\jarjar\metadata.json from lootjs-neoforge-1.21.1-3.7.0.jar, it does not contain dependency information.",
            "[29Aug2026 23:35:44.998] [modloading-worker-0/DEBUG] [net.neoforged.fml.javafmlmod.AutomaticEventSubscriber/LOADING]: Subscribing method public static void dev.latvian.mods.kubejs.client.KubeJSClientEventHandler.registerCoreShaders(net.neoforged.neoforge.client.event.RegisterShadersEvent) throws java.io.IOException to the event bus of mod kubejs",
            r"[29Aug2026 23:40:06.496] [Render thread/DEBUG] [mixin/]: Renaming synthetic method lambda$lootjs$runLootTableEventJS$1()Ljava/lang/IllegalStateException; to md21e312$lootjs$lambda$lootjs$runLootTableEventJS$1$0 in lootjs.mixins.json:ReloadableServerRegistriesMixin from mod lootjs",
        ))
        with tempfile.TemporaryDirectory() as temporary:
            clean = Path(temporary) / "debug.log"
            clean.write_text(benign_lines + "\n", encoding="utf-8")
            findings, input_errors, scanned_lines = scan_runtime_logs([clean])
            self.assertEqual([], findings)
            self.assertEqual([], input_errors)
            self.assertEqual(4, scanned_lines)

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

    def test_butchercraft_upstream_asset_gaps_have_narrow_reference_only_adapters(self) -> None:
        assets = self.pack / "kubejs/assets"
        blood_state = json.loads((assets / "butchercraft/blockstates/blood_fluid_block.json").read_text(encoding="utf-8"))
        self.assertEqual([{"apply": {"model": "sbb:block/empty_compat"}}], blood_state["multipart"])
        empty_model = json.loads((assets / "sbb/models/block/empty_compat.json").read_text(encoding="utf-8"))
        self.assertEqual("minecraft:block/water_still", empty_model["textures"]["particle"])
        self.assertNotIn("elements", empty_model)
        rabbit = json.loads((assets / "butchercraft/models/meathook/rabbit_head.json").read_text(encoding="utf-8"))
        self.assertEqual("butchercraft:meathook/brown_rabbit_head", rabbit["parent"])
        self.assertEqual("butchercraft:block/entity/rabbit", rabbit["textures"]["0"])

    def test_retained_opening_items_use_original_bundled_pixel_textures(self) -> None:
        resources = REPO / "core/sbb_core/src/main/resources/assets/sbb_core"
        expected_parents = {
            "plant_fiber": "minecraft:item/generated",
            "sharp_flake": "minecraft:item/generated",
            "hafted_knife": "minecraft:item/handheld",
            "cordage": "minecraft:item/generated",
            "unfired_vessel": "minecraft:item/generated",
            "fired_vessel": "minecraft:item/generated",
        }
        vanilla_proxy_names = ("wheat", "flint", "wooden_sword", "lead", "clay_ball", "brick")

        for item_name, expected_parent in expected_parents.items():
            with self.subTest(item=item_name):
                model = json.loads((resources / f"models/item/{item_name}.json").read_text(encoding="utf-8"))
                self.assertEqual(expected_parent, model["parent"])
                self.assertEqual(f"sbb_core:item/{item_name}", model["textures"]["layer0"])
                self.assertFalse(any(proxy in json.dumps(model) for proxy in vanilla_proxy_names))

                texture = (resources / f"textures/item/{item_name}.png").read_bytes()
                self.assertEqual(b"\x89PNG\r\n\x1a\n", texture[:8])
                self.assertEqual(
                    (16, 16),
                    (int.from_bytes(texture[16:20], "big"), int.from_bytes(texture[20:24], "big")),
                )
                self.assertEqual(6, texture[25], f"{item_name} texture must retain a real alpha channel")

    def test_protected_campfire_is_core_owned_and_survives_pack_removal(self) -> None:
        script = (self.pack / "kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
        self.assertIn("'minecraft:campfire'", script)
        self.assertNotIn("sbb_core:protected_campfire", script)
        recipe = json.loads((REPO / "core/sbb_core/src/main/resources/data/sbb_core/recipe/protected_campfire.json").read_text(encoding="utf-8"))
        ingredients = [
            ingredient["item"] if "item" in ingredient else f"#{ingredient['tag']}"
            for ingredient in recipe["ingredients"]
        ]
        self.assertEqual(2, ingredients.count("#sbb_core:fallen_branches"))
        self.assertEqual(
            {"#sbb_core:fallen_branches", "#sbb_core:plant_fibers", "sbb_core:loose_stone"},
            set(ingredients),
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
            self.assertTrue(entry["advancement"].startswith("sbb_core:stone_age/"), path.name)
            advancement = entry["advancement"].split(":", 1)[1]
            self.assertTrue((REPO / f"core/sbb_core/src/main/resources/data/sbb_core/advancement/{advancement}.json").is_file(), path.name)
        book = json.loads((self.pack / "kubejs/data/sbb/patchouli_books/field_journal/book.json").read_text(encoding="utf-8"))
        self.assertIs(book["use_resource_pack"], True)
        self.assertIs(book["dont_generate_book"], True)
        self.assertEqual("sbb_core:field_journal", book["custom_book_item"])
        self.assertIs(book["show_toasts"], False)
        self.assertNotIn("advancements_tab", book)

    def test_legacy_milestone_advancements_never_surface_a_parallel_tree(self) -> None:
        advancements = REPO / "core/sbb_core/src/main/resources/data/sbb_core/advancement"
        for path in advancements.glob("*.json"):
            advancement = json.loads(path.read_text(encoding="utf-8"))
            self.assertNotIn("display", advancement, path.name)

    def test_gradle_entry_points_are_project_local_and_gametest_is_owner_only(self) -> None:
        for name in ("RUN_AUTOMATED_TESTS.ps1", "BUILD_AND_EXPORT.ps1", "OWNER_RUN_GAMETESTS.ps1"):
            script = (REPO / "tools" / name).read_text(encoding="utf-8")
            self.assertIn("GRADLE_USER_HOME", script, name)
            self.assertIn(".gradle-user-home", script, name)
            self.assertIn("Assert-JavaMajorVersion", script, name)
        gametest = (REPO / "tools/OWNER_RUN_GAMETESTS.ps1").read_text(encoding="utf-8")
        self.assertIn("runGameTestServer", gametest)
        self.assertNotIn("'gameTestServer'", gametest)
        self.assertIn("not correct\\. Correcting", gametest)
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
