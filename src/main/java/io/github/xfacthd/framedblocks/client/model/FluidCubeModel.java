package io.github.xfacthd.framedblocks.client.model;

import com.mojang.blaze3d.platform.Transparency;
import com.mojang.math.Quadrant;
import io.github.xfacthd.framedblocks.platform.model.CapturedBlockModelPart;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.util.TriState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import java.util.ArrayList;
import java.util.List;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.data.camo.fluid.FluidCamoContent;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Direction;
import net.minecraft.util.Util;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FluidCubeModel
{
    public static final Identifier BARE_MODEL = Utils.id("fluid/bare");
    public static final Identifier BARE_MODEL_SINGLE = Utils.id("fluid/bare_single");
    private static final Map<FluidCamoContent, BlockStateModel> FLUID_MODEL_CACHE = new ConcurrentHashMap<>();
    private static final ModelBaker.Interner INTERNER = new ModelBaker.Interner()
    {
        @Override
        public Vector3fc vector(Vector3fc vector)
        {
            return vector;
        }

        @Override
        public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo material)
        {
            return material;
        }
    };
    private static final Vector3fc FROM = new Vector3f(0, 0, 0);
    private static final Vector3fc TO = new Vector3f(16, 16, 16);
    private static final CuboidFace.UVs UVS_FULL = new CuboidFace.UVs(0, 0, 16, 16);
    private static final CuboidFace.UVs UVS_SIDE = new CuboidFace.UVs(0, 0, 8, 8);
    private static final BlockModelRotation[] ROTATIONS = Util.make(new BlockModelRotation[6], arr ->
    {
        arr[Direction.DOWN.ordinal()] = BlockModelRotation.IDENTITY;
        arr[Direction.UP.ordinal()] = BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R180, Quadrant.R0));
        arr[Direction.NORTH.ordinal()] = BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R270, Quadrant.R0));
        arr[Direction.SOUTH.ordinal()] = BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R0));
        arr[Direction.WEST.ordinal()] = BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R90));
        arr[Direction.EAST.ordinal()] = BlockModelRotation.get(Quadrant.fromXYAngles(Quadrant.R90, Quadrant.R270));
    });

    public static BlockStateModel getOrCreate(FluidCamoContent fluidCamo)
    {
        return FLUID_MODEL_CACHE.computeIfAbsent(fluidCamo, FluidCubeModel::create);
    }

    @SuppressWarnings("unchecked")
    public static BlockStateModel create(FluidCamoContent fluidCamo)
    {
        // Baked directly: NeoForge's access to the model bakery at runtime has no Fabric counterpart
        FluidModel fluidModel = ModelUtils.getFluidModel(fluidCamo.getFluid().defaultFluidState());
        Material.Baked still = fluidModel.stillMaterial();
        Material.Baked flowing = fluidModel.flowingMaterial();
        boolean singleTexture = flowing.sprite() == still.sprite();
        BlockModelRotation rotation = ROTATIONS[fluidCamo.getFlowDirection().ordinal()];

        List<BakedQuad>[] quads = new List[7];
        for (int i = 0; i < quads.length; i++)
        {
            quads[i] = new ArrayList<>(1);
        }
        for (Direction face : Direction.values())
        {
            boolean vertical = face.getAxis() == Direction.Axis.Y;
            Material.Baked material = vertical ? still : flowing;
            Transparency transparency = material.forceTranslucent() ? Transparency.TRANSLUCENT : material.sprite().transparency();
            BakedQuad quad = FaceBakery.bakeQuad(
                    INTERNER, FROM, TO, vertical || singleTexture ? UVS_FULL : UVS_SIDE, Quadrant.R0,
                    BakedQuad.MaterialInfo.of(material, transparency, 0, true, 0), face, rotation, null
            );
            // Cube faces: the cull face of the rotated quad is the direction the rotated quad faces
            quads[quad.direction().ordinal()].add(quad);
        }
        for (int i = 0; i < quads.length; i++)
        {
            quads[i] = List.copyOf(quads[i]);
        }

        return new SingleVariant(new CapturedBlockModelPart(quads, TriState.FALSE, still));
    }

    public static void clearCaches()
    {
        FLUID_MODEL_CACHE.clear();
        INTERNER.invalidate();
    }

    private FluidCubeModel() { }
}
