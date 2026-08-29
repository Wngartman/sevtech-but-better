package dev.sbb.core.manifest;

import dev.sbb.core.SbbCore;

public final class ManifestManager {
    private static volatile ProgressionManifest current = ProgressionManifest.safeDefault();

    private ManifestManager() {}

    public static ProgressionManifest current() {
        return current;
    }

    public static void install(ProgressionManifest manifest) {
        var errors = manifest.validate();
        if (!errors.isEmpty()) throw new IllegalArgumentException("invalid progression manifest: " + String.join("; ", errors));
        current = manifest;
        SbbCore.LOGGER.info("Installed progression manifest schema={} rules={} boundary={} future={}",
                manifest.schemaVersion(), manifest.rules().size(), manifest.classifiedNamespaces(), manifest.futureNamespaces());
    }
}
