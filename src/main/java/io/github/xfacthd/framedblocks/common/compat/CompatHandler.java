package io.github.xfacthd.framedblocks.common.compat;

import io.github.xfacthd.framedblocks.common.compat.atlasviewer.AtlasViewerCompat;
import io.github.xfacthd.framedblocks.common.compat.diagonalblocks.DiagonalBlocksCompat;
import io.github.xfacthd.framedblocks.common.compat.jei.JeiCompat;
import io.github.xfacthd.framedblocks.common.compat.searchables.SearchablesCompat;

public final class CompatHandler
{
    /**
     * Must run before any framed block is registered, must not load {@code FBContent}
     */
    public static void initEarly()
    {
        DiagonalBlocksCompat.initEarly();
    }

    public static void init()
    {
        AtlasViewerCompat.init();
        DiagonalBlocksCompat.init();
        JeiCompat.init();
        SearchablesCompat.init();
    }

    public static void commonSetup()
    {
        DiagonalBlocksCompat.commonSetup();
    }



    private CompatHandler() { }
}
