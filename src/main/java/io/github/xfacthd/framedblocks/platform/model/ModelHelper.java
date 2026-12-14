package io.github.xfacthd.framedblocks.platform.model;

import io.github.xfacthd.framedblocks.api.model.ExtendedBlockModelPart;
import io.github.xfacthd.framedblocks.mixin.client.render.AccessorWrapperBlockStateModel;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.material.ShadeMode;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBlockModelPart;
import net.fabricmc.fabric.api.renderer.v1.model.FabricBlockStateModel;
import net.fabricmc.fabric.api.renderer.v1.model.MeshBakedGeometry;
import net.fabricmc.fabric.api.renderer.v1.model.SpriteFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.SimpleModelWrapper;
import net.minecraft.client.renderer.block.model.SingleVariant;
import net.minecraft.client.renderer.block.model.multipart.MultiPartModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.WeightedVariants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Static replacements for the methods NeoForge added to the vanilla {@link BlockStateModel} and
 * {@link BlockModelPart} interfaces and the bridge between FramedBlocks' {@link BakedQuad} based model pipeline and the
 * Fabric Renderer API (FRAPI).
 * <ul>
 *     <li>Part collection ({@link #collectParts(BlockStateModel, BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)}):
 *     own models ({@link DelegateBlockStateModel}) get the level context, vanilla models are asked for their parts
 *     directly and models which only produce geometry through
 *     {@link FabricBlockStateModel#emitQuads(QuadEmitter, BlockAndTintGetter, BlockPos, BlockState, RandomSource, Predicate)}
 *     (connected textures mods, other FRAPI models, vanilla parts holding a {@link MeshBakedGeometry}) are captured
 *     through a mesh and converted back to {@link BakedQuad}s, grouped into one {@link CapturedBlockModelPart} per
 *     (render layer, AO mode, emissive flag)</li>
 *     <li>Emission ({@link #emitPart(BlockModelPart, BlockState, QuadEmitter, Predicate)}): writes the quads of a part into
 *     a FRAPI emitter with the part's render layer and AO mode, the per-quad AO flag, tint, emissive flag, cull face
 *     and the explicit normals/colors carried by the quads</li>
 * </ul>
 * <p>
 * Owner: N-B1
 */
public final class ModelHelper
{
    private static final @Nullable Direction[] DIRECTIONS_WITH_NULL = Arrays.copyOf(Direction.values(), 7);
    private static final Predicate<@Nullable Direction> NO_CULL = side -> false;
    private static final Class<?>[] EMIT_MODEL_PARAMS = new Class<?>[] {
            QuadEmitter.class, BlockAndTintGetter.class, BlockPos.class, BlockState.class, RandomSource.class, Predicate.class
    };
    /**
     * Vanilla model classes whose {@code emitQuads()} (added by FRAPI mixins) produces the same output as their
     * {@code collectParts()} (as long as their sub-models are vanilla models as well)
     */
    private static final Set<Class<?>> VANILLA_MODELS = Set.of(SingleVariant.class, WeightedVariants.class, MultiPartModel.class);
    private static final ClassValue<Boolean> MODEL_EMITS_QUADS = new ClassValue<>()
    {
        @Override
        protected Boolean computeValue(Class<?> type)
        {
            Class<?> declaring = getDeclaringClass(type, "emitQuads", EMIT_MODEL_PARAMS);
            return declaring != null && declaring != FabricBlockStateModel.class && !VANILLA_MODELS.contains(declaring);
        }
    };
    private static final ClassValue<Boolean> WRAPPER_IS_PASSTHROUGH = new ClassValue<>()
    {
        @Override
        protected Boolean computeValue(Class<?> type)
        {
            return getDeclaringClass(type, "emitQuads", EMIT_MODEL_PARAMS) == WrapperBlockStateModel.class;
        }
    };
    private static final ClassValue<Boolean> PART_EMITS_QUADS = new ClassValue<>()
    {
        @Override
        protected Boolean computeValue(Class<?> type)
        {
            if (ExtendedBlockModelPart.class.isAssignableFrom(type) || type == SimpleModelWrapper.class)
            {
                return false;
            }
            Class<?> declaring = getDeclaringClass(type, "emitQuads", QuadEmitter.class, Predicate.class);
            return declaring != null && declaring != FabricBlockModelPart.class;
        }
    };
    private static final ThreadLocal<ArrayDeque<MutableMesh>> MESH_POOL = ThreadLocal.withInitial(ArrayDeque::new);

    /**
     * Replacement for NeoForge's {@code BlockStateModel#collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)}
     */
    public static void collectParts(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts
    )
    {
        model = unwrapPassthrough(model);
        if (model instanceof DelegateBlockStateModel delegating)
        {
            delegating.collectParts(level, pos, state, random, parts);
            return;
        }
        if (MODEL_EMITS_QUADS.get(model.getClass()))
        {
            captureModel(model, level, pos, state, random, parts);
            return;
        }

        int start = parts.size();
        model.collectParts(random, parts);
        for (int i = start; i < parts.size(); i++)
        {
            if (partNeedsCapture(parts.get(i)))
            {
                replaceFrapiParts(parts, start);
                break;
            }
        }
    }

    /**
     * Replacement for NeoForge's {@code BlockStateModel#collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource)}
     */
    public static List<BlockModelPart> collectParts(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random
    )
    {
        List<BlockModelPart> parts = new ObjectArrayList<>();
        collectParts(model, level, pos, state, random, parts);
        return parts;
    }

    /**
     * Replacement for NeoForge's {@code BlockStateModel#particleIcon(BlockAndTintGetter, BlockPos, BlockState)}
     */
    public static TextureAtlasSprite particleIcon(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        if (model instanceof DelegateBlockStateModel delegating)
        {
            return delegating.particleIcon(level, pos, state);
        }
        return model.particleSprite(level, pos, state);
    }

    /**
     * Replacement for NeoForge's {@code ModelManager#getStandaloneModel(StandaloneModelKey)}
     */
    @Nullable
    public static <T> T getStandaloneModel(ModelManager manager, StandaloneModelKey<T> key)
    {
        return manager.getModel(key.fabricKey());
    }

    /**
     * Replacement for NeoForge's {@code BlockModelPart#getRenderType(BlockState)}
     */
    public static RenderType getRenderType(BlockModelPart part, BlockState state)
    {
        if (part instanceof ExtendedBlockModelPart extended)
        {
            return extended.getRenderType(state);
        }
        return ItemBlockRenderTypes.getChunkRenderType(state);
    }

    /**
     * Replacement for NeoForge's {@code BlockModelPart#ambientOcclusion()}
     */
    public static TriState ambientOcclusion(BlockModelPart part)
    {
        if (part instanceof ExtendedBlockModelPart extended)
        {
            return extended.ambientOcclusion();
        }
        return part.useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }

    /**
     * Unwraps all Fabric {@link WrapperBlockStateModel}s around the given model, for {@code instanceof} checks against
     * own model classes (e.g. {@code AbstractFramedBlockModel}) when other mods wrap block models. Do not render the
     * returned model instead of the given one, the wrappers may alter the geometry
     */
    public static BlockStateModel unwrap(BlockStateModel model)
    {
        int depth = 0;
        while (model instanceof WrapperBlockStateModel wrapper && depth++ < 16)
        {
            BlockStateModel wrapped = ((AccessorWrapperBlockStateModel) wrapper).framedblocks$getWrapped();
            if (wrapped == null) break;
            model = wrapped;
        }
        return model;
    }

    /**
     * Unwraps Fabric {@link WrapperBlockStateModel}s which do not change the FRAPI output of the wrapped model
     */
    private static BlockStateModel unwrapPassthrough(BlockStateModel model)
    {
        int depth = 0;
        while (model instanceof WrapperBlockStateModel wrapper && WRAPPER_IS_PASSTHROUGH.get(wrapper.getClass()) && depth++ < 16)
        {
            BlockStateModel wrapped = ((AccessorWrapperBlockStateModel) wrapper).framedblocks$getWrapped();
            if (wrapped == null) break;
            model = wrapped;
        }
        return model;
    }

    /*
     * Emission
     */

    /**
     * Emits all given parts, see {@link #emitPart(BlockModelPart, BlockState, QuadEmitter, Predicate)}
     */
    @SuppressWarnings("ForLoopReplaceableByForEach")
    public static void emitParts(List<BlockModelPart> parts, @Nullable BlockState state, QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        for (int i = 0; i < parts.size(); i++)
        {
            emitPart(parts.get(i), state, emitter, cullTest);
        }
    }

    /**
     * Emits the quads of the given part into the emitter. For {@link ExtendedBlockModelPart}s the render layer is taken
     * from {@link ExtendedBlockModelPart#getRenderType(BlockState)} (or {@link FixedLayerModelPart#fixedRenderLayer()}
     * if no state is given), the AO mode from {@link ExtendedBlockModelPart#ambientOcclusion()}. Any other part emits
     * through its own {@link FabricBlockModelPart#emitQuads(QuadEmitter, Predicate)} with the default layer of the
     * block being rendered
     *
     * @param state The state the part is rendered for, used to look up the render layer of the part, may be
     *              {@code null} when it is unknown
     */
    public static void emitPart(BlockModelPart part, @Nullable BlockState state, QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        if (part instanceof ExtendedBlockModelPart extended)
        {
            RenderType layer = state != null ? extended.getRenderType(state) : fixedRenderLayer(extended);
            emitQuads(extended, layer, toFabricTriState(extended.ambientOcclusion()), emitter, cullTest);
        }
        else
        {
            part.emitQuads(emitter, cullTest);
        }
    }

    /**
     * Emits the quads of the given part with the given render layer and AO mode
     *
     * @param layer The render layer of the quads, {@code null} for the default layer of the block being rendered
     * @param ao    The AO mode of the part, quads with disabled AO (see {@link BakedQuadHelper#hasAmbientOcclusion(BakedQuad)})
     *              are emitted with {@link net.fabricmc.fabric.api.util.TriState#FALSE}
     */
    @SuppressWarnings("ForLoopReplaceableByForEach")
    public static void emitQuads(
            BlockModelPart part,
            @Nullable RenderType layer,
            net.fabricmc.fabric.api.util.TriState ao,
            QuadEmitter emitter,
            Predicate<@Nullable Direction> cullTest
    )
    {
        for (int sideIdx = 0; sideIdx < DIRECTIONS_WITH_NULL.length; sideIdx++)
        {
            Direction side = DIRECTIONS_WITH_NULL[sideIdx];
            if (cullTest.test(side)) continue;

            List<BakedQuad> quads = part.getQuads(side);
            for (int i = 0; i < quads.size(); i++)
            {
                emitQuad(emitter, quads.get(i), side, layer, ao);
            }
        }
    }

    /**
     * Emits a single quad, see {@link #emitQuads(BlockModelPart, RenderType, net.fabricmc.fabric.api.util.TriState, QuadEmitter, Predicate)}
     */
    public static void emitQuad(
            QuadEmitter emitter,
            BakedQuad quad,
            @Nullable Direction cullFace,
            @Nullable RenderType layer,
            net.fabricmc.fabric.api.util.TriState ao
    )
    {
        // Sets positions, UVs, white colors, tint index, nominal face, diffuse shade, atlas, light emission (as
        // lightmap) and the emissive flag (light emission 15)
        RenderMaterial baseMaterial = Renderer.get().materialFinder()
                .blendMode(layer == null ? BlendMode.DEFAULT : BlendMode.fromRenderLayer(layer))
                .disableDiffuse(!quad.shade())
                .ambientOcclusion(BakedQuadHelper.hasAmbientOcclusion(quad) ? ao : net.fabricmc.fabric.api.util.TriState.FALSE)
                .find();
        emitter.fromVanilla(quad, baseMaterial, cullFace);
        BakedQuadHelper.applyExtras(emitter, quad);
        emitter.cullFace(cullFace);
        // Axis-aligned quads use vanilla shading to match neighboring vanilla blocks, everything else (slopes etc.)
        // uses the normal-based enhanced shading (equivalent of NeoForge's "enhanced lighting" pipeline)
        ShadeMode shadeMode = isAxisAligned(emitter.faceNormal()) ? ShadeMode.VANILLA : ShadeMode.ENHANCED;
        emitter.material(Renderer.get().materialFinder().copyFrom(emitter.material()).shadeMode(shadeMode).find());
        emitter.emit();
    }

    @Nullable
    private static RenderType fixedRenderLayer(ExtendedBlockModelPart part)
    {
        if (part instanceof FixedLayerModelPart fixed)
        {
            return fixed.fixedRenderLayer();
        }
        return null;
    }

    private static boolean isAxisAligned(Vector3fc normal)
    {
        float max = Math.max(Math.abs(normal.x()), Math.max(Math.abs(normal.y()), Math.abs(normal.z())));
        return max > 0.9999F;
    }

    public static net.fabricmc.fabric.api.util.TriState toFabricTriState(TriState state)
    {
        return switch (state)
        {
            case TRUE -> net.fabricmc.fabric.api.util.TriState.TRUE;
            case FALSE -> net.fabricmc.fabric.api.util.TriState.FALSE;
            case DEFAULT -> net.fabricmc.fabric.api.util.TriState.DEFAULT;
        };
    }

    public static TriState fromFabricTriState(net.fabricmc.fabric.api.util.TriState state)
    {
        return switch (state)
        {
            case TRUE -> TriState.TRUE;
            case FALSE -> TriState.FALSE;
            case DEFAULT -> TriState.DEFAULT;
        };
    }

    /*
     * Mesh capture
     */

    private static boolean partNeedsCapture(BlockModelPart part)
    {
        if (part instanceof SimpleModelWrapper wrapper)
        {
            return wrapper.quads() instanceof MeshBakedGeometry;
        }
        return PART_EMITS_QUADS.get(part.getClass());
    }

    private static void replaceFrapiParts(List<BlockModelPart> parts, int start)
    {
        List<BlockModelPart> sub = parts.subList(start, parts.size());
        List<BlockModelPart> collected = new ArrayList<>(sub);
        sub.clear();
        for (BlockModelPart part : collected)
        {
            if (partNeedsCapture(part))
            {
                capturePart(part, parts);
            }
            else
            {
                parts.add(part);
            }
        }
    }

    private static void captureModel(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts
    )
    {
        MutableMesh mesh = acquireMesh();
        try
        {
            model.emitQuads(mesh.emitter(), level, pos, state, random, NO_CULL);
            meshToParts(mesh, model.particleSprite(level, pos, state), parts);
        }
        finally
        {
            releaseMesh(mesh);
        }
    }

    private static void capturePart(BlockModelPart part, List<BlockModelPart> parts)
    {
        MutableMesh mesh = acquireMesh();
        try
        {
            part.emitQuads(mesh.emitter(), NO_CULL);
            meshToParts(mesh, part.particleIcon(), parts);
        }
        finally
        {
            releaseMesh(mesh);
        }
    }

    @SuppressWarnings("unchecked")
    private static void meshToParts(MutableMesh mesh, TextureAtlasSprite particle, List<BlockModelPart> parts)
    {
        if (mesh.size() == 0) return;

        Map<CaptureGroup, List<BakedQuad>[]> groups = new LinkedHashMap<>();
        SpriteFinder[] finders = new SpriteFinder[1];
        mesh.forEach(quad ->
        {
            CaptureGroup group = new CaptureGroup(quad.material().blendMode().blockRenderLayer, quad.material().ambientOcclusion(), quad.material().emissive());
            List<BakedQuad>[] quads = groups.computeIfAbsent(group, $ -> new List[7]);
            Direction cullFace = quad.cullFace();
            int idx = cullFace == null ? 6 : cullFace.ordinal();
            if (quads[idx] == null)
            {
                quads[idx] = new ArrayList<>();
            }
            // The AO mode is kept on the part, the emissive flag is carried by the light emission (15)
            quads[idx].add(BakedQuadHelper.fromQuadView(quad, findSprite(finders, quad), true));
        });

        groups.forEach((group, quads) ->
        {
            for (int i = 0; i < quads.length; i++)
            {
                if (quads[i] == null)
                {
                    quads[i] = List.of();
                }
            }
            parts.add(new CapturedBlockModelPart(quads, fromFabricTriState(group.ao), particle, group.layer));
        });
    }

    private static TextureAtlasSprite findSprite(SpriteFinder[] finders, QuadView quad)
    {
        SpriteFinder finder = finders[0];
        if (finder == null)
        {
            finder = Minecraft.getInstance()
                    .getModelManager()
                    .getAtlas(TextureAtlas.LOCATION_BLOCKS)
                    .spriteFinder();
            finders[0] = finder;
        }
        return finder.find(quad);
    }

    private static MutableMesh acquireMesh()
    {
        MutableMesh mesh = MESH_POOL.get().pollFirst();
        return mesh != null ? mesh : Renderer.get().mutableMesh();
    }

    private static void releaseMesh(MutableMesh mesh)
    {
        mesh.clear();
        MESH_POOL.get().addFirst(mesh);
    }

    @Nullable
    private static Class<?> getDeclaringClass(Class<?> type, String name, Class<?>... params)
    {
        try
        {
            Method method = type.getMethod(name, params);
            return method.getDeclaringClass();
        }
        catch (NoSuchMethodException e)
        {
            return null;
        }
    }

    private record CaptureGroup(@Nullable RenderType layer, net.fabricmc.fabric.api.util.TriState ao, boolean emissive) { }

    private ModelHelper() { }
}
