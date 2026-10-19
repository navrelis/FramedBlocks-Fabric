package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Stand-in for NeoForge's {@code BakedNormals}: per-vertex normals of a quad, packed as three signed bytes per normal.
 * The value {@link #UNSPECIFIED} marks a normal that was not set and has to be computed from the quad's vertices.
 * <p>
 * The values are carried on the vanilla {@code BakedQuad} through a mixin, see {@link BakedQuadHelper}. Packing,
 * unpacking, {@link #isUnspecified(int)} and {@link #computeQuadNormal} match NeoForge's implementation (rounding,
 * winding of the cross product), the geometry code compares packed normals.
 */
public final class BakedNormals
{
    public static final int UNSPECIFIED = 0;
    public static final BakedNormals EMPTY = new BakedNormals(UNSPECIFIED, UNSPECIFIED, UNSPECIFIED, UNSPECIFIED);

    private final int n0;
    private final int n1;
    private final int n2;
    private final int n3;

    private BakedNormals(int n0, int n1, int n2, int n3)
    {
        this.n0 = n0;
        this.n1 = n1;
        this.n2 = n2;
        this.n3 = n3;
    }

    public int normal(int vertex)
    {
        return switch (vertex)
        {
            case 0 -> n0;
            case 1 -> n1;
            case 2 -> n2;
            case 3 -> n3;
            default -> throw new IndexOutOfBoundsException(vertex);
        };
    }

    public boolean hasNormal(int vertex)
    {
        return !isUnspecified(normal(vertex));
    }

    public static BakedNormals of(int normal)
    {
        return normal == UNSPECIFIED ? EMPTY : new BakedNormals(normal, normal, normal, normal);
    }

    public static BakedNormals of(int n0, int n1, int n2, int n3)
    {
        return new BakedNormals(n0, n1, n2, n3);
    }

    public static boolean isUnspecified(int normal)
    {
        return (normal & 0x00FFFFFF) == 0;
    }

    public static int pack(float x, float y, float z)
    {
        int packedX = ((byte) Math.round(x * 127F)) & 0xFF;
        int packedY = ((byte) Math.round(y * 127F)) & 0xFF;
        int packedZ = ((byte) Math.round(z * 127F)) & 0xFF;
        return packedX | (packedY << 8) | (packedZ << 16);
    }

    public static float unpackX(int normal)
    {
        return ((byte) (normal & 0xFF)) / 127F;
    }

    public static float unpackY(int normal)
    {
        return ((byte) ((normal >> 8) & 0xFF)) / 127F;
    }

    public static float unpackZ(int normal)
    {
        return ((byte) ((normal >> 16) & 0xFF)) / 127F;
    }

    public static float unpackComponent(int normal, int idx)
    {
        return switch (idx)
        {
            case 0 -> unpackX(normal);
            case 1 -> unpackY(normal);
            case 2 -> unpackZ(normal);
            default -> throw new IndexOutOfBoundsException(idx);
        };
    }

    public static Vector3f unpack(int normal, Vector3f out)
    {
        return out.set(unpackX(normal), unpackY(normal), unpackZ(normal));
    }

    /**
     * Computes the normal of the quad from the cross product of its diagonals and returns it packed. The winding is
     * the one of vanilla quads (counter-clockwise seen from the front): {@code (p2 - p0) x (p3 - p1)}, i.e. an up-facing
     * vanilla quad yields {@code +Y}. Degenerate quads yield {@link #UNSPECIFIED}
     */
    public static int computeQuadNormal(Vector3fc v0, Vector3fc v1, Vector3fc v2, Vector3fc v3)
    {
        float dx0 = v3.x() - v1.x();
        float dy0 = v3.y() - v1.y();
        float dz0 = v3.z() - v1.z();
        float dx1 = v2.x() - v0.x();
        float dy1 = v2.y() - v0.y();
        float dz1 = v2.z() - v0.z();

        float nx = dy1 * dz0 - dz1 * dy0;
        float ny = dz1 * dx0 - dx1 * dz0;
        float nz = dx1 * dy0 - dy1 * dx0;

        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 0F)
        {
            nx /= len;
            ny /= len;
            nz /= len;
        }
        return pack(nx, ny, nz);
    }
}
