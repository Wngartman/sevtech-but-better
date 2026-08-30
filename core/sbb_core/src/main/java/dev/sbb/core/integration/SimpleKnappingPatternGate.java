package dev.sbb.core.integration;

import dev.sbb.core.SbbCore;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Narrows Simple Knapping to the two physical shapes used by this milestone.
 *
 * <p>The provider deliberately exposes a mutable effective recipe map. Reflection keeps the
 * integration optional at compile time and avoids copying the provider's shaping engine. The
 * knife blade is always physical; the axe head joins it only after the first-night proof.</p>
 */
public final class SimpleKnappingPatternGate {
    private static final String MANAGER = "be.winnetrie.mod.simpleknapping.knapping.KnappingRecipeManager";
    private static String lastFailure = "";

    private SimpleKnappingPatternGate() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void reconcile(MinecraftServer server) {
        // Core-only unit/GameTest runs deliberately omit the provider. The
        // exact pack lock validates its required presence before real runtime.
        if (!ModList.get().isLoaded("simpleknapping")) return;
        boolean axeUnlocked = SbbStateService.model(server).milestones().contains(Milestone.HUNGRY_NIGHT);
        try {
            Class<?> manager = Class.forName(MANAGER);
            Method getResourceRecipes = manager.getMethod("getResourceRecipes");
            Map resources = (Map) getResourceRecipes.invoke(null);
            Field effectiveField = manager.getField("RECIPES");
            Map effective = (Map) effectiveField.get(null);

            Map<Object, Object> admitted = new LinkedHashMap<>();
            for (Object rawEntry : resources.entrySet()) {
                Map.Entry entry = (Map.Entry) rawEntry;
                String id = String.valueOf(entry.getKey());
                if (id.equals("simpleknapping:flint_knife_blade")
                        || axeUnlocked && id.equals("simpleknapping:flint_axe_head")) {
                    admitted.put(entry.getKey(), entry.getValue());
                }
            }
            synchronized (effective) {
                if (effective.equals(admitted)) return;
                effective.clear();
                effective.putAll(admitted);
            }
            lastFailure = "";
            SbbCore.LOGGER.info("Reconciled Simple Knapping patterns axe_unlocked={} active={}",
                    axeUnlocked, admitted.keySet());
        } catch (ReflectiveOperationException | RuntimeException failure) {
            String signature = failure.getClass().getName() + ":" + failure.getMessage();
            if (!signature.equals(lastFailure)) {
                lastFailure = signature;
                SbbCore.LOGGER.error("Could not enforce the admitted Simple Knapping pattern set; failing closed requires provider review", failure);
            }
        }
    }
}
