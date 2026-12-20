package xfacthd.framedblocks.api.model.geometry;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import xfacthd.framedblocks.platform.model.ChunkRenderTypeSet;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.api.model.FramedBlockModel;
import xfacthd.framedblocks.api.model.data.QuadMap;
import xfacthd.framedblocks.api.model.wrapping.GeometryFactory;
import xfacthd.framedblocks.platform.model.ModelData;

import java.util.List;
import java.util.Map;

public final class GeometryModel extends FramedBlockModel
{
    private final Geometry geometry;

    public GeometryModel(BlockState state, BakedModel baseModel, GeometryFactory factory)
    {
        super(state, baseModel);
        this.geometry = factory.create(new GeometryFactory.Context(state, baseModel));
        this.transformAllQuads = geometry.transformAllQuads();
        this.useSolidBase = geometry.useSolidNoCamoModel();
    }

    @Override
    protected void transformQuad(Map<Direction, List<BakedQuad>> quadMap, BakedQuad quad, ModelData data)
    {
        geometry.transformQuad((QuadMap) quadMap, quad, data);
    }

    @Override
    protected void transformQuad(Map<Direction, List<BakedQuad>> quadMap, BakedQuad quad)
    {
        geometry.transformQuad((QuadMap) quadMap, quad);
    }

    @Override
    protected void applyInHandTransformation(PoseStack poseStack, ItemDisplayContext ctx)
    {
        geometry.getItemModelInfo().applyItemTransform(poseStack, ctx, false);
    }

    @Override
    protected ChunkRenderTypeSet getAdditionalRenderTypes(RandomSource rand, ModelData extraData)
    {
        return geometry.getAdditionalRenderTypes(rand, extraData);
    }

    @Override
    protected void getAdditionalQuads(
            Map<Direction, List<BakedQuad>> quadMap, BlockState state, RandomSource rand, ModelData data, RenderType renderType
    )
    {
        geometry.getAdditionalQuads((QuadMap) quadMap, rand, data, renderType);
    }

    @Override
    protected boolean useBaseModel()
    {
        return geometry != null && geometry.useBaseModel() || super.useBaseModel();
    }
}
