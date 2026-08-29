package dev.sbb.core;

import com.mojang.logging.LogUtils;
import dev.sbb.core.registry.SbbBlockEntities;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.registry.SbbCriteria;
import dev.sbb.core.registry.SbbEffects;
import dev.sbb.core.registry.SbbItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(SbbCore.MOD_ID)
public final class SbbCore {
    public static final String MOD_ID = "sbb_core";
    public static final String VERSION = "0.0.2-prealpha";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SbbCore(IEventBus modBus, ModContainer container) {
        SbbBlocks.BLOCKS.register(modBus);
        SbbItems.ITEMS.register(modBus);
        SbbBlockEntities.BLOCK_ENTITIES.register(modBus);
        SbbEffects.EFFECTS.register(modBus);
        SbbCriteria.TRIGGERS.register(modBus);
        LOGGER.info("Initializing sbb_core {} with physical milestone authority and ProgressiveStages access projection", VERSION);
    }
}
