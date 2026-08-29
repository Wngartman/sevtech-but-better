package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.MilestoneCriterionTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SbbCriteria {
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS =
            DeferredRegister.create(Registries.TRIGGER_TYPE, SbbCore.MOD_ID);
    public static final DeferredHolder<CriterionTrigger<?>, MilestoneCriterionTrigger> MILESTONE =
            TRIGGERS.register("milestone", MilestoneCriterionTrigger::new);

    private SbbCriteria() {}
}
