package dev.sbb.core.mixin;

import dev.sbb.core.compat.ButchercraftGoalPolicy;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Leaves Butchercraft's carcass and clothing hooks intact while Friendly or Not owns retaliation. */
@Pseudo
@Mixin(targets = "com.lance5057.butchercraft.ButchercraftForgeEvents", remap = false)
abstract class ButchercraftAngryGoalMixin {
    @Redirect(
            method = "EntityJoined(Lnet/neoforged/neoforge/event/entity/EntityJoinLevelEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ai/goal/GoalSelector;addGoal(ILnet/minecraft/world/entity/ai/goal/Goal;)V"),
            remap = false)
    private static void sbb$keepFriendlyOrNotAuthoritative(
            GoalSelector selector, int priority, Goal goal) {
        if (!ButchercraftGoalPolicy.isButchercraftAngryGoal(goal.getClass().getName())) {
            selector.addGoal(priority, goal);
        }
    }
}
