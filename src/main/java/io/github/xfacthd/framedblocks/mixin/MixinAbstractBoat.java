package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link AbstractBoat#getGroundFriction()} which replaces the block-only
 * {@code Block#getFriction()} of the blocks under the boat with the position and entity sensitive
 * {@code IBlockExtension#getFriction()}. Only framed blocks are diverted
 */
@Mixin(AbstractBoat.class)
public class MixinAbstractBoat
{
    @WrapOperation(
            method = "getGroundFriction",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getFriction()F")
    )
    private float framedblocks$getPositionalFriction(
            Block block, Operation<Float> original, @Local BlockPos.MutableBlockPos pos, @Local BlockState state
    )
    {
        if (block instanceof IFramedBlock)
        {
            AbstractBoat self = (AbstractBoat) (Object) this;
            return BlockHooks.getFriction(state, self.level(), pos, self);
        }
        return original.call(block);
    }
}
