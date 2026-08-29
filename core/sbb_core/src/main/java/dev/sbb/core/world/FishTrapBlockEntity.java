package dev.sbb.core.world;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.item.ItemTransfer;
import dev.sbb.core.registry.SbbBlockEntities;
import dev.sbb.core.state.Milestone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FishTrapBlockEntity extends BlockEntity {
    public static final int CATCH_TICKS = 20 * 60;
    private int progress;
    private boolean ready;

    public FishTrapBlockEntity(BlockPos pos, BlockState state) {
        super(SbbBlockEntities.FISH_TRAP.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FishTrapBlockEntity trap) {
        if (trap.ready || level.getGameTime() % 20 != 0) return;
        boolean water = false;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (level.getFluidState(pos.relative(direction)).is(FluidTags.WATER)) {
                water = true;
                break;
            }
        }
        if (!water) return;
        trap.progress += 20;
        if (trap.progress >= CATCH_TICKS) trap.ready = true;
        trap.setChanged();
    }

    public boolean service(ServerPlayer player) {
        if (!ready) return false;
        ready = false;
        progress = 0;
        setChanged();
        ItemTransfer.giveOrDrop(player, new ItemStack(Items.COD));
        SbbMilestones.complete(player.server, Milestone.FOOD_FROM_WATER, player);
        return true;
    }

    public int progress() { return progress; }
    public boolean ready() { return ready; }

    public ItemStack drainRecoveryDrop() {
        if (!ready) return ItemStack.EMPTY;
        ready = false;
        progress = 0;
        setChanged();
        return new ItemStack(Items.COD);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("progress", progress);
        tag.putBoolean("ready", ready);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = Math.clamp(tag.getInt("progress"), 0, CATCH_TICKS);
        ready = tag.getBoolean("ready");
    }
}
