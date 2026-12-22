package xfacthd.framedblocks.client.render.item;

import xfacthd.framedblocks.api.camo.CamoContainer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import xfacthd.framedblocks.api.model.data.FramedBlockData;
import xfacthd.framedblocks.client.render.block.FramedBannerRenderer;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.platform.model.ModelData;

/**
 * Renders the Framed Banner item like the vanilla banner item: the standing banner without rotation and without
 * swing, with the camo stored on the item applied to the flag. The item model inherits the display transforms of
 * {@code minecraft:item/template_banner}, which are applied by the item renderer before this renderer is invoked
 */
public final class BannerItemRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer
{
    @Nullable
    private ModelPart pole = null;
    @Nullable
    private ModelPart bar = null;
    @Nullable
    private BlockState lastCamo = null;
    private ModelData lastModelData = ModelData.EMPTY;

    @Override
    public void render(ItemStack stack, ItemTransforms.TransformType ctx, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay)
    {
        Minecraft mc = Minecraft.getInstance();
        if (pole == null || bar == null)
        {
            ModelPart root = FramedBannerRenderer.bakeBannerModel(mc.getEntityModels());
            pole = root.getChild("pole");
            bar = root.getChild("bar");
        }

        BlockState camo = Blocks.AIR.defaultBlockState();
        CompoundTag tag = stack.getTagElement("BlockEntityTag");
        if (tag != null)
        {
            camo = CamoContainer.load(tag.getCompound("camo")).getState();
        }
        if (camo != lastCamo)
        {
            lastCamo = camo;
            FramedBlockData data = new FramedBlockData();
            data.setCamoState(camo);
            lastModelData = ModelData.builder().with(FramedBlockData.PROPERTY, data).build();
        }

        BlockState state = FBContent.BLOCK_FRAMED_BANNER.get().defaultBlockState();
        ItemColor itemColor = ColorProviderRegistry.ITEM.get(stack.getItem());
        int color = itemColor != null ? itemColor.getColor(stack, 0) : -1;
        FramedBannerRenderer.renderBanner(state, pole, bar, lastModelData, color, 0F, poseStack, buffer, light, overlay);
    }
}
