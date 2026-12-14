package io.github.xfacthd.framedblocks.client.model;

import io.github.xfacthd.framedblocks.api.model.ExtendedBlockStateModelPart;
import io.github.xfacthd.framedblocks.api.util.DirUtils;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import io.github.xfacthd.framedblocks.client.model.quadmap.QuadMap;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;

/**
 * @param quads            The quad lists this part is made up of
 * @param ambientOcclusion Whether AO should be used
 * @param particleMaterial The particle texture used by this part
 * @param shaderState      The {@link BlockState} the framed block or part thereof is pretending to be, for use by shader mods
 */
public record FramedBlockStateModelPart(
        QuadMap quads,
        TriState ambientOcclusion,
        Material.Baked particleMaterial,
        @Nullable BlockState shaderState
) implements ExtendedBlockStateModelPart
{
    @Override
    public List<BakedQuad> getQuads(@Nullable Direction side)
    {
        return quads.get(side);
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
        return quads.materialFlags();
    }

    @Nullable
    @Override
    public BlockState getBlockAppearance()
    {
        return shaderState;
    }

    /**
     * Fabric Renderer API emission: render layer, AO mode, per-quad AO, emissive flag, tint and cull face are set on
     * the emitter by {@link ModelHelper#emitQuads}
     */
    @Override
    public void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        ModelHelper.emitQuads(this, ModelHelper.toFabricTriState(ambientOcclusion), emitter, cullTest);
    }
}
