package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/**
 * Stand-in for the NeoForge patch to {@link AbstractHorse#playStepSound(BlockPos, BlockState)} which replaces the
 * block-only {@code BlockState#getSounds(LevelReader)} with the position and entity sensitive
 * {@code IBlockStateExtension#getSounds(LevelReader, BlockPos, Entity)}. Vanilla uses the block above the
 * block being walked on if it is snow, which is never a framed block, so only the block being walked on is handled
 */
@Mixin(AbstractHorse.class)
public class MixinAbstractHorse
{
    @WrapOperation(
            method = "playStepSound",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundsAsHolder(Lnet/minecraft/world/level/LevelReader;)Ljava/util/Optional;"
            )
    )
    private Optional<Holder<BlockSoundSet>> framedblocks$getPositionalSounds(
            BlockState state, LevelReader level, Operation<Optional<Holder<BlockSoundSet>>> original, @Local(argsOnly = true) BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            AbstractHorse self = (AbstractHorse) (Object) this;
            return Optional.of(Holder.direct(BlockHooks.getSounds(state, self.level(), pos, self)));
        }
        return original.call(state, level);
    }
}
