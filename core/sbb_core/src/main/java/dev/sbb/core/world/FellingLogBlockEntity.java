package dev.sbb.core.world;

import dev.sbb.core.SbbCore;
import dev.sbb.core.policy.TreeFellingPolicy;
import dev.sbb.core.registry.SbbBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Persists the exact bounded felling plan so logout/restart never resets or changes the material. */
public final class FellingLogBlockEntity extends BlockEntity {
    private BlockState originalBase = Blocks.OAK_LOG.defaultBlockState();
    private List<StoredLog> plannedLogs = List.of();
    private int requiredStrikes;
    private int completedStrikes;

    public FellingLogBlockEntity(BlockPos pos, BlockState state) {
        super(SbbBlockEntities.FELLING_LOG.get(), pos, state);
    }

    public void initialize(TreeFellingScanner.Plan plan) {
        if (plan.logs().isEmpty()) throw new IllegalArgumentException("felling plan cannot be empty");
        this.plannedLogs = List.copyOf(plan.logs());
        this.originalBase = plannedLogs.stream().filter(entry -> entry.relativePos().equals(BlockPos.ZERO))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("felling plan lacks base log")).state();
        this.requiredStrikes = plan.requiredStrikes();
        this.completedStrikes = 1;
        setChanged();
    }

    public boolean initialized() {
        return requiredStrikes > 0 && !plannedLogs.isEmpty();
    }

    public TreeFellingPolicy.StrikeResult strike() {
        TreeFellingPolicy.StrikeResult result = TreeFellingPolicy.strike(completedStrikes, requiredStrikes);
        if (result.accepted()) {
            completedStrikes = result.completedStrikes();
            setChanged();
        }
        return result;
    }

    public int requiredStrikes() {
        return requiredStrikes;
    }

    public int completedStrikes() {
        return completedStrikes;
    }

    public List<StoredLog> plannedLogs() {
        return List.copyOf(plannedLogs);
    }

    public ItemStack recoveryStack() {
        var item = originalBase.getBlock().asItem();
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("original_base", NbtUtils.writeBlockState(originalBase));
        tag.putInt("required_strikes", requiredStrikes);
        tag.putInt("completed_strikes", completedStrikes);
        ListTag entries = new ListTag();
        for (StoredLog log : plannedLogs) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("x", log.relativePos().getX());
            entry.putInt("y", log.relativePos().getY());
            entry.putInt("z", log.relativePos().getZ());
            entry.put("state", NbtUtils.writeBlockState(log.state()));
            entries.add(entry);
        }
        tag.put("planned_logs", entries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        HolderGetter<Block> blocks = this.level != null
                ? this.level.holderLookup(Registries.BLOCK)
                : BuiltInRegistries.BLOCK.asLookup();
        if (tag.contains("original_base", Tag.TAG_COMPOUND)) {
            originalBase = NbtUtils.readBlockState(blocks, tag.getCompound("original_base"));
        }
        requiredStrikes = tag.getInt("required_strikes");
        completedStrikes = tag.getInt("completed_strikes");
        List<StoredLog> restored = new ArrayList<>();
        ListTag entries = tag.getList("planned_logs", Tag.TAG_COMPOUND);
        for (int index = 0; index < entries.size(); index++) {
            CompoundTag entry = entries.getCompound(index);
            BlockState state = NbtUtils.readBlockState(blocks, entry.getCompound("state"));
            restored.add(new StoredLog(new BlockPos(entry.getInt("x"), entry.getInt("y"), entry.getInt("z")), state));
        }
        plannedLogs = List.copyOf(restored);
        if (!initialized()) {
            SbbCore.LOGGER.error("Loaded invalid felling workpiece at {}. It remains recoverable as {}.",
                    worldPosition, BuiltInRegistries.BLOCK.getKey(originalBase.getBlock()));
            requiredStrikes = 0;
            completedStrikes = 0;
            plannedLogs = List.of();
        } else {
            completedStrikes = Math.max(1, Math.min(completedStrikes, requiredStrikes - 1));
        }
    }

    public record StoredLog(BlockPos relativePos, BlockState state) {
        public StoredLog {
            relativePos = relativePos.immutable();
        }
    }
}
