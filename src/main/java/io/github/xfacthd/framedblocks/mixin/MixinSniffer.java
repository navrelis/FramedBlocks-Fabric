package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to the digging sound of the {@link Sniffer} which replaces the block-only
 * {@code BlockState#getSounds(LevelReader)} with the position and entity sensitive
 * {@code IBlockStateExtension#getSounds(LevelReader, BlockPos, Entity)}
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
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"
            )
    )
    private BlockSoundSet framedblocks$getPositionalSounds(BlockState state, LevelReader level, Operation<BlockSoundSet> original)
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            Sniffer self = (Sniffer) (Object) this;
            return BlockHooks.getSounds(state, self.level(), getHeadBlock().below(), self);
        }
        return original.call(state, level);
    }
}
