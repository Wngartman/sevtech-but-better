package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/** Pure causal contract for the bounded v0.0.4 first-hour route. */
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
        if (requirement == null) {
            return AccessDecision.deny(requested.id() + " is a legacy milestone outside the v0.0.4 first-hour route");
        }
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
        put(route, Milestone.CUTTING_EDGE, Milestone.READ_THE_LAND);
        put(route, Milestone.PRIMITIVE_KNIFE, Milestone.CUTTING_EDGE, Milestone.FALLEN_WOOD);
        put(route, Milestone.FIBERS_OF_LIFE, Milestone.PRIMITIVE_KNIFE);
        put(route, Milestone.TWIST_AND_BIND, Milestone.FIBERS_OF_LIFE);
        put(route, Milestone.FOOD_FROM_LAND, Set.of(),
                Set.of(Milestone.FOOD_FROM_WATER, Milestone.FOOD_FROM_FORAGE, Milestone.FOOD_FROM_HUNT));
        put(route, Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND, Milestone.FALLEN_WOOD,
                Milestone.TWIST_AND_BIND);
        put(route, Milestone.FIRST_COOKED_MEAL, Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND);
        put(route, Milestone.HUNGRY_NIGHT, Milestone.FIRST_COOKED_MEAL);
        put(route, Milestone.HATCHET, Milestone.HUNGRY_NIGHT, Milestone.CUTTING_EDGE,
                Milestone.TWIST_AND_BIND, Milestone.FALLEN_WOOD);
        put(route, Milestone.FIRST_TREE, Milestone.HATCHET);
        return Map.copyOf(route);
    }

    private static Map<Milestone, Requirement> completionRequirements() {
        EnumMap<Milestone, Requirement> requirements = new EnumMap<>(Milestone.class);
        requirements.putAll(requiredRoute());
        // These are alternative physical proofs. Each route starts only after the canonical knife,
        // then converges on FOOD_FROM_LAND without requiring all three routes.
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
