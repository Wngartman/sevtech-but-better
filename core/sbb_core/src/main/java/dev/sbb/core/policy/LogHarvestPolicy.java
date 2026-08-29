package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;

/** Pure policy for the early, fail-closed log mining hooks. */
public final class LogHarvestPolicy {
    public static final long HINT_INTERVAL_TICKS = 30L;

    private LogHarvestPolicy() {}

    public static Decision evaluate(boolean minecraftLog, boolean admittedLog, boolean creative,
                                    boolean spectator, boolean debugBypass,
                                    CivilizationStage stage, ToolKind tool) {
        if ((!minecraftLog && !admittedLog) || creative || spectator || debugBypass) {
            return Decision.allow();
        }
        AccessDecision access = ProgressionPolicy.canBreakLog(stage, tool);
        if (access.allowed()) return Decision.allow();
        String hintKey = stage == CivilizationStage.PROLOGUE && tool == ToolKind.PRIMITIVE_AXE
                ? "message.sbb_core.logs.use_stump"
                : tool == ToolKind.VANILLA_OR_MODDED_AXE
                ? "message.sbb_core.logs.tool_locked"
                : "message.sbb_core.logs.need_cutting_tool";
        return new Decision(true, hintKey);
    }

    public static boolean shouldSendHint(long gameTime, Long previousHintTime) {
        return previousHintTime == null || gameTime < previousHintTime
                || gameTime - previousHintTime >= HINT_INTERVAL_TICKS;
    }

    public record Decision(boolean blocked, String hintTranslationKey) {
        private static Decision allow() {
            return new Decision(false, "");
        }
    }
}
