package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link ExplosionDamageCalculator#getBlockExplosionResistance} which replaces
 * the block-only {@code Block#getExplosionResistance()} with the position sensitive
 * {@code IBlockExtension#getExplosionResistance()}. Only framed blocks are diverted. The subclasses
 * ({@code EntityBasedExplosionDamageCalculator}, {@code SimpleExplosionDamageCalculator}) call through to this method
 */
@Mixin(ExplosionDamageCalculator.class)
public class MixinExplosionDamageCalculator
{
    @WrapOperation(
            method = "getBlockExplosionResistance",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/Block;getExplosionResistance()F")
    )
    private float framedblocks$getPositionalExplosionResistance(
            Block block,
            Operation<Float> original,
            @Local(argsOnly = true) Explosion explosion,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos,
            @Local(argsOnly = true) BlockState state
    )
    {
        if (block instanceof IFramedBlock)
        {
            return BlockHooks.getExplosionResistance(state, level, pos, explosion);
        }
        return original.call(block);
    }
}
