package dev.sbb.core.world;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class ProcessingStumpBlock extends Block {
    public static final IntegerProperty CUTS = IntegerProperty.create("cuts", 0, 2);
    private static final VoxelShape[] SHAPES = {
            box(0, 0, 0, 16, 8, 16), box(0, 0, 0, 14, 8, 16), box(0, 0, 1, 12, 8, 15)
    };

    public ProcessingStumpBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CUTS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CUTS);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(CUTS)];
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(SbbItems.PRIMITIVE_AXE.get())) {
            if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.sbb_core.stump.need_hatchet"), true);
            return ItemInteractionResult.FAIL;
        }
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;
        int cuts = state.getValue(CUTS);
        ItemTransfer.damageOne(stack);
        level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.85F, 0.92F + cuts * 0.08F);
        level.levelEvent(2001, pos, Block.getId(state));
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
        if (cuts < 2) {
            level.setBlock(pos, state.setValue(CUTS, cuts + 1), Block.UPDATE_ALL);
            player.displayClientMessage(Component.translatable("message.sbb_core.stump.progress", cuts + 1, 3), true);
            return ItemInteractionResult.CONSUME;
        }
        level.removeBlock(pos, false);
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.WOOD_BILLET.get(), 2));
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.BARK.get()));
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.FIREWOOD.get(), 2));
        if (player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.WOOD_PRODUCTS, serverPlayer);
        }
        player.displayClientMessage(Component.translatable("message.sbb_core.stump.complete"), true);
        return ItemInteractionResult.CONSUME;
    }
}
