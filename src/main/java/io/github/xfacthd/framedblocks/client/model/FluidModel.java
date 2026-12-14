package io.github.xfacthd.framedblocks.client.model;

import com.google.common.base.Preconditions;
import com.mojang.math.Quadrant;
import io.github.xfacthd.framedblocks.api.util.ClientUtils;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.data.camo.fluid.FluidCamoContent;
import io.github.xfacthd.framedblocks.platform.client.IClientFluidTypeExtensions;
import io.github.xfacthd.framedblocks.platform.model.CapturedBlockModelPart;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.SingleVariant;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.TriState;
import net.minecraft.Util;
import net.minecraft.world.level.material.Fluid;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds the block model used to render a fluid as a camo: a full cube with the still texture on the vertical axis
 * ends and the flowing texture on the sides (top-left quarter of the texture, the whole texture if the fluid uses the
 * same texture for both), tint index 0 on all faces, rotated to the flow direction of the camo.
 * <p>
 * NeoForge baked {@code framedblocks:fluid/bare(_single)} through patches to {@code ModelManager}/{@code ResolvedModel}.
 * Fabric has no access to the model bakery after the reload, so the (trivial) cube is baked directly with the
 * vanilla {@link FaceBakery} and wrapped in a {@link CapturedBlockModelPart} (carries the render layer of the fluid
 * for the Fabric Renderer API emission). The two JSON models are therefore only kept as the reference for the geometry
 * and for resource packs, they are not baked
 * <p>
 * Owner: N-B3
 */
public final class FluidModel
{
    public static final ResourceLocation BARE_MODEL = Utils.id("fluid/bare");
    public static final ResourceLocation BARE_MODEL_SINGLE = Utils.id("fluid/bare_single");
    private static final BlockModelRotation[] ROTATIONS = Util.make(new BlockModelRotation[6], arr ->
    {
        arr[Direction.DOWN.ordinal()] = BlockModelRotation.X0_Y0;
        arr[Direction.UP.ordinal()] = BlockModelRotation.by(Quadrant.R180, Quadrant.R0);
        arr[Direction.NORTH.ordinal()] = BlockModelRotation.by(Quadrant.R270, Quadrant.R0);
        arr[Direction.SOUTH.ordinal()] = BlockModelRotation.by(Quadrant.R90, Quadrant.R0);
        arr[Direction.WEST.ordinal()] = BlockModelRotation.by(Quadrant.R90, Quadrant.R90);
        arr[Direction.EAST.ordinal()] = BlockModelRotation.by(Quadrant.R90, Quadrant.R270);
    });
    private static final Vector3fc FROM = new Vector3f(0, 0, 0);
    private static final Vector3fc TO = new Vector3f(16, 16, 16);
    private static final BlockElementFace.UVs UVS_FULL = new BlockElementFace.UVs(0, 0, 16, 16);
    private static final BlockElementFace.UVs UVS_SIDE = new BlockElementFace.UVs(0, 0, 8, 8);

    @SuppressWarnings("unchecked")
    public static BlockStateModel create(FluidCamoContent fluidCamo)
    {
        Fluid fluid = fluidCamo.getFluid();
        IClientFluidTypeExtensions props = IClientFluidTypeExtensions.of(fluid);
        ResourceLocation stillTexture = Preconditions.checkNotNull(
                props.getStillTexture(),
                "Fluid %s returned null from IClientFluidTypeExtensions#getStillTexture()",
                fluid
        );
        ResourceLocation flowingTexture = Preconditions.checkNotNull(
                props.getFlowingTexture(),
                "Fluid %s returned null from IClientFluidTypeExtensions#getFlowingTexture()",
                fluid
        );
        boolean singleTexture = flowingTexture.equals(stillTexture);
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/FluidModel.java
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        ResolvedModel bareModel = baker.getModel(singleTexture ? BARE_MODEL_SINGLE : BARE_MODEL);
        Preconditions.checkNotNull(bareModel, "Bare fluid model not loaded!");

        TextureSlots textures = new TextureSlots(Map.of(
                "end", new Material(ClientUtils.BLOCK_ATLAS, stillTexture),
                "side", new Material(ClientUtils.BLOCK_ATLAS, flowingTexture),
                "particle", new Material(ClientUtils.BLOCK_ATLAS, stillTexture)
        ));
        QuadCollection fluidQuads = bareModel.getTopGeometry().bake(
                textures,
                baker,
                BlockModelRotation.X0_Y0,
                bareModel,
                bareModel.getTopAdditionalProperties()
        );
        Preconditions.checkNotNull(fluidQuads, "Failed to bake fluid model for fluid %s", fluid);
        ChunkSectionLayer chunkLayer = ItemBlockRenderTypes.getRenderLayer(fluid.defaultFluidState());
=======
        ResolvedModel bareModel = baker.getModel(singleTexture ? BARE_MODEL_SINGLE : BARE_MODEL);
        Preconditions.checkNotNull(bareModel, "Bare fluid model not loaded!");

        TextureSlots textures = new TextureSlots(Map.of(
                "end", new Material(ClientUtils.BLOCK_ATLAS, stillTexture),
                "side", new Material(ClientUtils.BLOCK_ATLAS, flowingTexture),
                "particle", new Material(ClientUtils.BLOCK_ATLAS, stillTexture)
        ));
        QuadCollection fluidQuads = bareModel.getTopGeometry().bake(
                textures,
                baker,
                BlockModelRotation.X0_Y0,
                bareModel,
                bareModel.getTopAdditionalProperties()
        );
        Preconditions.checkNotNull(fluidQuads, "Failed to bake fluid model for fluid %s", fluid);
        RenderType layer = ItemBlockRenderTypes.getRenderLayer(fluid.defaultFluidState());
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/FluidModel.java
        TextureAtlasSprite stillSprite = ClientUtils.getBlockSprite(stillTexture);
        TextureAtlasSprite sideSprite = singleTexture ? stillSprite : ClientUtils.getBlockSprite(flowingTexture);
        BlockModelRotation rotation = ROTATIONS[fluidCamo.getFlowDirection().ordinal()];
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        return new SingleVariant(new SimpleModelWrapper(fluidQuads, false, ClientUtils.getBlockSprite(stillTexture), chunkLayer));
    }
=======
        return new SingleVariant(new SimpleModelWrapper(fluidQuads, false, ClientUtils.getBlockSprite(stillTexture), layer));
    }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t

        List<BakedQuad>[] quads = new List[7];
        for (int i = 0; i < quads.length; i++)
        {
            quads[i] = new ArrayList<>(1);
        }
        for (Direction face : Direction.values())
        {
            boolean vertical = face.getAxis() == Direction.Axis.Y;
            BlockElementFace.UVs uvs = vertical || singleTexture ? UVS_FULL : UVS_SIDE;
            BlockElementFace elementFace = new BlockElementFace(face, 0, vertical ? "#end" : "#side", uvs, Quadrant.R0);
            BakedQuad quad = FaceBakery.bakeQuad(
                    FROM, TO, elementFace, vertical ? stillSprite : sideSprite, face, rotation, null, true, 0
            );
            // Cube faces: the cull face of the rotated quad is the direction the rotated quad faces
            quads[quad.direction().ordinal()].add(quad);
        }
        for (int i = 0; i < quads.length; i++)
        {
            quads[i] = List.copyOf(quads[i]);
        }

        ChunkSectionLayer chunkLayer = ItemBlockRenderTypes.getRenderLayer(fluid.defaultFluidState());
        return new SingleVariant(new CapturedBlockModelPart(quads, TriState.FALSE, stillSprite, chunkLayer));
    }

    private FluidModel() { }
}
