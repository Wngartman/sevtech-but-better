package dev.sbb.core.integration;

import dev.sbb.core.SbbCore;
import ht.treechop.api.ChopEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Observes the selected felling provider's authoritative successful-fell event. */
@EventBusSubscriber(modid = SbbCore.MOD_ID)
public final class TreeChopEvidenceBridge {
    private static final Map<UUID, HatchetSnapshot> ACTIVE_HATCHETS = new HashMap<>();

    private TreeChopEvidenceBridge() {}

    /** Captures the exact held stack before TreeChop applies a chop. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onStartChop(ChopEvent.StartChopEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;

        UUID playerId = player.getUUID();
        ACTIVE_HATCHETS.remove(playerId);
        ItemStack hatchet = player.getMainHandItem();
        if (PrimitiveFoundationIds.is(hatchet, PrimitiveFoundationIds.PRIMITIVE_HATCHET)
                && hatchet.isDamageableItem()) {
            ACTIVE_HATCHETS.put(playerId, new HatchetSnapshot(
                    event.getChoppedBlockPos().immutable(), hatchet, hatchet.getDamageValue()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFinishChop(ChopEvent.FinishChopEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;

        HatchetSnapshot snapshot = ACTIVE_HATCHETS.remove(player.getUUID());
        ItemStack hatchet = player.getMainHandItem();
        boolean canonicalHatchet = PrimitiveFoundationIds.is(hatchet, PrimitiveFoundationIds.PRIMITIVE_HATCHET);
        if (!event.getFelled() || !canonicalHatchet) return;

        boolean matchingOperation = snapshot != null
                && snapshot.choppedBlockPos().equals(event.getChoppedBlockPos());
        boolean sameStack = snapshot != null && snapshot.hatchet() == hatchet;
        int startingDamage = snapshot == null ? -1 : snapshot.damageValue();
        if (TreeChopDurabilityPolicy.shouldCharge(true, true, matchingOperation, sameStack,
                hatchet.isDamageableItem(), startingDamage, hatchet.getDamageValue())) {
            hatchet.hurtAndBreak(1, player, player.getEquipmentSlotForItem(hatchet));
        }

        PrimitiveFoundationEvidenceBridge.completeFirstTree(player);
    }

    private record HatchetSnapshot(BlockPos choppedBlockPos, ItemStack hatchet, int damageValue) {}
}
