package xfacthd.framedblocks.platform.model;

import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableMesh;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.*;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Records the quads a model implementing the Fabric Rendering API emits instead of rendering them, in order to make
 * them available as {@link BakedQuad}s. The model emits into a mesh of the active renderer, the quads of which are
 * then copied into an int buffer in the vanilla vertex format together with the relevant material properties.
 * <p>
 * All state is confined to the thread-local instance, captures may run on any thread. If the emission of a model
 * throws, the capture falls back to the plain vanilla quads of the model
 */
final class QuadCapturer implements Supplier<RandomSource>
{
    static final int VERTEX_DATA_SIZE = QuadView.VANILLA_QUAD_STRIDE;
    private static final ThreadLocal<QuadCapturer> INSTANCES = ThreadLocal.withInitial(QuadCapturer::new);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Set<String> FALLBACK_LOGGED = ConcurrentHashMap.newKeySet();

    private MutableMesh mesh;
    private QuadEmitter emitter;
    private final RandomSource random = RandomSource.create();
    private final CapturedQuads.Key probeKey = new CapturedQuads.Key();
    private int[] buffer = new int[CapturedQuads.QUAD_STRIDE * 12];
    private int size = 0;
    private long seed = 0;
    private BlockState state = null;
    private boolean active = false;

    private QuadCapturer() { }

    /**
     * Run {@link BakedModel#emitBlockQuads(BlockAndTintGetter, BlockState, BlockPos, Supplier, RenderContext)} of
     * the given model and return the interned snapshot of the emitted quads
     */
    static CapturedQuads capture(BakedModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, long seed)
    {
        QuadCapturer capturer = INSTANCES.get();
        if (capturer.active)
        {
            // Captures can only nest when a captured model requests a capture itself
            QuadCapturer outer = capturer;
            capturer = new QuadCapturer();
            INSTANCES.set(capturer);
            try
            {
                return capturer.run(model, level, state, pos, seed);
            }
            finally
            {
                INSTANCES.set(outer);
            }
        }
        return capturer.run(model, level, state, pos, seed);
    }

    private CapturedQuads run(BakedModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, long seed)
    {
        this.active = true;
        this.state = state;
        this.seed = seed;
        this.size = 0;
        this.mesh = Renderer.get().mutableMesh();
        this.emitter = mesh.emitter();
        try
        {
            try
            {
                model.emitBlockQuads(emitter, level, state, pos, this, face -> false);
            }
            catch (RuntimeException | LinkageError e)
            {
                if (FALLBACK_LOGGED.add(model.getClass().getName()))
                {
                    LOGGER.warn(
                            "Model {} threw while emitting the quads of {} into the quad capture, falling back to its plain quads",
                            model.getClass().getName(), state, e
                    );
                }
                // The mesh may have been left with transforms of the failed model
                this.mesh = Renderer.get().mutableMesh();
                this.emitter = mesh.emitter();
                accept(model, state);
            }
            mesh.forEach(this::record);
            return CapturedQuads.intern(probeKey.set(model, state, buffer, size));
        }
        finally
        {
            this.active = false;
            this.state = null;
            this.mesh = null;
            this.emitter = null;
            this.probeKey.clear();
        }
    }

    private void record(QuadView quad)
    {
        if (size + CapturedQuads.QUAD_STRIDE > buffer.length)
        {
            buffer = Arrays.copyOf(buffer, buffer.length * 2);
        }

        quad.toVanilla(buffer, size);

        RenderMaterial material = quad.material();
        if (material.emissive())
        {
            for (int vert = 0; vert < 4; vert++)
            {
                buffer[size + vert * IQuadTransformer.STRIDE + IQuadTransformer.UV2] = LightTexture.FULL_BRIGHT;
            }
        }

        Direction cullFace = quad.cullFace();
        int meta = cullFace == null ? DIRECTIONS.length : cullFace.ordinal();
        meta |= quad.lightFace().ordinal() << CapturedQuads.META_FACE_SHIFT;
        meta |= material.blendMode().ordinal() << CapturedQuads.META_BLEND_SHIFT;
        if (material.ambientOcclusion() != TriState.FALSE)
        {
            meta |= CapturedQuads.META_FLAG_AO;
        }
        if (!material.disableDiffuse())
        {
            meta |= CapturedQuads.META_FLAG_SHADE;
        }
        buffer[size + CapturedQuads.META_OFFSET] = meta;
        buffer[size + CapturedQuads.TINT_OFFSET] = quad.tintIndex();

        size += CapturedQuads.QUAD_STRIDE;
    }

    @Override
    public RandomSource get()
    {
        random.setSeed(seed);
        return random;
    }

    static boolean emitVanilla(BakedModel model, @Nullable BlockState state, QuadEmitter emitter)
    {
        QuadCapturer capturer = INSTANCES.get();
        if (!capturer.active || capturer.emitter != emitter) return false;
        capturer.accept(model, state);
        return true;
    }

    private void accept(BakedModel model, @Nullable BlockState state)
    {
        int ao = model.useAmbientOcclusion() ? ModelBridge.AO_DEFAULT : ModelBridge.AO_FALSE;
        for (int i = 0; i <= DIRECTIONS.length; i++)
        {
            Direction cullFace = i < DIRECTIONS.length ? DIRECTIONS[i] : null;
            ModelBridge.emitQuads(emitter, model.getQuads(state, cullFace, get()), cullFace, BlendMode.DEFAULT.ordinal(), ao, null);
        }
    }
}
