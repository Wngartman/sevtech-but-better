package dev.sbb.core.mixin;

import be.winnetrie.mod.simpleknapping.network.RecipeEditorPayload;
import be.winnetrie.mod.simpleknapping.network.RecipeGuidePayload;
import be.winnetrie.mod.simpleknapping.network.SettingsPayload;
import dev.sbb.core.compat.SimpleKnappingNetworkContract;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Avoids resolving Simple Knapping's client Screen handlers on a dedicated server.
 * Physical clients and integrated servers continue through the provider's original method.
 */
@Pseudo
@Mixin(targets = "be.winnetrie.mod.simpleknapping.network.RecipeEditorNetwork", remap = false)
abstract class SimpleKnappingDedicatedNetworkMixin {
    @Shadow(remap = false)
    private static void handleServerPayload(RecipeEditorPayload payload, IPayloadContext context) {
        throw new AssertionError();
    }

    @Inject(
            method = "registerPayloads(Lnet/neoforged/neoforge/network/event/RegisterPayloadHandlersEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private static void sbb$registerDedicatedSafePayloads(
            RegisterPayloadHandlersEvent event, CallbackInfo ci) {
        if (!SimpleKnappingNetworkContract.useDedicatedAdapter(FMLEnvironment.dist.isDedicatedServer())) {
            return;
        }

        PayloadRegistrar registrar = event.registrar(SimpleKnappingNetworkContract.NETWORK_VERSION);
        registrar.playBidirectional(
                RecipeEditorPayload.TYPE,
                RecipeEditorPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        SimpleKnappingDedicatedNetworkMixin::sbb$ignoreClientbound,
                        SimpleKnappingDedicatedNetworkMixin::handleServerPayload));
        registrar.playBidirectional(
                SettingsPayload.TYPE,
                SettingsPayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        SimpleKnappingDedicatedNetworkMixin::sbb$ignoreClientbound,
                        SimpleKnappingSettingsNetworkInvoker::sbb$handleServerPayload));
        registrar.playBidirectional(
                RecipeGuidePayload.TYPE,
                RecipeGuidePayload.STREAM_CODEC,
                new DirectionalPayloadHandler<>(
                        SimpleKnappingDedicatedNetworkMixin::sbb$ignoreClientbound,
                        SimpleKnappingDedicatedNetworkMixin::sbb$ignoreServerboundGuidePayload));
        ci.cancel();
    }

    private static <T extends CustomPacketPayload> void sbb$ignoreClientbound(
            T payload, IPayloadContext context) {
    }

    private static void sbb$ignoreServerboundGuidePayload(
            RecipeGuidePayload payload, IPayloadContext context) {
    }
}
