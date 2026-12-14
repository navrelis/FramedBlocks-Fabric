package io.github.xfacthd.framedblocks.client.model.geometry.interactive;

import io.github.xfacthd.framedblocks.api.model.data.FramedBlockData;
import io.github.xfacthd.framedblocks.api.model.geometry.OverlayPartGenerator;
import io.github.xfacthd.framedblocks.api.model.wrapping.GeometryFactory;
import io.github.xfacthd.framedblocks.api.util.DirUtils;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.WeightedPressurePlateBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public class FramedMarkedPressurePlateGeometry extends FramedPressurePlateGeometry
{
    private static final ResourceLocation STONE_FRAME_LOCATION = Utils.id("block/stone_plate_frame");
    private static final ResourceLocation OBSIDIAN_FRAME_LOCATION = Utils.id("block/obsidian_plate_frame");
    private static final ResourceLocation GOLD_FRAME_LOCATION = Utils.id("block/gold_plate_frame");
    private static final ResourceLocation IRON_FRAME_LOCATION = Utils.id("block/iron_plate_frame");
    private static final @Nullable Direction[] OVERLAY_CULL_FACES = { Direction.DOWN, null };

    private final TextureAtlasSprite frameSprite;
    private final BlockState frameShaderState;

    private FramedMarkedPressurePlateGeometry(TextureAtlasSprite frameSprite, BlockState frameShaderState, boolean powered)
    {
        super(powered, true);
        this.frameSprite = frameSprite;
        this.frameShaderState = frameShaderState;
    }

    @Override
    public boolean hasGeneratedOverlay(FramedBlockData blockData, @Nullable Object cacheKeyUserData)
    {
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/geometry/interactive/FramedMarkedPressurePlateGeometry.java
        return !blockData.getCamoContent().isEmpty();
    }

    @Override
    public void generateOverlayParts(OverlayPartGenerator generator, RandomSource rand, @Nullable Object cacheKeyUserData)
    {
        generator.generate(OVERLAY_CULL_FACES, frameSprite, DirUtils::isY, ChunkSectionLayer.CUTOUT, frameShaderState);
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        AbstractFramedBlockData fbData = data.get(AbstractFramedBlockData.PROPERTY);
        if (fbData != null && !fbData.unwrap(state).getCamoContent().isEmpty())
        {
            generator.generate(OVERLAY_CULL_FACES, frameSprite, Utils::isY, ChunkSectionLayer.CUTOUT, frameShaderState);
        }
=======
        AbstractFramedBlockData fbData = data.get(AbstractFramedBlockData.PROPERTY);
        if (fbData != null && !fbData.unwrap(state).getCamoContent().isEmpty())
        {
            generator.generate(OVERLAY_CULL_FACES, frameSprite, Utils::isY, RenderType.cutout(), frameShaderState);
        }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    }



    public static FramedPressurePlateGeometry stone(GeometryFactory.Context ctx)
    {
        boolean powered = ctx.state().getValue(PressurePlateBlock.POWERED);
        if (!ClientConfig.VIEW.showButtonPlateOverlay())
        {
            return new FramedPressurePlateGeometry(powered, true);
        }

        TextureAtlasSprite frame = ctx.textureLookup().get(STONE_FRAME_LOCATION);
        return new FramedMarkedPressurePlateGeometry(frame, Blocks.STONE.defaultBlockState(), powered);
    }

    public static FramedPressurePlateGeometry obsidian(GeometryFactory.Context ctx)
    {
        boolean powered = ctx.state().getValue(PressurePlateBlock.POWERED);
        if (!ClientConfig.VIEW.showButtonPlateOverlay())
        {
            return new FramedPressurePlateGeometry(powered, true);
        }

        TextureAtlasSprite frame = ctx.textureLookup().get(OBSIDIAN_FRAME_LOCATION);
        return new FramedMarkedPressurePlateGeometry(frame, Blocks.OBSIDIAN.defaultBlockState(), powered);
    }

    public static FramedPressurePlateGeometry gold(GeometryFactory.Context ctx)
    {
        boolean powered = ctx.state().getValue(WeightedPressurePlateBlock.POWER) > 0;
        if (!ClientConfig.VIEW.showButtonPlateOverlay())
        {
            return new FramedPressurePlateGeometry(powered, true);
        }

        TextureAtlasSprite frame = ctx.textureLookup().get(GOLD_FRAME_LOCATION);
        return new FramedMarkedPressurePlateGeometry(frame, Blocks.GOLD_BLOCK.defaultBlockState(), powered);
    }

    public static FramedPressurePlateGeometry iron(GeometryFactory.Context ctx)
    {
        boolean powered = ctx.state().getValue(WeightedPressurePlateBlock.POWER) > 0;
        if (!ClientConfig.VIEW.showButtonPlateOverlay())
        {
            return new FramedPressurePlateGeometry(powered, true);
        }

        TextureAtlasSprite frame = ctx.textureLookup().get(IRON_FRAME_LOCATION);
        return new FramedMarkedPressurePlateGeometry(frame, Blocks.IRON_BLOCK.defaultBlockState(), powered);
    }
}
