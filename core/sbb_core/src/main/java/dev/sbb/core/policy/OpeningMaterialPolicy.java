package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** Pure mapping from a completed item transfer to the opening material milestones it proves. */
public final class OpeningMaterialPolicy {
    private OpeningMaterialPolicy() {}

    public static Set<Milestone> pickupMilestones(boolean fallenBranch, boolean plantFiber, int pickedCount) {
        if (pickedCount <= 0) return Set.of();
        EnumSet<Milestone> milestones = EnumSet.noneOf(Milestone.class);
        if (fallenBranch) milestones.add(Milestone.FALLEN_WOOD);
        if (plantFiber) milestones.add(Milestone.FIBERS_OF_LIFE);
        return Collections.unmodifiableSet(milestones);
    }
}
