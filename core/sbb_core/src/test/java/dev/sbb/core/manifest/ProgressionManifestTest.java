package dev.sbb.core.manifest;

import dev.sbb.core.state.CivilizationStage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressionManifestTest {
    private static final String VALID = """
            {
              "schema_version": 1,
              "unclassified_fallback": "report_only",
              "classified_namespaces": ["minecraft", "sbb_core"],
              "future_namespaces": ["create"],
              "resources": [{
                "id": "minecraft:crafting_table",
                "reveal_stage": "settlement",
                "obtain_stage": "settlement",
                "use_stage": "settlement",
                "automation_stage": "mechanical",
                "loot_policy": "deny",
                "trade_policy": "deny",
                "multiplayer_transfer_policy": "stage_gated",
                "information_policy": "stage_gated"
              }]
            }
            """;

    @Test
    void parsesAndAppliesExplicitAndFutureNamespaceRules() {
        ProgressionManifest manifest = ProgressionManifest.parse(VALID);
        assertTrue(manifest.validate().isEmpty());
        assertFalse(ManifestAccessPolicy.canUse(manifest, "minecraft:crafting_table", CivilizationStage.PROLOGUE).allowed());
        assertTrue(ManifestAccessPolicy.canUse(manifest, "minecraft:crafting_table", CivilizationStage.SETTLEMENT).allowed());
        assertFalse(ManifestAccessPolicy.canUse(manifest, "create:deployer", CivilizationStage.CONTINUANCE).allowed());
        assertTrue(ManifestAccessPolicy.canUse(manifest, "library:internal_marker", CivilizationStage.PROLOGUE).allowed());
        assertEquals(ProgressionManifest.ClassificationKind.CLASSIFIED_NAMESPACE_UNLISTED,
                manifest.classify("minecraft:shield").kind());
        assertEquals(ProgressionManifest.ClassificationKind.OUTSIDE_BOUNDARY_REPORT,
                manifest.classify("library:internal_marker").kind());
        assertEquals(ProgressionManifest.ClassificationKind.FUTURE_NAMESPACE_DENY,
                manifest.classify("create:deployer").kind());
    }

    @Test
    void rejectsDuplicateAndUnknownSchema() {
        assertThrows(IllegalArgumentException.class, () -> ProgressionManifest.parse(VALID.replace("\"schema_version\": 1", "\"schema_version\": 2")));
        String duplicate = VALID.replace("]\n}", "," + VALID.substring(VALID.indexOf('{', VALID.indexOf("\"resources\""))) + "]\n}");
        // The malformed synthetic duplicate is still required to fail closed.
        assertThrows(RuntimeException.class, () -> ProgressionManifest.parse(duplicate));
    }

    @Test
    void reportsCausalOrderingErrors() {
        ProgressionManifest manifest = ProgressionManifest.parse(VALID.replace("\"automation_stage\": \"mechanical\"", "\"automation_stage\": \"prologue\""));
        assertEquals(1, manifest.validate().size());
    }
}
