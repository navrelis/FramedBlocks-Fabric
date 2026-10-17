package io.github.xfacthd.framedblocks.common.compat.jei;

import io.github.xfacthd.framedblocks.platform.Platform;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;

public final class JeiCompat
{
    public static void init()
    {
        if (Platform.isModLoaded("jei"))
        {
            GuardedAccess.init();
        }
    }

    private static final class GuardedAccess
    {
        public static void init()
        {
            if (Platform.isClient())
            {
                ClientRecipeSynchronizedEvent.EVENT.register((client, recipes) -> FramedJeiPlugin.onRecipesReceived(recipes));
            }
        }
    }

    private JeiCompat() { }
}
