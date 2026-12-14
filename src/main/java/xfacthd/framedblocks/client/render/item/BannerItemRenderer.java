package xfacthd.framedblocks.client.render.item;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import xfacthd.framedblocks.api.util.ConfigView;
import xfacthd.framedblocks.api.util.Utils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import xfacthd.framedblocks.api.camo.CamoContent;
import xfacthd.framedblocks.api.model.data.FramedBlockData;
import xfacthd.framedblocks.api.util.CamoList;
import xfacthd.framedblocks.client.render.block.FramedBannerRenderer;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.platform.model.ModelData;

/**
 * Renders the Framed Banner item like the vanilla banner item: the standing banner without rotation and without
 * swing, with the camo stored on the item applied to the flag. The item model inherits the display transforms of
 * {@code minecraft:item/template_banner}, which are applied by the item renderer before this renderer is invoked
 */
public final class BannerItemRenderer implements SpecialModelRenderer<ItemStack>
{
    private final ModelPart pole;
    private final ModelPart bar;
    @Nullable
    private CamoContent<?> lastCamo = null;
    private ModelData lastModelData = ModelData.EMPTY;

    @Override
    public void render(ItemStack stack, ItemDisplayContext ctx, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, boolean glint)
    {
        CamoList camos = stack.getOrDefault(FBContent.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY);
        CamoContent<?> camo = camos.getCamo(0).getContent();
        if (!camo.equals(lastCamo))
        {
            lastCamo = camo;
            lastModelData = ModelData.builder().with(FramedBlockData.PROPERTY, new FramedBlockData(camo, false)).build();
        }

        BlockState state = FBContent.BLOCK_FRAMED_BANNER.value().defaultBlockState();
        boolean showCamo = ConfigView.Client.INSTANCE.shouldRenderItemModelsWithCamo();
        int color = showCamo ? ARGB.opaque(camos.getCamo(0).getTintColor(stack, 0)) : -1;
        FramedBannerRenderer.renderBanner(state, pole, bar, lastModelData, color, 0F, poseStack, buffer, light, overlay);
    }
    @Override
    public ItemStack extractArgument(ItemStack stack)
    {
        return stack;
    }

    private BannerItemRenderer(EntityModelSet entityModels)
    {
        ModelPart root = FramedBannerRenderer.bakeBannerModel(entityModels);
        pole = root.getChild("pole");
        bar = root.getChild("bar");
    }

    public record Unbaked() implements SpecialModelRenderer.Unbaked
    {
        public static final ResourceLocation ID = Utils.rl("banner");
        public static final MapCodec<Unbaked> CODEC = MapCodec.unit(new Unbaked());

        @Override
        public SpecialModelRenderer<?> bake(EntityModelSet entityModels)
        {
            return new BannerItemRenderer(entityModels);
        }

        @Override
        public MapCodec<Unbaked> type()
        {
            return CODEC;
        }
    }
}
