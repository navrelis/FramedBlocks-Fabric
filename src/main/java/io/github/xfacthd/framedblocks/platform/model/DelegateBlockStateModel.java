package io.github.xfacthd.framedblocks.platform.model;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * Stand-in for NeoForge's {@code DelegateBlockStateModel}: forwards everything to the wrapped model. The
 * context-aware variants of {@code collectParts()} and {@code particleIcon()} which NeoForge added to
 * {@link BlockStateModel} are provided here and dispatched to through {@link ModelHelper}.
 * <p>
 * The Fabric Renderer API entry points are routed to the context-aware variants:
 * {@link #emitQuads(QuadEmitter, BlockAndTintGetter, BlockPos, BlockState, RandomSource, Predicate)} collects the parts
 * through {@link #collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)} and emits them with
 * {@link ModelHelper#emitParts(List, BlockState, QuadEmitter, Predicate)} (render layer and AO per part; AO flag, tint,
 * emissive flag, cull face, normals and colors per quad), {@link #particleSprite(BlockAndTintGetter, BlockPos, BlockState)}
 * calls {@link #particleIcon(BlockAndTintGetter, BlockPos, BlockState)}.
 * <p>
 * Owner: N-B1
 */
public abstract class DelegateBlockStateModel implements BlockStateModel
{
    protected final BlockStateModel delegate;

    protected DelegateBlockStateModel(BlockStateModel delegate)
    {
        this.delegate = delegate;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts)
    {
        delegate.collectParts(random, parts);
    }

    @Override
    public TextureAtlasSprite particleIcon()
    {
        return delegate.particleIcon();
    }

    /**
     * Context-aware variant of {@link #collectParts(RandomSource, List)}
     */
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts)
    {
        ModelHelper.collectParts(delegate, level, pos, state, random, parts);
    }

    /**
     * Context-aware variant of {@link #particleIcon()}
     */
    public TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return ModelHelper.particleIcon(delegate, level, pos, state);
    }

    public List<BlockModelPart> collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
    {
        List<BlockModelPart> parts = new ObjectArrayList<>();
        collectParts(level, pos, state, random, parts);
        return parts;
    }

    /**
     * FRAPI entry point (chunk meshing, block entity/entity block rendering), goes through the context-aware
     * {@code collectParts()}. The FRAPI default would only call the context-free {@link #collectParts(RandomSource)}
     */
    @Override
    public void emitQuads(
            QuadEmitter emitter,
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            RandomSource random,
            Predicate<@Nullable Direction> cullTest
    )
    {
        List<BlockModelPart> parts = new ObjectArrayList<>();
        collectParts(level, pos, state, random, parts);
        ModelHelper.emitParts(parts, state, emitter, cullTest);
    }

    /**
     * The output of the models built on this class depends on block entity data and neighbors which cannot be
     * represented by a cheap key, therefore no geometry key is provided for any context ({@code null} is explicitly
     * allowed by the FRAPI contract and makes consumers skip caching)
     */
    @Override
    @Nullable
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
    {
        return null;
    }

    @Override
    public TextureAtlasSprite particleSprite(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return particleIcon(level, pos, state);
    }
}
