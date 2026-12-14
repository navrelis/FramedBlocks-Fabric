package io.github.xfacthd.framedblocks.platform.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadView;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Access to the data NeoForge added to the vanilla {@link BakedQuad} record (per-vertex normals and colors, per-quad
 * ambient occlusion flag). The data is carried in unique fields added by {@code mixin.client.render.MixinBakedQuad},
 * see {@link BakedQuadExtension}. Quads created by vanilla or other mods carry no data: no explicit normals (derived
 * from the positions on read), white colors and ambient occlusion enabled.
 * <p>
 * Consumers of the data:
 * <ul>
 *     <li>FRAPI emission: {@link #applyExtras(MutableQuadView, BakedQuad)} (used by {@link ModelHelper#emitQuad})</li>
 *     <li>Vanilla buffer paths: {@link #putBulkData(VertexConsumer, PoseStack.Pose, BakedQuad, float, float, float, float, int, int)}
 *     instead of {@link VertexConsumer#putBulkData(PoseStack.Pose, BakedQuad, float, float, float, float, int, int)}</li>
 * </ul>
 * <p>
 * Owner: N-B1
 */
public final class BakedQuadHelper
{
    /** Ints per vertex of {@link BakedQuad#vertices()}: position (3), color, UV (2), light, normal */
    private static final int STRIDE = 8;

    public static Vector3f position(BakedQuad quad, int vertex)
    {
        int offset = vertex * STRIDE;
        int[] vertices = quad.vertices();
        return new Vector3f(
                Float.intBitsToFloat(vertices[offset]),
                Float.intBitsToFloat(vertices[offset + 1]),
                Float.intBitsToFloat(vertices[offset + 2])
        );
    }

    public static long packedUV(BakedQuad quad, int vertex)
    {
        int offset = vertex * STRIDE + 4;
        int[] vertices = quad.vertices();
        return packUV(Float.intBitsToFloat(vertices[offset]), Float.intBitsToFloat(vertices[offset + 1]));
    }

    public static long packUV(float u, float v)
    {
        return (long) Float.floatToIntBits(u) << 32 | Float.floatToIntBits(v) & 0xFFFFFFFFL;
    }

    public static float unpackU(long uv)
    {
        return Float.intBitsToFloat((int) (uv >>> 32));
    }

    public static float unpackV(long uv)
    {
        return Float.intBitsToFloat((int) uv);
    }

    /**
     * {@return the normals of the quad} Explicit normals are returned as is, quads without explicit normals get the
     * face normal computed from the vertex positions (NeoForge would return {@code UNSPECIFIED} normals in that case,
     * all callers either compute the face normal themselves on {@code UNSPECIFIED} or need a usable normal)
     */
    public static BakedNormals normals(BakedQuad quad)
    {
        BakedNormals normals = explicitNormals(quad);
        if (normals != null)
        {
            return normals;
        }
        return BakedNormals.of(BakedNormals.computeQuadNormal(
                position(quad, 0), position(quad, 1), position(quad, 2), position(quad, 3)
        ));
    }

    /**
     * {@return the explicitly set normals of the quad or {@code null} if it has none}
     */
    @Nullable
    public static BakedNormals explicitNormals(BakedQuad quad)
    {
        return ext(quad).framedblocks$getNormals();
    }

    public static BakedColors colors(BakedQuad quad)
    {
        BakedColors colors = ext(quad).framedblocks$getColors();
        return colors != null ? colors : BakedColors.EMPTY;
    }

    public static boolean hasAmbientOcclusion(BakedQuad quad)
    {
        return ext(quad).framedblocks$hasAmbientOcclusion();
    }

    /**
     * {@return true if the quad carries colors or explicit normals, i.e. vanilla's buffer code would drop data}
     */
    public static boolean hasVertexData(BakedQuad quad)
    {
        BakedQuadExtension ext = ext(quad);
        return ext.framedblocks$getColors() != null || ext.framedblocks$getNormals() != null;
    }

    /**
     * Creates a quad from the given data, normals, colors and the AO flag are stored on the quad
     */
    public static BakedQuad create(
            Vector3fc pos0,
            Vector3fc pos1,
            Vector3fc pos2,
            Vector3fc pos3,
            long uv0,
            long uv1,
            long uv2,
            long uv3,
            int tintIndex,
            Direction direction,
            TextureAtlasSprite sprite,
            boolean shade,
            int lightEmission,
            BakedNormals normals,
            BakedColors colors,
            boolean ambientOcclusion
    )
    {
        int[] vertices = new int[4 * STRIDE];
        Vector3fc[] positions = { pos0, pos1, pos2, pos3 };
        long[] uvs = { uv0, uv1, uv2, uv3 };
        for (int i = 0; i < 4; i++)
        {
            int offset = i * STRIDE;
            vertices[offset] = Float.floatToRawIntBits(positions[i].x());
            vertices[offset + 1] = Float.floatToRawIntBits(positions[i].y());
            vertices[offset + 2] = Float.floatToRawIntBits(positions[i].z());
            vertices[offset + 3] = -1;
            vertices[offset + 4] = Float.floatToRawIntBits(unpackU(uvs[i]));
            vertices[offset + 5] = Float.floatToRawIntBits(unpackV(uvs[i]));
        }
        BakedQuad quad = new BakedQuad(vertices, tintIndex, direction, sprite, shade, lightEmission);
        setExtras(quad, normals, colors, ambientOcclusion);
        return quad;
    }

    /**
     * Stores the given extra data on a freshly created quad. Must not be called on a quad which was already published
     */
    public static void setExtras(BakedQuad quad, @Nullable BakedNormals normals, @Nullable BakedColors colors, boolean ambientOcclusion)
    {
        BakedQuadExtension ext = ext(quad);
        ext.framedblocks$setNormals(normals == null || isAllUnspecified(normals) ? null : normals);
        ext.framedblocks$setColors(colors == null || colors.isEmpty() ? null : colors);
        ext.framedblocks$setAmbientOcclusion(ambientOcclusion);
    }

    /**
     * Applies the colors and explicit normals of the quad to the given quad view. Must be called after
     * {@link MutableQuadView#fromBakedQuad(BakedQuad)} (which resets both). The AO flag is not applied here, it is
     * combined with the part's AO by {@link ModelHelper#emitQuad}
     */
    public static void applyExtras(MutableQuadView view, BakedQuad quad)
    {
        BakedQuadExtension ext = ext(quad);
        BakedColors colors = ext.framedblocks$getColors();
        if (colors != null)
        {
            for (int i = 0; i < 4; i++)
            {
                view.color(i, colors.color(i));
            }
        }
        BakedNormals normals = ext.framedblocks$getNormals();
        if (normals != null)
        {
            for (int i = 0; i < 4; i++)
            {
                int normal = normals.normal(i);
                if (!BakedNormals.isUnspecified(normal))
                {
                    view.normal(i, BakedNormals.unpackX(normal), BakedNormals.unpackY(normal), BakedNormals.unpackZ(normal));
                }
            }
        }
    }

    /**
     * Converts a quad of a FRAPI mesh to a {@link BakedQuad} carrying the colors, normals and AO flag of the quad view.
     * Render layer, emissive flag (folded into the light emission by {@link QuadView#toBakedQuad}) and AO tri-state
     * have to be kept by the caller (see the mesh capture in {@link ModelHelper})
     */
    public static BakedQuad fromQuadView(QuadView view, TextureAtlasSprite sprite, boolean ambientOcclusion)
    {
        BakedQuad quad = view.toBakedQuad(sprite);

        BakedColors colors = null;
        int c0 = view.color(0);
        int c1 = view.color(1);
        int c2 = view.color(2);
        int c3 = view.color(3);
        if (c0 != -1 || c1 != -1 || c2 != -1 || c3 != -1)
        {
            colors = BakedColors.of(c0, c1, c2, c3);
        }

        BakedNormals normals = null;
        if (view.hasNormal(0) || view.hasNormal(1) || view.hasNormal(2) || view.hasNormal(3))
        {
            normals = BakedNormals.of(packNormal(view, 0), packNormal(view, 1), packNormal(view, 2), packNormal(view, 3));
        }

        setExtras(quad, normals, colors, ambientOcclusion);
        return quad;
    }

    /**
     * Replacement for {@link VertexConsumer#putBulkData(PoseStack.Pose, BakedQuad, float, float, float, float, int, int)}
     * which also applies the per-vertex colors and explicit normals carried by the quad. Falls through to the vanilla
     * method for quads without such data
     */
    public static void putBulkData(
            VertexConsumer consumer,
            PoseStack.Pose pose,
            BakedQuad quad,
            float red,
            float green,
            float blue,
            float alpha,
            int packedLight,
            int packedOverlay
    )
    {
        if (!hasVertexData(quad))
        {
            consumer.putBulkData(pose, quad, red, green, blue, alpha, packedLight, packedOverlay);
            return;
        }

        BakedColors colors = colors(quad);
        BakedNormals normals = explicitNormals(quad);
        Matrix4f matrix = pose.pose();
        Vector3f faceNormal = pose.transformNormal(quad.direction().getUnitVec3f(), new Vector3f());
        Vector3f vertNormal = new Vector3f();
        Vector3f pos = new Vector3f();
        int light = LightTexture.lightCoordsWithEmission(packedLight, quad.lightEmission());

        for (int i = 0; i < 4; i++)
        {
            int vertColor = colors.color(i);
            int color = ARGB.colorFromFloat(
                    alpha * ARGB.alphaFloat(vertColor),
                    red * ARGB.redFloat(vertColor),
                    green * ARGB.greenFloat(vertColor),
                    blue * ARGB.blueFloat(vertColor)
            );

            Vector3f normal = faceNormal;
            if (normals != null && !BakedNormals.isUnspecified(normals.normal(i)))
            {
                BakedNormals.unpack(normals.normal(i), vertNormal);
                normal = pose.transformNormal(vertNormal, vertNormal);
            }

            matrix.transformPosition(position(quad, i), pos);
            long uv = packedUV(quad, i);
            consumer.addVertex(
                    pos.x(), pos.y(), pos.z(),
                    color,
                    unpackU(uv), unpackV(uv),
                    packedOverlay,
                    light,
                    normal.x(), normal.y(), normal.z()
            );
        }
    }

    private static int packNormal(QuadView view, int vertex)
    {
        if (!view.hasNormal(vertex))
        {
            return BakedNormals.UNSPECIFIED;
        }
        return BakedNormals.pack(view.normalX(vertex), view.normalY(vertex), view.normalZ(vertex));
    }

    private static boolean isAllUnspecified(BakedNormals normals)
    {
        return normals == BakedNormals.EMPTY || (
                BakedNormals.isUnspecified(normals.normal(0)) &&
                BakedNormals.isUnspecified(normals.normal(1)) &&
                BakedNormals.isUnspecified(normals.normal(2)) &&
                BakedNormals.isUnspecified(normals.normal(3))
        );
    }

    private static BakedQuadExtension ext(BakedQuad quad)
    {
        return (BakedQuadExtension) (Object) quad;
    }

    private BakedQuadHelper() { }
}
