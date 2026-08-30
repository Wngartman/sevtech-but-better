package dev.sbb.core.item;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.Milestone;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

/** A reusable handstone that proves grinding and prepares copper-bearing samples. */
public final class HandstoneItem extends Item {
    public HandstoneItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getPlayer() instanceof ServerPlayer player)) return InteractionResult.PASS;
        if (!context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.STONE)
                && !context.getLevel().getBlockState(context.getClickedPos()).is(Blocks.COBBLESTONE)
                && !context.getLevel().getBlockState(context.getClickedPos()).is(dev.sbb.core.registry.SbbBlocks.PROCESSING_STUMP.get())) {
            return InteractionResult.PASS;
        }

        InteractionHand materialHand = context.getHand() == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack material = player.getItemInHand(materialHand);
        ItemStack output;
        if (material.is(SbbItems.COPPER_SAMPLE.get())) {
            output = new ItemStack(SbbItems.PREPARED_COPPER.get());
        } else if (material.is(SbbItems.LOOSE_STONE.get())) {
            output = new ItemStack(net.minecraft.world.item.Items.GRAVEL);
        } else {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Place a loose stone or identified copper sample in the other hand, then grind it on stone or the stump."), true);
            return InteractionResult.FAIL;
        }

        if (!player.getAbilities().instabuild) material.shrink(1);
        ItemTransfer.giveOrDrop(player, output);
        ItemTransfer.damageOne(context.getItemInHand());
        context.getLevel().playSound(null, context.getClickedPos(), SoundEvents.GRINDSTONE_USE,
                SoundSource.BLOCKS, 0.6F, 0.75F);
        SbbMilestones.complete(player.server, Milestone.GRIND_AND_CRUSH, player);
        if (output.is(SbbItems.PREPARED_COPPER.get())) {
            SbbMilestones.complete(player.server, Milestone.PREPARED_COPPER, player);
        }
        return InteractionResult.SUCCESS;
    }
}
