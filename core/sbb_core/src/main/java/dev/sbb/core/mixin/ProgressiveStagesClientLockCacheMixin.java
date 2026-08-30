package dev.sbb.core.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * ProgressiveStages 3.0.3 clears its client lock cache during logout and then
 * starts a new asynchronous EMI bake. EMI is already tearing down for that
 * disconnect, so the extra bake can outlive the client level and flood the log
 * with null-level errors. Suppress only this logout-path reload; every in-world
 * stage and lock update continues to use ProgressiveStages' normal refresh.
 */
@Pseudo
@Mixin(targets = "com.enviouse.progressivestages.client.ClientLockCache", remap = false)
abstract class ProgressiveStagesClientLockCacheMixin {
    @Redirect(
        method = "clear",
        at = @At(
            value = "INVOKE",
            target = "Lcom/enviouse/progressivestages/client/ClientLockCache;triggerEmiReload()V"
        ),
        remap = false
    )
    private static void sbb$skipDisconnectEmiReload() {
        // EMI's own logout teardown already discards the disconnected world's index.
    }
}
