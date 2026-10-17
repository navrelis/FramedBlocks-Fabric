package io.github.xfacthd.framedblocks.platform.client;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

/**
 * Stand-in for NeoForge's {@code IClientFluidTypeExtensions}: client-side rendering properties of a fluid.
 * Fabric counterpart: {@code FluidRenderHandlerRegistry}
 * <p>
 * Owner: N-B3
 */
public interface IClientFluidTypeExtensions
{
    Identifier WATER_STILL = Identifier.withDefaultNamespace("block/water_still");
    Identifier WATER_FLOW = Identifier.withDefaultNamespace("block/water_flow");
    Identifier LAVA_STILL = Identifier.withDefaultNamespace("block/lava_still");
    Identifier LAVA_FLOW = Identifier.withDefaultNamespace("block/lava_flow");

    Identifier getStillTexture();

    Identifier getFlowingTexture();

    /**
     * {@return the still texture of the given fluid state at the given position}
     */
    default Identifier getStillTexture(FluidState state, BlockAndTintGetter level, BlockPos pos)
    {
        return getStillTexture();
    }

    /**
     * {@return the flowing texture of the given fluid state at the given position}
     */
    default Identifier getFlowingTexture(FluidState state, BlockAndTintGetter level, BlockPos pos)
    {
        return getFlowingTexture();
    }

    /**
     * {@return the ARGB tint color of the fluid}
     */
    default int getTintColor()
    {
        return 0xFFFFFFFF;
    }

    /**
     * {@return the ARGB tint color of the given fluid state at the given position}
     */
    default int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos)
    {
        return getTintColor();
    }

    static IClientFluidTypeExtensions of(FluidState state)
    {
        return of(state.getType());
    }

    static IClientFluidTypeExtensions of(Fluid fluid)
    {
        // TODO N-B3: query the FluidRenderHandlerRegistry for the sprites and the tint
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA)
        {
            return new Simple(LAVA_STILL, LAVA_FLOW);
        }
        return new Simple(WATER_STILL, WATER_FLOW);
    }

    record Simple(Identifier getStillTexture, Identifier getFlowingTexture) implements IClientFluidTypeExtensions { }
}
