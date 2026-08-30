package dev.sbb.core.world;

import dev.sbb.core.advancement.SbbMilestones;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import dev.sbb.core.state.SbbWorldData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Persistent first layer of a sparse, multi-age ruined-hearth thread. */
public final class SealedHearthMarkerBlock extends Block {
    public SealedHearthMarkerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;

        String location = "ruin_site:" + level.dimension().location() + ":"
                + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        SbbStateService.observe(serverPlayer.server, serverPlayer.getUUID(), location);
        SbbWorldData data = SbbStateService.data(serverPlayer.server);
        if (data.model().publishArchiveEntry(location)) data.changed();
        if (data.model().publishArchiveEntry("echoes_beneath_soil")) data.changed();
        SbbMilestones.complete(serverPlayer.server, Milestone.RUIN_DISCOVERY, serverPlayer);
        serverPlayer.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                "message.sbb_core.ruin.first_layer", pos.getX(), pos.getY(), pos.getZ()));
        return InteractionResult.CONSUME;
    }
}
