package io.github.xfacthd.framedblocks.mixin.light.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.model.data.AbstractFramedBlockData;
import io.github.xfacthd.framedblocks.platform.model.ModelDataHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The packed light used for block rendering is raised to the emission of the block, which must be the per-position
 * value for framed blocks (NeoForge calls {@code getLightEmission(level, pos)} here). Used by vanilla and Indigo
 * terrain rendering; render regions are resolved to their level by {@code MixinRenderSectionRegion}.
 * <p>
 * The emissive rendering predicate of a state no longer gets the level and position, so emissive camos are applied here
 */
@Mixin(LightCoordsUtil.class)
public abstract class MixinLightCoordsUtil
{
    private static final String GET_LIGHT_COORDS = "getLightCoords(Lnet/minecraft/util/LightCoordsUtil$BrightnessGetter;Lnet/minecraft/world/level/BlockAndLightGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I";

    @ModifyExpressionValue(method = GET_LIGHT_COORDS, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;emissiveRendering()Z"))
    private static boolean framedblocks$isEmissiveAtPos(
            boolean original, LightCoordsUtil.BrightnessGetter brightnessGetter, BlockAndLightGetter level, BlockState state, BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock)
        {
            AbstractFramedBlockData fbData = ModelDataHelper.get(level, pos).get(AbstractFramedBlockData.PROPERTY);
            return fbData != null && fbData.isCamoEmissive();
        }
        return original;
    }

    @ModifyExpressionValue(method = GET_LIGHT_COORDS, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I"))
    private static int framedblocks$getEmissionAtPos(
            int original, LightCoordsUtil.BrightnessGetter brightnessGetter, BlockAndLightGetter level, BlockState state, BlockPos pos
    )
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getLightEmission(state, level, pos);
        }
        return original;
    }
}
