package io.github.xfacthd.framedblocks.client.util;

import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipeCache;

public final class ClientEventHandler
{
    public static void onClientDisconnect()
    {
        FramingSawRecipeCache.get(true).clear();
        CacheCleaner.clearModelCaches(CacheCleaner.Reason.DISCONNECT);
    }



    private ClientEventHandler() { }
}
