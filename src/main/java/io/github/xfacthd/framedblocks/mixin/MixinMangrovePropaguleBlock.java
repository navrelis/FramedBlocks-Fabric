package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link MangrovePropaguleBlock#canSurvive} which asks the block above a hanging
 * propagule ({@code IBlockExtension#canSustainPlant()}, queried for the downwards face). The non-hanging case ends up
 * in {@code VegetationBlock#canSurvive()} and is handled by {@link MixinPlantSurvival}
 */
@Mixin(MangrovePropaguleBlock.class)
public class MixinMangrovePropaguleBlock
{
    @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
    private boolean framedblocks$canSurviveHangingFromFramedBlock(
            boolean original,
            @Local(argsOnly = true) BlockState state,
            @Local(argsOnly = true) LevelReader level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (original || !state.getValue(MangrovePropaguleBlock.HANGING))
        {
            return original;
        }
        BlockPos soilPos = pos.above();
        BlockState soil = level.getBlockState(soilPos);
        return soil.getBlock() instanceof IFramedBlock && BlockHooks.canSustainPlant(soil, level, soilPos, Direction.DOWN, state) == TriState.TRUE;
    }
}
