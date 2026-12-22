package io.github.xfacthd.framedblocks.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.model.standalone.StandaloneWrapperKey;
import io.github.xfacthd.framedblocks.api.render.RenderUtils;
import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.model.special.FramedBannerFlagModel;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.block.interactive.banner.FramedBannerBlock;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedBannerBlockEntity;
import io.github.xfacthd.framedblocks.platform.model.ModelDataHelper;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.BannerModel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/**
 * Renders the Framed Banner: the vanilla banner pole (standing banner only) and cross bar, placed exactly like the
 * vanilla {@code BannerRenderer} does it, and the swaying flag made from the camo. The flag consists of two standalone
 * framed models (top and bottom half) per horizontal direction, which select the face of the camo shown on the front
 */
public final class FramedBannerRenderer implements BlockEntityRenderer<FramedBannerBlockEntity>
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
        this.models = Models.bake(ctx::bakeLayer);
    }

    @Override
    public void render(
            FramedBannerBlockEntity be,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            int overlay,
            Vec3 cameraPos
    )
    {
        Level level = be.getLevel();
        if (level == null) return;

        BlockPos pos = be.getBlockPos();
        BlockState state = be.getBlockState();
        SingleBlockFakeLevel fakeLevel = SingleBlockFakeLevel.atPos(level, pos, state, ModelDataHelper.get(level, pos));
        float phase = ((float) Math.floorMod(pos.getX() * 7L + pos.getY() * 9L + pos.getZ() * 13L + level.getGameTime(), 100L) + partialTick) / 100F;
        renderBanner(models, fakeLevel, state, pos, phase, poseStack, buffer, light, OverlayTexture.NO_OVERLAY);
    }

    @Override
    public boolean shouldRenderOffScreen()
    {
        return false;
    }

    /**
     * Render the full banner (pole, bar and camo flag) of the given standing or wall banner state
     */
    public static void renderBanner(
            Models models,
            SingleBlockFakeLevel level,
            BlockState state,
            BlockPos pos,
            float phase,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            int overlay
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
        (standing ? models.standing : models.wall).renderToBuffer(
                poseStack, material.buffer(buffer, RenderType::entitySolid), light, overlay
        );

        // Flag pivot and sway, see vanilla BannerFlagModel
        poseStack.translate(0F, (standing ? -44F : -20.5F) / 16F, (standing ? 0F : 10.5F) / 16F);
        poseStack.mulPose(Axis.XP.rotation((-0.0125F + 0.01F * Mth.cos(Mth.TWO_PI * phase)) * Mth.PI));
        // The flag models span [0, 1] x [-2, 0] x [0, 1/16] with the front facing south
        poseStack.scale(1F, -1F, -1F);
        poseStack.translate(-10F / 16F, 0F, 1F / 16F);
        poseStack.scale(FLAG_SCALE, FLAG_SCALE, FLAG_SCALE);
        renderFlag(TOP_KEY, level, pos, modelDir, poseStack, buffer, light, overlay);
        renderFlag(BOTTOM_KEY, level, pos, modelDir, poseStack, buffer, light, overlay);
        poseStack.popPose();
    }

    private static void renderFlag(
            StandaloneWrapperKey<FramedBannerFlagModel> key,
            SingleBlockFakeLevel level,
            BlockPos pos,
            Direction dir,
            PoseStack poseStack,
            MultiBufferSource buffer,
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
        RenderUtils.renderModel(state, level, pos, poseStack.last(), buffer, model.getModel(dir), RANDOM, light, overlay);
    }

    public record Models(BannerModel standing, BannerModel wall)
    {
        public static Models bake(java.util.function.Function<net.minecraft.client.model.geom.ModelLayerLocation, net.minecraft.client.model.geom.ModelPart> baker)
        {
            return new Models(
                    new BannerModel(baker.apply(ModelLayers.STANDING_BANNER)),
                    new BannerModel(baker.apply(ModelLayers.WALL_BANNER))
            );
        }
    }
}
