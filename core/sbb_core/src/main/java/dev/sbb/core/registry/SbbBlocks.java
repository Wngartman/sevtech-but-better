package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.world.FishTrapBlock;
import dev.sbb.core.world.FellingLogBlock;
import dev.sbb.core.world.KnappingSurfaceBlock;
import dev.sbb.core.world.PitKilnBlock;
import dev.sbb.core.world.ProcessingStumpBlock;
import dev.sbb.core.world.GroundResourceBlock;
import dev.sbb.core.world.SealedHearthMarkerBlock;
import dev.sbb.core.world.WovenBasketBlock;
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
            () -> new ProcessingStumpBlock(BlockBehaviour.Properties.of().strength(1.2F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredBlock<KnappingSurfaceBlock> KNAPPING_SURFACE = BLOCKS.register("knapping_surface",
            () -> new KnappingSurfaceBlock(BlockBehaviour.Properties.of().noCollission().noOcclusion()
                    .strength(0.25F).sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FellingLogBlock> FELLING_LOG = BLOCKS.register("felling_log",
            () -> new FellingLogBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOD).noOcclusion()));
    public static final DeferredBlock<PitKilnBlock> PIT_KILN = BLOCKS.register("pit_kiln",
            () -> new PitKilnBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.GRAVEL)));
    public static final DeferredBlock<PitKilnBlock> HIGH_HEAT_KILN = BLOCKS.register("high_heat_kiln",
            () -> new PitKilnBlock(BlockBehaviour.Properties.of().strength(2.5F).sound(SoundType.DEEPSLATE_BRICKS)));
    public static final DeferredBlock<FishTrapBlock> FISH_TRAP = BLOCKS.register("fish_trap",
            () -> new FishTrapBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.BAMBOO_WOOD).noOcclusion()));
    public static final DeferredBlock<WovenBasketBlock> WOVEN_BASKET = BLOCKS.register("woven_basket",
            () -> new WovenBasketBlock(BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.BAMBOO_WOOD).noOcclusion()));
    public static final DeferredBlock<SealedHearthMarkerBlock> SEALED_HEARTH_MARKER = BLOCKS.register("sealed_hearth_marker",
            () -> new SealedHearthMarkerBlock(BlockBehaviour.Properties.of().strength(-1.0F, 3_600_000.0F)
                    .sound(SoundType.TUFF_BRICKS)));
    public static final DeferredBlock<GroundResourceBlock> LOOSE_STONE = groundResource("loose_stone",
            "sbb_core:loose_stone", 1, GroundResourceBlock.Profile.PEBBLES, SoundType.STONE, Milestone.READ_THE_LAND);
    public static final DeferredBlock<GroundResourceBlock> LOOSE_FLINT = groundResource("loose_flint",
            "sbb_core:loose_flint", 1, GroundResourceBlock.Profile.FLINT, SoundType.STONE, Milestone.READ_THE_LAND);
    public static final DeferredBlock<GroundResourceBlock> FALLEN_BRANCH = groundResource("fallen_branch",
            "minecraft:stick", 2, GroundResourceBlock.Profile.BRANCH, SoundType.WOOD, Milestone.FALLEN_WOOD);
    public static final DeferredBlock<GroundResourceBlock> FIBER_TUFT = BLOCKS.register("fiber_tuft",
            () -> new GroundResourceBlock(groundResourceProperties(SoundType.GRASS),
                    ResourceLocation.parse("sbb_core:plant_fiber"), 2,
                    ResourceLocation.parse("sbb_core:wild_roots"), 2,
                    GroundResourceBlock.Profile.TUFT, Milestone.FIBERS_OF_LIFE));
    public static final DeferredBlock<GroundResourceBlock> CLAY_LUMP = groundResource("clay_lump",
            "minecraft:clay_ball", 2, GroundResourceBlock.Profile.LUMP, SoundType.GRAVEL, Milestone.CLAY_AT_WATERLINE);

    private static DeferredBlock<GroundResourceBlock> groundResource(String name, String pickupItem, int count,
                                                                      GroundResourceBlock.Profile profile, SoundType sound,
                                                                      Milestone milestone) {
        return BLOCKS.register(name, () -> new GroundResourceBlock(BlockBehaviour.Properties.of()
                .noCollission().noOcclusion().instabreak().sound(sound).pushReaction(PushReaction.DESTROY),
                ResourceLocation.parse(pickupItem), count, profile, milestone));
    }

    private static BlockBehaviour.Properties groundResourceProperties(SoundType sound) {
        return BlockBehaviour.Properties.of().noCollission().noOcclusion().instabreak().sound(sound)
                .pushReaction(PushReaction.DESTROY);
    }

    private SbbBlocks() {}
}
