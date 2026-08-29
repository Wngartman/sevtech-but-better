package dev.sbb.core.manifest;

import dev.sbb.core.policy.AccessDecision;
import dev.sbb.core.state.CivilizationStage;

public final class ManifestAccessPolicy {
    private ManifestAccessPolicy() {}

    public static AccessDecision canUse(ProgressionManifest manifest, String resourceId, CivilizationStage stage) {
        ProgressionManifest.Classification classification = manifest.classify(resourceId);
        return switch (classification.kind()) {
            case FUTURE_NAMESPACE_DENY -> AccessDecision.deny("Future namespace is intentionally absent at this civilization stage: " + resourceId);
            case EXPLICIT_RULE -> stage.atLeast(classification.rule().useStage())
                    ? AccessDecision.allow()
                    : AccessDecision.deny(resourceId + " requires use stage " + classification.rule().useStage().serializedName());
            case CLASSIFIED_NAMESPACE_UNLISTED, OUTSIDE_BOUNDARY_REPORT -> manifest.unclassifiedFallback() == PolicyMode.DENY
                    ? AccessDecision.deny("Unclassified content is denied by manifest fallback: " + resourceId)
                    : AccessDecision.allow();
        };
    }
}
