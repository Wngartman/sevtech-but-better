package dev.sbb.core.item;

import com.enviouse.progressivestages.common.team.TeamProvider;
import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Extracts a bounded copper sample without exposing vanilla raw-copper processing. */
public final class StoneHammerItem extends Item {
    public StoneHammerItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onCraftedBy(ItemStack stack, net.minecraft.world.level.Level level,
                            net.minecraft.world.entity.player.Player player) {
        super.onCraftedBy(stack, level, player);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            SbbMilestones.complete(serverPlayer.server, Milestone.STONE_TOOLS, serverPlayer);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) return InteractionResult.PASS;
        BlockPos pos = context.getClickedPos();
        BlockState state = context.getLevel().getBlockState(pos);
        if (!state.is(Blocks.COPPER_ORE) && !state.is(Blocks.DEEPSLATE_COPPER_ORE)) return InteractionResult.PASS;

        var teamId = TeamProvider.getInstance().getTeamId(player);
        if (!SbbStateService.model(player.server).teamMilestones(teamId).contains(Milestone.HIGH_HEAT_KILN)) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "The vein is still unknown. Build and prove a high-heat kiln before prospecting."), true);
            return InteractionResult.FAIL;
        }

        context.getLevel().setBlock(pos, state.is(Blocks.DEEPSLATE_COPPER_ORE)
                ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
        ItemTransfer.giveOrDrop(player, new ItemStack(dev.sbb.core.registry.SbbItems.COPPER_SAMPLE.get()));
        ItemTransfer.damageOne(context.getItemInHand());
        context.getLevel().playSound(null, pos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.7F, 0.8F);
        SbbMilestones.complete(player.server, Milestone.PROSPECTING, player);
        return InteractionResult.SUCCESS;
    }
}
