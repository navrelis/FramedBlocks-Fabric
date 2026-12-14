package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.common.block.rail.IPoweredRailBlock;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Treats framed powered and activator rails like their vanilla counterparts in the minecart code ({@code getRedstoneDirection()}: powered rail).
 * Vanilla compares the block identity, NeoForge checks {@code PoweredRailBlock#isActivatorRail()}, the equivalent
 * here is the rail kind ({@link IPoweredRailBlock#getRailKind(Block)})
 */
@Mixin(AbstractMinecart.class)
public abstract class MixinAbstractMinecart
{
    @WrapOperation(
            method = "getRedstoneDirection",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z")
    )
    private boolean framedblocks$treatFramedRailsLikeVanillaRails(BlockState state, Object block, Operation<Boolean> original)
    {
        return original.call(state, block) || IPoweredRailBlock.isFramedRailOfKind(state, (Block) block);
    }
}
