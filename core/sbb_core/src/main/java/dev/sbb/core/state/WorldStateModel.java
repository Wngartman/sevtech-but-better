package dev.sbb.core.state;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Mutable domain model persisted by the single Overworld SavedData authority. */
public final class WorldStateModel {
    public static final int CURRENT_DATA_VERSION = 3;

    private int dataVersion = CURRENT_DATA_VERSION;
    private CivilizationStage stage = CivilizationStage.PROLOGUE;
    private HeatTier heatTier = HeatTier.OPEN_FIRE;
    private final EnumSet<Milestone> milestones = EnumSet.noneOf(Milestone.class);
    private final Map<UUID, EnumSet<Milestone>> teamMilestones = new LinkedHashMap<>();
    private final Set<String> sharedArchive = new LinkedHashSet<>();
    private final Set<HearthLocation> authoredHearths = new LinkedHashSet<>();
    private final Map<UUID, PlayerProfile> players = new LinkedHashMap<>();
    private final List<CrimeRecord> crimes = new ArrayList<>();
    private MobProfile mobProfileOverride;
    private long revision;

    public int dataVersion() { return dataVersion; }
    public CivilizationStage stage() { return stage; }
    public HeatTier heatTier() { return heatTier; }
    public long revision() { return revision; }
    public Set<Milestone> milestones() { return Collections.unmodifiableSet(milestones); }
    public Set<Milestone> teamMilestones(UUID teamId) {
        EnumSet<Milestone> values = teamMilestones.get(teamId);
        return values == null ? Set.of() : Collections.unmodifiableSet(values);
    }
    public Map<UUID, Set<Milestone>> allTeamMilestones() {
        Map<UUID, Set<Milestone>> copy = new LinkedHashMap<>();
        teamMilestones.forEach((id, values) -> copy.put(id, Set.copyOf(values)));
        return Collections.unmodifiableMap(copy);
    }
    public Set<String> sharedArchive() { return Collections.unmodifiableSet(sharedArchive); }
    public Set<HearthLocation> authoredHearths() { return Collections.unmodifiableSet(authoredHearths); }
    public Map<UUID, PlayerProfile> players() { return Collections.unmodifiableMap(players); }
    public List<CrimeRecord> crimes() { return Collections.unmodifiableList(crimes); }
    public Optional<MobProfile> mobProfileOverride() { return Optional.ofNullable(mobProfileOverride); }

    public boolean grantStage(CivilizationStage requested) {
        if (requested.order() <= stage.order()) return false;
        stage = requested;
        revision++;
        return true;
    }

    public void forceStage(CivilizationStage requested) {
        if (stage != requested) {
            stage = requested;
            revision++;
        }
    }

    public boolean raiseHeatTier(HeatTier requested) {
        if (requested.atLeast(heatTier) && requested != heatTier) {
            heatTier = requested;
            revision++;
            return true;
        }
        return false;
    }

    public void forceHeatTier(HeatTier requested) {
        if (heatTier != requested) {
            heatTier = requested;
            revision++;
        }
    }

    public boolean complete(Milestone milestone) {
        boolean changed = milestones.add(milestone);
        if (changed) revision++;
        return changed;
    }

    public boolean completeForTeam(UUID teamId, Milestone milestone) {
        EnumSet<Milestone> values = teamMilestones.computeIfAbsent(teamId,
                ignored -> EnumSet.noneOf(Milestone.class));
        boolean changed = values.add(milestone);
        if (changed) revision++;
        return changed;
    }

    public void putLoadedTeamMilestone(UUID teamId, Milestone milestone) {
        teamMilestones.computeIfAbsent(teamId, ignored -> EnumSet.noneOf(Milestone.class)).add(milestone);
    }

    public boolean publishArchiveEntry(String entry) {
        boolean changed = sharedArchive.add(entry);
        if (changed) revision++;
        return changed;
    }

    public PlayerProfile player(UUID playerId) {
        return players.computeIfAbsent(playerId, ignored -> {
            revision++;
            return new PlayerProfile();
        });
    }

    public void putPlayer(UUID playerId, PlayerProfile profile) {
        players.put(playerId, profile);
    }

    public boolean grantExpertise(UUID playerId, Expertise expertise) {
        boolean changed = player(playerId).grantExpertise(expertise);
        if (changed) revision++;
        return changed;
    }

    public boolean observe(UUID playerId, String observation) {
        boolean changed = player(playerId).observe(observation);
        if (changed) revision++;
        return changed;
    }

    public boolean forgetObservation(UUID playerId, String observation) {
        boolean changed = player(playerId).forgetObservation(observation);
        if (changed) revision++;
        return changed;
    }

    public boolean adjustReputation(UUID playerId, int delta) {
        PlayerProfile profile = player(playerId);
        int before = profile.reputationPoints();
        profile.adjustReputation(delta);
        if (profile.reputationPoints() != before) {
            revision++;
            return true;
        }
        return false;
    }

    public boolean consumeJoinGrace(UUID playerId) {
        boolean changed = player(playerId).consumeJoinGrace();
        if (changed) revision++;
        return changed;
    }

    public boolean recordAuthoredHearthCraft(UUID playerId) {
        boolean changed = player(playerId).recordAuthoredHearthCraft();
        if (changed) revision++;
        return changed;
    }

    public boolean consumeAuthoredHearthPlacement(UUID playerId) {
        boolean changed = player(playerId).consumeAuthoredHearthPlacement();
        if (changed) revision++;
        return changed;
    }

    public boolean addAuthoredHearth(HearthLocation hearth) {
        boolean changed = authoredHearths.add(hearth);
        if (changed) revision++;
        return changed;
    }

    public boolean removeAuthoredHearth(HearthLocation hearth) {
        boolean changed = authoredHearths.remove(hearth);
        if (changed) revision++;
        return changed;
    }

    public void putLoadedAuthoredHearth(HearthLocation hearth) {
        authoredHearths.add(hearth);
    }

    public void addCrime(CrimeRecord crime) {
        crimes.add(crime);
        if (crime.witnessed()) {
            player(crime.offender()).adjustReputation(-crime.type().severity());
        }
        revision++;
    }

    public void putLoadedCrime(CrimeRecord crime) {
        crimes.add(crime);
    }

    public int restituteOldest(UUID offender, String villageId, int budget) {
        int remaining = Math.max(0, budget);
        int restored = 0;
        for (int index = 0; index < crimes.size() && remaining > 0; index++) {
            CrimeRecord crime = crimes.get(index);
            if (!crime.offender().equals(offender) || !crime.villageId().equals(villageId) || crime.restituted()) continue;
            int cost = crime.type().severity();
            if (cost > remaining) continue;
            crimes.set(index, crime.withRestitution());
            remaining -= cost;
            restored += cost;
        }
        if (restored > 0) {
            player(offender).adjustReputation(restored);
            revision++;
        }
        return restored;
    }

    public void setMobProfileOverride(MobProfile override) {
        if (mobProfileOverride != override) {
            mobProfileOverride = override;
            revision++;
        }
    }

    public void clearMobProfileOverride() {
        setMobProfileOverride(null);
    }

    public List<String> audit() {
        List<String> findings = new ArrayList<>();
        if (dataVersion != CURRENT_DATA_VERSION) findings.add("data_version=" + dataVersion + " expected=" + CURRENT_DATA_VERSION);
        if (heatTier.atLeast(HeatTier.PIT_FIRED) && !milestones.contains(Milestone.PIT_KILN)) {
            findings.add("pit-fired heat tier lacks pit_kiln milestone");
        }
        if (heatTier.atLeast(HeatTier.CHARCOAL) && !milestones.contains(Milestone.CHARCOAL)) {
            findings.add("charcoal heat tier lacks charcoal milestone");
        }
        if (heatTier.atLeast(HeatTier.CONTROLLED_COPPER) && !milestones.contains(Milestone.COPPER_PROOF)) {
            findings.add("controlled-copper heat tier lacks copper_proof milestone");
        }
        return findings;
    }

    public List<String> repair() {
        List<String> actions = new ArrayList<>();
        if (dataVersion != CURRENT_DATA_VERSION) {
            dataVersion = CURRENT_DATA_VERSION;
            actions.add("normalized data version");
        }
        if (heatTier.atLeast(HeatTier.PIT_FIRED) && milestones.add(Milestone.PIT_KILN)) {
            actions.add("restored pit_kiln milestone implied by pit-fired heat tier");
        }
        if (heatTier.atLeast(HeatTier.CHARCOAL) && milestones.add(Milestone.CHARCOAL)) {
            actions.add("restored charcoal milestone implied by heat tier");
        }
        if (heatTier.atLeast(HeatTier.CONTROLLED_COPPER) && milestones.add(Milestone.COPPER_PROOF)) {
            actions.add("restored copper_proof milestone implied by controlled-copper heat tier");
        }
        if (!actions.isEmpty()) revision++;
        return actions;
    }

    public void setLoadedMetadata(int version, long loadedRevision) {
        dataVersion = version;
        revision = Math.max(0, loadedRevision);
    }
}
