package dev.sbb.core.state;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum Milestone {
    READ_THE_LAND("read_the_land"),
    CUTTING_EDGE("cutting_edge"),
    FOOD_FROM_WATER("food_from_water"),
    FIRST_COOKED_MEAL("first_cooked_meal"),
    HUNGRY_NIGHT("hungry_night"),
    BEDROLL("bedroll"),
    VILLAGE_CONTACT("village_contact"),
    PIT_KILN("pit_kiln"),
    CHARCOAL("charcoal"),
    PROPER_BED("proper_bed"),
    RUIN_DISCOVERY("ruin_discovery"),
    COPPER_PROOF("copper_proof");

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
