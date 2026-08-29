package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;

import java.util.Set;

/** Side-effect-free authority policy shared by events, commands, tests, and adapters. */
public final class ProgressionPolicy {
    private ProgressionPolicy() {}

    public static AccessDecision canBreakLog(CivilizationStage stage, ToolKind tool) {
        if (stage == CivilizationStage.PROLOGUE) {
            return AccessDecision.deny("Logs must be worked into a stump with a primitive axe during the prologue.");
        }
        if (!stage.atLeast(CivilizationStage.METALLURGY) && tool == ToolKind.VANILLA_OR_MODDED_AXE) {
            return AccessDecision.deny("Vanilla and substitute axes remain unavailable through the settlement slice.");
        }
        if (tool == ToolKind.EMPTY_HAND || tool == ToolKind.OTHER) {
            return AccessDecision.deny("A suitable axe is required for deliberate wood processing.");
        }
        return AccessDecision.allow();
    }

    public static AccessDecision canUseVanillaGate(CivilizationStage stage, HeatTier heatTier, VanillaGate gate) {
        return switch (gate) {
            case DIRECT_LOG_BREAK -> stage.atLeast(CivilizationStage.SETTLEMENT)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Direct log harvesting is unavailable; shape the log at a stump.");
            case PLANK_OBTAIN, CRAFTING_TABLE -> stage.atLeast(CivilizationStage.SETTLEMENT)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Milled boards and the crafting table unlock with stable settlement.");
            case FURNACE, SMOKER, BLAST_FURNACE -> stage.atLeast(CivilizationStage.METALLURGY)
                    && heatTier.atLeast(HeatTier.CONTROLLED_COPPER)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Masonry furnaces require controlled high heat.");
            case PROPER_BED -> stage.atLeast(CivilizationStage.SETTLEMENT) && heatTier.atLeast(HeatTier.CHARCOAL)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("A bedroll can set spawn, but night skipping requires settlement and a proven charcoal hearth.");
            case RAW_ANIMAL_DROP -> AccessDecision.deny("Animals yield carcasses that must be processed with a cutting edge.");
            case EARLY_TOOL -> stage.atLeast(CivilizationStage.METALLURGY)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Vanilla wooden and stone tools remain unavailable through the settlement slice.");
            case SHIELD, BUCKET, EARLY_IRON -> stage.atLeast(CivilizationStage.METALLURGY)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Ironworking, buckets, and shields require the metallurgy stage.");
        };
    }

    public static AccessDecision canMakeCopperProof(HeatTier heatTier, boolean hasCharcoal, boolean hasFiredCrucible) {
        if (!heatTier.atLeast(HeatTier.CHARCOAL)) {
            return AccessDecision.deny("The pit has not demonstrated charcoal heat.");
        }
        if (!hasCharcoal) {
            return AccessDecision.deny("A charcoal charge is required for the copper proof.");
        }
        if (!hasFiredCrucible) {
            return AccessDecision.deny("A pit-fired crucible is required and remains reusable after the proof.");
        }
        return AccessDecision.allow();
    }

    public static AccessDecision canCompleteMilestone(Milestone requested, Set<Milestone> completed,
                                                       boolean protectedHearthPlaced) {
        AccessDecision causal = MilestoneDependencyPolicy.canComplete(requested, completed);
        if (!causal.allowed()) return causal;
        if (requested != Milestone.FIRST_COOKED_MEAL) return AccessDecision.allow();
        if (!completed.contains(Milestone.CUTTING_EDGE)) {
            return AccessDecision.deny("Shape a cutting edge before the first cooked-meal milestone can advance.");
        }
        if (!protectedHearthPlaced) {
            return AccessDecision.deny("Craft and place the protected hearth before the first cooked-meal milestone can advance.");
        }
        return AccessDecision.allow();
    }

    public static AccessDecision canUseProperBed(CivilizationStage stage, HeatTier heatTier,
                                                  boolean authoredBedCrafted) {
        AccessDecision base = canUseVanillaGate(stage, heatTier, VanillaGate.PROPER_BED);
        if (!base.allowed()) return base;
        return authoredBedCrafted
                ? AccessDecision.allow()
                : AccessDecision.deny("Craft the authored proper bed from three bedrolls and three oak planks before any bed can skip time.");
    }
}
