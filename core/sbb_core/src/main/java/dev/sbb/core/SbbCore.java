package dev.sbb.core;

import com.mojang.logging.LogUtils;
import dev.sbb.core.registry.SbbCriteria;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(SbbCore.MOD_ID)
public final class SbbCore {
    public static final String MOD_ID = "sbb_core";
    public static final String VERSION = "0.0.4-prealpha";
    public static final Logger LOGGER = LogUtils.getLogger();

    public SbbCore(IEventBus modBus, ModContainer container) {
        SbbCriteria.TRIGGERS.register(modBus);
        LOGGER.info("Initializing sbb_core {} as the primitive-provider milestone orchestrator", VERSION);
    }
}
