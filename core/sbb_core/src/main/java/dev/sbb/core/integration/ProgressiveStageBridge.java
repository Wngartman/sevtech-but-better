package dev.sbb.core.integration;

import com.enviouse.progressivestages.common.api.ProgressiveStagesAPI;
import com.enviouse.progressivestages.common.api.StageCause;
import com.enviouse.progressivestages.common.api.StageId;
import dev.sbb.core.SbbCore;
import dev.sbb.core.state.Milestone;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Keeps ProgressiveStages access tokens as a deterministic projection of sbb_core evidence. */
public final class ProgressiveStageBridge {
    private static final Set<String> MISSING_DEFINITIONS_LOGGED =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private ProgressiveStageBridge() {}

    public static void reconcilePlayer(ServerPlayer player, Set<Milestone> completed) {
        var entries = StoneAgeStagePlan.entries();

        // Remove unbacked tokens from newest to oldest. Commands and quest state are not evidence.
        for (int index = entries.size() - 1; index >= 0; index--) {
            var entry = entries.get(index);
            StageId stage = StageId.parse(entry.stageId());
            if (!completed.contains(entry.milestone()) && ProgressiveStagesAPI.hasStage(player, stage)) {
                if (ProgressiveStagesAPI.revokeStage(player, stage, StageCause.API)) {
                    SbbCore.LOGGER.warn("Reconciled unbacked access token player={} stage={} missing_milestone={}",
                            player.getGameProfile().getName(), entry.stageId(), entry.milestone().id());
                }
            }
        }

        // Grant in dependency order, and only from persisted physical/story evidence.
        for (var entry : entries) {
            if (!completed.contains(entry.milestone())) continue;
            StageId stage = StageId.parse(entry.stageId());
            if (!ProgressiveStagesAPI.stageExists(stage)) {
                if (MISSING_DEFINITIONS_LOGGED.add(entry.stageId())) {
                    SbbCore.LOGGER.error("Cannot reconcile Stone Age access: missing ProgressiveStages definition {}",
                            entry.stageId());
                }
                continue;
            }
            if (ProgressiveStagesAPI.hasStage(player, stage)) continue;
            if (!ProgressiveStagesAPI.grantStage(player, stage, StageCause.API)) {
                SbbCore.LOGGER.error("Cannot grant access token player={} stage={} milestone={} missing_dependencies={}",
                        player.getGameProfile().getName(), entry.stageId(), entry.milestone().id(),
                        ProgressiveStagesAPI.getMissingDependencies(player, stage));
            }
        }
    }
}
