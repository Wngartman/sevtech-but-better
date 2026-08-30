package dev.sbb.core.world;

import dev.sbb.core.SbbCore;
import dev.sbb.core.policy.SpawnResourcePlan;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.state.SbbStateService;
import dev.sbb.core.state.SbbWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.EnumSet;
import java.util.List;

/** Adds one recoverable opening set near shared spawn without overwriting terrain or player blocks. */
public final class SpawnResourceSeeder {
    public static final String ARCHIVE_MARKER = "spawn_ground_resources_seeded_v2";

    private SpawnResourceSeeder() {}

    public static boolean ensure(MinecraftServer server) {
        SbbWorldData data = SbbStateService.data(server);
        if (data.model().sharedArchive().contains(ARCHIVE_MARKER)) return true;
        ServerLevel level = server.overworld();
        BlockPos spawn = level.getSharedSpawnPos();
        EnumSet<SpawnResourcePlan.Resource> available = EnumSet.noneOf(SpawnResourcePlan.Resource.class);
        for (SpawnResourcePlan.Resource resource : SpawnResourcePlan.Resource.values()) {
            if (ensureOne(level, spawn, resource, block(resource))) available.add(resource);
        }
        if (!available.containsAll(SpawnResourcePlan.requiredResources())) {
            SbbCore.LOGGER.warn("Spawn resource safety plan incomplete at {}: available={}", spawn, available);
            return false;
        }
        if (data.model().publishArchiveEntry(ARCHIVE_MARKER)) data.changed();
        SbbCore.LOGGER.info("Spawn resource safety plan established around {} resources={}", spawn, available);
        return true;
    }

    private static boolean ensureOne(ServerLevel level, BlockPos spawn, SpawnResourcePlan.Resource resource, Block block) {
        List<SpawnResourcePlan.Offset> candidates = SpawnResourcePlan.candidates(resource);
        for (SpawnResourcePlan.Offset offset : candidates) {
            BlockPos target = surfaceTarget(level, spawn, offset);
            if (target != null && level.getBlockState(target).is(block)) return true;
        }
        for (SpawnResourcePlan.Offset offset : candidates) {
            BlockPos target = surfaceTarget(level, spawn, offset);
            if (target == null) continue;
            if (!level.isEmptyBlock(target) || !level.getFluidState(target).isEmpty()) continue;
            if (!block.defaultBlockState().canSurvive(level, target)) continue;
            if (resource == SpawnResourcePlan.Resource.CLAY_LUMP && !isClaySite(level, target)) continue;
            if (level.setBlock(target, block.defaultBlockState(), Block.UPDATE_ALL)) return true;
        }
        return false;
    }

    @org.jetbrains.annotations.Nullable
    private static BlockPos surfaceTarget(ServerLevel level, BlockPos spawn, SpawnResourcePlan.Offset offset) {
        int x = spawn.getX() + offset.x();
        int z = spawn.getZ() + offset.z();
        if (!level.hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) return null;
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (y <= level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) return null;
        return new BlockPos(x, y, z);
    }

    private static boolean isClaySite(ServerLevel level, BlockPos target) {
        if (level.getBlockState(target.below()).is(Blocks.CLAY) || level.getBlockState(target.below()).is(Blocks.MUD)) {
            return true;
        }
        for (net.minecraft.core.Direction direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(target.relative(direction)).is(FluidTags.WATER)
                    || level.getFluidState(target.below().relative(direction)).is(FluidTags.WATER)) return true;
        }
        return false;
    }

    private static Block block(SpawnResourcePlan.Resource resource) {
        return switch (resource) {
            case LOOSE_STONE -> SbbBlocks.LOOSE_STONE.get();
            case LOOSE_FLINT -> SbbBlocks.LOOSE_FLINT.get();
            case FALLEN_BRANCH -> SbbBlocks.FALLEN_BRANCH.get();
            case FIBER_TUFT -> SbbBlocks.FIBER_TUFT.get();
            case CLAY_LUMP -> SbbBlocks.CLAY_LUMP.get();
        };
    }
}
