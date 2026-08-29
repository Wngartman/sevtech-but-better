package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import dev.sbb.core.registry.SbbBlocks;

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
        if (!(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        }
        var surface = context.getLevel().getBlockState(context.getClickedPos());
        if (!surface.is(BlockTags.BASE_STONE_OVERWORLD) && !surface.is(SbbBlocks.PROCESSING_STUMP.get())) {
            player.displayClientMessage(Component.translatable("message.sbb_core.knapping.surface"), true);
            return InteractionResult.FAIL;
        }
        String progressKey = "knapping_in_progress";
        if (!SbbStateService.model(player.server).player(player.getUUID()).observations().contains(progressKey)) {
            SbbStateService.observe(player.server, player.getUUID(), progressKey);
            player.displayClientMessage(Component.translatable("message.sbb_core.knapping.first_strike"), true);
            return InteractionResult.SUCCESS;
        }
        SbbStateService.forgetObservation(player.server, player.getUUID(), progressKey);
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        ItemTransfer.giveOrDrop(player, new ItemStack(SbbItems.SHARP_FLAKE.get()));
        SbbMilestones.complete(player.server, Milestone.CUTTING_EDGE, player);
        player.displayClientMessage(Component.translatable("message.sbb_core.knapping.complete"), true);
        return InteractionResult.SUCCESS;
    }
}
