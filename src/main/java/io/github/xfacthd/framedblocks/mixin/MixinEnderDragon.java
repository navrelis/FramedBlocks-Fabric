package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@code EnderDragon#checkWalls()} which asks the block at the position being
 * destroyed ({@code IBlockExtension#canEntityDestroy()}) in addition to the {@code minecraft:dragon_immune} tag.
 * Framed blocks are diverted: the camo decides whether the block is immune. All other blocks keep running the
 * unmodified vanilla code
 */
@Mixin(EnderDragon.class)
public class MixinEnderDragon
{
    @WrapOperation(
            method = "checkWalls",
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
            method = "checkWalls",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z"
            )
    )
    private boolean framedblocks$handlePositionalImmunity(
            BlockState state,
            TagKey<Block> tag,
            Operation<Boolean> original,
            @Share("framedblocks$destroyPos") LocalRef<BlockPos> posRef
    )
    {
        boolean result = original.call(state, tag);
        if (!result && tag == BlockTags.DRAGON_IMMUNE && state.getBlock() instanceof IFramedBlock)
        {
            EnderDragon self = (EnderDragon) (Object) this;
            return !BlockHooks.canEntityDestroy(state, self.level(), posRef.get(), self);
        }
        return result;
    }
}
