package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to the block destruction in {@code WitherBoss#customServerAiStep()} which asks the
 * block at the position being destroyed ({@code IBlockExtension#canEntityDestroy()}) instead of only checking the
 * {@code minecraft:wither_immune} tag. Framed blocks are diverted: the camo decides whether the block is immune.
 * All other blocks keep running the unmodified vanilla code
 */
@Mixin(WitherBoss.class)
public class MixinWitherBoss
{
    @WrapOperation(
            method = "customServerAiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"
            )
    )
    private BlockState framedblocks$captureDestroyedPos(
            ServerLevel level, BlockPos pos, Operation<BlockState> original, @Share("framedblocks$destroyPos") LocalRef<BlockPos> posRef
    )
    {
        posRef.set(pos);
        return original.call(level, pos);
    }

    @WrapOperation(
            method = "customServerAiStep",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/boss/wither/WitherBoss;canDestroy(Lnet/minecraft/world/level/block/state/BlockState;)Z"
            )
    )
    private boolean framedblocks$handlePositionalDestruction(
            BlockState state, Operation<Boolean> original, @Share("framedblocks$destroyPos") LocalRef<BlockPos> posRef
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            WitherBoss self = (WitherBoss) (Object) this;
            return BlockHooks.canEntityDestroy(state, self.level(), posRef.get(), self);
        }
        return original.call(state);
    }
}
