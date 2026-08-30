package dev.sbb.core.resources;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceContractTest {
    private static final List<String> GROUND_RESOURCES = List.of(
            "loose_stone", "loose_flint", "fallen_branch", "fiber_tuft", "clay_lump");
    private static final Set<String> ADVANCEMENTS = Set.of(
            "read_the_land", "cutting_edge", "food_from_water", "first_cooked_meal", "hungry_night",
            "place_to_return", "stranger_at_gate", "fire_in_earth", "charcoal", "home_not_hole",
            "echoes_beneath_soil", "copper_proof", "hatchet", "first_tree", "working_stump", "wood_products"
    );

    @Test
    void protectedCampfireRequiresTinderFuelAndStone() {
        JsonObject recipe = json("data/sbb_core/recipe/protected_campfire.json");
        List<String> ingredients = recipe.getAsJsonArray("ingredients").asList().stream()
                .map(ResourceContractTest::ingredientSelector)
                .toList();
        assertEquals(2, ingredients.stream().filter("#sbb_core:fallen_branches"::equals).count());
        assertEquals(Set.of("#sbb_core:fallen_branches", "#sbb_core:plant_fibers", "sbb_core:loose_stone"),
                Set.copyOf(ingredients));
        assertEquals("minecraft:campfire", recipe.getAsJsonObject("result").get("id").getAsString());

        List<String> firestarter = json("data/sbb_core/recipe/firestarter.json")
                .getAsJsonArray("ingredients").asList().stream()
                .map(ResourceContractTest::ingredientSelector)
                .toList();
        assertEquals(2, firestarter.stream().filter("#sbb_core:fallen_branches"::equals).count());
        assertEquals(Set.of("#sbb_core:fallen_branches", "sbb_core:cordage"), Set.copyOf(firestarter));
        assertTrue(firestarter.stream().noneMatch(selector -> selector.equals("sbb_core:firewood")
                        || selector.equals("sbb_core:wood_billet")),
                "the pre-night ignition route cannot depend on post-felling wood products");
    }

    @Test
    void openingRecipesShareCanonicalBranchAndFiberTags() {
        JsonObject branches = json("data/sbb_core/tags/item/fallen_branches.json");
        assertEquals(Set.of("minecraft:stick"), stringValues(branches),
                "only the legitimate vanilla stick is admitted; generic rods would broaden the opening gate");
        JsonObject fibers = json("data/sbb_core/tags/item/plant_fibers.json");
        assertEquals(Set.of("sbb_core:plant_fiber"), stringValues(fibers));

        for (String recipeId : List.of("hafted_knife", "primitive_axe", "firestarter", "fish_trap",
                "protected_campfire")) {
            assertTrue(recipeSelectors(recipeId).contains("#sbb_core:fallen_branches"), recipeId);
        }
        for (String recipeId : List.of("cordage", "bedroll", "protected_campfire")) {
            assertTrue(recipeSelectors(recipeId).contains("#sbb_core:plant_fibers"), recipeId);
        }
    }

    @Test
    void jungleAndVegetationHaveOpeningResourceRoutes() {
        assertTrue(stringValues(json("data/sbb_core/tags/worldgen/biome/fallen_branches.json"))
                .contains("#minecraft:is_jungle"));
        assertTrue(stringValues(json("data/sbb_core/tags/worldgen/biome/fiber_tufts.json"))
                .contains("#minecraft:is_overworld"));
        Set<String> plants = stringValues(json("data/sbb_core/tags/block/fiber_plants.json"));
        assertTrue(plants.containsAll(Set.of("minecraft:short_grass", "minecraft:fern", "minecraft:vine",
                "minecraft:sugar_cane", "minecraft:seagrass", "minecraft:dead_bush")));
    }

    @Test
    void vanillaCampfireFishCannotBypassAuthoredMealOutputs() {
        for (String id : List.of("campfire", "cooked_cod_from_campfire_cooking", "cooked_salmon_from_campfire_cooking")) {
            assertFalseCondition(json("data/minecraft/recipe/" + id + ".json"));
        }
        assertEquals("sbb_core:cooked_meat", json("data/sbb_core/recipe/cooked_meat_from_campfire.json")
                .getAsJsonObject("result").get("id").getAsString());
        assertEquals("sbb_core:prepared_fish", json("data/sbb_core/recipe/prepared_fish_from_campfire.json")
                .getAsJsonObject("result").get("id").getAsString());
    }

    @Test
    void criticalVanillaRecipesAreFailClosed() {
        for (String id : List.of("crafting_table", "oak_planks", "wooden_pickaxe", "stone_axe", "furnace",
                "smoker", "blast_furnace", "shield", "bucket", "iron_block", "iron_nugget",
                "iron_ingot_from_smelting_raw_iron", "iron_ingot_from_blasting_raw_iron")) {
            assertFalseCondition(json("data/minecraft/recipe/" + id + ".json"));
        }
        assertTrue(json("data/sbb_core/loot_table/blocks/processing_stump.json")
                .getAsJsonArray("pools").isEmpty(), "breaking a stump must not bypass the three deliberate cuts");
    }

    @Test
    void admittedLogExtensionIncludesTheCanonicalMinecraftTag() {
        JsonObject tag = json("data/sbb_core/tags/block/admitted_logs.json");
        assertTrue(tag.getAsJsonArray("values").asList().stream()
                .anyMatch(value -> "#minecraft:logs".equals(value.getAsString())));
        assertTrue(tag.getAsJsonArray("values").asList().stream()
                .anyMatch(value -> "sbb_core:felling_log".equals(value.getAsString())));
        assertTrue(json("data/sbb_core/tags/block/admitted_canopies.json").getAsJsonArray("values").asList().stream()
                .anyMatch(value -> "#minecraft:leaves".equals(value.getAsString())));
    }

    @Test
    void shapingAndWoodProcessesHaveVisibleRecoverableWorldContracts() {
        JsonObject knapping = json("assets/sbb_core/blockstates/knapping_surface.json").getAsJsonObject("variants");
        assertEquals(Set.of("strikes=0", "strikes=1", "strikes=2"), knapping.keySet());
        assertEquals("sbb_core:loose_flint", json("data/sbb_core/loot_table/blocks/knapping_surface.json")
                .getAsJsonArray("pools").get(0).getAsJsonObject().getAsJsonArray("entries")
                .get(0).getAsJsonObject().get("name").getAsString());
        assertEquals(Set.of("stage=0", "stage=1", "stage=2", "stage=3"),
                json("assets/sbb_core/blockstates/felling_log.json").getAsJsonObject("variants").keySet());
        assertTrue(json("data/sbb_core/loot_table/blocks/felling_log.json").getAsJsonArray("pools").isEmpty(),
                "notched-log recovery is dynamic and must not duplicate via static loot");
        assertEquals(Set.of("cuts=0", "cuts=1", "cuts=2"),
                json("assets/sbb_core/blockstates/processing_stump.json").getAsJsonObject("variants").keySet());
        for (String model : List.of("knapping_surface_0", "knapping_surface_1", "knapping_surface_2",
                "felling_log_0", "felling_log_1", "felling_log_2", "felling_log_3",
                "processing_stump_0", "processing_stump_1", "processing_stump_2")) {
            assertNotNull(json("assets/sbb_core/models/block/" + model + ".json"), model);
        }
        assertNotNull(json("assets/sbb_core/models/item/firewood.json"));
        assertTrue(json("assets/sbb_core/lang/en_us.json").has("item.sbb_core.firewood"));
        assertNull(ResourceContractTest.class.getClassLoader().getResourceAsStream("data/sbb_core/recipe/sharp_flake.json"),
                "a recipe-grid sharp flake would bypass the world workpiece");
    }

    @Test
    void earlySurvivalOutputsAreVisibleAndFirestarterIsAuthored() {
        JsonObject language = json("assets/sbb_core/lang/en_us.json");
        assertTrue(language.get("message.sbb_core.quest_book.delivered").getAsString().contains("Emergency Items"),
                "the first-join message must name the configured command-free quest-book recovery route");
        for (String id : List.of("firestarter", "prepared_roots", "dried_meat", "treated_hide")) {
            assertNotNull(json("assets/sbb_core/models/item/" + id + ".json"), id);
            assertTrue(language.has("item.sbb_core." + id), id);
        }
        JsonObject recipe = json("data/sbb_core/recipe/firestarter.json");
        List<String> ingredients = recipe.getAsJsonArray("ingredients").asList().stream()
                .map(ResourceContractTest::ingredientSelector)
                .toList();
        assertEquals(2, ingredients.stream().filter("#sbb_core:fallen_branches"::equals).count());
        assertEquals(Set.of("#sbb_core:fallen_branches", "sbb_core:cordage"), Set.copyOf(ingredients));
        assertEquals("sbb_core:firestarter", recipe.getAsJsonObject("result").get("id").getAsString());
        assertNull(ResourceContractTest.class.getClassLoader().getResourceAsStream("data/sbb_core/recipe/dried_meat.json"),
                "dried meat must be physical fired-vessel preservation, not a free grid recipe");
        assertNull(ResourceContractTest.class.getClassLoader().getResourceAsStream("data/sbb_core/recipe/treated_hide.json"),
                "finished hide belongs to the admitted tanning route, not a core shortcut recipe");
        JsonObject fiberTuft = json("data/sbb_core/loot_table/blocks/fiber_tuft.json");
        Set<String> tuftDrops = fiberTuft.getAsJsonArray("pools").asList().stream()
                .flatMap(pool -> pool.getAsJsonObject().getAsJsonArray("entries").asList().stream())
                .map(entry -> entry.getAsJsonObject().get("name").getAsString())
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(Set.of("sbb_core:plant_fiber", "sbb_core:wild_roots"), tuftDrops,
                "the visible spawn-safe tuft must provide both fiber and the finite forage input");
        assertEquals(2, fiberTuft.getAsJsonArray("pools").size(),
                "fiber and roots must use independent guaranteed rolls rather than compete in one pool");
    }

    @Test
    void everyGroundResourceHasVisiblePickupAndWorldgenContracts() {
        JsonObject language = json("assets/sbb_core/lang/en_us.json");
        for (String id : GROUND_RESOURCES) {
            JsonObject variants = json("assets/sbb_core/blockstates/" + id + ".json").getAsJsonObject("variants");
            assertEquals(Set.of("facing=north", "facing=east", "facing=south", "facing=west"),
                    variants.keySet(), id + " persistent presentation state");
            assertTrue(!variants.getAsJsonObject("facing=north").has("y"), id + " north model");
            assertEquals(90, variants.getAsJsonObject("facing=east").get("y").getAsInt(), id + " east model");
            assertEquals(180, variants.getAsJsonObject("facing=south").get("y").getAsInt(), id + " south model");
            assertEquals(270, variants.getAsJsonObject("facing=west").get("y").getAsInt(), id + " west model");
            assertTrue(json("assets/sbb_core/models/block/" + id + ".json")
                    .getAsJsonArray("elements").size() > 0, id);
            assertTrue(json("data/sbb_core/loot_table/blocks/" + id + ".json")
                    .getAsJsonArray("pools").size() > 0, id);
            JsonObject provider = json("data/sbb_core/worldgen/configured_feature/" + id + ".json")
                    .getAsJsonObject("config").getAsJsonObject("to_place");
            assertEquals("minecraft:weighted_state_provider", provider.get("type").getAsString(), id);
            JsonArray states = provider.getAsJsonArray("entries");
            assertEquals(4, states.size(), id + " worldgen orientation count");
            Set<String> configuredStates = states.asList().stream()
                    .map(entry -> entry.getAsJsonObject().getAsJsonObject("data").get("Name").getAsString())
                    .collect(java.util.stream.Collectors.toSet());
            assertEquals(Set.of("sbb_core:" + id), configuredStates, id);
            assertEquals(Set.of("north", "east", "south", "west"), states.asList().stream()
                    .map(entry -> entry.getAsJsonObject().getAsJsonObject("data")
                            .getAsJsonObject("Properties").get("facing").getAsString())
                    .collect(java.util.stream.Collectors.toSet()), id + " worldgen orientations");
            for (var entry : states) {
                assertEquals(1, entry.getAsJsonObject().get("weight").getAsInt(), id + " orientation weight");
            }
            JsonObject placed = json("data/sbb_core/worldgen/placed_feature/" + id + ".json");
            assertEquals("sbb_core:" + id, placed.get("feature").getAsString(), id);
            Set<String> placementTypes = placed.getAsJsonArray("placement").asList().stream()
                    .map(value -> value.getAsJsonObject().get("type").getAsString())
                    .collect(java.util.stream.Collectors.toSet());
            assertTrue(placementTypes.containsAll(Set.of("minecraft:heightmap",
                    "minecraft:block_predicate_filter", "minecraft:biome")), id);
            JsonObject modifier = json("data/sbb_core/neoforge/biome_modifier/" + id + ".json");
            assertEquals("neoforge:add_features", modifier.get("type").getAsString(), id);
            assertEquals("sbb_core:" + id, modifier.get("features").getAsString(), id);
            assertEquals("vegetal_decoration", modifier.get("step").getAsString(), id);
            assertTrue(language.has("block.sbb_core." + id), id);
        }
    }

    @Test
    void groundPickupItemsUseValidBoundedThreeDimensionalModels() {
        JsonObject pebbleItem = json("assets/sbb_core/models/item/loose_stone.json");
        assertEquals("sbb_core:block/loose_stone", pebbleItem.get("parent").getAsString(),
                "the dropped loose stone must use its low world geometry, not an upright generated card");
        JsonObject pebbleBlock = json("assets/sbb_core/models/block/loose_stone.json");
        assertEquals("minecraft:block/block", pebbleBlock.get("parent").getAsString());
        assertTrue(pebbleBlock.getAsJsonArray("elements").asList().stream()
                        .allMatch(element -> element.getAsJsonObject().getAsJsonArray("to").get(1).getAsDouble() <= 3.0D),
                "loose-stone item geometry must remain a low pebble cluster");

        JsonObject branch = json("assets/sbb_core/models/block/fallen_branch.json");
        JsonObject branchElement = branch.getAsJsonArray("elements").get(0).getAsJsonObject();
        assertNull(branchElement.get("rotation"),
                "branch orientation belongs to persistent block state, not an untracked element rotation");
        assertEquals(List.of(1, 0, 7), branchElement.getAsJsonArray("from").asList().stream()
                .map(value -> value.getAsInt()).toList());
        assertEquals(List.of(15, 2, 9), branchElement.getAsJsonArray("to").asList().stream()
                .map(value -> value.getAsInt()).toList());

        JsonObject bedroll = json("assets/sbb_core/models/item/bedroll.json");
        assertEquals("minecraft:block/block", bedroll.get("parent").getAsString());
        assertEquals(3, bedroll.getAsJsonArray("elements").size(),
                "bedroll must have a visible rolled form and two straps");
        assertEquals("minecraft:block/white_wool", bedroll.getAsJsonObject("textures").get("roll").getAsString());
        assertEquals("minecraft:block/brown_wool", bedroll.getAsJsonObject("textures").get("strap").getAsString());
        assertTrue(bedroll.toString().indexOf("minecraft:item/white_bed") < 0,
                "white_bed is a model/special renderer, not a valid layer texture for this custom item");
    }

    @Test
    void everyPublicAdvancementUsesTheCanonicalMilestoneTrigger() {
        for (String id : ADVANCEMENTS) {
            JsonObject root = json("data/sbb_core/advancement/" + id + ".json");
            assertEquals("sbb_core:milestone", root.getAsJsonObject("criteria").getAsJsonObject("earned")
                    .get("trigger").getAsString(), id);
        }
    }

    @Test
    void sealedHearthSiteIsSparsePersistentAndNonLooting() {
        JsonObject configured = json("data/sbb_core/worldgen/configured_feature/sealed_hearth_marker.json");
        assertEquals("minecraft:block_pile", configured.get("type").getAsString());
        assertEquals("sbb_core:sealed_hearth_marker", configured.getAsJsonObject("config")
                .getAsJsonObject("state_provider").getAsJsonObject("state").get("Name").getAsString());
        JsonObject placed = json("data/sbb_core/worldgen/placed_feature/sealed_hearth_marker.json");
        JsonObject rarity = placed.getAsJsonArray("placement").asList().stream()
                .map(value -> value.getAsJsonObject())
                .filter(value -> "minecraft:rarity_filter".equals(value.get("type").getAsString()))
                .findFirst().orElseThrow();
        assertEquals(192, rarity.get("chance").getAsInt());
        assertTrue(json("data/sbb_core/loot_table/blocks/sealed_hearth_marker.json")
                .getAsJsonArray("pools").isEmpty(), "the shared story marker must not be consumable loot");
    }

    @Test
    void gameTestTemplateIsGeneratedAsCompressedNbt() throws Exception {
        try (InputStream raw = resource("data/sbb_core/structure/empty.nbt");
             DataInputStream nbt = new DataInputStream(new GZIPInputStream(raw))) {
            assertEquals(10, nbt.readUnsignedByte());
            assertEquals("", nbt.readUTF());
            assertNamedTag(nbt, 3, "DataVersion");
            assertEquals(3955, nbt.readInt());
            assertNamedTag(nbt, 9, "size");
            assertEquals(3, nbt.readUnsignedByte());
            assertEquals(3, nbt.readInt());
            assertEquals(3, nbt.readInt());
            assertEquals(3, nbt.readInt());
            assertEquals(3, nbt.readInt());
            assertNamedTag(nbt, 9, "palette");
            assertEquals(10, nbt.readUnsignedByte());
            assertEquals(1, nbt.readInt());
            assertNamedTag(nbt, 8, "Name");
            assertEquals("minecraft:stone", nbt.readUTF());
            assertEquals(0, nbt.readUnsignedByte());
            assertNamedTag(nbt, 9, "blocks");
            assertEquals(10, nbt.readUnsignedByte());
            assertEquals(9, nbt.readInt(), "template needs a real floor so structure placement is non-empty");
            for (int block = 0; block < 9; block++) {
                assertNamedTag(nbt, 9, "pos");
                assertEquals(3, nbt.readUnsignedByte());
                assertEquals(3, nbt.readInt());
                nbt.readInt();
                assertEquals(0, nbt.readInt());
                nbt.readInt();
                assertNamedTag(nbt, 3, "state");
                assertEquals(0, nbt.readInt());
                assertEquals(0, nbt.readUnsignedByte());
            }
            assertNamedTag(nbt, 9, "entities");
            assertEquals(10, nbt.readUnsignedByte());
            assertEquals(0, nbt.readInt());
            assertEquals(0, nbt.readUnsignedByte());
        }
    }

    @Test
    void disconnectCompatibilityMixinOnlyTargetsTheProgressiveStagesCacheClear() {
        JsonObject mixins = json("sbb_core.mixins.json");
        assertTrue(mixins.get("required").getAsBoolean());
        assertEquals("dev.sbb.core.mixin", mixins.get("package").getAsString());
        assertEquals(
                List.of("ProgressiveStagesClientLockCacheMixin"),
                mixins.getAsJsonArray("client").asList().stream()
                        .map(value -> value.getAsString())
                        .toList()
        );
        assertEquals(1, mixins.getAsJsonObject("injectors").get("defaultRequire").getAsInt());
    }

    private static void assertNamedTag(DataInputStream nbt, int expectedType, String expectedName) throws java.io.IOException {
        assertEquals(expectedType, nbt.readUnsignedByte());
        assertEquals(expectedName, nbt.readUTF());
    }

    private static void assertFalseCondition(JsonObject root) {
        JsonArray conditions = root.getAsJsonArray("neoforge:conditions");
        assertNotNull(conditions);
        assertTrue(conditions.asList().stream().anyMatch(element -> "neoforge:false".equals(
                element.getAsJsonObject().get("type").getAsString())));
    }

    private static Set<String> recipeSelectors(String id) {
        JsonObject recipe = json("data/sbb_core/recipe/" + id + ".json");
        java.util.stream.Stream<com.google.gson.JsonElement> ingredients;
        if (recipe.has("ingredients")) {
            ingredients = recipe.getAsJsonArray("ingredients").asList().stream();
        } else {
            ingredients = recipe.getAsJsonObject("key").entrySet().stream().map(Map.Entry::getValue);
        }
        return ingredients.map(ResourceContractTest::ingredientSelector)
                .collect(java.util.stream.Collectors.toSet());
    }

    private static String ingredientSelector(com.google.gson.JsonElement element) {
        JsonObject ingredient = element.getAsJsonObject();
        return ingredient.has("item") ? ingredient.get("item").getAsString()
                : "#" + ingredient.get("tag").getAsString();
    }

    private static Set<String> stringValues(JsonObject tag) {
        return tag.getAsJsonArray("values").asList().stream()
                .map(value -> value.getAsString())
                .collect(java.util.stream.Collectors.toSet());
    }

    private static JsonObject json(String path) {
        try (InputStreamReader reader = new InputStreamReader(resource(path), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        } catch (java.io.IOException exception) {
            throw new AssertionError("Could not read " + path, exception);
        }
    }

    private static InputStream resource(String path) {
        InputStream stream = ResourceContractTest.class.getClassLoader().getResourceAsStream(path);
        assertNotNull(stream, "Missing packaged resource " + path);
        return stream;
    }
}
