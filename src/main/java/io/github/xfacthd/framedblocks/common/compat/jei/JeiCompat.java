package io.github.xfacthd.framedblocks.common.compat.jei;

import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.Platform;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.resources.ResourceLocation;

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
                ResourceLocation phase = Utils.id("capture_camo_recipe");
                ClientRecipeSynchronizedEvent.EVENT.addPhaseOrdering(phase, Event.DEFAULT_PHASE);
                ClientRecipeSynchronizedEvent.EVENT.register(phase, (client, recipes) -> FramedJeiPlugin.onRecipesReceived(recipes));
            }
        }
    }

    private JeiCompat() { }
}
