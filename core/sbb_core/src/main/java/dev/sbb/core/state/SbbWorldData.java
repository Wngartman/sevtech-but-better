package dev.sbb.core.state;

import dev.sbb.core.SbbCore;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.Locale;
import java.util.UUID;

/** The sole persistent authority for shared civilization and prototype player/village state. */
public final class SbbWorldData extends SavedData {
    public static final String FILE_ID = "sbb_core_civilization";
    public static final Factory<SbbWorldData> FACTORY = new Factory<>(SbbWorldData::new, SbbWorldData::load);

    private final WorldStateModel model;

    public SbbWorldData() {
        this(new WorldStateModel());
    }

    private SbbWorldData(WorldStateModel model) {
        this.model = model;
    }

    public WorldStateModel model() {
        return model;
    }

    public void changed() {
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("sbb_data_version", WorldStateModel.CURRENT_DATA_VERSION);
        tag.putLong("revision", model.revision());
        tag.putString("civilization_stage", model.stage().serializedName());
        tag.putString("heat_tier", model.heatTier().serializedName());

        ListTag milestones = new ListTag();
        model.milestones().stream().map(Milestone::id).sorted().map(StringTag::valueOf).forEach(milestones::add);
        tag.put("milestones", milestones);

        ListTag teamMilestones = new ListTag();
        model.allTeamMilestones().entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(entry -> {
            CompoundTag teamTag = new CompoundTag();
            teamTag.putUUID("team_id", entry.getKey());
            ListTag completed = new ListTag();
            entry.getValue().stream().map(Milestone::id).sorted().map(StringTag::valueOf).forEach(completed::add);
            teamTag.put("milestones", completed);
            teamMilestones.add(teamTag);
        });
        tag.put("team_milestones", teamMilestones);

        ListTag archive = new ListTag();
        model.sharedArchive().stream().sorted().map(StringTag::valueOf).forEach(archive::add);
        tag.put("shared_archive", archive);

        ListTag hearths = new ListTag();
        model.authoredHearths().stream()
                .sorted(java.util.Comparator.comparing(HearthLocation::dimension)
                        .thenComparingInt(HearthLocation::x).thenComparingInt(HearthLocation::y).thenComparingInt(HearthLocation::z))
                .forEach(hearth -> {
                    CompoundTag hearthTag = new CompoundTag();
                    hearthTag.putString("dimension", hearth.dimension());
                    hearthTag.putInt("x", hearth.x());
                    hearthTag.putInt("y", hearth.y());
                    hearthTag.putInt("z", hearth.z());
                    hearths.add(hearthTag);
                });
        tag.put("authored_hearths", hearths);

        ListTag players = new ListTag();
        model.players().entrySet().stream().sorted(java.util.Map.Entry.comparingByKey()).forEach(entry -> {
            CompoundTag playerTag = new CompoundTag();
            playerTag.putUUID("uuid", entry.getKey());
            PlayerProfile profile = entry.getValue();
            playerTag.putInt("reputation", profile.reputationPoints());
            playerTag.putBoolean("join_grace_consumed", profile.joinGraceConsumed());
            playerTag.putInt("pending_authored_hearths", profile.pendingAuthoredHearthPlacements());
            ListTag expertise = new ListTag();
            profile.expertise().stream().map(Expertise::id).sorted().map(StringTag::valueOf).forEach(expertise::add);
            playerTag.put("expertise", expertise);
            ListTag observations = new ListTag();
            profile.observations().stream().sorted().map(StringTag::valueOf).forEach(observations::add);
            playerTag.put("observations", observations);
            players.add(playerTag);
        });
        tag.put("players", players);

        ListTag crimes = new ListTag();
        for (CrimeRecord crime : model.crimes()) {
            CompoundTag crimeTag = new CompoundTag();
            crimeTag.putUUID("offender", crime.offender());
            crimeTag.putString("village", crime.villageId());
            crimeTag.putString("type", crime.type().name().toLowerCase(Locale.ROOT));
            crimeTag.putLong("game_time", crime.gameTime());
            crimeTag.putBoolean("witnessed", crime.witnessed());
            crimeTag.putBoolean("restituted", crime.restituted());
            crimes.add(crimeTag);
        }
        tag.put("crimes", crimes);

        model.mobProfileOverride().ifPresent(profile -> tag.putString("mob_profile_override", profile.id()));
        return tag;
    }

    static SbbWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        WorldStateModel model = new WorldStateModel();
        int version = tag.contains("sbb_data_version", Tag.TAG_INT) ? tag.getInt("sbb_data_version") : 0;
        long revision = tag.getLong("revision");
        if (version == 0) {
            migrateVersionZero(tag, model);
            SbbCore.LOGGER.warn("Migrated legacy sbb_core world data from version 0 to {}", WorldStateModel.CURRENT_DATA_VERSION);
        } else {
            CivilizationStage.parse(tag.getString("civilization_stage")).ifPresent(model::forceStage);
            model.forceHeatTier(HeatTier.parseOrDefault(tag.getString("heat_tier"), HeatTier.OPEN_FIRE));
        }

        readStrings(tag.getList("milestones", Tag.TAG_STRING), value -> Milestone.parse(value).ifPresent(model::complete));
        ListTag teamMilestones = tag.getList("team_milestones", Tag.TAG_COMPOUND);
        for (int index = 0; index < teamMilestones.size(); index++) {
            CompoundTag teamTag = teamMilestones.getCompound(index);
            if (!teamTag.hasUUID("team_id")) {
                SbbCore.LOGGER.error("Skipping team milestone state without UUID at index {}", index);
                continue;
            }
            UUID teamId = teamTag.getUUID("team_id");
            readStrings(teamTag.getList("milestones", Tag.TAG_STRING), value ->
                    Milestone.parse(value).ifPresent(milestone -> model.putLoadedTeamMilestone(teamId, milestone)));
        }
        readStrings(tag.getList("shared_archive", Tag.TAG_STRING), model::publishArchiveEntry);
        if (version > 0 && version < 3 && !model.milestones().isEmpty()) {
            model.publishArchiveEntry("migration:v2_unscoped_milestones");
        }

        ListTag hearths = tag.getList("authored_hearths", Tag.TAG_COMPOUND);
        for (int index = 0; index < hearths.size(); index++) {
            CompoundTag hearthTag = hearths.getCompound(index);
            try {
                model.putLoadedAuthoredHearth(new HearthLocation(hearthTag.getString("dimension"),
                        hearthTag.getInt("x"), hearthTag.getInt("y"), hearthTag.getInt("z")));
            } catch (IllegalArgumentException invalidHearth) {
                SbbCore.LOGGER.error("Skipping invalid authored hearth at index {}", index, invalidHearth);
            }
        }

        ListTag players = tag.getList("players", Tag.TAG_COMPOUND);
        for (int index = 0; index < players.size(); index++) {
            CompoundTag playerTag = players.getCompound(index);
            if (!playerTag.hasUUID("uuid")) {
                SbbCore.LOGGER.error("Skipping player state without UUID at index {}", index);
                continue;
            }
            UUID id = playerTag.getUUID("uuid");
            PlayerProfile profile = new PlayerProfile();
            profile.setReputationPoints(playerTag.getInt("reputation"));
            profile.setJoinGraceConsumed(playerTag.getBoolean("join_grace_consumed"));
            profile.setPendingAuthoredHearthPlacements(playerTag.getInt("pending_authored_hearths"));
            readStrings(playerTag.getList("expertise", Tag.TAG_STRING), value -> Expertise.parse(value).ifPresent(profile::grantExpertise));
            readStrings(playerTag.getList("observations", Tag.TAG_STRING), profile::observe);
            model.putPlayer(id, profile);
        }

        ListTag crimes = tag.getList("crimes", Tag.TAG_COMPOUND);
        for (int index = 0; index < crimes.size(); index++) {
            CompoundTag crimeTag = crimes.getCompound(index);
            if (!crimeTag.hasUUID("offender")) continue;
            try {
                CrimeType type = CrimeType.valueOf(crimeTag.getString("type").toUpperCase(Locale.ROOT));
                model.putLoadedCrime(new CrimeRecord(crimeTag.getUUID("offender"), crimeTag.getString("village"), type,
                        crimeTag.getLong("game_time"), crimeTag.getBoolean("witnessed"), crimeTag.getBoolean("restituted")));
            } catch (IllegalArgumentException invalidCrime) {
                SbbCore.LOGGER.error("Skipping unknown persisted crime type '{}'", crimeTag.getString("type"));
            }
        }

        MobProfile.parse(tag.getString("mob_profile_override")).ifPresent(model::setMobProfileOverride);
        if (version > 0 && version < WorldStateModel.CURRENT_DATA_VERSION) {
            SbbCore.LOGGER.warn("Migrated sbb_core world data from version {} to {}", version, WorldStateModel.CURRENT_DATA_VERSION);
        }
        model.setLoadedMetadata(version <= WorldStateModel.CURRENT_DATA_VERSION
                ? WorldStateModel.CURRENT_DATA_VERSION : version, revision);
        if (version > WorldStateModel.CURRENT_DATA_VERSION) {
            SbbCore.LOGGER.error("World data version {} is newer than supported {}; audit and update sbb_core before repair",
                    version, WorldStateModel.CURRENT_DATA_VERSION);
        }
        return new SbbWorldData(model);
    }

    private static void migrateVersionZero(CompoundTag tag, WorldStateModel model) {
        String legacyStage = tag.contains("age", Tag.TAG_STRING) ? tag.getString("age") : tag.getString("civilization_stage");
        CivilizationStage.parse(legacyStage).ifPresent(model::forceStage);
        model.forceHeatTier(HeatTier.parseOrDefault(tag.getString("heat_tier"), HeatTier.OPEN_FIRE));
    }

    private static void readStrings(ListTag list, java.util.function.Consumer<String> consumer) {
        for (int index = 0; index < list.size(); index++) consumer.accept(list.getString(index));
    }
}
