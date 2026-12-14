package xfacthd.framedblocks.platform.model;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.*;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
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
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * {@link RenderContext} which records the quads a model implementing the Fabric Rendering API emits instead of
 * rendering them, in order to make them available as {@link BakedQuad}s (renderer API 1.2.1 of Fabric API 0.77).
 * <p>
 * The model writes into the emitter of a {@link MeshBuilder} of the active renderer, which is used as scratch
 * storage for a single quad only. When the model emits the quad, the transforms pushed by the model are applied,
 * the quad is copied into an int buffer in the vanilla vertex format together with the relevant material
 * properties and the scratch quad is reset by re-acquiring the emitter. Meshes passed to the
 * {@link #meshConsumer()} are copied quad by quad into the scratch quad and go through the same path.
 * <p>
 * Renderer API 1.2.1 has no material getters and no face culling query: the material properties are resolved
 * through {@link RendererMaterials#flags(RenderMaterial)}, and as the capturing context cannot cull anything, the
 * model emits all faces (with their cull faces) and the requesting model culls them itself. Only the first sprite
 * layer of a material is captured (Indigo and Indium only support a sprite depth of 1).
 * <p>
 * All state is confined to the thread-local instance, captures may run on any thread
 * <p>
 * Models may rely on the context being the one of the active renderer, which can make them throw when they are
 * handed this one. If the emission of a model throws, the capture falls back to the plain vanilla quads of the model
 */
final class QuadCapturer implements RenderContext, RenderContext.BakedModelConsumer, Supplier<RandomSource>
{
    static final int VERTEX_DATA_SIZE = QuadView.VANILLA_QUAD_STRIDE;
    private static final ThreadLocal<QuadCapturer> INSTANCES = ThreadLocal.withInitial(QuadCapturer::new);
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Set<String> FALLBACK_LOGGED = ConcurrentHashMap.newKeySet();

    private final MeshBuilder meshBuilder = RendererAccess.INSTANCE.getRenderer().meshBuilder();
    private final Emitter emitter = new Emitter();
    private final Consumer<Mesh> meshConsumer = this::acceptMesh;
    private final ArrayList<QuadTransform> transforms = new ArrayList<>();
    private final RandomSource random = RandomSource.create();
    private final CapturedQuads.Key probeKey = new CapturedQuads.Key();
    private int[] buffer = new int[CapturedQuads.QUAD_STRIDE * 12];
    private int size = 0;
    private long seed = 0;
    private BlockState state = null;
    private boolean active = false;

    private QuadCapturer() { }

    /**
     * Run {@code FabricBakedModel#emitBlockQuads(BlockAndTintGetter, BlockState, BlockPos, Supplier, RenderContext)}
     * of the given model and return the interned snapshot of the emitted quads
     */
    static CapturedQuads capture(BakedModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, long seed)
    {
        QuadCapturer capturer = INSTANCES.get();
        if (capturer.active)
        {
            // Captures can only nest when a captured model requests a capture itself
            capturer = new QuadCapturer();
        }
        return capturer.run(model, level, state, pos, seed);
    }

    private CapturedQuads run(BakedModel model, BlockAndTintGetter level, BlockState state, BlockPos pos, long seed)
    {
        this.active = true;
        this.state = state;
        this.seed = seed;
        this.size = 0;
        try
        {
            try
            {
                ModelBridge.fabric(model).emitBlockQuads(level, state, pos, this, this);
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
                size = 0;
                transforms.clear();
                accept(model, state);
            }
            return CapturedQuads.intern(probeKey.set(model, state, buffer, size));
        }
        finally
        {
            this.active = false;
            this.state = null;
            this.transforms.clear();
            this.probeKey.clear();
        }
    }

    private void record(QuadView quad)
    {
        if (size + CapturedQuads.QUAD_STRIDE > buffer.length)
        {
            buffer = Arrays.copyOf(buffer, buffer.length * 2);
        }

        quad.toVanilla(0, buffer, size, false);

        int flags = RendererMaterials.flags(quad.material());
        if ((flags & RendererMaterials.FLAG_EMISSIVE) != 0)
        {
            for (int vert = 0; vert < 4; vert++)
            {
                buffer[size + vert * IQuadTransformer.STRIDE + IQuadTransformer.UV2] = LightTexture.FULL_BRIGHT;
            }
        }

        Direction cullFace = quad.cullFace();
        int meta = cullFace == null ? DIRECTIONS.length : cullFace.ordinal();
        meta |= quad.lightFace().ordinal() << CapturedQuads.META_FACE_SHIFT;
        meta |= RendererMaterials.blendMode(flags).ordinal() << CapturedQuads.META_BLEND_SHIFT;
        if ((flags & RendererMaterials.FLAG_NO_AO) == 0)
        {
            meta |= CapturedQuads.META_FLAG_AO;
        }
        if ((flags & RendererMaterials.FLAG_NO_DIFFUSE) == 0)
        {
            meta |= CapturedQuads.META_FLAG_SHADE;
        }
        buffer[size + CapturedQuads.META_OFFSET] = meta;
        buffer[size + CapturedQuads.TINT_OFFSET] = (flags & RendererMaterials.FLAG_NO_COLOR_INDEX) != 0 ? -1 : quad.colorIndex();

        size += CapturedQuads.QUAD_STRIDE;
    }

    @Override
    public RandomSource get()
    {
        random.setSeed(seed);
        return random;
    }

    @Override
    public QuadEmitter getEmitter()
    {
        emitter.reset();
        return emitter;
    }

    @Override
    public Consumer<Mesh> meshConsumer()
    {
        return meshConsumer;
    }

    /**
     * Mesh consumer: every quad of the mesh is copied into the scratch quad (the copy excludes the material) and
     * emitted like a quad written by the model
     */
    private void acceptMesh(Mesh mesh)
    {
        mesh.forEach(quad ->
        {
            emitter.reset();
            quad.copyTo(emitter.delegate);
            emitter.delegate.material(quad.material());
            emitter.emit();
        });
    }

    @Override
    public void pushTransform(QuadTransform transform)
    {
        transforms.add(Objects.requireNonNull(transform));
    }

    @Override
    public void popTransform()
    {
        transforms.remove(transforms.size() - 1);
    }

    @Override
    public BakedModelConsumer bakedModelConsumer()
    {
        return this;
    }

    @Override
    @Deprecated
    public Consumer<BakedModel> fallbackConsumer()
    {
        return this;
    }

    @Override
    public void accept(BakedModel model)
    {
        accept(model, state);
    }

    @Override
    public void accept(BakedModel model, @Nullable BlockState state)
    {
        emitter.reset();
        int ao = model.useAmbientOcclusion() ? ModelBridge.AO_DEFAULT : ModelBridge.AO_FALSE;
        for (int i = 0; i <= DIRECTIONS.length; i++)
        {
            Direction cullFace = i < DIRECTIONS.length ? DIRECTIONS[i] : null;
            ModelBridge.emitQuads(emitter, model.getQuads(state, cullFace, get()), cullFace, BlendMode.DEFAULT.ordinal(), ao, null);
        }
    }



    /**
     * {@link QuadEmitter} forwarding everything to the scratch quad of the mesh builder, intercepting only
     * {@link #emit()}
     */
    private final class Emitter implements QuadEmitter
    {
        private QuadEmitter delegate = meshBuilder.getEmitter();

        /**
         * Acquiring the emitter of a mesh builder clears the previously written, not emitted quad
         */
        void reset()
        {
            delegate = meshBuilder.getEmitter();
        }

        @Override
        public QuadEmitter emit()
        {
            QuadEmitter quad = delegate;
            boolean accepted = true;
            for (int i = transforms.size() - 1; i >= 0; i--)
            {
                if (!transforms.get(i).transform(quad))
                {
                    accepted = false;
                    break;
                }
            }
            if (accepted)
            {
                record(quad);
            }
            reset();
            return this;
        }

        // MutableQuadView / QuadEmitter

        @Override
        public QuadEmitter material(RenderMaterial material)
        {
            delegate.material(material);
            return this;
        }

        @Override
        public QuadEmitter cullFace(@Nullable Direction face)
        {
            delegate.cullFace(face);
            return this;
        }

        @Override
        public QuadEmitter nominalFace(@Nullable Direction face)
        {
            delegate.nominalFace(face);
            return this;
        }

        @Override
        public QuadEmitter colorIndex(int colorIndex)
        {
            delegate.colorIndex(colorIndex);
            return this;
        }

        @Override
        @Deprecated
        public QuadEmitter fromVanilla(int[] quadData, int startIndex, boolean isItem)
        {
            delegate.fromVanilla(quadData, startIndex, isItem);
            return this;
        }

        @Override
        public MutableQuadView fromVanilla(BakedQuad quad, RenderMaterial material, @Nullable Direction cullFace)
        {
            delegate.fromVanilla(quad, material, cullFace);
            return this;
        }

        @Override
        public QuadEmitter tag(int tag)
        {
            delegate.tag(tag);
            return this;
        }

        @Override
        public QuadEmitter pos(int vertexIndex, float x, float y, float z)
        {
            delegate.pos(vertexIndex, x, y, z);
            return this;
        }

        @Override
        public MutableQuadView normal(int vertexIndex, float x, float y, float z)
        {
            delegate.normal(vertexIndex, x, y, z);
            return this;
        }

        @Override
        public QuadEmitter lightmap(int vertexIndex, int lightmap)
        {
            delegate.lightmap(vertexIndex, lightmap);
            return this;
        }

        @Override
        public QuadEmitter spriteColor(int vertexIndex, int spriteIndex, int color)
        {
            delegate.spriteColor(vertexIndex, spriteIndex, color);
            return this;
        }

        @Override
        public QuadEmitter sprite(int vertexIndex, int spriteIndex, float u, float v)
        {
            delegate.sprite(vertexIndex, spriteIndex, u, v);
            return this;
        }

        @Override
        public QuadEmitter spriteBake(int spriteIndex, TextureAtlasSprite sprite, int bakeFlags)
        {
            delegate.spriteBake(spriteIndex, sprite, bakeFlags);
            return this;
        }

        // QuadView

        @Override
        public void toVanilla(int spriteIndex, int[] target, int targetIndex, boolean isItem)
        {
            delegate.toVanilla(spriteIndex, target, targetIndex, isItem);
        }

        @Override
        public void copyTo(MutableQuadView target)
        {
            delegate.copyTo(target);
        }

        @Override
        public RenderMaterial material()
        {
            return delegate.material();
        }

        @Override
        public int colorIndex()
        {
            return delegate.colorIndex();
        }

        @Override
        public Direction lightFace()
        {
            return delegate.lightFace();
        }

        @Nullable
        @Override
        public Direction cullFace()
        {
            return delegate.cullFace();
        }

        @Override
        public Direction nominalFace()
        {
            return delegate.nominalFace();
        }

        @Override
        public Vector3f faceNormal()
        {
            return delegate.faceNormal();
        }

        @Override
        public int tag()
        {
            return delegate.tag();
        }

        @Override
        public Vector3f copyPos(int vertexIndex, @Nullable Vector3f target)
        {
            return delegate.copyPos(vertexIndex, target);
        }

        @Override
        public float posByIndex(int vertexIndex, int coordinateIndex)
        {
            return delegate.posByIndex(vertexIndex, coordinateIndex);
        }

        @Override
        public float x(int vertexIndex)
        {
            return delegate.x(vertexIndex);
        }

        @Override
        public float y(int vertexIndex)
        {
            return delegate.y(vertexIndex);
        }

        @Override
        public float z(int vertexIndex)
        {
            return delegate.z(vertexIndex);
        }

        @Override
        public boolean hasNormal(int vertexIndex)
        {
            return delegate.hasNormal(vertexIndex);
        }

        @Nullable
        @Override
        public Vector3f copyNormal(int vertexIndex, @Nullable Vector3f target)
        {
            return delegate.copyNormal(vertexIndex, target);
        }

        @Override
        public float normalX(int vertexIndex)
        {
            return delegate.normalX(vertexIndex);
        }

        @Override
        public float normalY(int vertexIndex)
        {
            return delegate.normalY(vertexIndex);
        }

        @Override
        public float normalZ(int vertexIndex)
        {
            return delegate.normalZ(vertexIndex);
        }

        @Override
        public int lightmap(int vertexIndex)
        {
            return delegate.lightmap(vertexIndex);
        }

        @Override
        public int spriteColor(int vertexIndex, int spriteIndex)
        {
            return delegate.spriteColor(vertexIndex, spriteIndex);
        }

        @Override
        public float spriteU(int vertexIndex, int spriteIndex)
        {
            return delegate.spriteU(vertexIndex, spriteIndex);
        }

        @Override
        public float spriteV(int vertexIndex, int spriteIndex)
        {
            return delegate.spriteV(vertexIndex, spriteIndex);
        }
    }
}
