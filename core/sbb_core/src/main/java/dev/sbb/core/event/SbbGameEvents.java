package dev.sbb.core.event;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.command.SbbCommands;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.item.PlayerMilestoneGate;
import dev.sbb.core.manifest.ManifestAccessPolicy;
import dev.sbb.core.manifest.ManifestManager;
import dev.sbb.core.manifest.ProgressionManifestReloadListener;
import dev.sbb.core.policy.AccessDecision;
import dev.sbb.core.policy.AuthoredCraftPolicy;
import dev.sbb.core.policy.FireIgnitionPolicy;
import dev.sbb.core.policy.FoodEvidencePolicy;
import dev.sbb.core.policy.LogHarvestPolicy;
import dev.sbb.core.policy.MobProfileDirector;
import dev.sbb.core.policy.NightWatchPolicy;
import dev.sbb.core.policy.MobSpawnGracePolicy;
import dev.sbb.core.policy.OpeningMaterialPolicy;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.policy.ReactiveLivestockPolicy;
import dev.sbb.core.policy.ShelterPolicy;
import dev.sbb.core.policy.ToolKind;
import dev.sbb.core.policy.VanillaGate;
import dev.sbb.core.policy.VillageLawPolicy;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.registry.SbbEffects;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.registry.SbbTags;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.CrimeRecord;
import dev.sbb.core.state.CrimeType;
import dev.sbb.core.state.Expertise;
import dev.sbb.core.state.HearthLocation;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.MobProfile;
import dev.sbb.core.state.PlayerProfile;
import dev.sbb.core.state.SbbStateService;
import dev.sbb.core.state.SbbWorldData;
import dev.sbb.core.world.FishTrapBlockEntity;
import dev.sbb.core.world.AuthoredHearthService;
import dev.sbb.core.world.PitKilnBlockEntity;
import dev.sbb.core.world.SpawnResourceSeeder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.TickTask;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Container;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FurnaceBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.SleepFinishedTimeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = SbbCore.MOD_ID)
public final class SbbGameEvents {
    private static final Set<Item> EARLY_TOOL_BYPASSES = Set.of(
            Items.WOODEN_AXE, Items.WOODEN_HOE, Items.WOODEN_PICKAXE, Items.WOODEN_SHOVEL, Items.WOODEN_SWORD,
            Items.STONE_AXE, Items.STONE_HOE, Items.STONE_PICKAXE, Items.STONE_SHOVEL, Items.STONE_SWORD
    );
    private static final Set<Item> EARLY_IRON_BYPASSES = Set.of(
            Items.IRON_INGOT, Items.IRON_NUGGET, Items.IRON_BLOCK, Items.RAW_IRON, Items.RAW_IRON_BLOCK,
            Items.SHIELD, Items.BUCKET, Items.WATER_BUCKET, Items.LAVA_BUCKET, Items.MILK_BUCKET, Items.POWDER_SNOW_BUCKET,
            Items.SHEARS, Items.FLINT_AND_STEEL, Items.IRON_AXE, Items.IRON_HOE, Items.IRON_PICKAXE,
            Items.IRON_SHOVEL, Items.IRON_SWORD, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS
    );
    private static final Set<Block> VILLAGE_WORKSTATIONS = Set.of(
            Blocks.COMPOSTER, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.CARTOGRAPHY_TABLE,
            Blocks.BREWING_STAND, Blocks.CAULDRON, Blocks.BARREL, Blocks.FLETCHING_TABLE,
            Blocks.LECTERN, Blocks.STONECUTTER, Blocks.GRINDSTONE, Blocks.LOOM, Blocks.SMITHING_TABLE
    );
    private static final Map<UUID, NightWatchPolicy.Watch> NIGHT_WATCHES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> JOIN_GAME_TIMES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LOG_HINT_TIMES = new ConcurrentHashMap<>();
    private static final Map<UUID, HerdDefense> HERD_DEFENSES = new ConcurrentHashMap<>();
    private static final String QUEST_BOOK_OBSERVATION = "received_ftbquests_book_v1";
    private static final String FISH_TRAP_OBSERVATION_PREFIX = "fish_trap_service_";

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
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer player)) return;
        if (event.getState().is(Blocks.CAMPFIRE)) {
            SbbStateService.removeAuthoredHearth(player.server, AuthoredHearthService.location(level, event.getPos()));
        }
        if (isProtectedLog(event.getState())) {
            LogHarvestPolicy.Decision decision = logDecision(player, event.getState());
            if (decision.blocked()) {
                event.setCanceled(true);
                showLogHint(player, decision);
                return;
            }
        }
        if (isVillageProperty(event.getState()) && findWitness(level, event.getPos(), player) != null) {
            recordVillageCrime(player, event.getPos(), CrimeType.PROPERTY_DAMAGE);
        }
    }

    /**
     * Converts ordinary gatherable vegetation into the same fiber used by ground tufts. LOWEST
     * priority prevents a canceled protection/gating event from producing a free duplicate drop.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onFiberPlantBreak(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)
                || event.getPlayer().isCreative() || event.getPlayer().isSpectator()
                || !event.getState().is(SbbTags.Blocks.FIBER_PLANTS)) return;
        Block.popResource(level, event.getPos(), new ItemStack(SbbItems.PLANT_FIBER.get()));
    }

    @SubscribeEvent
    public static void onLogBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!isProtectedLog(event.getState())) return;
        if (logDecision(event.getEntity(), event.getState()).blocked()) {
            event.setNewSpeed(0.0F);
        }
    }

    @SubscribeEvent
    public static void onLogHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (!isProtectedLog(event.getTargetBlock())) return;
        if (logDecision(event.getEntity(), event.getTargetBlock()).blocked()) {
            event.setCanHarvest(false);
        }
    }

    @SubscribeEvent
    public static void onLeftClickLog(PlayerInteractEvent.LeftClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!isProtectedLog(state) || event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.ABORT) return;
        LogHarvestPolicy.Decision decision = logDecision(event.getEntity(), state);
        if (!decision.blocked()) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) {
            player.serverLevel().destroyBlockProgress(player.getId(), event.getPos(), -1);
            player.connection.send(new ClientboundBlockUpdatePacket(event.getPos(), state));
            if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) showLogHint(player, decision);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player)) return;
        String id = BuiltInRegistries.BLOCK.getKey(event.getPlacedBlock().getBlock()).toString();
        AccessDecision decision = ManifestAccessPolicy.canUse(ManifestManager.current(), id, SbbStateService.model(player.server).stage());
        if (!decision.allowed()) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal(decision.reason()), true);
            SbbCore.LOGGER.warn("Denied future block placement player={} block={}", player.getGameProfile().getName(), id);
            return;
        }
        if (event.getPlacedBlock().is(Blocks.CAMPFIRE)) {
            BlockPos placedAt = event.getPos().immutable();
            UUID actorId = player.getUUID();
            String actorName = player.getGameProfile().getName();
            if (SbbStateService.profile(player.server, actorId).pendingAuthoredHearthPlacements() > 0
                    && event.getPlacedBlock().getValue(CampfireBlock.LIT)) {
                level.setBlock(placedAt, event.getPlacedBlock().setValue(CampfireBlock.LIT, false), Block.UPDATE_ALL);
            }
            player.server.tell(new TickTask(player.server.getTickCount() + 1,
                    () -> registerAuthoredHearthPlacement(level, placedAt, actorId, actorName)));
        } else if (event.getPlacedBlock().is(SbbBlocks.WOVEN_BASKET.get())) {
            SbbMilestones.complete(player.server, Milestone.WOVEN_STORAGE, player);
        } else if (event.getPlacedBlock().is(SbbBlocks.PIT_KILN.get())) {
            SbbMilestones.complete(player.server, Milestone.PIT_KILN_BUILT, player);
        } else if (event.getPlacedBlock().is(SbbBlocks.HIGH_HEAT_KILN.get())) {
            SbbMilestones.complete(player.server, Milestone.HIGH_HEAT_KILN, player);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        ItemStack held = event.getItemStack();
        CivilizationStage stage = SbbStateService.model(player.server).stage();

        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        AccessDecision blockDecision = ManifestAccessPolicy.canUse(ManifestManager.current(), blockId, stage);
        if (!blockDecision.allowed()) {
            deny(event, player, blockDecision.reason());
            return;
        }
        if (!held.isEmpty()) {
            String itemId = BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
            AccessDecision itemDecision = ManifestAccessPolicy.canUse(ManifestManager.current(), itemId, stage);
            if (!itemDecision.allowed()) {
                deny(event, player, itemDecision.reason());
                return;
            }
            String criticalDenial = forbiddenPickupReason(held, stage, SbbStateService.model(player.server).heatTier());
            if (criticalDenial != null) {
                deny(event, player, criticalDenial);
                return;
            }
        }

        if (state.getBlock() instanceof CampfireBlock && AuthoredHearthService.isAuthored(level, pos)
                && !state.getValue(CampfireBlock.LIT)) {
            if (held.is(SbbItems.FIRESTARTER.get())) return;
            if (held.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.FIRESTARTER_LIGHT)) {
                deny(event, player, FireIgnitionPolicy.canIgnite(true, false, false).reason());
                return;
            }
        }

        if (handleProcessBlock(event, player, level, pos, state, held)) return;
        if (handleVillageBell(event, player, level, pos, state, held)) return;

        VanillaGate gate = gateForBlock(state.getBlock());
        if (gate != null) {
            AccessDecision decision = ProgressionPolicy.canUseVanillaGate(stage, SbbStateService.model(player.server).heatTier(), gate);
            if (!decision.allowed()) {
                deny(event, player, decision.reason());
                return;
            }
        }

        maybeDiscoverRuin(player, level, pos, state);
        if (isVillageProperty(state) && findWitness(level, pos, player) != null) {
            SbbMilestones.complete(player.server, Milestone.VILLAGE_CONTACT, player);
            CrimeType type = state.getBlock() instanceof BedBlock ? CrimeType.BED_MISUSE
                    : state.getBlock() instanceof CropBlock ? CrimeType.CROP_THEFT : CrimeType.CONTAINER_THEFT;
            recordVillageCrime(player, pos, type);
            player.displayClientMessage(Component.translatable("message.sbb_core.village.witnessed"), true);
        }
    }

    @SubscribeEvent
    public static void onVillagerContact(PlayerInteractEvent.EntityInteract event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof Villager villager
                && player.serverLevel().isVillage(villager.blockPosition())) {
            SbbMilestones.complete(player.server, Milestone.VILLAGE_CONTACT, player);
            VillageLawPolicy.TradeAccess access = VillageLawPolicy.tradeAccess(
                    SbbStateService.profile(player.server, player.getUUID()).reputationPoints());
            if (access == VillageLawPolicy.TradeAccess.REFUSED) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                player.displayClientMessage(Component.translatable("message.sbb_core.village.trade_refused"), true);
            } else if (access == VillageLawPolicy.TradeAccess.WARY) {
                player.displayClientMessage(Component.translatable("message.sbb_core.village.trade_wary"), true);
            }
        }
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String denied = forbiddenPickupReason(event.getItemStack(), SbbStateService.model(player.server).stage(),
                SbbStateService.model(player.server).heatTier());
        if (denied != null) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.FAIL);
            player.displayClientMessage(Component.literal(denied), true);
        }
    }

    @SubscribeEvent
    public static void onCanSleep(CanPlayerSleepEvent event) {
        ServerPlayer player = event.getEntity();
        if (!(event.getState().getBlock() instanceof BedBlock)) return;
        var world = SbbStateService.model(player.server);
        AccessDecision decision = ProgressionPolicy.canUseProperBed(world.stage(), world.heatTier(),
                world.sharedArchive().contains("proper_bed_crafted"));
        if (decision.allowed()) decision = PlayerMilestoneGate.canComplete(player, Milestone.PROPER_BED);
        if (!decision.allowed()) {
            event.setProblem(Player.BedSleepingProblem.OTHER_PROBLEM);
            player.displayClientMessage(Component.literal(decision.reason()), true);
        } else {
            SbbMilestones.complete(player.server, Milestone.PROPER_BED, player);
        }
    }

    @SubscribeEvent
    public static void onProperNightSkipped(SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        level.players().stream().filter(Player::isSleeping).findFirst()
                .ifPresent(player -> SbbMilestones.complete(level.getServer(), Milestone.PROPER_BED, player));
    }

    @SubscribeEvent
    public static void onPickupPre(ItemEntityPickupEvent.Pre event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getItemEntity().getItem();
        String denied = forbiddenPickupReason(stack, SbbStateService.model(player.server).stage(), SbbStateService.model(player.server).heatTier());
        if (denied != null) {
            event.setCanPickup(TriState.FALSE);
            player.displayClientMessage(Component.literal(denied), true);
        }
    }

    @SubscribeEvent
    public static void onPickupPost(ItemEntityPickupEvent.Post event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack original = event.getOriginalStack();
        ItemStack current = event.getCurrentStack();
        String originalId = BuiltInRegistries.ITEM.getKey(original.getItem()).toString();
        String currentId = current.isEmpty() ? "minecraft:air"
                : BuiltInRegistries.ITEM.getKey(current.getItem()).toString();
        int picked = FoodEvidencePolicy.admittedPickedCount("sbb_core:raw_cut_meat", originalId,
                original.getCount(), currentId, current.getCount());
        if (picked > 0) {
            SbbMilestones.complete(player.server, Milestone.FOOD_FROM_HUNT, player);
        }
        int openingMaterialPicked = original.getCount()
                - (!current.isEmpty() && current.is(original.getItem()) ? current.getCount() : 0);
        for (Milestone milestone : OpeningMaterialPolicy.pickupMilestones(
                original.is(SbbTags.Items.FALLEN_BRANCHES),
                original.is(SbbTags.Items.PLANT_FIBERS), openingMaterialPicked)) {
            SbbMilestones.complete(player.server, milestone, player);
        }
    }

    @SubscribeEvent
    public static void onFinishedUsingItem(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (isAuthoredCookedMeal(event.getItem())) {
            SbbMilestones.complete(player.server, Milestone.FIRST_COOKED_MEAL, player);
        }
    }

    @SubscribeEvent
    public static void onStartUsingItem(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        String denied = forbiddenPickupReason(event.getItem(), SbbStateService.model(player.server).stage(),
                SbbStateService.model(player.server).heatTier());
        if (denied != null) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal(denied), true);
            return;
        }
        if (isAuthoredCookedMeal(event.getItem())) {
            if (!PlayerMilestoneGate.hasCompleted(player, Milestone.FIRST_COOKED_MEAL)
                    && !AuthoredHearthService.hasFrictionLitHearthNear(player.serverLevel(), player.blockPosition(), 4.5D)) {
                event.setCanceled(true);
                player.displayClientMessage(Component.translatable("message.sbb_core.meal.needs_hearth"), true);
                return;
            }
            AccessDecision mealDecision = PlayerMilestoneGate.canComplete(player, Milestone.FIRST_COOKED_MEAL);
            if (!mealDecision.allowed()) {
                event.setCanceled(true);
                player.displayClientMessage(Component.literal(mealDecision.reason()), true);
            }
        }
    }

    @SubscribeEvent
    public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack output = event.getCrafting();
        String denied = forbiddenPickupReason(output, SbbStateService.model(player.server).stage(), SbbStateService.model(player.server).heatTier());
        if (denied != null) {
            SbbCore.LOGGER.error("Blocked substitute/recipe bypass after craft player={} output={}", player.getGameProfile().getName(), output);
            if (quarantineStack(player, output.copy(), "crafted_output")) output.setCount(0);
            player.displayClientMessage(Component.literal(denied + " The intact output was quarantined when storage allowed; report this recipe as a progression leak."), false);
            return;
        }
        List<String> inputs = craftingSlots(event.getInventory());
        if (output.is(Items.CAMPFIRE) && AuthoredCraftPolicy.isProtectedHearth(inputs)) {
            SbbStateService.recordAuthoredHearthCraft(player.server, player.getUUID());
            SbbStateService.observe(player.server, player.getUUID(), "protected_hearth_crafted");
            player.displayClientMessage(Component.translatable("message.sbb_core.hearth.crafted"), true);
        } else if (output.is(Items.WHITE_BED) && AuthoredCraftPolicy.isProperBed(inputs)) {
            SbbWorldData data = SbbStateService.data(player.server);
            if (data.model().publishArchiveEntry("proper_bed_crafted")) data.changed();
            SbbStateService.observe(player.server, player.getUUID(), "proper_bed_crafted");
            player.displayClientMessage(Component.translatable("message.sbb_core.bed.authored"), true);
        }
    }

    @SubscribeEvent
    public static void onAnimalDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof IronGolem golem && golem.level() instanceof ServerLevel level
                && !SbbStateService.model(level.getServer()).stage().atLeast(CivilizationStage.METALLURGY)) {
            event.getDrops().removeIf(drop -> drop.getItem().is(Items.IRON_INGOT) || drop.getItem().is(Items.IRON_NUGGET));
            SbbCore.LOGGER.info("Suppressed pre-metallurgy iron-golem metal drops at {}", golem.blockPosition());
            return;
        }
        if (!(event.getEntity() instanceof Cow || event.getEntity() instanceof Pig || event.getEntity() instanceof Sheep
                || event.getEntity() instanceof Chicken || event.getEntity() instanceof Rabbit)) return;
        event.getDrops().removeIf(drop -> isDirectAnimalProduct(drop.getItem().getItem()));
        event.getDrops().add(new ItemEntity(event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(),
                event.getEntity().getZ(), new ItemStack(SbbItems.CARCASS.get())));
    }

    @SubscribeEvent
    public static void onVillageLivestockKilled(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer deadPlayer) {
            NIGHT_WATCHES.remove(deadPlayer.getUUID());
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !(event.getEntity().level() instanceof ServerLevel level)
                || !(event.getEntity() instanceof Cow || event.getEntity() instanceof Pig || event.getEntity() instanceof Sheep
                || event.getEntity() instanceof Chicken || event.getEntity() instanceof Rabbit)) return;
        BlockPos pos = event.getEntity().blockPosition();
        if (findWitness(level, pos, player) != null) {
            recordVillageCrime(player, pos, CrimeType.LIVESTOCK_HARM);
            player.displayClientMessage(Component.translatable("message.sbb_core.village.livestock_witnessed"), true);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        NIGHT_WATCHES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        ServerLevel level = player.serverLevel();
        long dayTime = level.getDayTime();
        long day = Math.floorDiv(dayTime, 24000L);
        long time = Math.floorMod(dayTime, 24000L);
        if (level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            NightWatchPolicy.Update watch = NightWatchPolicy.observe(Optional.ofNullable(NIGHT_WATCHES.get(player.getUUID())),
                    day, time, level.getGameTime());
            if (watch.watch().isPresent()) NIGHT_WATCHES.put(player.getUUID(), watch.watch().get());
            else NIGHT_WATCHES.remove(player.getUUID());
            if (watch.completedNight()) SbbMilestones.complete(player.server, Milestone.HUNGRY_NIGHT, player);
        } else {
            NIGHT_WATCHES.remove(player.getUUID());
        }
        quarantineDeniedInventory(player);
        applyHearthWarmth(player, level);
        maybeCompleteShelter(player, level);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SpawnResourceSeeder.ensure(player.server);
            SbbMilestones.complete(player.server, Milestone.AWAKENED, player);
            deliverQuestBook(player);
            MobProfile profile = MobProfileDirector.select(SbbStateService.model(player.server).stage(),
                    SbbStateService.model(player.server).mobProfileOverride().orElse(null));
            if (profile == MobProfile.ORGANIZED_THREATS
                    && SbbStateService.consumeJoinGrace(player.server, player.getUUID())) {
                JOIN_GAME_TIMES.put(player.getUUID(), player.serverLevel().getGameTime());
            } else {
                JOIN_GAME_TIMES.remove(player.getUUID());
            }
            SbbMilestones.replayTo(player);
            player.sendSystemMessage(Component.literal("Civilization stage: " + SbbStateService.model(player.server).stage().serializedName()
                    + ". Use the SBB Field Journal for shared and personal context."));
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        NIGHT_WATCHES.remove(event.getEntity().getUUID());
        JOIN_GAME_TIMES.remove(event.getEntity().getUUID());
        LOG_HINT_TIMES.remove(event.getEntity().getUUID());
        if (event.getEntity() instanceof ServerPlayer player) {
            clearHerdDefensesFor(player.server, player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLivestockProvoked(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Animal victim)
                || !(victim.level() instanceof ServerLevel level)
                || !(event.getSource().getEntity() instanceof ServerPlayer aggressor)
                || aggressor.isCreative() || aggressor.isSpectator()) return;
        ReactiveLivestockPolicy.Species victimSpecies = livestockSpecies(victim);
        if (victimSpecies == ReactiveLivestockPolicy.Species.OTHER) return;

        List<Animal> nearby = level.getEntitiesOfClass(Animal.class,
                        new AABB(victim.blockPosition()).inflate(ReactiveLivestockPolicy.HERD_RADIUS),
                        animal -> livestockSpecies(animal) != ReactiveLivestockPolicy.Species.OTHER)
                .stream().sorted(java.util.Comparator.comparingDouble(animal -> animal.distanceToSqr(victim)))
                .limit(ReactiveLivestockPolicy.MAX_REACTORS).toList();
        for (Animal reactor : nearby) {
            ReactiveLivestockPolicy.Species species = livestockSpecies(reactor);
            boolean youngNearby = level.getEntitiesOfClass(Animal.class, new AABB(reactor.blockPosition()).inflate(6.0D),
                    animal -> animal.isBaby() && livestockSpecies(animal) == species).stream().findAny().isPresent();
            var reaction = ReactiveLivestockPolicy.reaction(species, !reactor.isBaby(),
                    species == victimSpecies, youngNearby, reactor == victim, true);
            applyLivestockReaction(level, reactor, aggressor, species, reaction);
        }
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        validateAuthoredHearths(event.getServer());
        tickHerdDefenses(event.getServer());
    }

    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        MobProfile profile = MobProfileDirector.select(SbbStateService.model(level.getServer()).stage(),
                SbbStateService.model(level.getServer()).mobProfileOverride().orElse(null));
        if (profile != MobProfile.ORGANIZED_THREATS || !(event.getEntity() instanceof Zombie zombie)) return;
        level.getServer().tell(new TickTask(level.getServer().getTickCount() + 1,
                () -> applyOrganizedZombieEquipment(level, zombie)));
    }

    private static void applyOrganizedZombieEquipment(ServerLevel level, Zombie zombie) {
        if (!zombie.isAlive() || zombie.isRemoved() || zombie.level() != level) return;
        MobProfile profile = MobProfileDirector.select(SbbStateService.model(level.getServer()).stage(),
                SbbStateService.model(level.getServer()).mobProfileOverride().orElse(null));
        if (profile != MobProfile.ORGANIZED_THREATS) return;
        boolean protectedByJoinGrace = level.players().stream().anyMatch(player -> {
            Long joinedAt = JOIN_GAME_TIMES.get(player.getUUID());
            return joinedAt != null && MobSpawnGracePolicy.suppressOrganizedEquipment(level.getGameTime(), joinedAt,
                    player.distanceToSqr(zombie));
        });
        if (protectedByJoinGrace) return;
        if (level.random.nextDouble() < MobProfileDirector.zombieEquipmentChance(profile)) {
            zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
            zombie.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
    }

    private static boolean handleProcessBlock(PlayerInteractEvent.RightClickBlock event, ServerPlayer player,
                                              ServerLevel level, BlockPos pos, BlockState state, ItemStack held) {
        if (state.is(SbbBlocks.FISH_TRAP.get()) && level.getBlockEntity(pos) instanceof FishTrapBlockEntity trap) {
            if (trap.ready()) {
                if (trap.service(player)) {
                    recordFishTrapService(player);
                    player.displayClientMessage(Component.translatable("message.sbb_core.fish_trap.catch"), true);
                }
            } else {
                player.displayClientMessage(Component.literal("Fish trap: " + trap.progress() + "/" + FishTrapBlockEntity.CATCH_TICKS + " ticks near water"), true);
            }
            consumeInteraction(event);
            return true;
        }
        if ((state.is(SbbBlocks.PIT_KILN.get()) || state.is(SbbBlocks.HIGH_HEAT_KILN.get()))
                && level.getBlockEntity(pos) instanceof PitKilnBlockEntity kiln) {
            boolean handled = kiln.process().complete() ? kiln.retrieve(player) : kiln.insert(player, held);
            if (!handled) {
                boolean precise = SbbStateService.model(player.server).player(player.getUUID()).hasExpertise(Expertise.KILN_SENSE);
                player.displayClientMessage(Component.literal("Pit kiln: " + kiln.status(precise)
                        + ". Requires four earth walls and a lit campfire below."), true);
            }
            consumeInteraction(event);
            return true;
        }
        return false;
    }

    private static boolean handleVillageBell(PlayerInteractEvent.RightClickBlock event, ServerPlayer player,
                                             ServerLevel level, BlockPos pos, BlockState state, ItemStack held) {
        if (!state.is(Blocks.BELL) || findWitness(level, pos, player) == null) return false;
        SbbMilestones.complete(player.server, Milestone.VILLAGE_CONTACT, player);
        if (held.isEmpty()) return false;
        int giftCount = held.is(SbbItems.FIRED_VESSEL.get()) ? 1
                : held.is(SbbItems.COOKED_MEAT.get()) || held.is(Items.CHARCOAL) ? 4 : 0;
        if (giftCount == 0 || held.getCount() < giftCount) return false;
        String villageId = villageId(level, pos);
        PlayerProfile profile = SbbStateService.profile(player.server, player.getUUID());
        int restored = SbbStateService.restitute(player.server, player.getUUID(), villageId, 20);
        if (restored == 0) {
            SbbStateService.adjustReputation(player.server, player.getUUID(), 20);
        }
        calmRestitutedGolems(level, pos, player,
                SbbStateService.profile(player.server, player.getUUID()).reputationPoints());
        if (!player.getAbilities().instabuild) held.shrink(giftCount);
        player.displayClientMessage(Component.literal(restored > 0
                ? "Restitution accepted; restored " + restored + " reputation."
                : "Hospitality gift accepted; you are now " + profile.reputationBand().name().toLowerCase() + "."), false);
        consumeInteraction(event);
        return true;
    }

    private static void deliverQuestBook(ServerPlayer player) {
        PlayerProfile profile = SbbStateService.profile(player.server, player.getUUID());
        if (profile.observations().contains(QUEST_BOOK_OBSERVATION)) return;
        ResourceLocation bookId = ResourceLocation.fromNamespaceAndPath("ftbquests", "book");
        Optional<Item> book = BuiltInRegistries.ITEM.getOptional(bookId)
                .filter(item -> item != Items.AIR);
        if (book.isEmpty()) {
            SbbCore.LOGGER.error("Cannot deliver first-join quest book: registry entry {} is unavailable; delivery will retry", bookId);
            return;
        }
        ItemTransfer.giveOrDrop(player, new ItemStack(book.get()));
        if (SbbStateService.observe(player.server, player.getUUID(), QUEST_BOOK_OBSERVATION)) {
            player.sendSystemMessage(Component.translatable("message.sbb_core.quest_book.delivered"));
            SbbCore.LOGGER.info("Delivered first-join physical quest book player={} item={}",
                    player.getGameProfile().getName(), bookId);
        }
    }

    private static void recordFishTrapService(ServerPlayer player) {
        PlayerProfile profile = SbbStateService.profile(player.server, player.getUUID());
        FoodEvidencePolicy.CountPlan plan = FoodEvidencePolicy.nextObservation(
                profile.observations(), FISH_TRAP_OBSERVATION_PREFIX, 3);
        plan.nextObservation().ifPresent(key -> SbbStateService.observe(player.server, player.getUUID(), key));
        if (plan.thresholdMet() && PlayerMilestoneGate.canComplete(player, Milestone.SUSTAINABLE_FOOD).allowed()) {
            SbbMilestones.complete(player.server, Milestone.SUSTAINABLE_FOOD, player);
        }
    }

    private static void maybeDiscoverRuin(ServerPlayer player, ServerLevel level, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.CHISELED_STONE_BRICKS) && !state.is(Blocks.DECORATED_POT)
                && !state.is(Blocks.SUSPICIOUS_GRAVEL) && !state.is(Blocks.SUSPICIOUS_SAND)) return;
        String observation = "ruin:" + level.dimension().location() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        SbbStateService.observe(player.server, player.getUUID(), observation);
        SbbWorldData data = SbbStateService.data(player.server);
        if (data.model().publishArchiveEntry("echoes_beneath_soil")) data.changed();
        SbbMilestones.complete(player.server, Milestone.RUIN_DISCOVERY, player);
    }

    private static void applyHearthWarmth(ServerPlayer player, ServerLevel level) {
        BlockPos origin = player.blockPosition();
        for (BlockPos candidate : BlockPos.betweenClosed(origin.offset(-4, -2, -4), origin.offset(4, 2, 4))) {
            BlockState state = level.getBlockState(candidate);
            HearthLocation location = AuthoredHearthService.location(level, candidate);
            if (!SbbStateService.model(player.server).authoredHearths().contains(location)) continue;
            if (!(state.getBlock() instanceof CampfireBlock) || !(level.getBlockEntity(candidate) instanceof CampfireBlockEntity hearth)) {
                SbbStateService.removeAuthoredHearth(player.server, location);
                continue;
            }
            if (AuthoredHearthService.isFrictionLit(level, candidate)) {
                player.addEffect(new MobEffectInstance(SbbEffects.HEARTH_WARMTH, 60, 0, true, false, true));
                return;
            }
        }
    }

    private static void maybeCompleteShelter(ServerPlayer player, ServerLevel level) {
        if (!PlayerMilestoneGate.canComplete(player, Milestone.HEARTH_UNDER_COVER).allowed()) return;
        String dimension = level.dimension().location().toString();
        BlockPos playerPos = player.blockPosition();
        for (HearthLocation location : List.copyOf(SbbStateService.model(player.server).authoredHearths())) {
            if (!dimension.equals(location.dimension())) continue;
            BlockPos hearth = new BlockPos(location.x(), location.y(), location.z());
            if (hearth.distSqr(playerPos) > 64.0D || !level.hasChunkAt(hearth)
                    || !AuthoredHearthService.isFrictionLit(level, hearth)) continue;
            boolean floor = level.getBlockState(hearth.below()).isFaceSturdy(level, hearth.below(), Direction.UP);
            int bestRoof = 0;
            for (int height = 2; height <= 4; height++) {
                int coverage = 0;
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos roof = hearth.offset(x, height, z);
                        if (!level.getBlockState(roof).getCollisionShape(level, roof).isEmpty()) coverage++;
                    }
                }
                bestRoof = Math.max(bestRoof, coverage);
            }
            int shelteredSides = 0;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                boolean sheltered = false;
                for (int distance = 1; distance <= 2 && !sheltered; distance++) {
                    BlockPos lower = hearth.relative(direction, distance);
                    sheltered = !level.getBlockState(lower).getCollisionShape(level, lower).isEmpty()
                            && !level.getBlockState(lower.above()).getCollisionShape(level, lower.above()).isEmpty();
                }
                if (sheltered) shelteredSides++;
            }
            if (ShelterPolicy.evaluate(true, floor, bestRoof, shelteredSides).allowed()) {
                SbbMilestones.complete(player.server, Milestone.HEARTH_UNDER_COVER, player);
                return;
            }
        }
    }

    private static void validateAuthoredHearths(MinecraftServer server) {
        if (server.getTickCount() % 20 != 0) return;
        for (HearthLocation location : List.copyOf(SbbStateService.model(server).authoredHearths())) {
            for (ServerLevel level : server.getAllLevels()) {
                if (!location.dimension().equals(level.dimension().location().toString())) continue;
                BlockPos pos = new BlockPos(location.x(), location.y(), location.z());
                if (level.hasChunkAt(pos) && AuthoredHearthService.validateIgnition(level, pos)) {
                    SbbCore.LOGGER.warn("Extinguished alternate ignition at authored hearth dimension={} pos={}",
                            location.dimension(), pos);
                }
                break;
            }
        }
    }

    private static void applyLivestockReaction(ServerLevel level, Animal reactor, ServerPlayer aggressor,
                                                ReactiveLivestockPolicy.Species species,
                                                ReactiveLivestockPolicy.Reaction reaction) {
        switch (reaction) {
            case TEMPORARY_DEFENSE -> {
                long now = level.getGameTime();
                HERD_DEFENSES.put(reactor.getUUID(), new HerdDefense(level.dimension(), aggressor.getUUID(),
                        now + ReactiveLivestockPolicy.DEFENSE_TICKS, now));
                reactor.setTarget(aggressor);
                reactor.getNavigation().moveTo(aggressor, 1.15D);
            }
            case LIMITED_DEFENSE -> {
                if (reactor.distanceToSqr(aggressor) <= 6.25D) {
                    aggressor.hurt(level.damageSources().mobAttack(reactor), 0.5F);
                }
                fleeFrom(reactor, aggressor, 1.25D);
            }
            case WEAK_SCATTER -> {
                if (reactor.distanceToSqr(aggressor) <= 4.0D) {
                    aggressor.hurt(level.damageSources().mobAttack(reactor), 0.25F);
                }
                fleeFrom(reactor, aggressor, 1.35D);
            }
            case FLEE -> fleeFrom(reactor, aggressor, 1.35D);
            case NONE -> { }
        }
    }

    private static void tickHerdDefenses(MinecraftServer server) {
        long serverTick = server.getTickCount();
        if (serverTick % 5 != 0) return;
        for (var entry : List.copyOf(HERD_DEFENSES.entrySet())) {
            UUID defenderId = entry.getKey();
            HerdDefense defense = entry.getValue();
            ServerLevel level = server.getLevel(defense.dimension());
            Entity defenderEntity = level == null ? null : level.getEntity(defenderId);
            ServerPlayer aggressor = server.getPlayerList().getPlayer(defense.aggressor());
            if (!(defenderEntity instanceof Animal defender) || aggressor == null || aggressor.level() != level
                    || !defender.isAlive() || !aggressor.isAlive()
                    || !ReactiveLivestockPolicy.active(level.getGameTime(), defense.expiresAt())
                    || defender.distanceToSqr(aggressor) > 18.0D * 18.0D) {
                clearHerdDefense(defenderEntity, aggressor);
                HERD_DEFENSES.remove(defenderId, defense);
                continue;
            }
            defender.setTarget(aggressor);
            defender.getNavigation().moveTo(aggressor, 1.15D);
            long now = level.getGameTime();
            if (defender.distanceToSqr(aggressor) <= 5.29D && now >= defense.nextAttackAt()) {
                ReactiveLivestockPolicy.Species species = livestockSpecies(defender);
                float damage = species == ReactiveLivestockPolicy.Species.COW ? 2.0F : 1.0F;
                aggressor.hurt(level.damageSources().mobAttack(defender), damage);
                HERD_DEFENSES.replace(defenderId, defense,
                        defense.withNextAttack(now + ReactiveLivestockPolicy.ATTACK_COOLDOWN_TICKS));
            }
        }
    }

    private static void clearHerdDefensesFor(MinecraftServer server, UUID aggressorId) {
        for (var entry : List.copyOf(HERD_DEFENSES.entrySet())) {
            HerdDefense defense = entry.getValue();
            if (!defense.aggressor().equals(aggressorId)) continue;
            ServerLevel level = server.getLevel(defense.dimension());
            clearHerdDefense(level == null ? null : level.getEntity(entry.getKey()),
                    server.getPlayerList().getPlayer(aggressorId));
            HERD_DEFENSES.remove(entry.getKey(), defense);
        }
    }

    private static void clearHerdDefense(Entity entity, ServerPlayer aggressor) {
        if (!(entity instanceof Animal animal)) return;
        if (aggressor == null || animal.getTarget() == aggressor) animal.setTarget(null);
        animal.getNavigation().stop();
    }

    private static void fleeFrom(Animal animal, ServerPlayer aggressor, double speed) {
        double dx = animal.getX() - aggressor.getX();
        double dz = animal.getZ() - aggressor.getZ();
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.01D) {
            dx = (animal.getUUID().hashCode() & 1) == 0 ? 1.0D : -1.0D;
            dz = 0.5D;
            length = Math.sqrt(dx * dx + dz * dz);
        }
        dx /= length;
        dz /= length;
        animal.getNavigation().moveTo(animal.getX() + dx * 7.0D, animal.getY(), animal.getZ() + dz * 7.0D, speed);
        animal.push(dx * 0.2D, 0.08D, dz * 0.2D);
    }

    private static ReactiveLivestockPolicy.Species livestockSpecies(Animal animal) {
        if (animal instanceof Cow) return ReactiveLivestockPolicy.Species.COW;
        if (animal instanceof Pig) return ReactiveLivestockPolicy.Species.PIG;
        if (animal instanceof Sheep) return ReactiveLivestockPolicy.Species.SHEEP;
        if (animal instanceof Chicken) return ReactiveLivestockPolicy.Species.CHICKEN;
        if (animal instanceof Rabbit) return ReactiveLivestockPolicy.Species.RABBIT;
        return ReactiveLivestockPolicy.Species.OTHER;
    }

    private static void recordVillageCrime(ServerPlayer player, BlockPos pos, CrimeType type) {
        String villageId = villageId(player.serverLevel(), pos);
        SbbStateService.recordCrime(player.server, new CrimeRecord(player.getUUID(), villageId, type,
                player.serverLevel().getGameTime(), true, false));
        if (VillageLawPolicy.alertsGolem(type)) {
            player.serverLevel().getEntitiesOfClass(IronGolem.class, new AABB(pos).inflate(24.0D),
                            golem -> golem.getTarget() == null || golem.getTarget() == player)
                    .stream().min(java.util.Comparator.comparingDouble(golem -> golem.distanceToSqr(player)))
                    .ifPresent(golem -> {
                        golem.setPersistentAngerTarget(player.getUUID());
                        golem.setRemainingPersistentAngerTime(VillageLawPolicy.golemAngerTicks(type));
                        golem.setTarget(player);
                    });
        }
        SbbCore.LOGGER.warn("Witnessed village crime player={} village={} type={}", player.getGameProfile().getName(), villageId, type);
    }

    private static void calmRestitutedGolems(ServerLevel level, BlockPos pos, ServerPlayer player, int reputationPoints) {
        int remaining = VillageLawPolicy.golemAngerTicksAfterRestitution(reputationPoints);
        for (IronGolem golem : level.getEntitiesOfClass(IronGolem.class, new AABB(pos).inflate(32.0D),
                candidate -> player.getUUID().equals(candidate.getPersistentAngerTarget()))) {
            if (remaining == 0) {
                if (golem.getTarget() == player) golem.setTarget(null);
                golem.setPersistentAngerTarget(null);
                golem.setRemainingPersistentAngerTime(0);
            } else {
                golem.setRemainingPersistentAngerTime(Math.min(golem.getRemainingPersistentAngerTime(), remaining));
            }
        }
    }

    private static void registerAuthoredHearthPlacement(ServerLevel level, BlockPos pos, UUID actorId, String actorName) {
        BlockState state = level.getBlockState(pos);
        if (!state.is(Blocks.CAMPFIRE) || !(level.getBlockEntity(pos) instanceof CampfireBlockEntity hearth)) return;
        if (!SbbStateService.consumeAuthoredHearthPlacement(level.getServer(), actorId)) {
            SbbCore.LOGGER.warn("Campfire placement lacks actor-scoped authored craft proof actor={} pos={}", actorName, pos);
            return;
        }
        if (!AuthoredHearthService.markAuthored(level, pos)) {
            SbbCore.LOGGER.error("Could not mark actor-authored protected hearth actor={} pos={}", actorName, pos);
            return;
        }
        SbbWorldData data = SbbStateService.data(level.getServer());
        if (data.model().publishArchiveEntry("protected_hearth_placed")) data.changed();
        ServerPlayer onlineActor = level.getServer().getPlayerList().getPlayer(actorId);
        if (onlineActor != null) onlineActor.sendSystemMessage(Component.translatable("message.sbb_core.hearth.protected"));
        SbbCore.LOGGER.info("Recorded actor-authored protected hearth actor={} dimension={} pos={}",
                actorName, level.dimension().location(), pos);
    }

    private static List<String> craftingSlots(Container container) {
        List<String> slots = new ArrayList<>(container.getContainerSize());
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            slots.add(stack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        }
        return slots;
    }

    private static Villager findWitness(ServerLevel level, BlockPos pos, ServerPlayer player) {
        if (!level.isVillage(pos)) return null;
        return level.getEntitiesOfClass(Villager.class, new AABB(pos).inflate(16.0D), villager -> villager.hasLineOfSight(player))
                .stream().findFirst().orElse(null);
    }

    private static String villageId(ServerLevel level, BlockPos pos) {
        return level.dimension().location() + ":" + (pos.getX() >> 4) + "," + (pos.getZ() >> 4);
    }

    private static boolean isVillageProperty(BlockState state) {
        return state.getBlock() instanceof ChestBlock || state.getBlock() instanceof BarrelBlock
                || state.getBlock() instanceof BedBlock || state.getBlock() instanceof CropBlock
                || state.is(Blocks.HAY_BLOCK) || VILLAGE_WORKSTATIONS.contains(state.getBlock());
    }

    private static VanillaGate gateForBlock(Block block) {
        if (block == Blocks.CRAFTING_TABLE) return VanillaGate.CRAFTING_TABLE;
        if (block == Blocks.FURNACE) return VanillaGate.FURNACE;
        if (block == Blocks.SMOKER) return VanillaGate.SMOKER;
        if (block == Blocks.BLAST_FURNACE) return VanillaGate.BLAST_FURNACE;
        return null;
    }

    private static boolean isProtectedLog(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(SbbTags.Blocks.ADMITTED_LOGS);
    }

    private static LogHarvestPolicy.Decision logDecision(Player player, BlockState state) {
        CivilizationStage stage = player instanceof ServerPlayer serverPlayer
                ? SbbStateService.model(serverPlayer.server).stage()
                : CivilizationStage.CONTINUANCE;
        boolean debugBypass = player.getMainHandItem().is(Items.DEBUG_STICK)
                && (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.hasPermissions(2));
        return LogHarvestPolicy.evaluate(state.is(BlockTags.LOGS), state.is(SbbTags.Blocks.ADMITTED_LOGS),
                player.isCreative(), player.isSpectator(), debugBypass, stage, toolKind(player.getMainHandItem()));
    }

    private static void showLogHint(ServerPlayer player, LogHarvestPolicy.Decision decision) {
        long now = player.serverLevel().getGameTime();
        Long previous = LOG_HINT_TIMES.get(player.getUUID());
        if (!LogHarvestPolicy.shouldSendHint(now, previous)) return;
        LOG_HINT_TIMES.put(player.getUUID(), now);
        player.displayClientMessage(Component.translatable(decision.hintTranslationKey()), true);
        player.playNotifySound(SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 0.35F, 0.65F);
    }

    private static ToolKind toolKind(ItemStack stack) {
        if (stack.isEmpty()) return ToolKind.EMPTY_HAND;
        if (stack.is(SbbItems.PRIMITIVE_AXE.get())) return ToolKind.PRIMITIVE_AXE;
        if (stack.canPerformAction(net.neoforged.neoforge.common.ItemAbilities.AXE_DIG)) return ToolKind.VANILLA_OR_MODDED_AXE;
        return ToolKind.OTHER;
    }

    private static String forbiddenPickupReason(ItemStack stack, CivilizationStage stage, dev.sbb.core.state.HeatTier heat) {
        VanillaGate gate = null;
        if (stack.is(ItemTags.PLANKS)) gate = VanillaGate.PLANK_OBTAIN;
        else if (stack.is(Items.CRAFTING_TABLE)) gate = VanillaGate.CRAFTING_TABLE;
        else if (stack.is(Items.FURNACE)) gate = VanillaGate.FURNACE;
        else if (stack.is(Items.SMOKER)) gate = VanillaGate.SMOKER;
        else if (stack.is(Items.BLAST_FURNACE)) gate = VanillaGate.BLAST_FURNACE;
        if (gate != null) {
            AccessDecision decision = ProgressionPolicy.canUseVanillaGate(stage, heat, gate);
            return decision.allowed() ? null : decision.reason();
        }
        if (!stage.atLeast(CivilizationStage.METALLURGY) && EARLY_TOOL_BYPASSES.contains(stack.getItem())) {
            return ProgressionPolicy.canUseVanillaGate(stage, heat, VanillaGate.EARLY_TOOL).reason();
        }
        if (!stage.atLeast(CivilizationStage.METALLURGY) && EARLY_IRON_BYPASSES.contains(stack.getItem())) {
            VanillaGate criticalGate = stack.is(Items.SHIELD) ? VanillaGate.SHIELD
                    : stack.getItem() == Items.BUCKET || stack.getItem() == Items.WATER_BUCKET || stack.getItem() == Items.LAVA_BUCKET
                    || stack.getItem() == Items.MILK_BUCKET || stack.getItem() == Items.POWDER_SNOW_BUCKET ? VanillaGate.BUCKET
                    : VanillaGate.EARLY_IRON;
            return ProgressionPolicy.canUseVanillaGate(stage, heat, criticalGate).reason();
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        AccessDecision manifest = ManifestAccessPolicy.canUse(ManifestManager.current(), id, stage);
        return manifest.allowed() ? null : manifest.reason();
    }

    private static boolean isDirectAnimalProduct(Item item) {
        return item == Items.BEEF || item == Items.COOKED_BEEF || item == Items.PORKCHOP || item == Items.COOKED_PORKCHOP
                || item == Items.CHICKEN || item == Items.COOKED_CHICKEN || item == Items.MUTTON || item == Items.COOKED_MUTTON
                || item == Items.RABBIT || item == Items.COOKED_RABBIT || item == Items.LEATHER || item == Items.RABBIT_HIDE;
    }

    private static boolean isAuthoredCookedMeal(ItemStack stack) {
        return stack.is(SbbItems.COOKED_MEAT.get()) || stack.is(SbbItems.PREPARED_FISH.get())
                || stack.is(SbbItems.ROASTED_ROOTS.get());
    }

    private static void quarantineDeniedInventory(ServerPlayer player) {
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.isEmpty()) continue;
            String denied = forbiddenPickupReason(stack, SbbStateService.model(player.server).stage(),
                    SbbStateService.model(player.server).heatTier());
            if (denied == null) continue;
            if (!quarantineStack(player, stack.copy(), "inventory_slot_" + slot)) {
                String warning = "quarantine_full:" + BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (SbbStateService.observe(player.server, player.getUUID(), warning)) {
                    player.sendSystemMessage(Component.literal("SBB could not quarantine denied item " + stack.getHoverName().getString()
                            + " because personal storage is full. The item remains preserved but unusable."));
                }
                continue;
            }
            player.getInventory().setItem(slot, ItemStack.EMPTY);
            player.getInventory().setChanged();
        }
    }

    private static boolean quarantineStack(ServerPlayer player, ItemStack preserved, String source) {
        int emptyPersonalSlot = -1;
        for (int slot = 0; slot < player.getEnderChestInventory().getContainerSize(); slot++) {
            if (player.getEnderChestInventory().getItem(slot).isEmpty()) {
                emptyPersonalSlot = slot;
                break;
            }
        }
        if (emptyPersonalSlot < 0) return false;
        player.getEnderChestInventory().setItem(emptyPersonalSlot, preserved);
        player.getEnderChestInventory().setChanged();
        String itemId = BuiltInRegistries.ITEM.getKey(preserved.getItem()).toString();
        SbbStateService.observe(player.server, player.getUUID(), "quarantined:" + itemId);
        player.sendSystemMessage(Component.literal("Denied item moved intact to personal ender-storage quarantine: "
                + preserved.getCount() + "x " + preserved.getHoverName().getString() + ". Retrieve it after the required stage."));
        SbbCore.LOGGER.warn("Quarantined denied transfer player={} item={} count={} source={} quarantine_slot={}",
                player.getGameProfile().getName(), itemId, preserved.getCount(), source, emptyPersonalSlot);
        return true;
    }

    private static void deny(PlayerInteractEvent.RightClickBlock event, ServerPlayer player, String reason) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
        player.displayClientMessage(Component.literal(reason), true);
    }

    private static void consumeInteraction(PlayerInteractEvent.RightClickBlock event) {
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
    }

    private record HerdDefense(ResourceKey<Level> dimension, UUID aggressor, long expiresAt, long nextAttackAt) {
        private HerdDefense withNextAttack(long tick) {
            return new HerdDefense(dimension, aggressor, expiresAt, tick);
        }
    }
}
