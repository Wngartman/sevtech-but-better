package dev.sbb.core.policy;

/** Pure bounded join-in-progress safety rule for the settlement mob-profile transition. */
public final class MobSpawnGracePolicy {
    public static final long GRACE_TICKS = 20L * 60L * 5L;
    public static final double RADIUS = 32.0D;
    public static final double RADIUS_SQUARED = RADIUS * RADIUS;

    private MobSpawnGracePolicy() {}

    public static boolean suppressOrganizedEquipment(long currentGameTime, long loginGameTime, double distanceSquared) {
        long elapsed = currentGameTime - loginGameTime;
        return elapsed >= 0 && elapsed < GRACE_TICKS && distanceSquared <= RADIUS_SQUARED;
    }
}
