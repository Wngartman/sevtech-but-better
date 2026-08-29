package dev.sbb.core.registry;

import dev.sbb.core.SbbCore;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class SbbEffects {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, SbbCore.MOD_ID);
    public static final DeferredHolder<MobEffect, MobEffect> HEARTH_WARMTH = EFFECTS.register("hearth_warmth",
            () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xD98A43) {});

    private SbbEffects() {}
}
