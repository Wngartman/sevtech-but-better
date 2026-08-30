package dev.sbb.core.integration;

import dev.sbb.core.SbbCore;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.policy.NightWatchPolicy;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Evidence-only bridge from focused provider mechanics to persisted SBB milestones.
 * It does not implement knapping, fire, felling, carcasses, or livestock AI.
 */
@EventBusSubscriber(modid = SbbCore.MOD_ID)
public final class PrimitiveFoundationEvidenceBridge {
    private static final Map<UUID, NightWatchPolicy.Watch> NIGHT_WATCHES = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LOG_HINT_TIMES = new ConcurrentHashMap<>();
    private static final String CAMPFIRE_PREFIX = "primitive_campfire:";

    private PrimitiveFoundationEvidenceBridge() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onProviderGroundResourceBroken(BlockEvent.BreakEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel level)
                || !(event.getPlayer() instanceof ServerPlayer player)) return;
        BlockState state = event.getState();
        if (PrimitiveFoundationIds.isThisRocksStick(state)) {
            SbbMilestones.complete(player.server, Milestone.FALLEN_WOOD, player);
        }

        ItemStack knife = player.getMainHandItem();
        boolean canonicalKnife = PrimitiveFoundationIds.is(knife, PrimitiveFoundationIds.PRIMITIVE_KNIFE);
        boolean usedKnife = false;
        if (isExtraFiberPlant(state) && canonicalKnife) {
            Item fiber = BuiltInRegistries.ITEM.get(PrimitiveFoundationIds.PLANT_FIBER);
            if (fiber != Items.AIR && level.random.nextFloat() < 0.75F) {
                Block.popResource(level, event.getPos(), new ItemStack(fiber));
            }
            usedKnife = true;
        }

        int potatoDrops = PrimitiveForagePolicy.potatoDrops(
                PrimitiveFoundationIds.blockId(state).toString(), canonicalKnife,
                has(player, Milestone.TWIST_AND_BIND));
        if (potatoDrops > 0) {
            Block.popResource(level, event.getPos(), new ItemStack(Items.POTATO, potatoDrops));
            usedKnife = true;
        }

        if (usedKnife) {
            knife.hurtAndBreak(1, player, player.getEquipmentSlotForItem(knife));
        }
    }

    /** Empty-hand and substitute-tool punching never displays misleading log progress. */
    @SubscribeEvent
    public static void onLogBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!event.getState().is(BlockTags.LOGS)) return;
        if (!PrimitiveFoundationIds.is(event.getEntity().getMainHandItem(), PrimitiveFoundationIds.PRIMITIVE_HATCHET)) {
            event.setNewSpeed(0.0F);
        }
    }

    @SubscribeEvent
    public static void onLeftClickLog(PlayerInteractEvent.LeftClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (!state.is(BlockTags.LOGS)
                || PrimitiveFoundationIds.is(event.getEntity().getMainHandItem(), PrimitiveFoundationIds.PRIMITIVE_HATCHET)
                || event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.ABORT) return;
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) {
            player.serverLevel().destroyBlockProgress(player.getId(), event.getPos(), -1);
            player.connection.send(new ClientboundBlockUpdatePacket(event.getPos(), state));
            if (event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) showLogHint(player);
        }
    }

    /** Records Build Your Campfire's fourth physical firewood conversion and later dual-flint ignition. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCampfireInteraction(PlayerInteractEvent.RightClickBlock event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player)
                || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos().immutable();
        ItemStack held = event.getItemStack();
        String existing = campfireProof(level, pos);

        if (PrimitiveFoundationIds.is(held, PrimitiveFoundationIds.FIREWOOD)) {
            player.server.tell(new TickTask(player.server.getTickCount() + 1, () -> {
                BlockState next = level.getBlockState(pos);
                if (next.is(Blocks.CAMPFIRE) && next.hasProperty(CampfireBlock.LIT)
                        && !next.getValue(CampfireBlock.LIT)) {
                    var data = SbbStateService.data(player.server);
                    if (data.model().publishArchiveEntry(campfireProof(level, pos))) data.changed();
                    SbbCore.LOGGER.info("Recorded physical four-firewood campfire actor={} dimension={} pos={}",
                            player.getGameProfile().getName(), level.dimension().location(), pos);
                }
            }));
            return;
        }

        if ((held.is(Items.FLINT) || player.getOffhandItem().is(Items.FLINT))
                && SbbStateService.model(player.server).sharedArchive().contains(existing)) {
            player.server.tell(new TickTask(player.server.getTickCount() + 1, () -> {
                BlockState next = level.getBlockState(pos);
                if (next.is(Blocks.CAMPFIRE) && next.hasProperty(CampfireBlock.LIT)
                        && next.getValue(CampfireBlock.LIT)) {
                    SbbMilestones.complete(player.server, Milestone.FIRE_BY_DESIGN, player);
                }
            }));
        }
    }

    /** Lets Primitive Start's canonical knife invoke Butchercraft's native species-carcass engine. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onButcherWithCanonicalKnife(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getTarget() instanceof Animal target)
                || !PrimitiveFoundationIds.is(event.getItemStack(), PrimitiveFoundationIds.PRIMITIVE_KNIFE)) return;
        Item nativeKnife = BuiltInRegistries.ITEM.get(PrimitiveFoundationIds.BUTCHER_KNIFE);
        if (nativeKnife == Items.AIR || !(target instanceof Mob) || !target.isAlive()) return;

        ItemStack delegate = new ItemStack(nativeKnife);
        InteractionResult result = nativeKnife.interactLivingEntity(delegate, player, (LivingEntity) target, event.getHand());
        if (!result.consumesAction() || target.isAlive()) return;

        ItemStack canonical = event.getItemStack();
        canonical.hurtAndBreak(1, player, player.getEquipmentSlotForItem(canonical));
        ResourceLocation species = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        SbbStateService.observe(player.server, player.getUUID(), "butchercraft_carcass:" + species);
        event.setCanceled(true);
        event.setCancellationResult(result);
    }

    @SubscribeEvent
    public static void onPickup(ItemEntityPickupEvent.Post event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack stack = event.getOriginalStack();
        if (stack.is(Items.STICK)) SbbMilestones.complete(player.server, Milestone.FALLEN_WOOD, player);
        if (PrimitiveFoodPolicy.isForagePickup(PrimitiveFoundationIds.itemId(stack).toString())) {
            SbbMilestones.complete(player.server, Milestone.FOOD_FROM_FORAGE, player);
        }
        if (isFish(stack)) SbbMilestones.complete(player.server, Milestone.FOOD_FROM_WATER, player);
        if (PrimitiveFoundationIds.isButchercraftProcessedCut(stack)) {
            SbbMilestones.complete(player.server, Milestone.FOOD_FROM_HUNT, player);
        }
    }

    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack eaten = event.getItem();
        if (isFish(eaten)) SbbMilestones.complete(player.server, Milestone.FOOD_FROM_WATER, player);
        else if (isForagedFood(eaten)) SbbMilestones.complete(player.server, Milestone.FOOD_FROM_FORAGE, player);
        else if (PrimitiveFoundationIds.isButchercraftProcessedCut(eaten)) {
            SbbMilestones.complete(player.server, Milestone.FOOD_FROM_HUNT, player);
        }
        if (isCookedMeal(eaten)) SbbMilestones.complete(player.server, Milestone.FIRST_COOKED_MEAL, player);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0) return;
        scanProviderInventory(player);
        observeFirstNight(player);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (event.getServer().getTickCount() % 20 == 0) SimpleKnappingPatternGate.reconcile(event.getServer());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        SbbMilestones.complete(player.server, Milestone.AWAKENED, player);
        SbbMilestones.replayTo(player);
        scanProviderInventory(player);
        SimpleKnappingPatternGate.reconcile(player.server);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        NIGHT_WATCHES.remove(event.getEntity().getUUID());
        LOG_HINT_TIMES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) NIGHT_WATCHES.remove(player.getUUID());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        NIGHT_WATCHES.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onCanSleep(CanPlayerSleepEvent event) {
        ServerPlayer player = event.getEntity();
        if (!(event.getState().getBlock() instanceof BedBlock)
                || has(player, Milestone.HUNGRY_NIGHT)) return;
        event.setProblem(net.minecraft.world.entity.player.Player.BedSleepingProblem.OTHER_PROBLEM);
        player.displayClientMessage(Component.literal("The first night must be survived awake before beds become relevant."), true);
    }

    public static void completeFirstTree(ServerPlayer player) {
        SbbMilestones.complete(player.server, Milestone.FIRST_TREE, player);
    }

    private static void scanProviderInventory(ServerPlayer player) {
        boolean looseRock = false;
        boolean flint = false;
        boolean blade = false;
        boolean knife = false;
        boolean fiber = false;
        boolean twine = false;
        boolean hatchet = false;
        boolean hunt = false;
        for (ItemStack stack : player.getInventory().items) {
            looseRock |= PrimitiveFoundationIds.is(stack, PrimitiveFoundationIds.ROCK_SPLITTER);
            flint |= stack.is(Items.FLINT);
            blade |= PrimitiveFoundationIds.is(stack, PrimitiveFoundationIds.KNAPPED_KNIFE_BLADE);
            knife |= PrimitiveFoundationIds.is(stack, PrimitiveFoundationIds.PRIMITIVE_KNIFE);
            fiber |= PrimitiveFoundationIds.is(stack, PrimitiveFoundationIds.PLANT_FIBER);
            twine |= PrimitiveFoundationIds.is(stack, PrimitiveFoundationIds.TWINE);
            hatchet |= PrimitiveFoundationIds.is(stack, PrimitiveFoundationIds.PRIMITIVE_HATCHET);
            hunt |= PrimitiveFoundationIds.isButchercraftProcessedCut(stack);
        }
        if (looseRock && flint) SbbMilestones.complete(player.server, Milestone.READ_THE_LAND, player);
        if (blade) SbbMilestones.complete(player.server, Milestone.CUTTING_EDGE, player);
        if (knife) SbbMilestones.complete(player.server, Milestone.PRIMITIVE_KNIFE, player);
        if (fiber) SbbMilestones.complete(player.server, Milestone.FIBERS_OF_LIFE, player);
        if (twine) SbbMilestones.complete(player.server, Milestone.TWIST_AND_BIND, player);
        if (hunt) SbbMilestones.complete(player.server, Milestone.FOOD_FROM_HUNT, player);
        if (hatchet) SbbMilestones.complete(player.server, Milestone.HATCHET, player);
    }

    private static void observeFirstNight(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        if (level.dimension() != net.minecraft.world.level.Level.OVERWORLD || has(player, Milestone.HUNGRY_NIGHT)) {
            NIGHT_WATCHES.remove(player.getUUID());
            return;
        }
        long dayTime = level.getDayTime();
        long day = Math.floorDiv(dayTime, 24_000L);
        long time = Math.floorMod(dayTime, 24_000L);
        NightWatchPolicy.Update update = NightWatchPolicy.observe(Optional.ofNullable(NIGHT_WATCHES.get(player.getUUID())),
                day, time, level.getGameTime());
        update.watch().ifPresentOrElse(watch -> NIGHT_WATCHES.put(player.getUUID(), watch),
                () -> NIGHT_WATCHES.remove(player.getUUID()));
        if (update.completedNight() && has(player, Milestone.FIRST_COOKED_MEAL)) {
            SbbMilestones.complete(player.server, Milestone.HUNGRY_NIGHT, player);
        }
    }

    private static boolean has(ServerPlayer player, Milestone milestone) {
        return SbbStateService.model(player.server).teamMilestones(
                com.enviouse.progressivestages.common.team.TeamProvider.getInstance().getTeamId(player)).contains(milestone);
    }

    private static boolean isExtraFiberPlant(BlockState state) {
        return state.is(Blocks.LARGE_FERN) || state.is(Blocks.VINE) || state.is(Blocks.SUGAR_CANE);
    }

    private static boolean isFish(ItemStack stack) {
        return stack.is(Items.COD) || stack.is(Items.SALMON) || stack.is(Items.TROPICAL_FISH)
                || stack.is(Items.PUFFERFISH) || stack.is(Items.COOKED_COD) || stack.is(Items.COOKED_SALMON);
    }

    private static boolean isForagedFood(ItemStack stack) {
        return PrimitiveFoodPolicy.isForagedFood(PrimitiveFoundationIds.itemId(stack).toString());
    }

    private static boolean isCookedMeal(ItemStack stack) {
        return PrimitiveFoodPolicy.isCookedMeal(PrimitiveFoundationIds.itemId(stack).toString());
    }

    private static String campfireProof(ServerLevel level, BlockPos pos) {
        return CAMPFIRE_PREFIX + level.dimension().location() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    private static void showLogHint(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        long previous = LOG_HINT_TIMES.getOrDefault(player.getUUID(), Long.MIN_VALUE / 2);
        if (now - previous < 40L) return;
        LOG_HINT_TIMES.put(player.getUUID(), now);
        player.displayClientMessage(Component.literal("You need a flint hatchet to fell a standing tree."), true);
    }
}
