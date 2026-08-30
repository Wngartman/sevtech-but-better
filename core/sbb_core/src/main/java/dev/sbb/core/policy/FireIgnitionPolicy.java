package dev.sbb.core.policy;

/** Pure authority contract for a tracked, player-authored hearth. */
public final class FireIgnitionPolicy {
    private FireIgnitionPolicy() {}

    public static AccessDecision canIgnite(boolean authoredHearth, boolean frictionFirestarter, boolean alreadyLit) {
        if (!authoredHearth) {
            return AccessDecision.deny("This firestarter only works on a campfire you assembled from the authored hearth recipe.");
        }
        if (alreadyLit) return AccessDecision.deny("The authored hearth is already lit.");
        if (!frictionFirestarter) {
            return AccessDecision.deny("Use the authored friction firestarter to light this hearth.");
        }
        return AccessDecision.allow();
    }

    /** A lit authored hearth without the block-entity ignition proof is an alternate-ignition bypass. */
    public static boolean mustExtinguish(boolean authoredHearth, boolean lit, boolean frictionIgnitionProof) {
        return authoredHearth && lit && !frictionIgnitionProof;
    }
}
