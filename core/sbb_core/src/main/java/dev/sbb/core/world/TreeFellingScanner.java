package dev.sbb.core.world;

import dev.sbb.core.policy.TreeFellingPolicy;
import dev.sbb.core.registry.SbbTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Creates a bounded snapshot of one canopied tree without loading chunks or chasing nearby structures. */
public final class TreeFellingScanner {
    private TreeFellingScanner() {}

    public static Optional<Plan> plan(ServerLevel level, BlockPos base) {
        if (!isLoaded(level, base) || !isProtectedLog(level.getBlockState(base))) return Optional.empty();
        boolean logBelow = isLoaded(level, base.below()) && isProtectedLog(level.getBlockState(base.below()));
        ArrayDeque<BlockPos> pending = new ArrayDeque<>();
        Set<Long> visited = new HashSet<>();
        List<BlockPos> logs = new ArrayList<>();
        pending.add(base.immutable());
        boolean canopy = false;
        boolean overflow = false;

        while (!pending.isEmpty()) {
            BlockPos current = pending.removeFirst();
            if (!withinBounds(base, current) || !visited.add(current.asLong()) || !isLoaded(level, current)) continue;
            if (!isProtectedLog(level.getBlockState(current))) continue;
            if (logs.size() == TreeFellingPolicy.MAX_TRUNK_PARTS) {
                overflow = true;
                break;
            }
            logs.add(current.immutable());
            canopy |= hasCanopyNeighbor(level, current);
            for (var direction : net.minecraft.core.Direction.values()) {
                BlockPos neighbor = current.relative(direction);
                if (withinBounds(base, neighbor) && !visited.contains(neighbor.asLong())) pending.addLast(neighbor);
            }
        }

        if (overflow || !TreeFellingPolicy.canStart(logBelow, logs.size(), canopy)) return Optional.empty();
        logs.sort(Comparator.comparingInt((BlockPos value) -> value.getY())
                .thenComparingInt(value -> value.getX()).thenComparingInt(value -> value.getZ()));
        List<FellingLogBlockEntity.StoredLog> stored = logs.stream()
                .map(pos -> new FellingLogBlockEntity.StoredLog(pos.subtract(base), level.getBlockState(pos)))
                .toList();
        return Optional.of(new Plan(stored, TreeFellingPolicy.requiredStrikes(stored.size())));
    }

    private static boolean withinBounds(BlockPos base, BlockPos candidate) {
        return candidate.getY() >= base.getY()
                && candidate.getY() <= base.getY() + TreeFellingPolicy.MAX_VERTICAL_REACH
                && Math.abs(candidate.getX() - base.getX()) <= TreeFellingPolicy.MAX_HORIZONTAL_RADIUS
                && Math.abs(candidate.getZ() - base.getZ()) <= TreeFellingPolicy.MAX_HORIZONTAL_RADIUS;
    }

    private static boolean hasCanopyNeighbor(ServerLevel level, BlockPos log) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    BlockPos neighbor = log.offset(x, y, z);
                    if (!isLoaded(level, neighbor)) continue;
                    BlockState state = level.getBlockState(neighbor);
                    if (state.is(BlockTags.LEAVES) || state.is(SbbTags.Blocks.ADMITTED_CANOPIES)) return true;
                }
            }
        }
        return false;
    }

    public static boolean isProtectedLog(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(SbbTags.Blocks.ADMITTED_LOGS);
    }

    private static boolean isLoaded(ServerLevel level, BlockPos pos) {
        return level.hasChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public record Plan(List<FellingLogBlockEntity.StoredLog> logs, int requiredStrikes) {
        public Plan {
            logs = List.copyOf(logs);
        }
    }
}
