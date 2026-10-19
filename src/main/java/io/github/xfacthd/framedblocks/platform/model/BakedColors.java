package io.github.xfacthd.framedblocks.platform.model;

/**
 * Stand-in for NeoForge's {@code BakedColors}: per-vertex ARGB colors of a quad, multiplied with the tint color
 * and the shading by the renderer ({@code -1} = opaque white = no change). Carried on the vanilla {@code BakedQuad}
 * through a mixin, see {@link BakedQuadHelper}
 */
public final class BakedColors
{
    public static final BakedColors EMPTY = new BakedColors(-1, -1, -1, -1);

    private final int c0;
    private final int c1;
    private final int c2;
    private final int c3;

    private BakedColors(int c0, int c1, int c2, int c3)
    {
        this.c0 = c0;
        this.c1 = c1;
        this.c2 = c2;
        this.c3 = c3;
    }

    public int color(int vertex)
    {
        return switch (vertex)
        {
            case 0 -> c0;
            case 1 -> c1;
            case 2 -> c2;
            case 3 -> c3;
            default -> throw new IndexOutOfBoundsException(vertex);
        };
    }

    public boolean isEmpty()
    {
        return this == EMPTY || (c0 == -1 && c1 == -1 && c2 == -1 && c3 == -1);
    }

    public static BakedColors of(int color)
    {
        return color == -1 ? EMPTY : new BakedColors(color, color, color, color);
    }

    public static BakedColors of(int c0, int c1, int c2, int c3)
    {
        return new BakedColors(c0, c1, c2, c3);
    }
}
