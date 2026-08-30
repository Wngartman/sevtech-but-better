package dev.sbb.core.compat;

/** Pure provider-class filter kept outside the mixin package for safe runtime use and unit tests. */
public final class ButchercraftGoalPolicy {
    private static final String ANGRY_TARGET_GOAL =
            "com.lance5057.butchercraft.entity.ai.AngryAnimalTargetGoal";
    private static final String ANGRY_ATTACK_GOAL =
            "com.lance5057.butchercraft.entity.ai.AngryAnimalAttackGoal";

    private ButchercraftGoalPolicy() {}

    public static boolean isButchercraftAngryGoal(String goalClassName) {
        return ANGRY_TARGET_GOAL.equals(goalClassName) || ANGRY_ATTACK_GOAL.equals(goalClassName);
    }
}
