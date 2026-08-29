package dev.sbb.core.world;

import dev.sbb.core.registry.SbbBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class FishTrapBlock extends Block implements EntityBlock {
    public FishTrapBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FishTrapBlockEntity(pos, state);
    }

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != SbbBlockEntities.FISH_TRAP.get()) return null;
        return (BlockEntityTicker<T>) (BlockEntityTicker<FishTrapBlockEntity>) FishTrapBlockEntity::serverTick;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FishTrapBlockEntity trap) {
            Block.popResource(level, pos, trap.drainRecoveryDrop());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
