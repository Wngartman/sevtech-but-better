package dev.sbb.core.state;

public enum ReputationBand {
    HOSTILE,
    WANTED,
    DISTRUSTED,
    OUTSIDER,
    GUEST,
    TRUSTED,
    ALLIED;

    public static ReputationBand fromPoints(int points) {
        if (points <= -80) return HOSTILE;
        if (points <= -40) return WANTED;
        if (points <= -10) return DISTRUSTED;
        if (points < 20) return OUTSIDER;
        if (points < 60) return GUEST;
        if (points < 100) return TRUSTED;
        return ALLIED;
    }
}
