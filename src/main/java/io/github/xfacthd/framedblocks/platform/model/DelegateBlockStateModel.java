package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * Stand-in for NeoForge's {@code DelegateBlockStateModel}: forwards everything to the wrapped model. The
 * context-aware variants of {@code collectParts()} and {@code particleIcon()} which NeoForge added to
 * {@link BlockStateModel} are provided here and dispatched to through {@link ModelHelper}.
 * <p>
 * Owner: N-B1 (must additionally override the Fabric Renderer API methods, i.e. {@code emitQuads()},
 * {@code createGeometryKey()} and {@code particleSprite()}, to pass the level context to the context-aware variants)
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
        List<BlockModelPart> parts = new ArrayList<>();
        collectParts(level, pos, state, random, parts);
        return parts;
    }
}
