package dev.sbb.core.mixin;

import dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps Friendly or Not as the AI owner while limiting the admitted opening behavior to cows and pigs. */
@Pseudo
@Mixin(targets = "com.pedrijoe.friendlyornot.FlockAggressionLogic", remap = false)
abstract class FriendlyOrNotSpeciesMixin {
    @Inject(method = "isEnabledForMob", at = @At("HEAD"), cancellable = true, remap = false)
    private static void sbb$limitOpeningSpecies(Mob mob, CallbackInfoReturnable<Boolean> cir) {
        if (!FriendlyOrNotSpeciesPolicy.allowsOpeningRetaliation(
                mob instanceof Cow, mob instanceof Pig, mob.isBaby())) {
            cir.setReturnValue(false);
        }
    }
}
