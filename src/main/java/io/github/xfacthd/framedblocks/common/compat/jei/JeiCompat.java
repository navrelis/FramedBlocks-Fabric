package io.github.xfacthd.framedblocks.common.compat.jei;

import io.github.xfacthd.framedblocks.platform.Platform;
import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipeCache;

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
                // JEI (re)starts its plugins from its own listener of this event, the camo recipe has to be captured
                // before that. JEI registers in its client entrypoint, which runs after this one, but the explicit phase
                // ordering makes the dependency independent of the entrypoint order
                FramingSawRecipeCache.CLIENT_LISTENERS.add(FramedJeiPlugin::onRecipesReceived);
            }
        }
    }

    private JeiCompat() { }
}
