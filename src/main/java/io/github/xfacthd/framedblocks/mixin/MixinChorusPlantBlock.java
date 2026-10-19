package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link ChorusPlantBlock#canSurvive} which asks the block below the plant
 * ({@code IBlockExtension#canSustainPlant()}) after the checks of the neighbouring plants. The soil of the
 * horizontal neighbours must stay untouched, so only the last {@code is()} check of the method, the one for end stone
 * on the block directly below the plant (ordinal 4: neighbour {@code is(this)}, neighbour-below {@code is(this)},
 * neighbour-below {@code is(END_STONE)}, below {@code is(this)}, below {@code is(END_STONE)}), is extended.
 * Verified against the 1.21.11 bytecode
 */
@Mixin(ChorusPlantBlock.class)
public class MixinChorusPlantBlock
{
    @ModifyExpressionValue(
            method = "canSurvive",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z",
                    ordinal = 4
            )
    )
    private boolean framedblocks$canSurviveOnFramedBlock(
            boolean original,
            @Local(argsOnly = true) BlockState state,
            @Local(argsOnly = true) LevelReader level,
            @Local(argsOnly = true) BlockPos pos
    )
    {
        if (original)
        {
            return true;
        }
        BlockPos soilPos = pos.below();
        BlockState soil = level.getBlockState(soilPos);
        return soil.getBlock() instanceof IFramedBlock && BlockHooks.canSustainPlant(soil, level, soilPos, Direction.UP, state) == TriState.TRUE;
    }
}
