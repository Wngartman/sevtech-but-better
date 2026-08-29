package dev.sbb.core.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ItemTransfer {
    private ItemTransfer() {}

    public static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) player.drop(stack, false);
    }

    public static void damageOne(ItemStack stack) {
        if (!stack.isDamageableItem()) return;
        int next = stack.getDamageValue() + 1;
        if (next >= stack.getMaxDamage()) stack.shrink(1);
        else stack.setDamageValue(next);
    }
}
