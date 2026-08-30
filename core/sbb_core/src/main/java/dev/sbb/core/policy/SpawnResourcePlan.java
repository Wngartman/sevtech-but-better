package dev.sbb.core.policy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Deterministic, bounded candidate plan used by the non-destructive first-login spawn safety hook. */
public final class SpawnResourcePlan {
    public static final int MIN_RADIUS = 4;
    public static final int MAX_RADIUS = 24;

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
        List<Offset> offsets = new ArrayList<>((MAX_RADIUS * 2 + 1) * (MAX_RADIUS * 2 + 1));
        for (int radius = MIN_RADIUS; radius <= MAX_RADIUS; radius++) {
            List<Offset> ring = ring(radius);
            int phase = Math.floorMod(resource.ordinal() * 17, ring.size());
            for (int step = 0; step < ring.size(); step++) {
                offsets.add(ring.get((step + phase) % ring.size()));
            }
        }
        return List.copyOf(offsets);
    }

    private static List<Offset> ring(int radius) {
        List<Offset> ring = new ArrayList<>(radius * 8);
        for (int x = -radius; x <= radius; x++) ring.add(new Offset(x, -radius));
        for (int z = -radius + 1; z <= radius; z++) ring.add(new Offset(radius, z));
        for (int x = radius - 1; x >= -radius; x--) ring.add(new Offset(x, radius));
        for (int z = radius - 1; z > -radius; z--) ring.add(new Offset(-radius, z));
        return ring;
    }

    public record Offset(int x, int z) {
        public int chebyshevRadius() {
            return Math.max(Math.abs(x), Math.abs(z));
        }
    }
}
