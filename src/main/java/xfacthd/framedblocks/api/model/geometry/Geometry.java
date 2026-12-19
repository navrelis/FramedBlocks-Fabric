package xfacthd.framedblocks.api.model.geometry;

import xfacthd.framedblocks.api.model.wrapping.itemmodel.ItemModelInfo;
import xfacthd.framedblocks.platform.model.ChunkRenderTypeSet;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.RenderType;
import xfacthd.framedblocks.api.model.wrapping.itemmodel.ItemModelInfo;
import net.minecraft.client.renderer.block.model.BakedQuad;
import xfacthd.framedblocks.api.model.data.QuadMap;
import xfacthd.framedblocks.platform.model.ModelData;

/**
 * The quad transformations of a block shape, the same contract as on the 1.21 line, used here through {@link GeometryModel}
 */
public abstract class Geometry
{
    public void transformQuad(QuadMap quadMap, BakedQuad quad, ModelData data)
    {
        transformQuad(quadMap, quad);
    }

    public abstract void transformQuad(QuadMap quadMap, BakedQuad quad);

    public boolean transformAllQuads()
    {
        return false;
    }

    public ItemModelInfo getItemModelInfo()
    {
        return ItemModelInfo.DEFAULT;
    }

    public ChunkRenderTypeSet getAdditionalRenderTypes(RandomSource rand, ModelData extraData)
    {
        return ChunkRenderTypeSet.none();
    }

    public void getAdditionalQuads(QuadMap quadMap, RandomSource rand, ModelData data, RenderType renderType) { }

    public boolean useBaseModel()
    {
        return false;
    }

    public boolean useSolidNoCamoModel()
    {
        return false;
    }
}
