package io.github.xfacthd.framedblocks.mixin.light;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for NeoForge's {@code IBlockStateExtension#onBlockStateChange()} hook, which NeoForge calls on the new
 * state right after the POI update at the end of a successful {@code Level#setBlock()}, i.e. after the neighbor and
 * shape updates, on both sides. Dispatches to {@link IFramedBlock#onBlockStateChange}
 */
@Mixin(Level.class)
public abstract class MixinLevelBlockStateChange
{
    @WrapOperation(
            method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;updatePOIOnBlockStateChange(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V"
            )
    )
    private void framedblocks$callOnBlockStateChange(
            Level level, BlockPos pos, BlockState oldState, BlockState newState, Operation<Void> original
    )
    {
        original.call(level, pos, oldState, newState);
        if (newState.getBlock() instanceof IFramedBlock block)
        {
            block.onBlockStateChange(level, pos, oldState, newState);
        }
    }
}
