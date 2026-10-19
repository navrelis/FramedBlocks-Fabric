package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link AbstractHorse#playStepSound(BlockPos, BlockState)} which replaces the
 * block-only {@code BlockState#getSoundType()} with the position and entity sensitive
 * {@code IBlockStateExtension#getSoundType(LevelReader, BlockPos, Entity)}. Vanilla looks at the block above the
 * block being walked on first (snow layers), then at the block itself
 */
@Mixin(AbstractHorse.class)
public class MixinAbstractHorse
{
    @WrapOperation(
            method = "playStepSound",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;",
                    ordinal = 0
            )
    )
    private SoundType framedblocks$getPositionalSoundTypeAbove(
            BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            AbstractHorse self = (AbstractHorse) (Object) this;
            return BlockHooks.getSoundType(state, self.level(), pos.above(), self);
        }
        return original.call(state);
    }

    @WrapOperation(
            method = "playStepSound",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;",
                    ordinal = 1
            )
    )
    private SoundType framedblocks$getPositionalSoundType(
            BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            AbstractHorse self = (AbstractHorse) (Object) this;
            return BlockHooks.getSoundType(state, self.level(), pos, self);
        }
        return original.call(state);
    }
}
