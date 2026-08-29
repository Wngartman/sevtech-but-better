package dev.sbb.core.state;

import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

public final class PlayerProfile {
    private final EnumSet<Expertise> expertise = EnumSet.noneOf(Expertise.class);
    private final Set<String> observations = new LinkedHashSet<>();
    private int reputationPoints;
    private boolean joinGraceConsumed;
    private int pendingAuthoredHearthPlacements;

    public Set<Expertise> expertise() {
        return Collections.unmodifiableSet(expertise);
    }

    public boolean grantExpertise(Expertise value) {
        return expertise.add(value);
    }

    public boolean hasExpertise(Expertise value) {
        return expertise.contains(value);
    }

    public Set<String> observations() {
        return Collections.unmodifiableSet(observations);
    }

    public boolean observe(String entry) {
        return observations.add(entry);
    }

    public boolean forgetObservation(String entry) {
        return observations.remove(entry);
    }

    public int reputationPoints() {
        return reputationPoints;
    }

    public ReputationBand reputationBand() {
        return ReputationBand.fromPoints(reputationPoints);
    }

    public void setReputationPoints(int reputationPoints) {
        this.reputationPoints = Math.clamp(reputationPoints, -100, 120);
    }

    public void adjustReputation(int delta) {
        setReputationPoints(reputationPoints + delta);
    }

    public boolean joinGraceConsumed() {
        return joinGraceConsumed;
    }

    public boolean consumeJoinGrace() {
        if (joinGraceConsumed) return false;
        joinGraceConsumed = true;
        return true;
    }

    public void setJoinGraceConsumed(boolean consumed) {
        joinGraceConsumed = consumed;
    }

    public int pendingAuthoredHearthPlacements() {
        return pendingAuthoredHearthPlacements;
    }

    public boolean recordAuthoredHearthCraft() {
        if (pendingAuthoredHearthPlacements >= 64) return false;
        pendingAuthoredHearthPlacements++;
        return true;
    }

    public boolean consumeAuthoredHearthPlacement() {
        if (pendingAuthoredHearthPlacements <= 0) return false;
        pendingAuthoredHearthPlacements--;
        return true;
    }

    public void setPendingAuthoredHearthPlacements(int count) {
        pendingAuthoredHearthPlacements = Math.clamp(count, 0, 64);
    }
}
