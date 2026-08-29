package dev.sbb.core.policy;

import dev.sbb.core.state.CrimeType;
import dev.sbb.core.state.ReputationBand;

public final class VillageLawPolicy {
    private VillageLawPolicy() {}

    public enum TradeAccess {
        NORMAL,
        WARY,
        REFUSED
    }

    public enum Response {
        PUBLIC_ACCESS,
        WARNING_AND_CANCEL,
        RECORD_WITNESSED_CRIME,
        HOSTILE_RESPONSE
    }

    public static Response responseFor(ReputationBand reputation, CrimeType attemptedCrime, boolean witnessed) {
        if (reputation == ReputationBand.HOSTILE) return Response.HOSTILE_RESPONSE;
        if (!witnessed) return Response.WARNING_AND_CANCEL;
        if (attemptedCrime == CrimeType.TRESPASS && reputation.ordinal() >= ReputationBand.GUEST.ordinal()) {
            return Response.PUBLIC_ACCESS;
        }
        return Response.RECORD_WITNESSED_CRIME;
    }

    public static int restitutionCost(CrimeType crime) {
        return crime.severity();
    }

    /** Keeps minor reputation debt visible while reserving refusal for wanted/hostile offenders. */
    public static TradeAccess tradeAccess(int reputationPoints) {
        if (reputationPoints <= -40) return TradeAccess.REFUSED;
        if (reputationPoints < 0) return TradeAccess.WARY;
        return TradeAccess.NORMAL;
    }

    public static boolean alertsGolem(CrimeType crime) {
        return crime.severity() >= CrimeType.LIVESTOCK_HARM.severity();
    }

    public static int golemAngerTicks(CrimeType crime) {
        return Math.clamp(crime.severity() * 20, 200, 1_200);
    }

    /** Restitution shortens existing anger proportionally; clearing the debt clears the prototype alert. */
    public static int golemAngerTicksAfterRestitution(int reputationPoints) {
        if (reputationPoints >= 0) return 0;
        return Math.clamp(-reputationPoints * 10, 100, 800);
    }
}
