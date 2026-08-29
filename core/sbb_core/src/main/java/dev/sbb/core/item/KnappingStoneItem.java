package dev.sbb.core.item;

import dev.sbb.core.policy.KnappingPolicy;
import dev.sbb.core.registry.SbbBlocks;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public final class KnappingStoneItem extends Item {
    public KnappingStoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide) player.displayClientMessage(Component.translatable("message.sbb_core.knapping.surface"), true);
        return InteractionResultHolder.fail(held);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.FAIL;
        Level level = context.getLevel();
        var support = level.getBlockState(context.getClickedPos());
        var target = context.getClickedPos().above();
        boolean canPlace = KnappingPolicy.canPlace(
                context.getClickedFace() == net.minecraft.core.Direction.UP,
                support.isFaceSturdy(level, context.getClickedPos(), net.minecraft.core.Direction.UP),
                level.getBlockState(target).isAir(),
                level.getFluidState(target).isEmpty());
        if (!canPlace) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.sbb_core.knapping.surface"), true);
            }
            return InteractionResult.FAIL;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.FAIL;
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        level.setBlock(target, SbbBlocks.KNAPPING_SURFACE.get().defaultBlockState(), Block.UPDATE_ALL);
        level.playSound(null, target, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.65F, 1.25F);
        serverPlayer.displayClientMessage(Component.translatable("message.sbb_core.knapping.placed"), true);
        return InteractionResult.CONSUME;
    }
}
