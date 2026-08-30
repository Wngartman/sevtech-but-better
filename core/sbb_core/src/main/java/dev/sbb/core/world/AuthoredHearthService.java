package dev.sbb.core.world;

import dev.sbb.core.policy.FireIgnitionPolicy;
import dev.sbb.core.state.HearthLocation;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Exact persisted hearth identity plus block-entity-local ignition provenance. */
public final class AuthoredHearthService {
    private static final String AUTHORED_MARKER = "sbb_core_authored_hearth";
    private static final String FRICTION_LIT_MARKER = "sbb_core_friction_lit";

    private AuthoredHearthService() {}

    public static HearthLocation location(ServerLevel level, BlockPos pos) {
        return new HearthLocation(level.dimension().location().toString(), pos.getX(), pos.getY(), pos.getZ());
    }

    public static boolean markAuthored(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockState(pos).getBlock() instanceof CampfireBlock)
                || !(level.getBlockEntity(pos) instanceof CampfireBlockEntity hearth)) return false;
        hearth.getPersistentData().putBoolean(AUTHORED_MARKER, true);
        hearth.getPersistentData().putBoolean(FRICTION_LIT_MARKER, false);
        hearth.setChanged();
        SbbStateService.addAuthoredHearth(level.getServer(), location(level, pos));
        return true;
    }

    public static boolean isAuthored(ServerLevel level, BlockPos pos) {
        return SbbStateService.model(level.getServer()).authoredHearths().contains(location(level, pos))
                && level.getBlockEntity(pos) instanceof CampfireBlockEntity hearth
                && hearth.getPersistentData().getBoolean(AUTHORED_MARKER);
    }

    public static boolean isFrictionLit(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return isAuthored(level, pos) && state.getBlock() instanceof CampfireBlock
                && state.getValue(CampfireBlock.LIT)
                && level.getBlockEntity(pos) instanceof CampfireBlockEntity hearth
                && hearth.getPersistentData().getBoolean(FRICTION_LIT_MARKER);
    }

    public static boolean markFrictionIgnition(ServerLevel level, BlockPos pos) {
        if (!isAuthored(level, pos) || !(level.getBlockEntity(pos) instanceof CampfireBlockEntity hearth)) return false;
        hearth.getPersistentData().putBoolean(FRICTION_LIT_MARKER, true);
        hearth.setChanged();
        return true;
    }

    /** Enforces alternate-ignition denial and clears authorization once a hearth is observed unlit. */
    public static boolean validateIgnition(ServerLevel level, BlockPos pos) {
        HearthLocation location = location(level, pos);
        if (!SbbStateService.model(level.getServer()).authoredHearths().contains(location)) return false;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CampfireBlock)
                || !(level.getBlockEntity(pos) instanceof CampfireBlockEntity hearth)
                || !hearth.getPersistentData().getBoolean(AUTHORED_MARKER)) {
            SbbStateService.removeAuthoredHearth(level.getServer(), location);
            return false;
        }
        boolean lit = state.getValue(CampfireBlock.LIT);
        boolean frictionProof = hearth.getPersistentData().getBoolean(FRICTION_LIT_MARKER);
        if (!lit) {
            if (frictionProof) {
                hearth.getPersistentData().putBoolean(FRICTION_LIT_MARKER, false);
                hearth.setChanged();
            }
            return false;
        }
        if (!FireIgnitionPolicy.mustExtinguish(true, true, frictionProof)) return false;
        CampfireBlock.dowse(null, level, pos, state);
        level.setBlock(pos, state.setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);
        level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.8F, 0.9F);
        return true;
    }

    public static boolean hasFrictionLitHearthNear(ServerLevel level, BlockPos origin, double radius) {
        double radiusSqr = radius * radius;
        String dimension = level.dimension().location().toString();
        for (HearthLocation hearth : SbbStateService.model(level.getServer()).authoredHearths()) {
            if (!dimension.equals(hearth.dimension())) continue;
            BlockPos pos = new BlockPos(hearth.x(), hearth.y(), hearth.z());
            if (pos.distSqr(origin) <= radiusSqr && isFrictionLit(level, pos)) return true;
        }
        return false;
    }
}
