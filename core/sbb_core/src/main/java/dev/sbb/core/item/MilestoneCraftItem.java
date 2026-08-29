package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.state.Milestone;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Records a physical authored craft without relying on a broad recipe-output event. */
public final class MilestoneCraftItem extends Item {
    private final Milestone milestone;

    public MilestoneCraftItem(Properties properties, Milestone milestone) {
        super(properties);
        this.milestone = milestone;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, milestone, serverPlayer);
        }
    }
}
