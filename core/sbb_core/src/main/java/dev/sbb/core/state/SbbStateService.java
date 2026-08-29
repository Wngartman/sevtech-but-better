package dev.sbb.core.state;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.UUID;

/** All game adapters mutate state through this facade so the Overworld SavedData remains canonical. */
public final class SbbStateService {
    private SbbStateService() {}

    public static SbbWorldData data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(SbbWorldData.FACTORY, SbbWorldData.FILE_ID);
    }

    public static WorldStateModel model(MinecraftServer server) {
        return data(server).model();
    }

    /** Returns a personal profile while ensuring a newly-created profile is marked for persistence. */
    public static PlayerProfile profile(MinecraftServer server, UUID playerId) {
        SbbWorldData data = data(server);
        boolean existed = data.model().players().containsKey(playerId);
        PlayerProfile profile = data.model().player(playerId);
        if (!existed) data.changed();
        return profile;
    }

    public static boolean completeMilestone(ServerPlayer player, Milestone milestone) {
        SbbWorldData data = data(player.server);
        boolean changed = data.model().complete(milestone);
        if (changed) data.changed();
        return changed;
    }

    public static boolean grantStage(MinecraftServer server, CivilizationStage stage) {
        SbbWorldData data = data(server);
        boolean changed = data.model().grantStage(stage);
        if (changed) data.changed();
        return changed;
    }

    public static boolean raiseHeat(MinecraftServer server, HeatTier tier) {
        SbbWorldData data = data(server);
        boolean changed = data.model().raiseHeatTier(tier);
        if (changed) data.changed();
        return changed;
    }

    public static boolean grantExpertise(MinecraftServer server, UUID playerId, Expertise expertise) {
        SbbWorldData data = data(server);
        boolean changed = data.model().grantExpertise(playerId, expertise);
        if (changed) data.changed();
        return changed;
    }

    public static boolean observe(MinecraftServer server, UUID playerId, String observation) {
        SbbWorldData data = data(server);
        boolean changed = data.model().observe(playerId, observation);
        if (changed) data.changed();
        return changed;
    }

    public static boolean forgetObservation(MinecraftServer server, UUID playerId, String observation) {
        SbbWorldData data = data(server);
        boolean changed = data.model().forgetObservation(playerId, observation);
        if (changed) data.changed();
        return changed;
    }

    public static boolean adjustReputation(MinecraftServer server, UUID playerId, int delta) {
        SbbWorldData data = data(server);
        boolean changed = data.model().adjustReputation(playerId, delta);
        if (changed) data.changed();
        return changed;
    }

    public static boolean consumeJoinGrace(MinecraftServer server, UUID playerId) {
        SbbWorldData data = data(server);
        boolean changed = data.model().consumeJoinGrace(playerId);
        if (changed) data.changed();
        return changed;
    }

    public static boolean recordAuthoredHearthCraft(MinecraftServer server, UUID playerId) {
        SbbWorldData data = data(server);
        boolean changed = data.model().recordAuthoredHearthCraft(playerId);
        if (changed) data.changed();
        return changed;
    }

    public static boolean consumeAuthoredHearthPlacement(MinecraftServer server, UUID playerId) {
        SbbWorldData data = data(server);
        boolean changed = data.model().consumeAuthoredHearthPlacement(playerId);
        if (changed) data.changed();
        return changed;
    }

    public static boolean addAuthoredHearth(MinecraftServer server, HearthLocation hearth) {
        SbbWorldData data = data(server);
        boolean changed = data.model().addAuthoredHearth(hearth);
        if (changed) data.changed();
        return changed;
    }

    public static boolean removeAuthoredHearth(MinecraftServer server, HearthLocation hearth) {
        SbbWorldData data = data(server);
        boolean changed = data.model().removeAuthoredHearth(hearth);
        if (changed) data.changed();
        return changed;
    }

    public static void recordCrime(MinecraftServer server, CrimeRecord crime) {
        SbbWorldData data = data(server);
        data.model().addCrime(crime);
        data.changed();
    }

    public static int restitute(MinecraftServer server, UUID playerId, String villageId, int budget) {
        SbbWorldData data = data(server);
        int restored = data.model().restituteOldest(playerId, villageId, budget);
        if (restored > 0) data.changed();
        return restored;
    }

    public static List<String> repair(MinecraftServer server) {
        SbbWorldData data = data(server);
        List<String> actions = data.model().repair();
        if (!actions.isEmpty()) data.changed();
        return actions;
    }
}
