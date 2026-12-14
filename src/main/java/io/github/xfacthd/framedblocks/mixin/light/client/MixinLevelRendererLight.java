package io.github.xfacthd.framedblocks.mixin.light.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The packed light used for block rendering is raised to the emission of the block, which must be the per-position
 * value for framed blocks (NeoForge calls {@code getLightEmission(level, pos)} here). Used by vanilla and Indigo
 * terrain rendering; render regions are resolved to their level by {@code MixinRenderSectionRegion}
 */
@Mixin(LevelRenderer.class)
public abstract class MixinLevelRendererLight
{
    @ModifyExpressionValue(
            method = "getLightColor(Lnet/minecraft/client/renderer/LevelRenderer$BrightnessGetter;Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I")
    )
    private static int framedblocks$getEmissionAtPos(
            int original, LevelRenderer.BrightnessGetter brightnessGetter, BlockAndTintGetter level, BlockState state, BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getLightEmission(state, level, pos);
        }
        return original;
    }
}
