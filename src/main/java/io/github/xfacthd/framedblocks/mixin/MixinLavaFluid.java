package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.LavaFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link LavaFluid} which replaces the block-only {@code BlockState#ignitedByLava()}
 * check with the position and face sensitive {@code IBlockExtension#ignitedByLava()}. Vanilla only has the
 * position-less private {@code isFlammable(LevelReader, BlockPos)}, NeoForge added a {@code Direction} parameter. The
 * call sites are diverted for framed blocks, the face is the one touched by the lava: the opposite of the direction
 * from the lava to the block
 */
@Mixin(LavaFluid.class)
public class MixinLavaFluid
{
    @WrapOperation(
            method = "hasFlammableNeighbours",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/material/LavaFluid;isFlammable(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"
            )
    )
    private boolean framedblocks$isNeighborFlammable(
            LavaFluid self,
            LevelReader level,
            BlockPos neighborPos,
            Operation<Boolean> original,
            @Local(argsOnly = true) BlockPos lavaPos
    )
    {
        Direction face = Direction.getApproximateNearest(
                lavaPos.getX() - neighborPos.getX(), lavaPos.getY() - neighborPos.getY(), lavaPos.getZ() - neighborPos.getZ()
        );
        return framedblocks$isFlammable(self, level, neighborPos, face, original);
    }

    @WrapOperation(
            method = "randomTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/material/LavaFluid;isFlammable(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"
            )
    )
    private boolean framedblocks$isBlockBelowFireFlammable(
            LavaFluid self, LevelReader level, BlockPos pos, Operation<Boolean> original
    )
    {
        // The block checked in randomTick() is the one the fire would be placed on top of
        return framedblocks$isFlammable(self, level, pos, Direction.UP, original);
    }

    private static boolean framedblocks$isFlammable(
            LavaFluid self, LevelReader level, BlockPos pos, Direction face, Operation<Boolean> original
    )
    {
        // Same guard as vanilla, a state lookup in an unloaded chunk must be avoided
        if (level.isInsideBuildHeight(pos.getY()) && !level.hasChunkAt(pos))
        {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof IFramedBlock)
        {
            return BlockHooks.ignitedByLava(state, level, pos, face);
        }
        return original.call(self, level, pos);
    }
}
