package io.github.xfacthd.framedblocks.common.compat.jei;

import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.Platform;
import net.fabricmc.fabric.api.client.recipe.v1.sync.ClientRecipeSynchronizedEvent;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.resources.Identifier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;

public final class JeiCompat
{
    public static final Component MSG_INVALID_RECIPE = Utils.translate("msg", "framing_saw.transfer.invalid_recipe");
    public static final Component MSG_TRANSFER_NOT_IMPLEMENTED = Utils.translate("msg", "framing_saw.transfer.not_implemented");
    public static final Component MSG_SUPPORTS_MOST_CAMOS = Utils.translate("msg", "camo_application.camo.most_supported")
            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC);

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
                Identifier phase = Utils.id("capture_camo_recipe");
                ClientRecipeSynchronizedEvent.EVENT.addPhaseOrdering(phase, Event.DEFAULT_PHASE);
                ClientRecipeSynchronizedEvent.EVENT.register(phase, (client, recipes) -> FramedJeiPlugin.onRecipesReceived(recipes));
            }
        }
    }

    private JeiCompat() { }
}
