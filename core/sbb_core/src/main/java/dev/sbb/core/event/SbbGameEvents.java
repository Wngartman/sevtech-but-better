package dev.sbb.core.event;

import dev.sbb.core.SbbCore;
import dev.sbb.core.command.SbbCommands;
import dev.sbb.core.manifest.ManifestAccessPolicy;
import dev.sbb.core.manifest.ManifestManager;
import dev.sbb.core.manifest.ProgressionManifestReloadListener;
import dev.sbb.core.policy.AccessDecision;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.policy.VanillaGate;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Set;

/**
 * Cross-mod leak protection and diagnostics.
 *
 * <p>Primitive mechanics intentionally do not live here. Focused provider mods own world debris,
 * knapping, fiber, campfires, felling, carcasses, livestock behavior, and village crime. The
 * evidence-only bridge in {@code integration} observes those mechanics.</p>
 */
@EventBusSubscriber(modid = SbbCore.MOD_ID)
public final class SbbGameEvents {
    private static final Set<Item> EARLY_TOOL_BYPASSES = Set.of(
            Items.WOODEN_AXE, Items.WOODEN_HOE, Items.WOODEN_PICKAXE, Items.WOODEN_SHOVEL, Items.WOODEN_SWORD,
            Items.STONE_AXE, Items.STONE_HOE, Items.STONE_PICKAXE, Items.STONE_SHOVEL, Items.STONE_SWORD
    );
    private static final Set<Item> EARLY_IRON_BYPASSES = Set.of(
            Items.IRON_INGOT, Items.IRON_NUGGET, Items.IRON_BLOCK, Items.RAW_IRON, Items.RAW_IRON_BLOCK,
            Items.SHIELD, Items.BUCKET, Items.WATER_BUCKET, Items.LAVA_BUCKET, Items.MILK_BUCKET,
            Items.POWDER_SNOW_BUCKET, Items.SHEARS, Items.FLINT_AND_STEEL, Items.IRON_AXE, Items.IRON_HOE,
            Items.IRON_PICKAXE, Items.IRON_SHOVEL, Items.IRON_SWORD, Items.IRON_HELMET,
            Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS
    );

    private SbbGameEvents() {}

    @SubscribeEvent
    public static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new ProgressionManifestReloadListener());
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        SbbCommands.register(event.getDispatcher(), event.getBuildContext());
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String id = BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock()).toString();
        AccessDecision decision = ManifestAccessPolicy.canUse(ManifestManager.current(), id,
                SbbStateService.model(player.server).stage());
        if (!decision.allowed()) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal(decision.reason()), true);
            SbbCore.LOGGER.warn("Denied future block placement player={} block={}",
                    player.getGameProfile().getName(), id);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        CivilizationStage stage = SbbStateService.model(player.server).stage();
        String blockId = BuiltInRegistries.BLOCK.getKey(event.getLevel().getBlockState(event.getPos()).getBlock()).toString();
        AccessDecision blockDecision = ManifestAccessPolicy.canUse(ManifestManager.current(), blockId, stage);
        if (!blockDecision.allowed()) {
            deny(event, player, blockDecision.reason());
            return;
        }
        String itemDenial = forbiddenItemReason(event.getItemStack(), player);
        if (itemDenial != null) {
            deny(event, player, itemDenial);
            return;
        }
        VanillaGate gate = gateForBlock(event.getLevel().getBlockState(event.getPos()).getBlock());
        if (gate == null) return;
        AccessDecision decision = ProgressionPolicy.canUseVanillaGate(stage,
                SbbStateService.model(player.server).heatTier(), gate);
        if (!decision.allowed()) deny(event, player, decision.reason());
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String denied = forbiddenItemReason(event.getItemStack(), player);
        if (denied == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        player.displayClientMessage(Component.literal(denied), true);
    }

    @SubscribeEvent
    public static void onPickupPre(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        String denied = forbiddenItemReason(event.getItemEntity().getItem(), player);
        if (denied == null) return;
        event.setCanPickup(TriState.FALSE);
        player.displayClientMessage(Component.literal(denied), true);
    }

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack output = event.getCrafting();
        String denied = forbiddenItemReason(output, player);
        if (denied == null) return;
        SbbCore.LOGGER.error("Blocked substitute recipe after craft player={} output={}",
                player.getGameProfile().getName(), output);
        if (quarantineStack(player, output.copy(), "crafted_output")) output.setCount(0);
        player.displayClientMessage(Component.literal(denied
                + " The intact output was moved to personal quarantine when space allowed."), false);
    }

    /** Metal from an early iron-golem kill remains a progression leak even though Thief owns response AI. */
    @SubscribeEvent
    public static void onIronGolemDrops(LivingDropsEvent event) {
        if (!BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType()).equals(
                net.minecraft.resources.ResourceLocation.withDefaultNamespace("iron_golem"))) return;
        var server = event.getEntity().level().getServer();
        if (server == null || SbbStateService.model(server).stage().atLeast(CivilizationStage.METALLURGY)) return;
        event.getDrops().removeIf(drop -> drop.getItem().is(Items.IRON_INGOT) || drop.getItem().is(Items.IRON_NUGGET));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0) {
            quarantineDeniedInventory(player);
        }
    }

    private static String forbiddenItemReason(ItemStack stack, ServerPlayer player) {
        if (stack.isEmpty()) return null;
        CivilizationStage stage = SbbStateService.model(player.server).stage();
        var heat = SbbStateService.model(player.server).heatTier();
        VanillaGate gate = null;
        if (stack.is(ItemTags.PLANKS)) gate = VanillaGate.PLANK_OBTAIN;
        else if (stack.is(Items.CRAFTING_TABLE)) gate = VanillaGate.CRAFTING_TABLE;
        else if (stack.is(Items.FURNACE)) gate = VanillaGate.FURNACE;
        else if (stack.is(Items.SMOKER)) gate = VanillaGate.SMOKER;
        else if (stack.is(Items.BLAST_FURNACE)) gate = VanillaGate.BLAST_FURNACE;
        if (gate != null) {
            AccessDecision decision = ProgressionPolicy.canUseVanillaGate(stage, heat, gate);
            if (!decision.allowed()) return decision.reason();
        }
        if (!stage.atLeast(CivilizationStage.METALLURGY) && EARLY_TOOL_BYPASSES.contains(stack.getItem())) {
            return ProgressionPolicy.canUseVanillaGate(stage, heat, VanillaGate.EARLY_TOOL).reason();
        }
        if (!stage.atLeast(CivilizationStage.METALLURGY) && EARLY_IRON_BYPASSES.contains(stack.getItem())) {
            VanillaGate critical = stack.is(Items.SHIELD) ? VanillaGate.SHIELD
                    : stack.getItem() == Items.BUCKET || stack.getItem() == Items.WATER_BUCKET
                    || stack.getItem() == Items.LAVA_BUCKET || stack.getItem() == Items.MILK_BUCKET
                    || stack.getItem() == Items.POWDER_SNOW_BUCKET ? VanillaGate.BUCKET : VanillaGate.EARLY_IRON;
            return ProgressionPolicy.canUseVanillaGate(stage, heat, critical).reason();
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        AccessDecision manifest = ManifestAccessPolicy.canUse(ManifestManager.current(), id, stage);
        return manifest.allowed() ? null : manifest.reason();
    }

    private static void quarantineDeniedInventory(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            String denied = forbiddenItemReason(stack, player);
            if (denied == null) continue;
            if (!quarantineStack(player, stack.copy(), "inventory_slot_" + slot)) {
                String warning = "quarantine_full:" + BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (SbbStateService.observe(player.server, player.getUUID(), warning)) {
                    player.sendSystemMessage(Component.literal("Personal quarantine is full; denied item "
                            + stack.getHoverName().getString() + " remains preserved but unusable."));
                }
                continue;
            }
            player.getInventory().setItem(slot, ItemStack.EMPTY);
            player.getInventory().setChanged();
        }
    }

    private static boolean quarantineStack(ServerPlayer player, ItemStack preserved, String source) {
        int emptySlot = -1;
        for (int slot = 0; slot < player.getEnderChestInventory().getContainerSize(); slot++) {
            if (player.getEnderChestInventory().getItem(slot).isEmpty()) {
                emptySlot = slot;
                break;
            }
        }
        if (emptySlot < 0) return false;
        player.getEnderChestInventory().setItem(emptySlot, preserved);
        player.getEnderChestInventory().setChanged();
        String itemId = BuiltInRegistries.ITEM.getKey(preserved.getItem()).toString();
        SbbStateService.observe(player.server, player.getUUID(), "quarantined:" + itemId);
        player.sendSystemMessage(Component.literal("Denied item moved intact to personal ender-storage quarantine: "
                + preserved.getCount() + "x " + preserved.getHoverName().getString() + "."));
        SbbCore.LOGGER.warn("Quarantined denied transfer player={} item={} count={} source={} quarantine_slot={}",
                player.getGameProfile().getName(), itemId, preserved.getCount(), source, emptySlot);
        return true;
    }

    private static VanillaGate gateForBlock(Block block) {
        if (block == Blocks.CRAFTING_TABLE) return VanillaGate.CRAFTING_TABLE;
        if (block == Blocks.FURNACE) return VanillaGate.FURNACE;
        if (block == Blocks.SMOKER) return VanillaGate.SMOKER;
        if (block == Blocks.BLAST_FURNACE) return VanillaGate.BLAST_FURNACE;
        return null;
    }

    private static void deny(PlayerInteractEvent.RightClickBlock event, ServerPlayer player, String reason) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        player.displayClientMessage(Component.literal(reason), true);
    }
}
