package io.github.xfacthd.framedblocks.platform.model;

import io.github.xfacthd.framedblocks.api.model.ExtendedBlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Model part built from the quads a model or model part emitted through the Fabric Renderer API into a mesh (see
 * {@link ModelHelper#collectParts(net.minecraft.client.renderer.block.model.BlockStateModel, net.minecraft.world.level.BlockAndTintGetter, net.minecraft.core.BlockPos, BlockState, net.minecraft.util.RandomSource, List)}).
 * All quads of one part share the render layer, the ambient occlusion mode and the emissive flag they were emitted
 * with. FRAPI emission goes through {@link ExtendedBlockStateModelPart#emitQuads}
 * <p>
 * Owner: N-B1
 *
 * @param quads            Quads by cull face ({@link Direction#ordinal()}), index 6 holds the quads without cull face
 * @param ambientOcclusion The ambient occlusion mode of all quads in this part
 * @param particleIcon     The particle sprite of the source model
 * @param layer            The render layer the quads were emitted with, {@code null} if they use the block's layer
 */
public record CapturedBlockModelPart(
        List<BakedQuad>[] quads,
        TriState ambientOcclusion,
        Material.Baked particleMaterial
) implements ExtendedBlockStateModelPart
{
    @Override
    public List<BakedQuad> getQuads(@Nullable Direction side)
    {
        return quads[side == null ? 6 : side.ordinal()];
    }

    @Override
    public boolean useAmbientOcclusion()
    {
        return ambientOcclusion != TriState.FALSE;
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags()
    {
        int flags = 0;
        for (List<BakedQuad> list : quads)
        {
            for (BakedQuad quad : list)
            {
                flags |= quad.materialInfo().flags();
            }
        }
        return flags;
    }

    @Override
    @Nullable
    public BlockState getBlockAppearance()
    {
        return null;
    }
}
