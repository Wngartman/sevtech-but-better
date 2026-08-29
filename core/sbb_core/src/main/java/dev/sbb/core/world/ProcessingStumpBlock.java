package dev.sbb.core.world;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public final class ProcessingStumpBlock extends Block {
    public static final IntegerProperty CUTS = IntegerProperty.create("cuts", 0, 2);

    public ProcessingStumpBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CUTS, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CUTS);
    }
}
