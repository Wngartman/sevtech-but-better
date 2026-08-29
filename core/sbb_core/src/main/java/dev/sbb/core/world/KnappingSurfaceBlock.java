package dev.sbb.core.world;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.policy.KnappingPolicy;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A placed flint workpiece. Its visible strike state lives in the world and survives chunk saves. */
public final class KnappingSurfaceBlock extends Block {
    public static final IntegerProperty STRIKES = IntegerProperty.create("strikes", 0,
            KnappingPolicy.REQUIRED_STRIKES - 1);
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 2, 14);

    public KnappingSurfaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(STRIKES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STRIKES);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == Direction.DOWN && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        KnappingPolicy.StrikeResult result = KnappingPolicy.strike(state.getValue(STRIKES),
                stack.is(SbbItems.LOOSE_STONE.get()));
        if (!result.accepted()) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.sbb_core.knapping.percussor"), true);
            }
            return ItemInteractionResult.FAIL;
        }
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        level.playSound(null, pos, SoundEvents.DEEPSLATE_HIT, SoundSource.BLOCKS, 0.8F,
                0.9F + result.completedStrikes() * 0.08F);
        level.levelEvent(2001, pos, Block.getId(state));
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        if (!result.complete()) {
            level.setBlock(pos, state.setValue(STRIKES, result.completedStrikes()), Block.UPDATE_ALL);
            player.displayClientMessage(Component.translatable("message.sbb_core.knapping.strike",
                    result.completedStrikes(), KnappingPolicy.REQUIRED_STRIKES), true);
            return ItemInteractionResult.CONSUME;
        }
        level.removeBlock(pos, false);
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.SHARP_FLAKE.get()));
        if (player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.CUTTING_EDGE, serverPlayer);
        }
        player.displayClientMessage(Component.translatable("message.sbb_core.knapping.complete"), true);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (!level.isClientSide) {
            player.displayClientMessage(Component.translatable("message.sbb_core.knapping.percussor"), true);
        }
        return InteractionResult.FAIL;
    }
}
