package dev.sbb.core.policy;

/** Bounded, provocation-only reactions for otherwise-passive early livestock. */
public final class ReactiveLivestockPolicy {
    public static final int DEFENSE_TICKS = 20 * 5;
    public static final int ATTACK_COOLDOWN_TICKS = 20;
    public static final double HERD_RADIUS = 10.0D;
    public static final int MAX_REACTORS = 8;

    private ReactiveLivestockPolicy() {}

    public static Reaction reaction(Species species, boolean adult, boolean sameHerd,
                                    boolean youngNearby, boolean directVictim, boolean playerProvoked) {
        if (!playerProvoked || species == Species.OTHER) return Reaction.NONE;
        return switch (species) {
            case COW, PIG -> adult && (sameHerd || youngNearby)
                    ? Reaction.TEMPORARY_DEFENSE : Reaction.FLEE;
            case SHEEP -> adult && directVictim && youngNearby
                    ? Reaction.LIMITED_DEFENSE : Reaction.FLEE;
            case CHICKEN -> Reaction.WEAK_SCATTER;
            case RABBIT -> Reaction.FLEE;
            case OTHER -> Reaction.NONE;
        };
    }

    public static boolean active(long gameTime, long expiresAt) {
        return gameTime < expiresAt;
    }

    public enum Species { COW, PIG, SHEEP, CHICKEN, RABBIT, OTHER }

    public enum Reaction { TEMPORARY_DEFENSE, LIMITED_DEFENSE, WEAK_SCATTER, FLEE, NONE }
}
