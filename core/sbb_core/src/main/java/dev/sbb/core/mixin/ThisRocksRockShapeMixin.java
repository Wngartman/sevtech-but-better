package dev.sbb.core.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Replaces the provider's full 16x16 slab selector with a compact natural stone profile. */
@Pseudo
@Mixin(targets = "eu.midnightdust.motschen.rocks.block.Rock", remap = false)
abstract class ThisRocksRockShapeMixin {
    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true, remap = false)
    private void sbb$compactGroundRock(BlockState state, BlockGetter level, BlockPos pos,
                                       CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(Shapes.or(
                Block.box(3.0D, 0.0D, 4.0D, 11.0D, 2.0D, 12.0D),
                Block.box(7.0D, 0.0D, 2.0D, 13.0D, 1.25D, 8.0D)));
    }
}
