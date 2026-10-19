package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to the digging sound of the {@link Sniffer} which replaces the block-only
 * {@code BlockState#getSoundType()} with the position and entity sensitive
 * {@code IBlockStateExtension#getSoundType(LevelReader, BlockPos, Entity)}
 */
@Mixin(Sniffer.class)
public abstract class MixinSniffer
{
    @Shadow
    protected abstract BlockPos getHeadBlock();

    @WrapOperation(
            method = "emitDiggingParticles",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"
            )
    )
    private SoundType framedblocks$getPositionalSoundType(BlockState state, Operation<SoundType> original)
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            Sniffer self = (Sniffer) (Object) this;
            return BlockHooks.getSoundType(state, self.level(), getHeadBlock().below(), self);
        }
        return original.call(state);
    }
}
