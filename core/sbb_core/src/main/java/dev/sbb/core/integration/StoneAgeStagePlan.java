package dev.sbb.core.integration;

import dev.sbb.core.state.Milestone;

import java.util.List;
import java.util.Optional;

/**
 * Ordered, one-way mapping from persisted physical milestones to access tokens.
 *
 * <p>The order is significant: reconciliation grants prerequisites before dependents. Quest
 * completion is deliberately absent from this contract and can never create access.</p>
 */
public final class StoneAgeStagePlan {
    public record Entry(Milestone milestone, String stageId) {}

    private static final List<Entry> ENTRIES = List.of(
            new Entry(Milestone.AWAKENED, "sbb:awakened"),
            new Entry(Milestone.READ_THE_LAND, "sbb:stone_knowledge"),
            new Entry(Milestone.FIBERS_OF_LIFE, "sbb:fiber_knowledge"),
            new Entry(Milestone.CUTTING_EDGE, "sbb:edge_knowledge"),
            new Entry(Milestone.PRIMITIVE_KNIFE, "sbb:knife_knowledge"),
            new Entry(Milestone.FOOD_FROM_LAND, "sbb:food_knowledge"),
            new Entry(Milestone.FIRE_BY_DESIGN, "sbb:hearth_knowledge"),
            new Entry(Milestone.HUNGRY_NIGHT, "sbb:night_knowledge"),
            new Entry(Milestone.FIRST_TREE, "sbb:woodcraft_knowledge"),
            new Entry(Milestone.WOOD_PRODUCTS, "sbb:stone_tool_knowledge"),
            new Entry(Milestone.GRIND_AND_CRUSH, "sbb:clay_knowledge"),
            new Entry(Milestone.PIT_KILN_BUILT, "sbb:pottery_knowledge"),
            new Entry(Milestone.SUSTAINABLE_FOOD, "sbb:settlement_knowledge"),
            new Entry(Milestone.CHARCOAL_PIT_BUILT, "sbb:charcoal_knowledge"),
            new Entry(Milestone.HIGH_HEAT_KILN, "sbb:prospecting_knowledge"),
            new Entry(Milestone.PREPARED_COPPER, "sbb:copperwork_knowledge"),
            new Entry(Milestone.COPPER_DAWN, "sbb:age_1_dawn")
    );

    private StoneAgeStagePlan() {}

    public static List<Entry> entries() {
        return ENTRIES;
    }

    public static Optional<String> stageFor(Milestone milestone) {
        return ENTRIES.stream().filter(entry -> entry.milestone() == milestone)
                .map(Entry::stageId).findFirst();
    }
}
