package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.state.Milestone;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public final class BedrollItem extends Item {
    public BedrollItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        if (!PlayerMilestoneGate.canComplete(player, Milestone.BEDROLL).allowed()) {
            player.displayClientMessage(Component.translatable("message.sbb_core.bedroll.before_night"), true);
            return InteractionResult.FAIL;
        }
        BlockPos spawn = context.getClickedPos().relative(context.getClickedFace());
        if (!context.getLevel().getBlockState(spawn).canBeReplaced()) {
            player.displayClientMessage(Component.translatable("message.sbb_core.bedroll.blocked"), true);
            return InteractionResult.FAIL;
        }
        player.setRespawnPosition(context.getLevel().dimension(), spawn, player.getYRot(), true, true);
        player.displayClientMessage(Component.translatable("message.sbb_core.bedroll.no_sleep"), false);
        SbbMilestones.complete(player.server, Milestone.BEDROLL, player);
        return InteractionResult.SUCCESS;
    }
}
