package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Finite gathered roots become route evidence only after deliberate edge preparation. */
public final class WildRootsItem extends Item {
    public WildRootsItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack roots = player.getItemInHand(hand);
        InteractionHand toolHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack edge = player.getItemInHand(toolHand);
        boolean knife = edge.is(SbbItems.HAFTED_KNIFE.get());
        if (roots.getCount() < 2 || (!knife && !edge.is(SbbItems.SHARP_FLAKE.get()))) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.sbb_core.roots.needs_edge"), true);
            return InteractionResultHolder.fail(roots);
        }
        if (level.isClientSide) return InteractionResultHolder.success(roots);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(roots);
        if (!player.getAbilities().instabuild) {
            roots.shrink(2);
            if (knife) ItemTransfer.damageOne(edge);
            else edge.shrink(1);
        }
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.PREPARED_ROOTS.get()));
        player.displayClientMessage(Component.translatable("message.sbb_core.roots.prepared"), true);
        SbbMilestones.complete(serverPlayer.server, Milestone.FOOD_FROM_FORAGE, serverPlayer);
        return InteractionResultHolder.consume(roots);
    }
}
