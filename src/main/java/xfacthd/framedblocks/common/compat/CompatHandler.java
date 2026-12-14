package xfacthd.framedblocks.common.compat;

import xfacthd.framedblocks.common.compat.diagonalblocks.DiagonalBlocksCompat;
import xfacthd.framedblocks.common.compat.emi.EmiCompat;
import xfacthd.framedblocks.common.compat.jei.JeiCompat;
import xfacthd.framedblocks.common.compat.rei.ReiCompat;

public final class CompatHandler
{
    public static void initEarly()
    {
        DiagonalBlocksCompat.initEarly();
    }

    public static void init()
    {
        // TODO(E3): CreateCompat.init();
        DiagonalBlocksCompat.init();
        EmiCompat.init();
        // TODO(E3): FlywheelCompat.init();
        JeiCompat.init();
        ReiCompat.init();
    }

    public static void commonSetup()
    {
        // TODO(E3): CreateCompat.commonSetup();
        DiagonalBlocksCompat.commonSetup();
    }



    private CompatHandler() { }
}
