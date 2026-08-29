package dev.sbb.core.item;

import dev.sbb.core.registry.SbbItems;
import net.minecraft.network.chat.Component;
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
            if (!player.getAbilities().instabuild) carcass.shrink(1);
            if (tool.is(SbbItems.HAFTED_KNIFE.get())) ItemTransfer.damageOne(tool);
            else if (!player.getAbilities().instabuild) tool.shrink(1);
            ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.RAW_CUT_MEAT.get(), 3));
        }
        return InteractionResultHolder.sidedSuccess(carcass, level.isClientSide);
    }
}
