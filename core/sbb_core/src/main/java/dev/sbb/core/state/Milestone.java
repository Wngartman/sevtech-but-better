package dev.sbb.core.state;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum Milestone {
    AWAKENED("awakened"),
    READ_THE_LAND("read_the_land"),
    FALLEN_WOOD("fallen_wood"),
    FIBERS_OF_LIFE("fibers_of_life"),
    CUTTING_EDGE("cutting_edge"),
    TWIST_AND_BIND("twist_and_bind"),
    PRIMITIVE_KNIFE("primitive_knife"),
    FOOD_FROM_FORAGE("food_from_forage"),
    FOOD_FROM_HUNT("food_from_hunt"),
    FOOD_FROM_WATER("food_from_water"),
    FOOD_FROM_LAND("food_from_land"),
    FIRE_BY_DESIGN("fire_by_design"),
    FIRST_COOKED_MEAL("first_cooked_meal"),
    HUNGRY_NIGHT("hungry_night"),
    BEDROLL("bedroll"),
    HATCHET("hatchet"),
    FIRST_TREE("first_tree"),
    WORKING_STUMP("working_stump"),
    WOOD_PRODUCTS("wood_products"),
    WOVEN_STORAGE("woven_storage"),
    HEARTH_UNDER_COVER("hearth_under_cover"),
    STONE_TOOLS("stone_tools"),
    GRIND_AND_CRUSH("grind_and_crush"),
    CLAY_AT_WATERLINE("clay_at_waterline"),
    UNFIRED_VESSEL("unfired_vessel"),
    PIT_KILN_BUILT("pit_kiln_built"),
    VILLAGE_CONTACT("village_contact"),
    PIT_KILN("pit_kiln"),
    BATCH_COOKING("batch_cooking"),
    PRESERVATION("preservation"),
    SUSTAINABLE_FOOD("sustainable_food"),
    CHARCOAL_PIT_BUILT("charcoal_pit_built"),
    CHARCOAL("charcoal"),
    HIGH_HEAT_KILN("high_heat_kiln"),
    PROSPECTING("prospecting"),
    PREPARED_COPPER("prepared_copper"),
    CRUCIBLE_AND_MOLD("crucible_and_mold"),
    PROPER_BED("proper_bed"),
    RUIN_DISCOVERY("ruin_discovery"),
    COPPER_PROOF("copper_proof"),
    COPPER_DAWN("copper_dawn"),

    FORAGERS_EYE("foragers_eye"),
    KNAPPING_RHYTHM("knapping_rhythm"),
    STONE_LORE("stone_lore"),
    FIREKEEPER("firekeeper"),
    TRAP_TENDER("trap_tender"),
    CLEAN_CUTS("clean_cuts"),
    LONG_DARK("long_dark"),
    TOOLMAKER("toolmaker"),
    NO_WASTED_TIMBER("no_wasted_timber"),
    SHELTER_BUILDER("shelter_builder"),
    KILN_SENSE("kiln_sense"),
    HIDEWORKER("hideworker"),
    HEARTH_COOK("hearth_cook"),
    SAFE_STORES("safe_stores"),
    VILLAGE_GUEST("village_guest"),
    VILLAGE_CRIME("village_crime"),
    VILLAGE_RESTITUTION("village_restitution"),
    PROSPECTORS_EYE("prospectors_eye"),
    NO_ORE_WASTED("no_ore_wasted"),
    FULL_CYCLE_POTTER("full_cycle_potter");

    private final String id;

    Milestone(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<Milestone> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String normalized = value.toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(milestone -> milestone.id.equals(normalized)).findFirst();
    }
}
