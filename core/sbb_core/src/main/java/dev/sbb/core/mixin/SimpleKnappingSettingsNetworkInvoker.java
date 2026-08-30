package dev.sbb.core.mixin;

import be.winnetrie.mod.simpleknapping.network.SettingsPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Generated bridge to Simple Knapping 1.1.0's private settings server handler. */
@Pseudo
@Mixin(targets = "be.winnetrie.mod.simpleknapping.network.SettingsNetwork", remap = false)
interface SimpleKnappingSettingsNetworkInvoker {
    @Invoker(value = "handleServerPayload", remap = false)
    static void sbb$handleServerPayload(SettingsPayload payload, IPayloadContext context) {
        throw new AssertionError();
    }
}
