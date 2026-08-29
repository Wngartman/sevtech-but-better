package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.MobProfile;

public final class MobProfileDirector {
    private MobProfileDirector() {}

    public static MobProfile select(CivilizationStage stage, MobProfile testOverride) {
        if (testOverride != null) return testOverride;
        return stage.atLeast(CivilizationStage.SETTLEMENT)
                ? MobProfile.ORGANIZED_THREATS
                : MobProfile.EARLY_VULNERABILITY;
    }

    public static double zombieEquipmentChance(MobProfile profile) {
        return profile == MobProfile.ORGANIZED_THREATS ? 0.18D : 0.0D;
    }
}
