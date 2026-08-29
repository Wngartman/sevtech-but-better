package dev.sbb.core.manifest;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import dev.sbb.core.SbbCore;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Map;

public final class ProgressionManifestReloadListener extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    public ProgressionManifestReloadListener() {
        super(GSON, "progression");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager resources, ProfilerFiller profiler) {
        var candidates = prepared.entrySet().stream()
                .filter(entry -> entry.getKey().getNamespace().equals(SbbCore.MOD_ID))
                .toList();
        if (candidates.size() != 1) {
            SbbCore.LOGGER.error("Expected exactly one sbb_core progression manifest, found {}. Keeping previous validated manifest.", candidates.size());
            return;
        }
        var candidate = candidates.getFirst();
        try {
            ManifestManager.install(ProgressionManifest.parse(GSON.toJson(candidate.getValue())));
        } catch (RuntimeException invalid) {
            SbbCore.LOGGER.error("Rejected progression manifest {}. Keeping previous validated manifest.", candidate.getKey(), invalid);
        }
    }
}
