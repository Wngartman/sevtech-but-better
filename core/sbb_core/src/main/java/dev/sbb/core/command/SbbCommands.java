package dev.sbb.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.sbb.core.SbbCore;
import dev.sbb.core.manifest.ManifestManager;
import dev.sbb.core.manifest.ProgressionManifest;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.MobProfile;
import dev.sbb.core.state.SbbStateService;
import dev.sbb.core.state.SbbWorldData;
import dev.sbb.core.world.SpawnResourceAudit;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class SbbCommands {
    private SbbCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext) {
        dispatcher.register(Commands.literal("sbb")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("status").executes(SbbCommands::status))
                .then(Commands.literal("stage")
                        .then(Commands.literal("inspect").executes(SbbCommands::inspectStage))
                        .then(Commands.literal("grant")
                                .then(Commands.argument("stage", StringArgumentType.word()).executes(SbbCommands::grantStage))))
                .then(Commands.literal("audit").executes(SbbCommands::audit)
                        .then(Commands.literal("spawn").executes(SbbCommands::auditSpawn)))
                .then(Commands.literal("repair").executes(SbbCommands::repair))
                .then(Commands.literal("registry")
                        .then(Commands.literal("unclassified").executes(SbbCommands::unclassified)))
                .then(Commands.literal("mobprofile")
                        .then(Commands.literal("test")
                                .then(Commands.argument("profile", StringArgumentType.word()).executes(SbbCommands::testMobProfile)))));
    }

    private static int status(CommandContext<CommandSourceStack> context) {
        SbbWorldData data = SbbStateService.data(context.getSource().getServer());
        context.getSource().sendSuccess(() -> Component.literal("sbb_core " + SbbCore.VERSION
                + " | data v" + data.model().dataVersion()
                + " | revision " + data.model().revision()
                + " | stage " + data.model().stage().serializedName()
                + " | heat " + data.model().heatTier().serializedName()
                + " | milestones " + data.model().milestones().size()), false);
        return 1;
    }

    private static int inspectStage(CommandContext<CommandSourceStack> context) {
        var model = SbbStateService.model(context.getSource().getServer());
        context.getSource().sendSuccess(() -> Component.literal("Civilization authority=custom:sbb_core stage="
                + model.stage().serializedName() + " revision=" + model.revision()
                + " mob_profile=" + model.mobProfileOverride().map(MobProfile::id).orElse("automatic")), false);
        return model.stage().order();
    }

    private static int grantStage(CommandContext<CommandSourceStack> context) {
        String raw = StringArgumentType.getString(context, "stage");
        CivilizationStage stage = CivilizationStage.parse(raw).orElse(null);
        if (stage == null) {
            context.getSource().sendFailure(Component.literal("Unknown stage '" + raw + "'. Valid: prologue, settlement, metallurgy, mechanical, industrial, information, orbital, continuance"));
            return 0;
        }
        boolean changed = SbbStateService.grantStage(context.getSource().getServer(), stage);
        if (!changed) {
            context.getSource().sendFailure(Component.literal("Grant refused: stages are monotonic and current stage is already "
                    + SbbStateService.model(context.getSource().getServer()).stage().serializedName()));
            return 0;
        }
        SbbCore.LOGGER.warn("Operator {} used recovery/test stage grant -> {}", context.getSource().getTextName(), stage.serializedName());
        context.getSource().sendSuccess(() -> Component.literal("Granted shared stage " + stage.serializedName()
                + " (operator recovery/test action; normal progression is interaction-driven)."), true);
        return 1;
    }

    private static int audit(CommandContext<CommandSourceStack> context) {
        var model = SbbStateService.model(context.getSource().getServer());
        List<String> findings = new ArrayList<>(model.audit());
        findings.addAll(ManifestManager.current().validate());
        if (findings.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("Audit passed: saved-state invariants and progression manifest are consistent."), false);
            return 1;
        }
        findings.forEach(finding -> context.getSource().sendFailure(Component.literal("AUDIT: " + finding)));
        return 0;
    }

    private static int auditSpawn(CommandContext<CommandSourceStack> context) {
        var result = SpawnResourceAudit.scan(context.getSource().getServer().overworld(), 24);
        Component message = Component.literal(result.summary());
        if (result.passed()) context.getSource().sendSuccess(() -> message, false);
        else context.getSource().sendFailure(message);
        return result.passed() ? 1 : 0;
    }

    private static int repair(CommandContext<CommandSourceStack> context) {
        List<String> actions = SbbStateService.repair(context.getSource().getServer());
        if (actions.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("Repair made no changes."), false);
            return 1;
        }
        actions.forEach(action -> context.getSource().sendSuccess(() -> Component.literal("REPAIR: " + action), true));
        SbbCore.LOGGER.warn("Operator {} repaired progression state: {}", context.getSource().getTextName(), actions);
        return actions.size();
    }

    private static int unclassified(CommandContext<CommandSourceStack> context) {
        ProgressionManifest manifest = ManifestManager.current();
        List<String> boundaryUnlisted = new ArrayList<>();
        List<String> outsideBoundary = new ArrayList<>();
        List<String> futureDenied = new ArrayList<>();
        BuiltInRegistries.ITEM.keySet().forEach(id -> {
            var classification = manifest.classify(id.toString());
            classifyForReport("item " + id, classification.kind(), boundaryUnlisted, outsideBoundary, futureDenied);
        });
        BuiltInRegistries.BLOCK.keySet().forEach(id -> {
            var classification = manifest.classify(id.toString());
            classifyForReport("block " + id, classification.kind(), boundaryUnlisted, outsideBoundary, futureDenied);
        });
        sendRegistryCategory(context, "BOUNDARY_UNLISTED", boundaryUnlisted);
        sendRegistryCategory(context, "OUTSIDE_BOUNDARY_REPORT_ONLY", outsideBoundary);
        sendRegistryCategory(context, "FUTURE_NAMESPACE_DENIED", futureDenied);
        int total = boundaryUnlisted.size() + outsideBoundary.size() + futureDenied.size();
        context.getSource().sendSuccess(() -> Component.literal("Registry classification totals: boundary-unlisted="
                + boundaryUnlisted.size() + ", outside-boundary-report-only=" + outsideBoundary.size()
                + ", future-namespace-denied=" + futureDenied.size()
                + ". First 20 of each category shown; fallback remains report_only."), false);
        return total;
    }

    private static void classifyForReport(String id, ProgressionManifest.ClassificationKind kind,
                                          List<String> boundaryUnlisted, List<String> outsideBoundary,
                                          List<String> futureDenied) {
        switch (kind) {
            case CLASSIFIED_NAMESPACE_UNLISTED -> boundaryUnlisted.add(id);
            case OUTSIDE_BOUNDARY_REPORT -> outsideBoundary.add(id);
            case FUTURE_NAMESPACE_DENY -> futureDenied.add(id);
            case EXPLICIT_RULE -> { }
        }
    }

    private static void sendRegistryCategory(CommandContext<CommandSourceStack> context, String label, List<String> ids) {
        ids.stream().sorted().limit(20).forEach(id ->
                context.getSource().sendFailure(Component.literal(label + ": " + id)));
    }

    private static int testMobProfile(CommandContext<CommandSourceStack> context) {
        String raw = StringArgumentType.getString(context, "profile");
        SbbWorldData data = SbbStateService.data(context.getSource().getServer());
        if (raw.equalsIgnoreCase("off") || raw.equalsIgnoreCase("automatic")) {
            data.model().clearMobProfileOverride();
            data.changed();
            context.getSource().sendSuccess(() -> Component.literal("Mob profile test override cleared; automatic stage profile active."), true);
            return 1;
        }
        MobProfile profile = MobProfile.parse(raw).orElse(null);
        if (profile == null) {
            context.getSource().sendFailure(Component.literal("Unknown profile. Valid: early, settlement, early_vulnerability, organized_threats, off"));
            return 0;
        }
        data.model().setMobProfileOverride(profile);
        data.changed();
        SbbCore.LOGGER.warn("Operator {} set test mob profile override {}", context.getSource().getTextName(), profile.id());
        context.getSource().sendSuccess(() -> Component.literal("Mob profile override=" + profile.id() + "; new spawns use it without restart."), true);
        return 1;
    }
}
