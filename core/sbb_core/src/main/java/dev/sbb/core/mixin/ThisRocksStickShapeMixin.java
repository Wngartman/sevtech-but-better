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

/** Gives fallen branches a stepped diagonal selector instead of a full one-pixel slab. */
@Pseudo
@Mixin(targets = "eu.midnightdust.motschen.rocks.block.Stick", remap = false)
abstract class ThisRocksStickShapeMixin {
    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true, remap = false)
    private void sbb$branchProfile(BlockState state, BlockGetter level, BlockPos pos,
                                   CollisionContext context, CallbackInfoReturnable<VoxelShape> cir) {
        cir.setReturnValue(Shapes.or(
                Block.box(1.0D, 0.0D, 3.0D, 6.0D, 1.0D, 5.0D),
                Block.box(5.0D, 0.0D, 4.0D, 10.5D, 1.0D, 7.0D),
                Block.box(9.5D, 0.0D, 6.0D, 15.0D, 1.0D, 8.0D)));
    }
}
