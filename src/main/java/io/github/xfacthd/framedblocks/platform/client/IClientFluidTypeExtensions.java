package io.github.xfacthd.framedblocks.platform.client;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

/**
 * Stand-in for NeoForge's {@code IClientFluidTypeExtensions}: client-side rendering properties of a fluid, backed by
 * the Fabric {@link FluidRenderHandlerRegistry}.
 * <p>
 * The sprites are read from the {@link FluidRenderHandler} of the fluid (still sprite at index 0, flowing sprite at
 * index 1) and converted to their atlas ids, the tint is the handler's RGB colour made opaque. Fluids without a
 * handler, handlers whose sprites are not loaded yet (before the first resource reload) and handlers returning
 * incomplete sprite arrays fall back to the vanilla water or lava textures (by fluid identity) and a white tint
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
        FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
        if (handler == null)
        {
            return Fallback.of(fluid);
        }
        return new HandlerBacked(fluid, handler);
    }

    /**
     * Extensions reading the sprites and tint from the {@link FluidRenderHandler} registered for the fluid
     */
    final class HandlerBacked implements IClientFluidTypeExtensions
    {
        private final Fluid fluid;
        private final FluidRenderHandler handler;
        private final Fallback fallback;

        private HandlerBacked(Fluid fluid, FluidRenderHandler handler)
        {
            this.fluid = fluid;
            this.handler = handler;
            this.fallback = Fallback.of(fluid);
        }

        @Override
        public Identifier getStillTexture()
        {
            return getTexture(null, null, fluid.defaultFluidState(), 0);
        }

        @Override
        public Identifier getFlowingTexture()
        {
            return getTexture(null, null, fluid.defaultFluidState(), 1);
        }

        @Override
        public Identifier getStillTexture(FluidState state, BlockAndTintGetter level, BlockPos pos)
        {
            return getTexture(level, pos, state, 0);
        }

        @Override
        public Identifier getFlowingTexture(FluidState state, BlockAndTintGetter level, BlockPos pos)
        {
            return getTexture(level, pos, state, 1);
        }

        @Override
        public int getTintColor()
        {
            return getTint(null, null, fluid.defaultFluidState());
        }

        @Override
        public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos)
        {
            return getTint(level, pos, state);
        }

        private Identifier getTexture(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos, FluidState state, int index)
        {
            TextureAtlasSprite[] sprites = handler.getFluidSprites(level, pos, state);
            if (sprites != null && sprites.length > index && sprites[index] != null)
            {
                return sprites[index].contents().name();
            }
            return index == 0 ? fallback.getStillTexture() : fallback.getFlowingTexture();
        }

        private int getTint(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos, FluidState state)
        {
            // Fabric handlers return a plain RGB colour (-1 = no tint), the alpha is baked into the texture
            return 0xFF000000 | handler.getFluidColor(level, pos, state);
        }
    }

    /**
     * Vanilla water or lava textures without tint, for fluids without a render handler
     */
    record Fallback(Identifier getStillTexture, Identifier getFlowingTexture) implements IClientFluidTypeExtensions
    {
        private static final Fallback WATER = new Fallback(WATER_STILL, WATER_FLOW);
        private static final Fallback LAVA = new Fallback(LAVA_STILL, LAVA_FLOW);

        static Fallback of(Fluid fluid)
        {
            return fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA ? LAVA : WATER;
        }
    }
}
