package dev.sbb.core.world;

import com.enviouse.progressivestages.common.team.TeamProvider;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.process.PitKilnMode;
import dev.sbb.core.process.PitKilnProcess;
import dev.sbb.core.policy.CopperCastingPolicy;
import dev.sbb.core.policy.MilestoneDependencyPolicy;
import dev.sbb.core.registry.SbbBlockEntities;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

public final class PitKilnBlockEntity extends BlockEntity {
    private final PitKilnProcess process = new PitKilnProcess();
    private boolean charcoalCharge;
    private boolean firingFuel;
    private boolean firedCrucible;
    private boolean castingMold;
    private UUID lastUser;
    private UUID lastTeam;

    public PitKilnBlockEntity(BlockPos pos, BlockState state) {
        super(SbbBlockEntities.PIT_KILN.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PitKilnBlockEntity kiln) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        PitKilnProcess.TickResult result = kiln.process.tick(kiln.hasEarthWalls(level, pos), kiln.hasLitCampfire(level, pos),
                state.is(SbbBlocks.HIGH_HEAT_KILN.get()), kiln.charcoalCharge, kiln.firedCrucible, kiln.castingMold);
        if (result == PitKilnProcess.TickResult.PROGRESSED && level.getGameTime() % 20 == 0) kiln.setChanged();
        if (result == PitKilnProcess.TickResult.COMPLETED) {
            kiln.setChanged();
            kiln.onCompleted(serverLevel);
        }
    }

    public boolean insert(ServerPlayer player, ItemStack held) {
        PitKilnMode mode;
        if (held.is(SbbItems.UNFIRED_VESSEL.get())) mode = PitKilnMode.POTTERY;
        else if (held.is(SbbItems.UNFIRED_CRUCIBLE.get())) mode = PitKilnMode.CRUCIBLE;
        else if (held.is(SbbItems.UNFIRED_MOLD.get())) mode = PitKilnMode.MOLD;
        else if (held.is(SbbItems.WOOD_BILLET.get())) mode = PitKilnMode.CHARCOAL;
        else if (held.is(SbbItems.PREPARED_COPPER.get())) mode = PitKilnMode.COPPER_PROOF;
        else return false;

        if (process.mode() != PitKilnMode.EMPTY) return false;
        UUID teamId = TeamProvider.getInstance().getTeamId(player);
        var teamMilestones = SbbStateService.model(player.server).teamMilestones(teamId);
        if (mode == PitKilnMode.CHARCOAL
                && !ensureMilestone(player, teamMilestones, Milestone.CHARCOAL_PIT_BUILT)) return false;
        int charcoalSlot = -1;
        int crucibleSlot = -1;
        int moldSlot = -1;
        int firewoodSlot = -1;
        if (mode == PitKilnMode.POTTERY || mode == PitKilnMode.CRUCIBLE || mode == PitKilnMode.MOLD) {
            firewoodSlot = player.getInventory().findSlotMatchingItem(new ItemStack(SbbItems.FIREWOOD.get()));
            if (firewoodSlot < 0) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Load one split firewood charge with the clay work."), true);
                return false;
            }
        }
        if (mode == PitKilnMode.COPPER_PROOF) {
            charcoalSlot = player.getInventory().findSlotMatchingItem(new ItemStack(Items.CHARCOAL));
            crucibleSlot = player.getInventory().findSlotMatchingItem(new ItemStack(SbbItems.FIRED_CRUCIBLE.get()));
            moldSlot = player.getInventory().findSlotMatchingItem(new ItemStack(SbbItems.CASTING_MOLD.get()));
            var decision = CopperCastingPolicy.canStart(getBlockState().is(SbbBlocks.HIGH_HEAT_KILN.get()),
                    teamMilestones, true, charcoalSlot >= 0, crucibleSlot >= 0, moldSlot >= 0);
            if (!decision.allowed()) {
                player.displayClientMessage(net.minecraft.network.chat.Component.literal(decision.reason()), true);
                return false;
            }
            if (!ensureMilestone(player, teamMilestones, Milestone.CRUCIBLE_AND_MOLD)) return false;
        }
        if (!process.insert(mode)) return false;
        if (firewoodSlot >= 0) {
            if (!player.getAbilities().instabuild) player.getInventory().getItem(firewoodSlot).shrink(1);
            firingFuel = true;
        }
        if (mode == PitKilnMode.COPPER_PROOF) {
            if (!player.getAbilities().instabuild) player.getInventory().getItem(charcoalSlot).shrink(1);
            if (!player.getAbilities().instabuild) player.getInventory().getItem(crucibleSlot).shrink(1);
            if (!player.getAbilities().instabuild) player.getInventory().getItem(moldSlot).shrink(1);
            charcoalCharge = true;
            firedCrucible = true;
            castingMold = true;
        }
        if (!player.getAbilities().instabuild) held.shrink(1);
        lastUser = player.getUUID();
        lastTeam = teamId;
        setChanged();
        return true;
    }

    public boolean retrieve(ServerPlayer player) {
        PitKilnMode completed = process.extractCompleted();
        if (completed == PitKilnMode.EMPTY) return false;
        List<ItemStack> results = switch (completed) {
            case POTTERY -> List.of(new ItemStack(SbbItems.FIRED_VESSEL.get()));
            case CRUCIBLE -> List.of(new ItemStack(SbbItems.FIRED_CRUCIBLE.get()));
            case MOLD -> List.of(new ItemStack(SbbItems.CASTING_MOLD.get()));
            case CHARCOAL -> List.of(new ItemStack(Items.CHARCOAL, 4));
            case COPPER_PROOF -> List.of(new ItemStack(SbbItems.COPPER_BEAD.get()),
                    new ItemStack(SbbItems.FIRED_CRUCIBLE.get()), new ItemStack(SbbItems.CASTING_MOLD.get()));
            case EMPTY -> List.of();
        };
        charcoalCharge = false;
        firingFuel = false;
        firedCrucible = false;
        castingMold = false;
        lastUser = null;
        lastTeam = null;
        setChanged();
        results.forEach(stack -> ItemTransfer.giveOrDrop(player, stack));
        return true;
    }

    public String status(boolean precise) {
        if (process.mode() == PitKilnMode.EMPTY) return "empty";
        if (process.complete()) return process.mode().id() + " complete";
        if (!precise) return process.mode().id() + (process.progressTicks() > process.mode().requiredTicks() / 2 ? " more than half fired" : " firing");
        return process.mode().id() + " " + process.progressTicks() + "/" + process.mode().requiredTicks() + " ticks";
    }

    public PitKilnProcess process() { return process; }

    /** Drains every recoverable material when the kiln block is removed, avoiding silent input loss. */
    public List<ItemStack> drainRecoveryDrops() {
        List<ItemStack> drops = new ArrayList<>();
        boolean complete = process.complete();
        switch (process.mode()) {
            case POTTERY -> drops.add(new ItemStack(complete ? SbbItems.FIRED_VESSEL.get() : SbbItems.UNFIRED_VESSEL.get()));
            case CRUCIBLE -> drops.add(new ItemStack(complete ? SbbItems.FIRED_CRUCIBLE.get() : SbbItems.UNFIRED_CRUCIBLE.get()));
            case MOLD -> drops.add(new ItemStack(complete ? SbbItems.CASTING_MOLD.get() : SbbItems.UNFIRED_MOLD.get()));
            case CHARCOAL -> drops.add(complete ? new ItemStack(Items.CHARCOAL, 4) : new ItemStack(SbbItems.WOOD_BILLET.get()));
            case COPPER_PROOF -> {
                drops.add(new ItemStack(complete ? SbbItems.COPPER_BEAD.get() : SbbItems.PREPARED_COPPER.get()));
                if (!complete && charcoalCharge) drops.add(new ItemStack(Items.CHARCOAL));
                if (firedCrucible) drops.add(new ItemStack(SbbItems.FIRED_CRUCIBLE.get()));
                if (castingMold) drops.add(new ItemStack(SbbItems.CASTING_MOLD.get()));
            }
            case EMPTY -> { }
        }
        if (!complete && firingFuel) drops.add(new ItemStack(SbbItems.FIREWOOD.get()));
        process.reset();
        charcoalCharge = false;
        firingFuel = false;
        firedCrucible = false;
        castingMold = false;
        lastUser = null;
        lastTeam = null;
        setChanged();
        return drops;
    }

    private void onCompleted(ServerLevel level) {
        ServerPlayer actor = lastUser == null ? null : level.getServer().getPlayerList().getPlayer(lastUser);
        switch (process.mode()) {
            case POTTERY -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.PIT_FIRED);
                SbbMilestones.complete(level.getServer(), Milestone.PIT_KILN, lastUser, lastTeam, actor);
            }
            case CRUCIBLE -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.PIT_FIRED);
                SbbMilestones.complete(level.getServer(), Milestone.PIT_KILN, lastUser, lastTeam, actor);
            }
            case MOLD -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.PIT_FIRED);
                SbbMilestones.complete(level.getServer(), Milestone.PIT_KILN, lastUser, lastTeam, actor);
            }
            case CHARCOAL -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.CHARCOAL);
                SbbMilestones.complete(level.getServer(), Milestone.CHARCOAL, lastUser, lastTeam, actor);
            }
            case COPPER_PROOF -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.CONTROLLED_COPPER);
                SbbMilestones.complete(level.getServer(), Milestone.COPPER_PROOF, lastUser, lastTeam, actor);
            }
            case EMPTY -> { }
        }
    }

    private boolean hasEarthWalls(Level level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockState side = level.getBlockState(pos.relative(direction));
            if (!side.is(BlockTags.DIRT) && !side.is(net.minecraft.world.level.block.Blocks.CLAY)
                    && !side.is(net.minecraft.world.level.block.Blocks.MUD)) return false;
        }
        return true;
    }

    private boolean hasLitCampfire(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.getBlock() instanceof CampfireBlock && below.getValue(CampfireBlock.LIT);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("mode", process.mode().id());
        tag.putInt("progress", process.progressTicks());
        tag.putBoolean("complete", process.complete());
        tag.putBoolean("charcoal_charge", charcoalCharge);
        tag.putBoolean("firing_fuel", firingFuel);
        tag.putBoolean("fired_crucible", firedCrucible);
        tag.putBoolean("casting_mold", castingMold);
        if (lastUser != null) tag.putUUID("last_user", lastUser);
        if (lastTeam != null) tag.putUUID("last_team", lastTeam);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        process.restore(PitKilnMode.parseOrEmpty(tag.getString("mode")), tag.getInt("progress"), tag.getBoolean("complete"));
        charcoalCharge = tag.getBoolean("charcoal_charge");
        firingFuel = tag.getBoolean("firing_fuel");
        firedCrucible = tag.getBoolean("fired_crucible");
        castingMold = tag.getBoolean("casting_mold");
        lastUser = tag.hasUUID("last_user") ? tag.getUUID("last_user") : null;
        lastTeam = tag.hasUUID("last_team") ? tag.getUUID("last_team") : lastUser;
    }

    private static boolean ensureMilestone(ServerPlayer player, java.util.Set<Milestone> completed,
                                           Milestone milestone) {
        if (completed.contains(milestone)) return true;
        if (!MilestoneDependencyPolicy.canComplete(milestone, completed).allowed()) return false;
        return SbbMilestones.complete(player.server, milestone, player);
    }
}
