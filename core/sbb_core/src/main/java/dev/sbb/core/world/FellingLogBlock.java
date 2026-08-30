package dev.sbb.core.world;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.policy.TreeFellingPolicy;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Visible, save-persistent notch that completes a bounded tree plan only through primitive-axe strikes. */
public final class FellingLogBlock extends Block implements EntityBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 3);

    public FellingLogBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STAGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FellingLogBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(SbbItems.PRIMITIVE_AXE.get())) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.sbb_core.felling.need_hatchet"), true);
            return ItemInteractionResult.FAIL;
        }
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        if (!(level instanceof ServerLevel serverLevel)
                || !(level.getBlockEntity(pos) instanceof FellingLogBlockEntity workpiece) || !workpiece.initialized()) {
            SbbCore.LOGGER.error("Cannot continue invalid felling workpiece at {}", pos);
            return ItemInteractionResult.FAIL;
        }
        TreeFellingPolicy.StrikeResult result = workpiece.strike();
        if (!result.accepted()) return ItemInteractionResult.FAIL;
        ItemTransfer.damageOne(stack);
        level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.9F,
                0.8F + result.completedStrikes() * 0.035F);
        level.levelEvent(2001, pos, Block.getId(state));
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        if (!result.complete()) {
            level.setBlock(pos, state.setValue(STAGE, result.visualStage()), Block.UPDATE_ALL);
            player.displayClientMessage(Component.translatable("message.sbb_core.felling.progress",
                    result.completedStrikes(), workpiece.requiredStrikes()), true);
            return ItemInteractionResult.CONSUME;
        }
        finishPlan(serverLevel, pos, player, workpiece.plannedLogs());
        return ItemInteractionResult.CONSUME;
    }

    private static void finishPlan(ServerLevel level, BlockPos base, Player player,
                                   List<FellingLogBlockEntity.StoredLog> plan) {
        level.setBlock(base, SbbBlocks.PROCESSING_STUMP.get().defaultBlockState(), Block.UPDATE_ALL);
        int recovered = 0;
        for (FellingLogBlockEntity.StoredLog entry : plan) {
            if (entry.relativePos().equals(BlockPos.ZERO)) continue;
            BlockPos target = base.offset(entry.relativePos());
            if (!level.hasChunk(SectionPos.blockToSectionCoord(target.getX()), SectionPos.blockToSectionCoord(target.getZ()))) {
                SbbCore.LOGGER.warn("Skipped unloaded planned log during felling completion at {}", target);
                continue;
            }
            BlockState current = level.getBlockState(target);
            if (!TreeFellingScanner.isProtectedLog(current) || current.getBlock() != entry.state().getBlock()) {
                SbbCore.LOGGER.warn("Planned log changed before felling completion at {}; preserving current block", target);
                continue;
            }
            var item = current.getBlock().asItem();
            if (item != Items.AIR) {
                ItemTransfer.giveOrDrop(player, new ItemStack(item));
                recovered++;
            } else {
                SbbCore.LOGGER.warn("Felled admitted log {} has no item form; no item emitted", current);
            }
            level.removeBlock(target, false);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.FIRST_TREE, serverPlayer);
            SbbMilestones.complete(serverPlayer.server, Milestone.WORKING_STUMP, serverPlayer);
        }
        player.displayClientMessage(Component.translatable("message.sbb_core.felling.complete", recovered), true);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (blockEntity instanceof FellingLogBlockEntity workpiece) {
            ItemStack recovery = workpiece.recoveryStack();
            return recovery.isEmpty() ? List.of() : List.of(recovery);
        }
        return List.of();
    }
}
