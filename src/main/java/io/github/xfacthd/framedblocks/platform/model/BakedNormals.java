package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.util.Mth;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Stand-in for NeoForge's {@code BakedNormals}: per-vertex normals of a quad, packed as three signed bytes per normal.
 * The value {@link #UNSPECIFIED} marks a normal that was not set and has to be computed from the quad's vertices.
 * <p>
 * Vanilla's {@code BakedQuad} cannot carry these, see {@link BakedQuadHelper} (TODO N-B1)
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
        return normal == UNSPECIFIED;
    }

    public static int pack(float x, float y, float z)
    {
        return ((int) (Mth.clamp(x, -1F, 1F) * 127F) & 0xFF) |
               (((int) (Mth.clamp(y, -1F, 1F) * 127F) & 0xFF) << 8) |
               (((int) (Mth.clamp(z, -1F, 1F) * 127F) & 0xFF) << 16);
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
     * Computes the normal of the quad from the cross product of its diagonals and returns it packed
     */
    public static int computeQuadNormal(Vector3fc v0, Vector3fc v1, Vector3fc v2, Vector3fc v3)
    {
        float dx1 = v3.x() - v1.x();
        float dy1 = v3.y() - v1.y();
        float dz1 = v3.z() - v1.z();
        float dx2 = v2.x() - v0.x();
        float dy2 = v2.y() - v0.y();
        float dz2 = v2.z() - v0.z();

        float nx = dy1 * dz2 - dz1 * dy2;
        float ny = dz1 * dx2 - dx1 * dz2;
        float nz = dx1 * dy2 - dy1 * dx2;
        float len = Mth.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-8F)
        {
            return UNSPECIFIED;
        }
        return pack(nx / len, ny / len, nz / len);
    }
}
