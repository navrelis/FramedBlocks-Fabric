package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patch to {@link BambooStalkBlock#getStateForPlacement} which asks the block below the
 * bamboo ({@code IBlockExtension#canSustainPlant()}). The survival check ({@code canSurvive()}) is handled by
 * {@link MixinPlantSurvival}. The placement check is the first {@code is(TagKey)} call of the method
 * ({@code minecraft:bamboo_plantable_on}), verified against the 1.21.11 bytecode
 */
@Mixin(BambooStalkBlock.class)
public class MixinBambooStalkBlock
{
    @ModifyExpressionValue(
            method = "getStateForPlacement(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/tags/TagKey;)Z", ordinal = 0)
    )
    private boolean framedblocks$canPlaceOnFramedBlock(boolean original, @Local(argsOnly = true) BlockPlaceContext context)
    {
        if (original)
        {
            return true;
        }
        Level level = context.getLevel();
        BlockPos soilPos = context.getClickedPos().below();
        BlockState soil = level.getBlockState(soilPos);
        if (soil.getBlock() instanceof IFramedBlock)
        {
            BlockState plant = ((BambooStalkBlock) (Object) this).defaultBlockState();
            return BlockHooks.canSustainPlant(soil, level, soilPos, Direction.UP, plant) == TriState.TRUE;
        }
        return false;
    }
}
