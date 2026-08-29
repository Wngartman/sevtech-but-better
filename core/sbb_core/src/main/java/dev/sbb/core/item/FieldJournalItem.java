package dev.sbb.core.item;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.PlayerProfile;
import dev.sbb.core.state.SbbStateService;
import dev.sbb.core.state.WorldStateModel;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import vazkii.patchouli.api.PatchouliAPI;

import java.util.stream.Collectors;

/** Compact server-readable journal boundary; Patchouli may present the same state but never owns it. */
public final class FieldJournalItem extends Item {
    public FieldJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.READ_THE_LAND, serverPlayer);
            WorldStateModel world = SbbStateService.model(serverPlayer.server);
            PlayerProfile profile = SbbStateService.profile(serverPlayer.server, serverPlayer.getUUID());
            if (tryOpenPatchouli(serverPlayer)) {
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
            serverPlayer.sendSystemMessage(Component.literal("Field Journal — " + world.stage().serializedName())
                    .withStyle(ChatFormatting.GOLD));
            serverPlayer.sendSystemMessage(Component.literal("Heat: " + world.heatTier().serializedName()
                    + " | Shared discoveries: " + world.milestones().size()
                    + " | Archive notes: " + world.sharedArchive().size()));
            String expertise = profile.expertise().isEmpty() ? "none" : profile.expertise().stream()
                    .map(value -> value.id()).sorted().collect(Collectors.joining(", "));
            serverPlayer.sendSystemMessage(Component.literal("Personal expertise: " + expertise));
            if (!profile.observations().isEmpty()) {
                serverPlayer.sendSystemMessage(Component.literal("Latest observation: "
                        + profile.observations().stream().reduce((first, second) -> second).orElse("none")));
            }
            if (!world.sharedArchive().isEmpty()) {
                serverPlayer.sendSystemMessage(Component.literal("Shared archive: "
                        + world.sharedArchive().stream().sorted().collect(Collectors.joining(", "))));
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static boolean tryOpenPatchouli(ServerPlayer player) {
        if (!ModList.get().isLoaded("patchouli")) return false;
        try {
            PatchouliBridge.open(player);
            return true;
        } catch (LinkageError | RuntimeException integrationFailure) {
            SbbCore.LOGGER.error("Patchouli is loaded but the field journal bridge failed; using server-readable fallback",
                    integrationFailure);
            return false;
        }
    }

    /** Isolates optional API linkage so class loading remains safe when Patchouli is absent. */
    private static final class PatchouliBridge {
        private static final ResourceLocation FIELD_JOURNAL =
                ResourceLocation.fromNamespaceAndPath("sbb", "field_journal");

        private PatchouliBridge() {}

        private static void open(ServerPlayer player) {
            PatchouliAPI.get().openBookGUI(player, FIELD_JOURNAL);
        }
    }
}
