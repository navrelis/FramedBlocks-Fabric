package xfacthd.framedblocks.client.util;

import xfacthd.framedblocks.common.crafting.FramingSawRecipeCache;

public final class ClientEventHandler
{
    public static void onClientDisconnect()
    {
        FramingSawRecipeCache.get(true).clear();
    }



    private ClientEventHandler() { }
}
