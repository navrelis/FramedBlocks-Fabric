package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link ChorusFlowerBlock#randomTick} which asks the block below the flower
 * ({@code IBlockExtension#canSustainPlant()}) to decide whether the flower may grow upwards. The survival check
 * ({@code canSurvive()}) is handled by {@link MixinPlantSurvival}.
 * <p>
 * Only the check of the block directly below the flower (the first {@code is(Block)} call of the method, the one for
 * end stone, verified against the 1.21.11 bytecode) is extended, the check of the soil below a stack of chorus plants
 * (limits the height of the stack) is not
 */
@Mixin(ChorusFlowerBlock.class)
public class MixinChorusFlowerBlock
{
    @ModifyExpressionValue(
            method = "randomTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z",
                    ordinal = 0
            )
    )
    private boolean framedblocks$growOnFramedBlock(
            boolean original,
            @Local(argsOnly = true) BlockState state,
            @Local(argsOnly = true) ServerLevel level,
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
