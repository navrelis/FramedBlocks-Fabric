package io.github.xfacthd.framedblocks.platform.model;

import io.github.xfacthd.framedblocks.api.model.ExtendedBlockModelPart;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Static replacements for the methods NeoForge added to the vanilla {@link BlockStateModel} and
 * {@link BlockModelPart} interfaces
 * <p>
 * Owner: N-B1
 */
public final class ModelHelper
{
    /**
     * Replacement for NeoForge's {@code BlockStateModel#collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)}
     */
    public static void collectParts(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts
    )
    {
        if (model instanceof DelegateBlockStateModel delegating)
        {
            delegating.collectParts(level, pos, state, random, parts);
        }
        else
        {
            // TODO N-B1: models which only implement emitQuads() need to be captured through a mesh
            model.collectParts(random, parts);
        }
    }

    /**
     * Replacement for NeoForge's {@code BlockStateModel#collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource)}
     */
    public static List<BlockModelPart> collectParts(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random
    )
    {
        List<BlockModelPart> parts = new ArrayList<>();
        collectParts(model, level, pos, state, random, parts);
        return parts;
    }

    /**
     * Replacement for NeoForge's {@code BlockStateModel#particleIcon(BlockAndTintGetter, BlockPos, BlockState)}
     */
    public static TextureAtlasSprite particleIcon(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        if (model instanceof DelegateBlockStateModel delegating)
        {
            return delegating.particleIcon(level, pos, state);
        }
        return model.particleIcon();
    }

    /**
     * Replacement for NeoForge's {@code ModelManager#getStandaloneModel(StandaloneModelKey)}
     */
    @Nullable
    public static <T> T getStandaloneModel(ModelManager manager, StandaloneModelKey<T> key)
    {
        return manager.getModel(key.fabricKey());
    }

    /**
     * Replacement for NeoForge's {@code BlockModelPart#getRenderType(BlockState)}
     */
    public static ChunkSectionLayer getRenderType(BlockModelPart part, BlockState state)
    {
        if (part instanceof ExtendedBlockModelPart extended)
        {
            return extended.getRenderType(state);
        }
        return ItemBlockRenderTypes.getChunkRenderType(state);
    }

    /**
     * Replacement for NeoForge's {@code BlockModelPart#ambientOcclusion()}
     */
    public static TriState ambientOcclusion(BlockModelPart part)
    {
        if (part instanceof ExtendedBlockModelPart extended)
        {
            return extended.ambientOcclusion();
        }
        return part.useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }



    private ModelHelper() { }
}
