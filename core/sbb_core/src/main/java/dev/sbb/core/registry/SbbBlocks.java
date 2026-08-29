package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import dev.sbb.core.world.FishTrapBlock;
import dev.sbb.core.world.PitKilnBlock;
import dev.sbb.core.world.ProcessingStumpBlock;
import dev.sbb.core.world.GroundResourceBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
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
    public static final DeferredBlock<GroundResourceBlock> LOOSE_STONE = groundResource("loose_stone",
            "sbb_core:loose_stone", 1, GroundResourceBlock.Profile.PEBBLES, SoundType.STONE);
    public static final DeferredBlock<GroundResourceBlock> LOOSE_FLINT = groundResource("loose_flint",
            "sbb_core:loose_flint", 1, GroundResourceBlock.Profile.FLINT, SoundType.STONE);
    public static final DeferredBlock<GroundResourceBlock> FALLEN_BRANCH = groundResource("fallen_branch",
            "minecraft:stick", 2, GroundResourceBlock.Profile.BRANCH, SoundType.WOOD);
    public static final DeferredBlock<GroundResourceBlock> FIBER_TUFT = groundResource("fiber_tuft",
            "sbb_core:plant_fiber", 2, GroundResourceBlock.Profile.TUFT, SoundType.GRASS);
    public static final DeferredBlock<GroundResourceBlock> CLAY_LUMP = groundResource("clay_lump",
            "minecraft:clay_ball", 2, GroundResourceBlock.Profile.LUMP, SoundType.GRAVEL);

    private static DeferredBlock<GroundResourceBlock> groundResource(String name, String pickupItem, int count,
                                                                      GroundResourceBlock.Profile profile, SoundType sound) {
        return BLOCKS.register(name, () -> new GroundResourceBlock(BlockBehaviour.Properties.of()
                .noCollission().noOcclusion().instabreak().sound(sound).pushReaction(PushReaction.DESTROY),
                ResourceLocation.parse(pickupItem), count, profile));
    }

    private SbbBlocks() {}
}
