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
import java.util.Set;
import java.util.zip.GZIPInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResourceContractTest {
    private static final Set<String> ADVANCEMENTS = Set.of(
            "read_the_land", "cutting_edge", "food_from_water", "first_cooked_meal", "hungry_night",
            "place_to_return", "stranger_at_gate", "fire_in_earth", "charcoal", "home_not_hole",
            "echoes_beneath_soil", "copper_proof"
    );

    @Test
    void protectedCampfireRequiresTinderFuelAndStone() {
        JsonObject recipe = json("data/sbb_core/recipe/protected_campfire.json");
        Set<String> ingredients = recipe.getAsJsonArray("ingredients").asList().stream()
                .map(element -> element.getAsJsonObject().get("item").getAsString())
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(Set.of("minecraft:stick", "sbb_core:wood_billet", "sbb_core:plant_fiber", "sbb_core:loose_stone"), ingredients);
        assertEquals("minecraft:campfire", recipe.getAsJsonObject("result").get("id").getAsString());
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
