package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link CactusBlock#canSurvive} which asks the block below the cactus
 * ({@code IBlockExtension#canSustainPlant()}). The soil check ({@code minecraft:sand} tag) comes after the check for
 * solid blocks next to the cactus, which must stay in effect for framed soil, so only the soil check is extended
 */
@Mixin(CactusBlock.class)
public class MixinCactusBlock
{
    @ModifyExpressionValue(
            method = "canSurvive",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z")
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
