package dev.sbb.core.manifest;

import dev.sbb.core.state.CivilizationStage;

public record ResourceRule(
        String resource,
        CivilizationStage revealStage,
        CivilizationStage obtainStage,
        CivilizationStage useStage,
        CivilizationStage automationStage,
        PolicyMode lootPolicy,
        PolicyMode tradePolicy,
        PolicyMode multiplayerTransferPolicy,
        PolicyMode informationPolicy
) {
    public ResourceRule {
        if (resource == null || resource.isBlank() || !resource.contains(":")) {
            throw new IllegalArgumentException("resource must be a namespaced id: " + resource);
        }
    }
}
