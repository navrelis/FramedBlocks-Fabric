package io.github.xfacthd.framedblocks.mixin.light;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.xfacthd.framedblocks.platform.light.AuxLight;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightEngine.class)
public class MixinLightEngine
{
    /**
     * The cached emission of a framed block does not change with its dynamic emission (glowing property), without
     * this neither {@code LevelChunk#setBlockState()} nor {@code ProtoChunk#setBlockState()} would react to it.
     * Stands in for NeoForge's {@code hasDynamicLightEmission()} check in this method
     */
    @ModifyReturnValue(method = "hasDifferentLightProperties", at = @At("RETURN"))
    private static boolean framedblocks$checkDynamicEmissionChanged(boolean original, BlockState firstState, BlockState secondState)
    {
        return original || AuxLight.hasDynamicEmission(firstState) != AuxLight.hasDynamicEmission(secondState);
    }
}
