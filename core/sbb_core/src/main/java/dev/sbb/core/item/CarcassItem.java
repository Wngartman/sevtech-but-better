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

public final class CarcassItem extends Item {
    public CarcassItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack carcass = player.getItemInHand(hand);
        InteractionHand toolHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack tool = player.getItemInHand(toolHand);
        if (!tool.is(SbbItems.HAFTED_KNIFE.get()) && !tool.is(SbbItems.SHARP_FLAKE.get())) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.sbb_core.carcass.needs_edge"), true);
            return InteractionResultHolder.fail(carcass);
        }
        if (!level.isClientSide) {
            boolean knifeProcessed = tool.is(SbbItems.HAFTED_KNIFE.get());
            if (!player.getAbilities().instabuild) carcass.shrink(1);
            if (knifeProcessed) ItemTransfer.damageOne(tool);
            else if (!player.getAbilities().instabuild) tool.shrink(1);
            ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.RAW_CUT_MEAT.get(), 3));
            if (player instanceof ServerPlayer serverPlayer) {
                SbbMilestones.complete(serverPlayer.server, Milestone.FOOD_FROM_HUNT, serverPlayer);
            }
        }
        return InteractionResultHolder.sidedSuccess(carcass, level.isClientSide);
    }
}
