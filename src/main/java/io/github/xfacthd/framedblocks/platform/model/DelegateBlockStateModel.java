package io.github.xfacthd.framedblocks.platform.model;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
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
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts)
    {
        delegate.collectParts(random, parts);
    }

    @Override
    public Material.Baked particleMaterial()
    {
        return delegate.particleMaterial();
    }

    /**
     * Context-aware variant of {@link #collectParts(RandomSource, List)}
     */
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts)
    {
        ModelHelper.collectParts(delegate, level, pos, state, random, parts);
    }

    /**
     * Context-aware variant of {@link #particleIcon()}
     */
    public Material.Baked particleMaterial(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return ModelHelper.particleMaterial(delegate, level, pos, state);
    }

    public List<BlockStateModelPart> collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
    {
        List<BlockStateModelPart> parts = new ObjectArrayList<>();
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
        List<BlockStateModelPart> parts = new ObjectArrayList<>();
        collectParts(level, pos, state, random, parts);
        ModelHelper.emitParts(parts, emitter, cullTest);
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

    /**
     * Replacement for NeoForge's {@code BlockStateModel#materialFlags(BlockAndTintGetter, BlockPos, BlockState)}
     */
    @BakedQuad.MaterialFlags
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return ModelHelper.materialFlags(delegate, level, pos, state);
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags()
    {
        return delegate.materialFlags();
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
    {
        return materialFlags(level, pos, state);
    }
}
