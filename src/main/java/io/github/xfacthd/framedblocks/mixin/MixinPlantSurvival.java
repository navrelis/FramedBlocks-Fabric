package io.github.xfacthd.framedblocks.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Stand-in for the NeoForge patches to the plant blocks which ask the block below the plant
 * ({@code IBlockExtension#canSustainPlant()}) before running the vanilla soil checks. A framed block whose camo
 * could sustain the plant answers with {@code TriState.TRUE}, a block never answers with {@code FALSE}, so the
 * result of the vanilla soil check is only ever extended: if the vanilla check fails and the framed block below can
 * sustain the plant, the plant survives.
 * <p>
 * The targeted classes are those whose {@code canSurvive()} is the soil check itself, all other plants
 * ({@code CropBlock}, {@code DoublePlantBlock}, {@code SaplingBlock}, ...) end up in {@link VegetationBlock}. Plants
 * with extra conditions before or around the soil check are handled by their own mixins
 * ({@link MixinCactusBlock}, {@link MixinChorusPlantBlock}, {@link MixinCocoaBlock}, {@link MixinMangrovePropaguleBlock})
 */
@Mixin({
        VegetationBlock.class,
        SugarCaneBlock.class,
        MushroomBlock.class,
        BambooStalkBlock.class,
        BambooSaplingBlock.class,
        BigDripleafBlock.class,
        SmallDripleafBlock.class,
        ChorusFlowerBlock.class
})
public class MixinPlantSurvival
{
    @ModifyReturnValue(method = "canSurvive", at = @At("RETURN"))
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
