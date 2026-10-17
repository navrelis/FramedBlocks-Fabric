package io.github.xfacthd.framedblocks.api.camo.block;

import io.github.xfacthd.framedblocks.api.camo.CamoClientHandler;
import io.github.xfacthd.framedblocks.api.camo.CamoContainerHelper;
import io.github.xfacthd.framedblocks.api.camo.CamoContent;
import io.github.xfacthd.framedblocks.api.util.ClientUtils;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.util.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import org.jspecify.annotations.Nullable;

public final class BlockCamoContent extends CamoContent<BlockCamoContent>
{
    private final BlockState state;

    public BlockCamoContent(BlockState state)
    {
        this.state = state;
    }

    public BlockState getState()
    {
        return state;
    }

    @Override
    public boolean propagatesSkylightDown()
    {
        return state.propagatesSkylightDown();
    }

    @Override
    public float getExplosionResistance(BlockGetter level, BlockPos pos, Explosion explosion)
    {
        return BlockHooks.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    public boolean isFlammable(BlockGetter level, BlockPos pos, Direction face)
    {
        return BlockHooks.isFlammable(state, level, pos, face);
    }

    @Override
    public int getFlammability(BlockGetter level, BlockPos pos, Direction face)
    {
        return BlockHooks.getFlammability(state, level, pos, face);
    }

    @Override
    public int getFireSpreadSpeed(BlockGetter level, BlockPos pos, Direction face)
    {
        return BlockHooks.getFireSpreadSpeed(state, level, pos, face);
    }

    @Override
    public boolean isIgnitedByLava(BlockGetter level, BlockPos pos, Direction face)
    {
        return BlockHooks.ignitedByLava(state, level, pos, face);
    }

    @Override
    public float getShadeBrightness(BlockGetter level, BlockPos pos, float frameShade)
    {
        return Math.max(state.getShadeBrightness(level, pos), frameShade);
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getLightEmission()
    {
        return state.getLightEmission();
    }

    @Override
    public boolean isEmissive()
    {
        return state.emissiveRendering(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    @Override
    @SuppressWarnings("deprecation")
    public SoundType getSoundType()
    {
        return state.getSoundType();
    }

    @Override
    public boolean shouldDisplayFluidOverlay(BlockAndTintGetter level, BlockPos pos, FluidState fluid)
    {
        return BlockHooks.shouldDisplayFluidOverlay(state, level, pos, fluid);
    }

    @Override
    public float getFriction(LevelReader level, BlockPos pos, @Nullable Entity entity, float frameFriction)
    {
        return BlockHooks.getFriction(state, level, pos, entity);
    }

    @Override
    public TriState canSustainPlant(BlockGetter level, BlockPos pos, Direction side, BlockState plant)
    {
        return CamoContainerHelper.canPlantSurviveOnCamo(state, level, pos, side, plant);
    }

    @Override
    public boolean canEntityDestroy(BlockGetter level, BlockPos pos, Entity entity)
    {
        return BlockHooks.canEntityDestroy(state, level, pos, entity);
    }

    @Override
    public MapColor getMapColor(BlockGetter level, BlockPos pos)
    {
        return state.getMapColor(level, pos);
    }

    @Override
    public int getTintColor(BlockAndTintGetter level, BlockPos pos, int tintIdx)
    {
        if (Utils.CLIENT_DIST)
        {
            return ClientUtils.getBlockColor(level, pos, state, tintIdx);
        }
        throw new UnsupportedOperationException("Block color is not available on the server!");
    }

    @Override
    public int getTintColor(ItemStack stack, int tintIdx)
    {
        if (Utils.CLIENT_DIST)
        {
            return ClientUtils.getBlockColor(null, null, state, tintIdx);
        }
        throw new UnsupportedOperationException("Block color is not available on the server!");
    }

    @Override
    @Nullable
    public Integer getBeaconColorMultiplier(LevelReader level, BlockPos pos, BlockPos beaconPos)
    {
        return BlockHooks.getBeaconColorMultiplier(state, level, pos, beaconPos);
    }

    @Override
    public boolean isSolid()
    {
        return state.isSolidRender();
    }

    @Override
    public boolean canOcclude()
    {
        return state.canOcclude();
    }

    @Override
    public BlockState getAsBlockState()
    {
        return state;
    }

    @Override
    public BlockState getAppearanceState()
    {
        return state;
    }

    @Override
    public boolean isOccludedBy(BlockState adjState, BlockGetter level, BlockPos pos, BlockPos adjPos, Direction side)
    {
        if (adjState.isSolidRender())
        {
            return true;
        }
        if (adjState.getBlock() == state.getBlock())
        {
            return !adjState.is(Utils.NON_OCCLUDEABLE);
        }
        return state.skipRendering(adjState, side);
    }

    @Override
    public boolean isOccludedBy(CamoContent<?> adjCamo, BlockGetter level, BlockPos pos, BlockPos adjPos, Direction side)
    {
        if (adjCamo instanceof BlockCamoContent blockCamo)
        {
            return isOccludedBy(blockCamo.state, level, pos, adjPos, side);
        }
        return adjCamo.isSolid();
    }

    @Override
    public boolean occludes(BlockState adjState, BlockGetter level, BlockPos pos, BlockPos adjPos, Direction side)
    {
        if (state.isSolidRender())
        {
            return true;
        }
        if (adjState.getBlock() == state.getBlock())
        {
            return !adjState.is(Utils.NON_OCCLUDEABLE);
        }
        return adjState.skipRendering(state, side.getOpposite());
    }

    @Override
    public ParticleOptions makeRunningLandingParticles(BlockPos pos)
    {
        return new BlockParticleOption(ParticleTypes.BLOCK, state);
    }

    @Override
    public String getCamoId()
    {
        return BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
    }

    @Override
    public MutableComponent getCamoName()
    {
        return state.getBlock().getName();
    }

    @Override
    public CamoClientHandler<BlockCamoContent> getClientHandler()
    {
        return BlockCamoClientHandler.INSTANCE;
    }

    @Override
    public int hashCode()
    {
        return state.hashCode();
    }

    @Override
    public boolean equals(@Nullable Object obj)
    {
        return obj == this || (obj instanceof BlockCamoContent camo && state == camo.state);
    }

    @Override
    public String toString()
    {
        return "BlockCamoContent{state=" + state + "}";
    }
}
