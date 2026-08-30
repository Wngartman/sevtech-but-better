package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.policy.AccessDecision;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.world.AuthoredHearthService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Reusable pit-fired vessel with explicit batch-cook and knife-assisted preservation actions. */
public final class FiredVesselItem extends Item {
    private static final int BATCH_SIZE = 3;
    private static final int PRESERVATION_SIZE = 2;

    public FiredVesselItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack vessel = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(vessel);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.fail(vessel);
        }
        if (!AuthoredHearthService.hasFrictionLitHearthNear(serverLevel, player.blockPosition(), 4.5D)) {
            serverPlayer.displayClientMessage(Component.translatable("message.sbb_core.vessel.needs_hearth"), true);
            return InteractionResultHolder.fail(vessel);
        }
        return player.isShiftKeyDown() ? preserve(serverLevel, serverPlayer, vessel) : batchCook(serverLevel, serverPlayer, vessel);
    }

    private InteractionResultHolder<ItemStack> batchCook(ServerLevel level, ServerPlayer player, ItemStack vessel) {
        AccessDecision decision = PlayerMilestoneGate.canComplete(player, Milestone.BATCH_COOKING);
        if (!decision.allowed()) return denied(player, vessel, decision.reason());
        if (player.getInventory().countItem(SbbItems.RAW_CUT_MEAT.get()) < BATCH_SIZE) {
            player.displayClientMessage(Component.translatable("message.sbb_core.vessel.needs_batch", BATCH_SIZE), true);
            return InteractionResultHolder.fail(vessel);
        }
        consume(player, SbbItems.RAW_CUT_MEAT.get(), BATCH_SIZE);
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.COOKED_MEAT.get(), BATCH_SIZE));
        completeProcess(level, player, Milestone.BATCH_COOKING, "message.sbb_core.vessel.batch_cooked");
        return InteractionResultHolder.consume(vessel);
    }

    private InteractionResultHolder<ItemStack> preserve(ServerLevel level, ServerPlayer player, ItemStack vessel) {
        AccessDecision decision = PlayerMilestoneGate.canComplete(player, Milestone.PRESERVATION);
        if (!decision.allowed()) return denied(player, vessel, decision.reason());
        ItemStack knife = firstStack(player, SbbItems.HAFTED_KNIFE.get());
        if (knife.isEmpty() || player.getInventory().countItem(SbbItems.COOKED_MEAT.get()) < PRESERVATION_SIZE) {
            player.displayClientMessage(Component.translatable("message.sbb_core.vessel.needs_preservation", PRESERVATION_SIZE), true);
            return InteractionResultHolder.fail(vessel);
        }
        consume(player, SbbItems.COOKED_MEAT.get(), PRESERVATION_SIZE);
        if (!player.getAbilities().instabuild) ItemTransfer.damageOne(knife);
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.DRIED_MEAT.get(), PRESERVATION_SIZE));
        completeProcess(level, player, Milestone.PRESERVATION, "message.sbb_core.vessel.preserved");
        return InteractionResultHolder.consume(vessel);
    }

    private static void completeProcess(ServerLevel level, ServerPlayer player, Milestone milestone, String message) {
        level.playSound(null, player.blockPosition(), SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.6F, 0.9F);
        player.displayClientMessage(Component.translatable(message), true);
        SbbMilestones.complete(player.server, milestone, player);
    }

    private static InteractionResultHolder<ItemStack> denied(ServerPlayer player, ItemStack vessel, String reason) {
        player.displayClientMessage(Component.literal(reason), true);
        return InteractionResultHolder.fail(vessel);
    }

    private static ItemStack firstStack(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item)) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static void consume(Player player, Item item, int count) {
        if (player.getAbilities().instabuild) return;
        int remaining = count;
        for (ItemStack stack : player.getInventory().items) {
            if (!stack.is(item)) continue;
            int removed = Math.min(remaining, stack.getCount());
            stack.shrink(removed);
            remaining -= removed;
            if (remaining == 0) return;
        }
    }
}
