package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.common.block.rail.IPoweredRailBlock;
import net.minecraft.world.entity.vehicle.minecart.NewMinecartBehavior;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Treats framed powered and activator rails like their vanilla counterparts in the minecart code (new (experimental) minecart behavior, activator rail in {@code moveAlongTrack()}, powered rail in the halt/boost speed calculations).
 * Vanilla compares the block identity, NeoForge checks {@code PoweredRailBlock#isActivatorRail()}, the equivalent
 * here is the rail kind ({@link IPoweredRailBlock#getRailKind(Block)})
 */
@Mixin(NewMinecartBehavior.class)
public abstract class MixinNewMinecartBehavior
{
    @WrapOperation(
            method = { "moveAlongTrack", "calculateHaltTrackSpeed", "calculateBoostTrackSpeed" },
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
    )
    private boolean framedblocks$treatFramedRailsLikeVanillaRails(BlockState state, Block block, Operation<Boolean> original)
    {
        return original.call(state, block) || IPoweredRailBlock.isFramedRailOfKind(state, block);
    }
}
