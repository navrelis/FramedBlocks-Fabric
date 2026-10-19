package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link WitherSkull#getBlockExplosionResistance} which asks the block
 * ({@code IBlockExtension#canEntityDestroy()}) instead of only checking the {@code minecraft:wither_immune} tag.
 * Framed blocks are diverted: the camo decides whether the block is immune. All other blocks keep running the
 * unmodified vanilla code
 */
@Mixin(WitherSkull.class)
public class MixinWitherSkull
{
    @WrapOperation(
            method = "getBlockExplosionResistance",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean framedblocks$handlePositionalDestruction(
            BlockState state,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockGetter level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.canEntityDestroy(state, level, pos, (WitherSkull) (Object) this);
        }
        return original.call(state);
    }
}
