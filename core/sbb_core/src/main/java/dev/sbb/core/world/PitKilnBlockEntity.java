package dev.sbb.core.world;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.process.PitKilnMode;
import dev.sbb.core.process.PitKilnProcess;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.registry.SbbBlockEntities;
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
    private boolean firedCrucible;
    private UUID lastUser;

    public PitKilnBlockEntity(BlockPos pos, BlockState state) {
        super(SbbBlockEntities.PIT_KILN.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, PitKilnBlockEntity kiln) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        PitKilnProcess.TickResult result = kiln.process.tick(kiln.hasEarthWalls(level, pos), kiln.hasLitCampfire(level, pos),
                kiln.charcoalCharge, kiln.firedCrucible);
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
        else if (held.is(SbbItems.WOOD_BILLET.get())) mode = PitKilnMode.CHARCOAL;
        else if (held.is(Items.RAW_COPPER)) mode = PitKilnMode.COPPER_PROOF;
        else return false;

        if (process.mode() != PitKilnMode.EMPTY) return false;
        int charcoalSlot = -1;
        int crucibleSlot = -1;
        if (mode == PitKilnMode.COPPER_PROOF) {
            charcoalSlot = player.getInventory().findSlotMatchingItem(new ItemStack(Items.CHARCOAL));
            crucibleSlot = player.getInventory().findSlotMatchingItem(new ItemStack(SbbItems.FIRED_CRUCIBLE.get()));
            if (!ProgressionPolicy.canMakeCopperProof(SbbStateService.model(player.server).heatTier(),
                    charcoalSlot >= 0, crucibleSlot >= 0).allowed()) return false;
        }
        if (!process.insert(mode)) return false;
        if (mode == PitKilnMode.COPPER_PROOF) {
            if (!player.getAbilities().instabuild) player.getInventory().getItem(charcoalSlot).shrink(1);
            charcoalCharge = true;
            firedCrucible = true;
        }
        if (!player.getAbilities().instabuild) held.shrink(1);
        lastUser = player.getUUID();
        setChanged();
        return true;
    }

    public boolean retrieve(ServerPlayer player) {
        PitKilnMode completed = process.extractCompleted();
        if (completed == PitKilnMode.EMPTY) return false;
        ItemStack result = switch (completed) {
            case POTTERY -> new ItemStack(SbbItems.FIRED_VESSEL.get());
            case CRUCIBLE -> new ItemStack(SbbItems.FIRED_CRUCIBLE.get());
            case CHARCOAL -> new ItemStack(Items.CHARCOAL, 4);
            case COPPER_PROOF -> new ItemStack(SbbItems.COPPER_BEAD.get());
            case EMPTY -> ItemStack.EMPTY;
        };
        charcoalCharge = false;
        firedCrucible = false;
        setChanged();
        ItemTransfer.giveOrDrop(player, result);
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
            case CHARCOAL -> drops.add(complete ? new ItemStack(Items.CHARCOAL, 4) : new ItemStack(SbbItems.WOOD_BILLET.get()));
            case COPPER_PROOF -> {
                drops.add(new ItemStack(complete ? SbbItems.COPPER_BEAD.get() : Items.RAW_COPPER));
                if (!complete && charcoalCharge) drops.add(new ItemStack(Items.CHARCOAL));
            }
            case EMPTY -> { }
        }
        process.reset();
        charcoalCharge = false;
        firedCrucible = false;
        lastUser = null;
        setChanged();
        return drops;
    }

    private void onCompleted(ServerLevel level) {
        ServerPlayer actor = lastUser == null ? null : level.getServer().getPlayerList().getPlayer(lastUser);
        switch (process.mode()) {
            case POTTERY -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.PIT_FIRED);
                SbbMilestones.complete(level.getServer(), Milestone.PIT_KILN, lastUser, actor);
            }
            case CRUCIBLE -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.PIT_FIRED);
                SbbMilestones.complete(level.getServer(), Milestone.PIT_KILN, lastUser, actor);
            }
            case CHARCOAL -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.CHARCOAL);
                SbbMilestones.complete(level.getServer(), Milestone.CHARCOAL, actor);
            }
            case COPPER_PROOF -> {
                SbbStateService.raiseHeat(level.getServer(), HeatTier.CONTROLLED_COPPER);
                SbbMilestones.complete(level.getServer(), Milestone.COPPER_PROOF, actor);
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
        tag.putBoolean("fired_crucible", firedCrucible);
        if (lastUser != null) tag.putUUID("last_user", lastUser);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        process.restore(PitKilnMode.parseOrEmpty(tag.getString("mode")), tag.getInt("progress"), tag.getBoolean("complete"));
        charcoalCharge = tag.getBoolean("charcoal_charge");
        firedCrucible = tag.getBoolean("fired_crucible");
        lastUser = tag.hasUUID("last_user") ? tag.getUUID("last_user") : null;
    }
}
