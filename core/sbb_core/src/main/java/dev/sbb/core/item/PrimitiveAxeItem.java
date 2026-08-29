package dev.sbb.core.item;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.policy.TreeFellingPolicy;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.world.FellingLogBlock;
import dev.sbb.core.world.FellingLogBlockEntity;
import dev.sbb.core.world.TreeFellingScanner;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Primitive hatchet whose authored use begins a bounded, visible felling process. */
public final class PrimitiveAxeItem extends Item {
    public PrimitiveAxeItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        super.onCraftedBy(stack, level, player);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.HATCHET, serverPlayer);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!TreeFellingScanner.isProtectedLog(context.getLevel().getBlockState(context.getClickedPos()))) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.FAIL;
        if (!player.isShiftKeyDown()) {
            if (!context.getLevel().isClientSide) {
                player.displayClientMessage(Component.translatable("message.sbb_core.felling.sneak"), true);
            }
            return InteractionResult.FAIL;
        }
        if (context.getLevel().isClientSide) return InteractionResult.SUCCESS;
        if (!(context.getLevel() instanceof ServerLevel level) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.FAIL;
        }
        var plan = TreeFellingScanner.plan(level, context.getClickedPos());
        if (plan.isEmpty()) {
            serverPlayer.displayClientMessage(Component.translatable("message.sbb_core.felling.invalid_tree",
                    TreeFellingPolicy.MIN_TRUNK_PARTS, TreeFellingPolicy.MAX_TRUNK_PARTS), true);
            return InteractionResult.FAIL;
        }
        var original = level.getBlockState(context.getClickedPos());
        int visualStage = TreeFellingPolicy.visualStage(1, plan.get().requiredStrikes());
        level.setBlock(context.getClickedPos(), SbbBlocks.FELLING_LOG.get().defaultBlockState()
                .setValue(FellingLogBlock.STAGE, visualStage), Block.UPDATE_ALL);
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof FellingLogBlockEntity workpiece)) {
            level.setBlock(context.getClickedPos(), original, Block.UPDATE_ALL);
            SbbCore.LOGGER.error("Felling block entity was not created at {}; original log restored", context.getClickedPos());
            return InteractionResult.FAIL;
        }
        workpiece.initialize(plan.get());
        ItemTransfer.damageOne(context.getItemInHand());
        level.playSound(null, context.getClickedPos(), SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.9F, 0.82F);
        level.levelEvent(2001, context.getClickedPos(), Block.getId(original));
        serverPlayer.displayClientMessage(Component.translatable("message.sbb_core.felling.started",
                1, plan.get().requiredStrikes(), plan.get().logs().size()), true);
        return InteractionResult.CONSUME;
    }
}
