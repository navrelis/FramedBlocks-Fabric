package io.github.xfacthd.framedblocks.platform.model;

import io.github.xfacthd.framedblocks.api.model.ExtendedBlockStateModelPart;
import io.github.xfacthd.framedblocks.mixin.client.render.AccessorWrapperBlockStateModel;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadAtlas;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.ShadeMode;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModelPart;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.model.MeshQuadCollection;
import net.fabricmc.fabric.api.client.renderer.v1.sprite.SpriteFinder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.renderer.block.dispatch.SingleVariant;
import net.minecraft.client.renderer.block.dispatch.multipart.MultiPartModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.renderer.block.dispatch.WeightedVariants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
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
 * {@link BlockStateModelPart} interfaces and the bridge between FramedBlocks' {@link BakedQuad} based model pipeline and the
 * Fabric Renderer API (FRAPI).
 * <ul>
 *     <li>Part collection ({@link #collectParts(BlockStateModel, BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)}):
 *     own models ({@link DelegateBlockStateModel}) get the level context, vanilla models are asked for their parts
 *     directly and models which only produce geometry through
 *     {@link FabricBlockStateModel#emitQuads(QuadEmitter, BlockAndTintGetter, BlockPos, BlockState, RandomSource, Predicate)}
 *     (connected textures mods, other FRAPI models, vanilla parts holding a {@link MeshQuadCollection}) are captured
 *     through a mesh and converted back to {@link BakedQuad}s, grouped into one {@link CapturedBlockModelPart} per
 *     (AO mode, emissive flag)</li>
 *     <li>Emission ({@link #emitPart(BlockStateModelPart, QuadEmitter, Predicate)}): writes the quads of a part into
 *     a FRAPI emitter with the part's AO mode, the per-quad AO flag, tint, emissive flag, cull face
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
            if (ExtendedBlockStateModelPart.class.isAssignableFrom(type) || type == SimpleModelWrapper.class)
            {
                return false;
            }
            Class<?> declaring = getDeclaringClass(type, "emitQuads", QuadEmitter.class, Predicate.class);
            return declaring != null && declaring != FabricBlockStateModelPart.class;
        }
    };
    private static final ThreadLocal<ArrayDeque<MutableMesh>> MESH_POOL = ThreadLocal.withInitial(ArrayDeque::new);

    /**
     * Replacement for NeoForge's {@code BlockStateModel#collectParts(BlockAndTintGetter, BlockPos, BlockState, RandomSource, List)}
     */
    public static void collectParts(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts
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
    public static List<BlockStateModelPart> collectParts(
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random
    )
    {
        List<BlockStateModelPart> parts = new ObjectArrayList<>();
        collectParts(model, level, pos, state, random, parts);
        return parts;
    }

    /**
     * Replacement for NeoForge's {@code BlockStateModel#particleMaterial(BlockAndTintGetter, BlockPos, BlockState)}
     */
    public static Material.Baked particleMaterial(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        if (model instanceof DelegateBlockStateModel delegating)
        {
            return delegating.particleMaterial(level, pos, state);
        }
        return model.particleMaterial(level, pos, state);
    }

    /**
     * Replacement for NeoForge's {@code BlockStateModel#materialFlags(BlockAndTintGetter, BlockPos, BlockState)}
     */
    @BakedQuad.MaterialFlags
    public static int materialFlags(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return model.materialFlags(level, pos, state, RandomSource.create(state.getSeed(pos)));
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
     * Replacement for NeoForge's {@code BlockStateModelPart#ambientOcclusion()}
     */
    public static TriState ambientOcclusion(BlockStateModelPart part)
    {
        if (part instanceof ExtendedBlockStateModelPart extended)
        {
            return extended.ambientOcclusion();
        }
        return part.useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }

    /**
     * Unwraps all Fabric {@link WrapperBlockStateModel}s around the given model, for {@code instanceof} checks against
     * own model classes (e.g. {@code AbstractFramedBlockStateModel}) when other mods wrap block models. Do not render the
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
     * Emits all given parts, see {@link #emitPart(BlockStateModelPart, QuadEmitter, Predicate)}
     */
    @SuppressWarnings("ForLoopReplaceableByForEach")
    public static void emitParts(List<BlockStateModelPart> parts, QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        for (int i = 0; i < parts.size(); i++)
        {
            emitPart(parts.get(i), emitter, cullTest);
        }
    }

    /**
     * Emits the quads of the given part into the emitter. For {@link ExtendedBlockStateModelPart}s the AO mode is taken from
     * {@link ExtendedBlockStateModelPart#ambientOcclusion()}. Any other part emits through its own
     * {@link FabricBlockStateModelPart#emitQuads(QuadEmitter, Predicate)}. The render layer is carried by the quads
     */
    public static void emitPart(BlockStateModelPart part, QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        if (part instanceof ExtendedBlockStateModelPart extended)
        {
            emitQuads(extended, toFabricTriState(extended.ambientOcclusion()), emitter, cullTest);
        }
        else
        {
            part.emitQuads(emitter, cullTest);
        }
    }

    /**
     * Emits the quads of the given part with the given AO mode
     *
     * @param ao The AO mode of the part, quads with disabled AO (see {@link BakedQuadHelper#hasAmbientOcclusion(BakedQuad)})
     *              are emitted with {@link net.fabricmc.fabric.api.util.TriState#FALSE}
     */
    @SuppressWarnings("ForLoopReplaceableByForEach")
    public static void emitQuads(
            BlockStateModelPart part,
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
                emitQuad(emitter, quads.get(i), side, ao);
            }
        }
    }

    /**
     * Emits a single quad, see {@link #emitQuads(BlockStateModelPart, net.fabricmc.fabric.api.util.TriState, QuadEmitter, Predicate)}
     */
    public static void emitQuad(
            QuadEmitter emitter,
            BakedQuad quad,
            @Nullable Direction cullFace,
            net.fabricmc.fabric.api.util.TriState ao
    )
    {
        // Sets positions, UVs, white colors, tint index, nominal face, diffuse shade, atlas, light emission (as
        // lightmap) and the emissive flag (light emission 15)
        emitter.fromBakedQuad(quad);
        BakedQuadHelper.applyExtras(emitter, quad);
        emitter.cullFace(cullFace);
        emitter.ambientOcclusion(BakedQuadHelper.hasAmbientOcclusion(quad) ? ao : net.fabricmc.fabric.api.util.TriState.FALSE);
        // Axis-aligned quads use vanilla shading to match neighboring vanilla blocks, everything else (slopes etc.)
        // uses the normal-based enhanced shading (equivalent of NeoForge's "enhanced lighting" pipeline)
        emitter.shadeMode(isAxisAligned(emitter.faceNormal()) ? ShadeMode.VANILLA : ShadeMode.ENHANCED);
        emitter.emit();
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

    private static boolean partNeedsCapture(BlockStateModelPart part)
    {
        if (part instanceof SimpleModelWrapper wrapper)
        {
            return wrapper.quads() instanceof MeshQuadCollection;
        }
        return PART_EMITS_QUADS.get(part.getClass());
    }

    private static void replaceFrapiParts(List<BlockStateModelPart> parts, int start)
    {
        List<BlockStateModelPart> sub = parts.subList(start, parts.size());
        List<BlockStateModelPart> collected = new ArrayList<>(sub);
        sub.clear();
        for (BlockStateModelPart part : collected)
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
            BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts
    )
    {
        MutableMesh mesh = acquireMesh();
        try
        {
            model.emitQuads(mesh.emitter(), level, pos, state, random, NO_CULL);
            meshToParts(mesh, model.particleMaterial(level, pos, state), parts);
        }
        finally
        {
            releaseMesh(mesh);
        }
    }

    private static void capturePart(BlockStateModelPart part, List<BlockStateModelPart> parts)
    {
        MutableMesh mesh = acquireMesh();
        try
        {
            part.emitQuads(mesh.emitter(), NO_CULL);
            meshToParts(mesh, part.particleMaterial(), parts);
        }
        finally
        {
            releaseMesh(mesh);
        }
    }

    @SuppressWarnings("unchecked")
    private static void meshToParts(MutableMesh mesh, Material.Baked particle, List<BlockStateModelPart> parts)
    {
        if (mesh.size() == 0) return;

        Map<CaptureGroup, List<BakedQuad>[]> groups = new LinkedHashMap<>();
        SpriteFinder[] finders = new SpriteFinder[QuadAtlas.values().length];
        mesh.forEach(quad ->
        {
            CaptureGroup group = new CaptureGroup(quad.ambientOcclusion(), quad.emissive());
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
            parts.add(new CapturedBlockModelPart(quads, fromFabricTriState(group.ao), particle));
        });
    }

    private static TextureAtlasSprite findSprite(SpriteFinder[] finders, QuadView quad)
    {
        QuadAtlas atlas = quad.atlas();
        SpriteFinder finder = finders[atlas.ordinal()];
        if (finder == null)
        {
            finder = Minecraft.getInstance()
                    .getAtlasManager()
                    .getAtlasOrThrow(atlas.getId())
                    .spriteFinder();
            finders[atlas.ordinal()] = finder;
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

    private record CaptureGroup(net.fabricmc.fabric.api.util.TriState ao, boolean emissive) { }

    private ModelHelper() { }
}
