package io.github.xfacthd.framedblocks.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.model.standalone.StandaloneWrapperKey;
import io.github.xfacthd.framedblocks.api.render.RenderUtils;
import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.model.special.FramedBannerFlagModel;
import io.github.xfacthd.framedblocks.client.render.block.state.FramedBannerRenderState;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.block.interactive.banner.FramedBannerBlock;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedBannerBlockEntity;
import io.github.xfacthd.framedblocks.platform.model.ModelDataHelper;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.object.banner.BannerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Renders the Framed Banner: the vanilla banner pole (standing banner only) and cross bar, placed exactly like the
 * vanilla {@code BannerRenderer} does it, and the swaying flag made from the camo. The flag consists of two standalone
 * framed models (top and bottom half) per horizontal direction, which select the face of the camo shown on the front
 */
public final class FramedBannerRenderer implements BlockEntityRenderer<FramedBannerBlockEntity, FramedBannerRenderState>
{
    public static final StandaloneWrapperKey<FramedBannerFlagModel> TOP_KEY =
            new StandaloneWrapperKey<>(FBContent.BLOCK_FRAMED_WALL_BANNER, Utils.id("framed_banner_flag_top"));
    public static final StandaloneWrapperKey<FramedBannerFlagModel> BOTTOM_KEY =
            new StandaloneWrapperKey<>(FBContent.BLOCK_FRAMED_WALL_BANNER, Utils.id("framed_banner_flag_bottom"));
    private static final RandomSource RANDOM = RandomSource.create();
    private static final float POLE_SCALE = 0.6666667F;
    // The flag is built from a 16x16 camo face but must be as wide as the 20 pixel wide vanilla flag
    private static final float FLAG_SCALE = 20F / 16F;

    private final Models models;

    public FramedBannerRenderer(BlockEntityRendererProvider.Context ctx)
    {
        this.models = Models.bake(ctx.entityModelSet(), ctx.materials());
    }

    @Override
    public FramedBannerRenderState createRenderState()
    {
        return new FramedBannerRenderState();
    }

    @Override
    public void extractRenderState(
            FramedBannerBlockEntity blockEntity,
            FramedBannerRenderState renderState,
            float partialTick,
            Vec3 cameraPos,
            ModelFeatureRenderer.@Nullable CrumblingOverlay crumblingOverlay
    )
    {
        BlockEntityRenderer.super.extractRenderState(blockEntity, renderState, partialTick, cameraPos, crumblingOverlay);

        Level level = Objects.requireNonNull(blockEntity.getLevel());
        BlockPos pos = blockEntity.getBlockPos();
        renderState.level = SingleBlockFakeLevel.atPos(level, pos, blockEntity.getBlockState(), ModelDataHelper.get(level, pos));
        renderState.phase = ((float) Math.floorMod(pos.getX() * 7L + pos.getY() * 9L + pos.getZ() * 13L + level.getGameTime(), 100L) + partialTick) / 100F;
    }

    @Override
    public void submit(FramedBannerRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera)
    {
        submitBanner(
                models,
                Objects.requireNonNull(renderState.level),
                renderState.blockState,
                renderState.blockPos,
                renderState.phase,
                poseStack,
                collector,
                renderState.lightCoords,
                OverlayTexture.NO_OVERLAY,
                0
        );
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return false;
    }

    /**
     * Render the full banner (pole, bar and camo flag) of the given standing or wall banner state
     */
    public static void submitBanner(
            Models models,
            SingleBlockFakeLevel level,
            BlockState state,
            BlockPos pos,
            float phase,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int light,
            int overlay,
            int outlineColor
    )
    {
        boolean standing = state.getBlock() instanceof FramedBannerBlock;
        float angle = standing
                ? RotationSegment.convertToDegrees(state.getValue(BlockStateProperties.ROTATION_16))
                : state.getValue(FramedProperties.FACING_HOR).toYRot();
        Direction modelDir = Direction.fromYRot(angle);

        poseStack.pushPose();
        poseStack.translate(.5F, 0F, .5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-angle));
        poseStack.scale(POLE_SCALE, -POLE_SCALE, -POLE_SCALE);

        Material material = ModelBakery.BANNER_BASE;
        collector.submitModel(
                standing ? models.standing : models.wall,
                Unit.INSTANCE,
                poseStack,
                material.renderType(RenderTypes::entitySolid),
                light,
                overlay,
                -1,
                models.materials.get(material),
                outlineColor,
                null
        );

        // Flag pivot and sway, see vanilla BannerFlagModel
        poseStack.translate(0F, (standing ? -44F : -20.5F) / 16F, (standing ? 0F : 10.5F) / 16F);
        poseStack.mulPose(Axis.XP.rotation((-0.0125F + 0.01F * Mth.cos(Mth.TWO_PI * phase)) * Mth.PI));
        // The flag models span [0, 1] x [-2, 0] x [0, 1/16] with the front facing south
        poseStack.scale(1F, -1F, -1F);
        poseStack.translate(-10F / 16F, 0F, 1F / 16F);
        poseStack.scale(FLAG_SCALE, FLAG_SCALE, FLAG_SCALE);
        submitFlag(TOP_KEY, level, pos, modelDir, poseStack, collector, light, overlay);
        submitFlag(BOTTOM_KEY, level, pos, modelDir, poseStack, collector, light, overlay);
        poseStack.popPose();
    }

    private static void submitFlag(
            StandaloneWrapperKey<FramedBannerFlagModel> key,
            SingleBlockFakeLevel level,
            BlockPos pos,
            Direction dir,
            PoseStack poseStack,
            SubmitNodeCollector collector,
            int light,
            int overlay
    )
    {
        FramedBannerFlagModel model = ModelHelper.getStandaloneModel(Minecraft.getInstance().getModelManager(), key.modelKey());
        if (model == null)
        {
            return;
        }

        BlockState state = FBContent.BLOCK_FRAMED_WALL_BANNER.value()
                .defaultBlockState()
                .setValue(FramedProperties.FACING_HOR, dir);
        RANDOM.setSeed(42);
        RenderUtils.submitModel(state, level, pos, poseStack, collector, model.getModel(dir), RANDOM, light, overlay);
    }

    public record Models(BannerModel standing, BannerModel wall, MaterialSet materials)
    {
        public static Models bake(net.minecraft.client.model.geom.EntityModelSet modelSet, MaterialSet materials)
        {
            return new Models(
                    new BannerModel(modelSet.bakeLayer(net.minecraft.client.model.geom.ModelLayers.STANDING_BANNER)),
                    new BannerModel(modelSet.bakeLayer(net.minecraft.client.model.geom.ModelLayers.WALL_BANNER)),
                    materials
            );
        }
    }
}
