package dev.sbb.core.world;

import dev.sbb.core.policy.SpawnResourcePlan;
import dev.sbb.core.registry.SbbBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.EnumMap;
import java.util.Map;

/** Read-only, console-friendly evidence for repeated fresh-seed start audits. */
public final class SpawnResourceAudit {
    private SpawnResourceAudit() {}

    public static Result scan(ServerLevel level, int radius) {
        if (radius < 1 || radius > 128) throw new IllegalArgumentException("spawn audit radius must be 1..128");
        BlockPos spawn = level.getSharedSpawnPos();
        EnumMap<SpawnResourcePlan.Resource, Integer> counts = emptyCounts();
        EnumMap<SpawnResourcePlan.Resource, Integer> nearest = new EnumMap<>(SpawnResourcePlan.Resource.class);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int x = spawn.getX() + dx;
                int z = spawn.getZ() + dz;
                if (!level.hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z))) continue;
                int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int y = Math.max(level.getMinBuildHeight(), surfaceY - 2);
                     y <= Math.min(level.getMaxBuildHeight() - 1, surfaceY + 2); y++) {
                    SpawnResourcePlan.Resource resource = resourceFor(level.getBlockState(new BlockPos(x, y, z)).getBlock());
                    if (resource == null) continue;
                    counts.compute(resource, (ignored, count) -> count == null ? 1 : count + 1);
                    int distance = Math.max(Math.abs(dx), Math.abs(dz));
                    nearest.merge(resource, distance, Math::min);
                }
            }
        }
        return new Result(level.getSeed(), spawn.getX(), spawn.getY(), spawn.getZ(), radius, counts, nearest);
    }

    static EnumMap<SpawnResourcePlan.Resource, Integer> emptyCounts() {
        EnumMap<SpawnResourcePlan.Resource, Integer> counts = new EnumMap<>(SpawnResourcePlan.Resource.class);
        for (SpawnResourcePlan.Resource resource : SpawnResourcePlan.Resource.values()) counts.put(resource, 0);
        return counts;
    }

    private static SpawnResourcePlan.Resource resourceFor(Block block) {
        if (block == SbbBlocks.LOOSE_STONE.get()) return SpawnResourcePlan.Resource.LOOSE_STONE;
        if (block == SbbBlocks.LOOSE_FLINT.get()) return SpawnResourcePlan.Resource.LOOSE_FLINT;
        if (block == SbbBlocks.FALLEN_BRANCH.get()) return SpawnResourcePlan.Resource.FALLEN_BRANCH;
        if (block == SbbBlocks.FIBER_TUFT.get()) return SpawnResourcePlan.Resource.FIBER_TUFT;
        if (block == SbbBlocks.CLAY_LUMP.get()) return SpawnResourcePlan.Resource.CLAY_LUMP;
        return null;
    }

    public record Result(long seed, int spawnX, int spawnY, int spawnZ, int radius,
                         Map<SpawnResourcePlan.Resource, Integer> counts,
                         Map<SpawnResourcePlan.Resource, Integer> nearest) {
        public Result {
            counts = Map.copyOf(counts);
            nearest = Map.copyOf(nearest);
        }

        public boolean passed() {
            return SpawnResourcePlan.requiredResources().stream().allMatch(resource -> counts.getOrDefault(resource, 0) > 0);
        }

        public String summary() {
            StringBuilder result = new StringBuilder("SPAWN_AUDIT seed=").append(seed)
                    .append(" spawn=").append(spawnX).append(',').append(spawnY).append(',').append(spawnZ)
                    .append(" radius=").append(radius);
            for (SpawnResourcePlan.Resource resource : SpawnResourcePlan.Resource.values()) {
                result.append(' ').append(resource.name().toLowerCase()).append('=')
                        .append(counts.getOrDefault(resource, 0)).append('@')
                        .append(nearest.containsKey(resource) ? nearest.get(resource) : "missing");
            }
            return result.append(" finite_food=")
                    .append(counts.getOrDefault(SpawnResourcePlan.Resource.FIBER_TUFT, 0) > 0 ? "yes" : "no")
                    .append(" pass=").append(passed() ? "yes" : "no").toString();
        }
    }
}
