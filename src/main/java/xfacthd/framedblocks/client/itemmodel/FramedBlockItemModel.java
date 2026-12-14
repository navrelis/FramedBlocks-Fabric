package xfacthd.framedblocks.client.itemmodel;

import xfacthd.framedblocks.api.util.CamoList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.util.CamoList;
import xfacthd.framedblocks.api.model.AbstractFramedBlockModel;
import xfacthd.framedblocks.api.model.DataAwareItemModel;
import xfacthd.framedblocks.api.model.ErrorModel;
import xfacthd.framedblocks.api.model.wrapping.itemmodel.ItemModelInfo;
import xfacthd.framedblocks.api.util.ConfigView;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.platform.model.ModelBridge;
import xfacthd.framedblocks.api.model.util.ModelUtils;
import xfacthd.framedblocks.client.model.cube.FramedTargetGeometry;
import java.util.List;
import java.util.Objects;
import java.util.function.IntUnaryOperator;

/**
 * Item model showing the model of a framed block with the camos stored on the item stack
 */
public record FramedBlockItemModel(BlockState state, TintProvider tintProvider) implements ItemModel
{
    @Override
    public void update(
            ItemStackRenderState renderState,
            ItemStack stack,
            ItemModelResolver resolver,
            ItemDisplayContext ctx,
            @Nullable ClientLevel level,
            @Nullable LivingEntity entity,
            int seed
    )
    {
        BakedModel model = ModelBridge.unwrapOwnModel(Minecraft.getInstance().getBlockRenderer().getBlockModel(state));
        if (!(model instanceof AbstractFramedBlockModel blockModel))
        {
            renderState.newLayer().setupBlockModel(ErrorModel.get(), Sheets.cutoutBlockSheet());
            return;
        }

        boolean showCamo = ConfigView.Client.INSTANCE.shouldRenderItemModelsWithCamo();
        CamoList camos = showCamo ? stack.getOrDefault(Utils.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY) : CamoList.EMPTY;
        IntUnaryOperator tint = tintIndex -> tintProvider.getColor(stack, camos, tintIndex);

        ItemModelInfo info = blockModel.getItemModelInfo();
        Matrix4f transform = null;
        if (info != null)
        {
            PoseStack poseStack = new PoseStack();
            boolean leftHand = ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
            // Quads are positioned before the -0.5 offset of the layer, the transform expects to be applied after it
            poseStack.translate(.5F, .5F, .5F);
            info.applyItemTransform(poseStack, ctx, leftHand);
            poseStack.translate(-.5F, -.5F, -.5F);
            transform = new Matrix4f(poseStack.last().pose());
        }

        boolean plain = info == null || (!info.isDataRequired() && camos.isEmpty());
        List<BakedModel> passes = plain ? List.of(blockModel) : blockModel.getItemRenderPasses(camos);
        for (BakedModel pass : passes)
        {
            ItemStackRenderState.LayerRenderState layer = renderState.newLayer();
            if (stack.hasFoil())
            {
                layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            }
            layer.setupBlockModel(
                    new ItemPassModel(pass, tint, transform),
                    pass instanceof DataAwareItemModel dataModel ? dataModel.getItemRenderType() : Sheets.cutoutBlockSheet()
            );
        }
    }

    public enum TintProvider implements StringRepresentable
    {
        SINGLE("single"),
        DOUBLE("double"),
        TARGET("target");

        public static final Codec<TintProvider> CODEC = StringRepresentable.fromEnum(TintProvider::values);

        private final String name;

        TintProvider(String name)
        {
            this.name = name;
        }

        int getColor(ItemStack stack, CamoList camos, int tintIndex)
        {
            if (this == TARGET && tintIndex == FramedTargetGeometry.OVERLAY_TINT_IDX)
            {
                return ARGB.opaque(DyeColor.RED.getTextColor());
            }
            if (tintIndex < -1 && this == DOUBLE)
            {
                tintIndex = ModelUtils.decodeSecondaryTintIndex(tintIndex);
                return ARGB.opaque(camos.getCamo(1).getTintColor(stack, tintIndex));
            }
            if (tintIndex >= 0)
            {
                return ARGB.opaque(camos.getCamo(0).getTintColor(stack, tintIndex));
            }
            return -1;
        }

        @Override
        public String getSerializedName()
        {
            return name;
        }
    }

    public record Unbaked(Block block, TintProvider tintProvider) implements ItemModel.Unbaked
    {
        public static final ResourceLocation ID = Utils.rl("block");
        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").forGetter(Unbaked::block),
                TintProvider.CODEC.optionalFieldOf("tint_provider", TintProvider.SINGLE).forGetter(Unbaked::tintProvider)
        ).apply(inst, Unbaked::new));

        @Override
        public ItemModel bake(ItemModel.BakingContext context)
        {
            BlockState state = ((IFramedBlock) block).getItemModelSource();
            return new FramedBlockItemModel(Objects.requireNonNull(state), tintProvider);
        }

        @Override
        public void resolveDependencies(Resolver resolver) { }

        @Override
        public MapCodec<Unbaked> type()
        {
            return CODEC;
        }
    }
}
