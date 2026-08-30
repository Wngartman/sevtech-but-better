package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/** Pure causal contract for the 36-node required Stone Age route. */
public final class MilestoneDependencyPolicy {
    public record Requirement(Set<Milestone> all, Set<Milestone> any) {
        public Requirement {
            all = Set.copyOf(all);
            any = Set.copyOf(any);
        }
    }

    private static final Map<Milestone, Requirement> COMPLETION_REQUIREMENTS = completionRequirements();

    private MilestoneDependencyPolicy() {}

    public static AccessDecision canComplete(Milestone requested, Set<Milestone> completed) {
        Requirement requirement = COMPLETION_REQUIREMENTS.get(requested);
        if (requirement == null) return AccessDecision.allow();
        if (!completed.containsAll(requirement.all())) {
            EnumSet<Milestone> missing = EnumSet.copyOf(requirement.all());
            missing.removeAll(completed);
            return AccessDecision.deny(requested.id() + " requires "
                    + missing.stream().map(Milestone::id).sorted().toList());
        }
        if (!requirement.any().isEmpty() && requirement.any().stream().noneMatch(completed::contains)) {
            return AccessDecision.deny(requested.id() + " requires one of "
                    + requirement.any().stream().map(Milestone::id).sorted().toList());
        }
        return AccessDecision.allow();
    }

    public static Map<Milestone, Requirement> requiredRoute() {
        EnumMap<Milestone, Requirement> route = new EnumMap<>(Milestone.class);
        put(route, Milestone.AWAKENED);
        put(route, Milestone.READ_THE_LAND, Milestone.AWAKENED);
        put(route, Milestone.FALLEN_WOOD, Milestone.AWAKENED);
        put(route, Milestone.FIBERS_OF_LIFE, Milestone.AWAKENED);
        put(route, Milestone.CUTTING_EDGE, Milestone.READ_THE_LAND);
        put(route, Milestone.TWIST_AND_BIND, Milestone.FIBERS_OF_LIFE);
        put(route, Milestone.PRIMITIVE_KNIFE, Milestone.CUTTING_EDGE, Milestone.TWIST_AND_BIND, Milestone.FALLEN_WOOD);
        put(route, Milestone.FOOD_FROM_LAND, Set.of(),
                Set.of(Milestone.FOOD_FROM_WATER, Milestone.FOOD_FROM_FORAGE, Milestone.FOOD_FROM_HUNT));
        put(route, Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND, Milestone.FALLEN_WOOD);
        put(route, Milestone.FIRST_COOKED_MEAL, Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND);
        put(route, Milestone.HUNGRY_NIGHT, Milestone.FIRST_COOKED_MEAL);
        put(route, Milestone.BEDROLL, Milestone.HUNGRY_NIGHT, Milestone.TWIST_AND_BIND);
        put(route, Milestone.HATCHET, Milestone.CUTTING_EDGE, Milestone.TWIST_AND_BIND, Milestone.FALLEN_WOOD);
        put(route, Milestone.FIRST_TREE, Milestone.HATCHET);
        put(route, Milestone.WORKING_STUMP, Milestone.FIRST_TREE);
        put(route, Milestone.WOOD_PRODUCTS, Milestone.WORKING_STUMP);
        put(route, Milestone.WOVEN_STORAGE, Milestone.WOOD_PRODUCTS, Milestone.TWIST_AND_BIND);
        put(route, Milestone.HEARTH_UNDER_COVER, Milestone.FIRE_BY_DESIGN, Milestone.WOOD_PRODUCTS);
        put(route, Milestone.STONE_TOOLS, Milestone.WORKING_STUMP, Milestone.CUTTING_EDGE);
        put(route, Milestone.GRIND_AND_CRUSH, Milestone.STONE_TOOLS);
        put(route, Milestone.CLAY_AT_WATERLINE, Milestone.HEARTH_UNDER_COVER, Milestone.GRIND_AND_CRUSH);
        put(route, Milestone.UNFIRED_VESSEL, Milestone.CLAY_AT_WATERLINE);
        put(route, Milestone.PIT_KILN_BUILT, Milestone.UNFIRED_VESSEL, Milestone.FIRE_BY_DESIGN);
        put(route, Milestone.PIT_KILN, Milestone.PIT_KILN_BUILT);
        put(route, Milestone.BATCH_COOKING, Milestone.PIT_KILN, Milestone.FIRST_COOKED_MEAL);
        put(route, Milestone.PRESERVATION, Milestone.BATCH_COOKING, Milestone.PRIMITIVE_KNIFE);
        put(route, Milestone.SUSTAINABLE_FOOD, Milestone.PRESERVATION);
        put(route, Milestone.PROPER_BED, Milestone.SUSTAINABLE_FOOD, Milestone.PIT_KILN, Milestone.HEARTH_UNDER_COVER);
        put(route, Milestone.CHARCOAL_PIT_BUILT, Milestone.PIT_KILN, Milestone.WOOD_PRODUCTS);
        put(route, Milestone.CHARCOAL, Milestone.CHARCOAL_PIT_BUILT);
        put(route, Milestone.HIGH_HEAT_KILN, Milestone.CHARCOAL, Milestone.PIT_KILN, Milestone.STONE_TOOLS);
        put(route, Milestone.PROSPECTING, Milestone.HIGH_HEAT_KILN, Milestone.GRIND_AND_CRUSH);
        put(route, Milestone.PREPARED_COPPER, Milestone.PROSPECTING, Milestone.GRIND_AND_CRUSH);
        put(route, Milestone.CRUCIBLE_AND_MOLD, Milestone.PREPARED_COPPER, Milestone.PIT_KILN);
        put(route, Milestone.COPPER_PROOF, Milestone.HIGH_HEAT_KILN, Milestone.CRUCIBLE_AND_MOLD, Milestone.CHARCOAL);
        put(route, Milestone.COPPER_DAWN, Milestone.COPPER_PROOF, Milestone.PROPER_BED);
        return Map.copyOf(route);
    }

    private static Map<Milestone, Requirement> completionRequirements() {
        EnumMap<Milestone, Requirement> requirements = new EnumMap<>(Milestone.class);
        requirements.putAll(requiredRoute());
        // These three route proofs remain optional alternatives in the quest graph, but each one
        // still happens after the authored hafted knife. This prevents pickup/use events from
        // satisfying Food from the Land before the physical food branch is actually available.
        put(requirements, Milestone.FOOD_FROM_WATER, Milestone.PRIMITIVE_KNIFE);
        put(requirements, Milestone.FOOD_FROM_FORAGE, Milestone.PRIMITIVE_KNIFE);
        put(requirements, Milestone.FOOD_FROM_HUNT, Milestone.PRIMITIVE_KNIFE);
        return Map.copyOf(requirements);
    }

    private static void put(Map<Milestone, Requirement> route, Milestone milestone, Milestone... all) {
        EnumSet<Milestone> required = EnumSet.noneOf(Milestone.class);
        Collections.addAll(required, all);
        put(route, milestone, required, Set.of());
    }

    private static void put(Map<Milestone, Requirement> route, Milestone milestone,
                            Set<Milestone> all, Set<Milestone> any) {
        route.put(milestone, new Requirement(all, any));
    }
}
