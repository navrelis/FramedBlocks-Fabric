package xfacthd.framedblocks.common.data.property;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

public enum StairsType implements StringRepresentable
{
    VERTICAL,
    TOP_CORNER,
    BOTTOM_CORNER;

    private final String name = toString().toLowerCase(Locale.ENGLISH);

    @Override
    public String getSerializedName()
    {
        return name;
    }

    public boolean isTop()
    {
        return this == TOP_CORNER;
    }

    /** Corner stairs on this line are the "both" variants of the 1.21 line */
    public boolean isForward()
    {
        return this != VERTICAL;
    }

    public boolean isCounterClockwise()
    {
        return this != VERTICAL;
    }

    public boolean isBottom()
    {
        return this == BOTTOM_CORNER;
    }
}