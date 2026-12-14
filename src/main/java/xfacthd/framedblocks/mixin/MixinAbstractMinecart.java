package xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.NewMinecartBehavior;
import net.minecraft.world.entity.vehicle.OldMinecartBehavior;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xfacthd.framedblocks.common.block.rail.IPoweredRailBlock;

/**
 * Makes minecarts treat framed powered and activator rails like their vanilla counterparts
 */
@Mixin({ AbstractMinecart.class, OldMinecartBehavior.class, NewMinecartBehavior.class })
public class MixinAbstractMinecart
{
    @WrapOperation(
            method = { "tick", "moveAlongTrack", "getRedstoneDirection", "calculateHaltTrackSpeed", "calculateBoostTrackSpeed" },
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"
            )
    )
    private boolean framedblocks$treatFramedRailsAsVanilla(BlockState state, Block block, Operation<Boolean> original)
    {
        if (original.call(state, block))
        {
            return true;
        }
        int kind = IPoweredRailBlock.getRailKind(state.getBlock());
        return (block == Blocks.ACTIVATOR_RAIL && kind == IPoweredRailBlock.KIND_ACTIVATOR) ||
               (block == Blocks.POWERED_RAIL && kind == IPoweredRailBlock.KIND_POWERED);
    }
}
