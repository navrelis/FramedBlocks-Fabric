package io.github.xfacthd.framedblocks.mixin.client.effects;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.platform.client.ClientBlockEffects;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Replacement for NeoForge's {@code IClientBlockExtensions#playBreakSound()}, hooks the block break sound of
 * level event 2001 ({@code LevelEvent.PARTICLES_DESTROY_BLOCK}) by handing vanilla an empty sound set if the
 * break sound was played by the block's client effects
 */
@Mixin(LevelEventHandler.class)
public abstract class MixinLevelEventHandlerBreakSound
{
    @WrapOperation(
            method = "levelEvent",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;getSounds(Lnet/minecraft/world/level/LevelReader;)Lnet/minecraft/world/level/block/sounds/BlockSoundSet;"
            )
    )
    private BlockSoundSet framedblocks$handleBreakSound(
            BlockState state, LevelReader level, Operation<BlockSoundSet> original, @Local(argsOnly = true) BlockPos pos
    )
    {
        if (level instanceof Level realLevel && ClientBlockEffects.of(state).playBreakSound(state, realLevel, pos))
        {
            return BlockSoundSet.EMPTY;
        }
        return original.call(state, level);
    }
}
