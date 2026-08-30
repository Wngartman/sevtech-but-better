package dev.sbb.core.mixin;

import dev.sbb.core.compat.ButchercraftGoalPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ButchercraftAngryGoalMixinTest {
    @Test
    void suppressesOnlyButchercraftGenericAngryGoals() {
        assertFalse(ButchercraftGoalPolicy.class.getPackageName().startsWith("dev.sbb.core.mixin"),
                "runtime helpers referenced by a transformed class cannot live in the owned mixin package");
        assertTrue(isButchercraftAngryGoal(
                "com.lance5057.butchercraft.entity.ai.AngryAnimalTargetGoal"));
        assertTrue(isButchercraftAngryGoal(
                "com.lance5057.butchercraft.entity.ai.AngryAnimalAttackGoal"));

        assertFalse(isButchercraftAngryGoal(
                "com.lance5057.butchercraft.entity.ai.ClothingTemptGoal"));
        assertFalse(isButchercraftAngryGoal(
                "com.pedrijoe.friendlyornot.ai.FlockRetaliateGoal"));
        assertFalse(isButchercraftAngryGoal(
                "com.lance5057.butchercraft.entity.ai.AngryAnimalTargetGoalExtension"));
    }

    private static boolean isButchercraftAngryGoal(String className) {
        return ButchercraftGoalPolicy.isButchercraftAngryGoal(className);
    }
}
