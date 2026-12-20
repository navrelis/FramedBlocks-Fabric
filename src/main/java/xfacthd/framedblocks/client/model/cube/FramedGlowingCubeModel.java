package xfacthd.framedblocks.client.model.cube;

import xfacthd.framedblocks.platform.model.ExtendedBakedQuad;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.platform.model.QuadTransformers;
import xfacthd.framedblocks.platform.model.ModelData;

import java.util.*;

public class FramedGlowingCubeModel extends FramedCubeBaseModel
{
    private final boolean glowing;

    public FramedGlowingCubeModel(BlockState state, BakedModel baseModel)
    {
        this(state, baseModel, true);
    }

    /**
     * @param glowing Whether the quads should be rendered fullbright, allows subclasses to toggle the effect by state
     */
    protected FramedGlowingCubeModel(BlockState state, BakedModel baseModel, boolean glowing)
    {
        super(state, baseModel);
        this.glowing = glowing;
    }

    @Override
    public List<BakedQuad> getQuads(
            BlockState state, Direction side, RandomSource rand, ModelData extraData, RenderType renderType
    )
    {
        List<BakedQuad> quads = super.getQuads(state, side, rand, extraData, renderType);
        return glowing ? applyFullbright(quads) : quads;
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand)
    {
        List<BakedQuad> quads = super.getQuads(state, side, rand);
        return glowing ? applyFullbright(quads) : quads;
    }

    @Override
    public boolean useAmbientOcclusion()
    {
        return !glowing && super.useAmbientOcclusion();
    }

    @Override
    public boolean useAmbientOcclusionWithLightEmission(BlockState state, RenderType layer)
    {
        // Return true despite explicitly not wanting AO on this, simply to avoid the light emission check
        return glowing || super.useAmbientOcclusionWithLightEmission(state, layer);
    }



    private static List<BakedQuad> applyFullbright(List<BakedQuad> quads)
    {
        List<BakedQuad> fullbrightQuads = new ArrayList<>(quads.size());
        quads.forEach(quad ->
        {
            int[] vertexData = quad.getVertices();
            BakedQuad newQuad = ExtendedBakedQuad.create(
                    Arrays.copyOf(vertexData, vertexData.length),
                    quad.getTintIndex(),
                    quad.getDirection(),
                    quad.getSprite(),
                    false,
                    false
            );
            QuadTransformers.settingMaxEmissivity().processInPlace(newQuad);
            fullbrightQuads.add(newQuad);
        });
        return fullbrightQuads;
    }
}
