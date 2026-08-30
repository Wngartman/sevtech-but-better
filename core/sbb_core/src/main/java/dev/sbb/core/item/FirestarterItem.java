package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.policy.AccessDecision;
import dev.sbb.core.policy.FireIgnitionPolicy;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.world.AuthoredHearthService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;

/** Authored friction tool; the only accepted ignition proof for a tracked hearth. */
public final class FirestarterItem extends Item {
    public FirestarterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel().getBlockState(context.getClickedPos()).getBlock() instanceof CampfireBlock)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.FAIL;
        }
        var state = level.getBlockState(context.getClickedPos());
        AccessDecision ignition = FireIgnitionPolicy.canIgnite(
                AuthoredHearthService.isAuthored(level, context.getClickedPos()), true,
                state.getValue(CampfireBlock.LIT));
        if (!ignition.allowed()) {
            player.displayClientMessage(Component.literal(ignition.reason()), true);
            return InteractionResult.FAIL;
        }
        if (state.getValue(CampfireBlock.WATERLOGGED)) {
            player.displayClientMessage(Component.translatable("message.sbb_core.firestarter.wet"), true);
            return InteractionResult.FAIL;
        }
        AccessDecision milestone = PlayerMilestoneGate.canComplete(player, Milestone.FIRE_BY_DESIGN);
        if (!milestone.allowed()) {
            player.displayClientMessage(Component.literal(milestone.reason()), true);
            return InteractionResult.FAIL;
        }
        level.setBlock(context.getClickedPos(), state.setValue(CampfireBlock.LIT, true), Block.UPDATE_ALL);
        if (!AuthoredHearthService.markFrictionIgnition(level, context.getClickedPos())) {
            level.setBlock(context.getClickedPos(), state, Block.UPDATE_ALL);
            return InteractionResult.FAIL;
        }
        ItemTransfer.damageOne(context.getItemInHand());
        level.playSound(null, context.getClickedPos(), SoundEvents.FLINTANDSTEEL_USE,
                SoundSource.BLOCKS, 0.8F, 0.7F);
        player.displayClientMessage(Component.translatable("message.sbb_core.firestarter.lit"), true);
        SbbMilestones.complete(player.server, Milestone.FIRE_BY_DESIGN, player);
        return InteractionResult.CONSUME;
    }
}
