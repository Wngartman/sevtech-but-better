package dev.sbb.core.policy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Deterministic, bounded candidate plan used by the non-destructive first-login spawn safety hook. */
public final class SpawnResourcePlan {
    private static final int[][] DIRECTIONS = {
            {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}
    };

    public enum Resource {
        LOOSE_STONE(true),
        LOOSE_FLINT(true),
        FALLEN_BRANCH(true),
        FIBER_TUFT(true),
        CLAY_LUMP(false);

        private final boolean requiredForSpawnSafety;

        Resource(boolean requiredForSpawnSafety) {
            this.requiredForSpawnSafety = requiredForSpawnSafety;
        }

        public boolean requiredForSpawnSafety() {
            return requiredForSpawnSafety;
        }
    }

    private SpawnResourcePlan() {}

    public static Set<Resource> requiredResources() {
        return Collections.unmodifiableSet(EnumSet.of(Resource.LOOSE_STONE, Resource.LOOSE_FLINT,
                Resource.FALLEN_BRANCH, Resource.FIBER_TUFT));
    }

    public static List<Offset> candidates(Resource resource) {
        List<Offset> offsets = new ArrayList<>(64);
        int phase = resource.ordinal() * 3;
        for (int radius = 4; radius <= 18; radius += 2) {
            for (int step = 0; step < DIRECTIONS.length; step++) {
                int[] direction = DIRECTIONS[(step + phase) % DIRECTIONS.length];
                offsets.add(new Offset(direction[0] * radius, direction[1] * radius));
            }
        }
        return List.copyOf(offsets);
    }

    public record Offset(int x, int z) {
        public int chebyshevRadius() {
            return Math.max(Math.abs(x), Math.abs(z));
        }
    }
}
