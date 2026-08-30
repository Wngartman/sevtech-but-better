package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import dev.sbb.core.world.FishTrapBlockEntity;
import dev.sbb.core.world.FellingLogBlockEntity;
import dev.sbb.core.world.PitKilnBlockEntity;
import dev.sbb.core.world.WovenBasketBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SbbBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, SbbCore.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PitKilnBlockEntity>> PIT_KILN =
            BLOCK_ENTITIES.register("pit_kiln", () -> BlockEntityType.Builder.of(PitKilnBlockEntity::new,
                    SbbBlocks.PIT_KILN.get(), SbbBlocks.HIGH_HEAT_KILN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FishTrapBlockEntity>> FISH_TRAP =
            BLOCK_ENTITIES.register("fish_trap", () -> BlockEntityType.Builder.of(FishTrapBlockEntity::new,
                    SbbBlocks.FISH_TRAP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FellingLogBlockEntity>> FELLING_LOG =
            BLOCK_ENTITIES.register("felling_log", () -> BlockEntityType.Builder.of(FellingLogBlockEntity::new,
                    SbbBlocks.FELLING_LOG.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WovenBasketBlockEntity>> WOVEN_BASKET =
            BLOCK_ENTITIES.register("woven_basket", () -> BlockEntityType.Builder.of(WovenBasketBlockEntity::new,
                    SbbBlocks.WOVEN_BASKET.get()).build(null));

    private SbbBlockEntities() {}
}
