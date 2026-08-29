package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import dev.sbb.core.world.FishTrapBlock;
import dev.sbb.core.world.PitKilnBlock;
import dev.sbb.core.world.ProcessingStumpBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SbbBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SbbCore.MOD_ID);

    public static final DeferredBlock<ProcessingStumpBlock> PROCESSING_STUMP = BLOCKS.register("processing_stump",
            () -> new ProcessingStumpBlock(BlockBehaviour.Properties.of().strength(1.2F).sound(SoundType.WOOD)));
    public static final DeferredBlock<PitKilnBlock> PIT_KILN = BLOCKS.register("pit_kiln",
            () -> new PitKilnBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.GRAVEL)));
    public static final DeferredBlock<FishTrapBlock> FISH_TRAP = BLOCKS.register("fish_trap",
            () -> new FishTrapBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.BAMBOO_WOOD).noOcclusion()));

    private SbbBlocks() {}
}
