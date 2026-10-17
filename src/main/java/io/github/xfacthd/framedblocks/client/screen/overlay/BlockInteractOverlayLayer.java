package io.github.xfacthd.framedblocks.client.screen.overlay;

import io.github.xfacthd.framedblocks.api.screen.overlay.BlockInteractOverlay;
import io.github.xfacthd.framedblocks.api.screen.overlay.OverlayDisplayMode;
import io.github.xfacthd.framedblocks.api.screen.overlay.RegisterBlockInteractOverlaysEvent;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class BlockInteractOverlayLayer implements HudElement
{
    public static final Identifier LISTENER_ID = Utils.id("block_interact_overlay");
    private static final List<BlockInteractOverlayWrapper> OVERLAYS = new ArrayList<>();

    @Override
    public void render(GuiGraphics graphics, DeltaTracker delta)
    {
        Player player = Objects.requireNonNull(Minecraft.getInstance().player);
        if (player.isSpectator() || Minecraft.getInstance().options.hideGui) return;

        OverlayDisplayMode cfgMode = ClientConfig.VIEW.getMaxOverlayMode();
        String renderedOverlay = null;
        for (BlockInteractOverlayWrapper overlay : OVERLAYS)
        {
            if (overlay.render(graphics, player, cfgMode))
            {
                if (Utils.PRODUCTION) break;

                if (renderedOverlay != null)
                {
                    String msg = "Only one overlay may be active at any time, encountered collision between '%s' and '%s'"
                            .formatted(renderedOverlay, overlay.getName());
                    throw new IllegalStateException(msg);
                }
                renderedOverlay = overlay.getName();
            }
        }
    }

    public static void register()
    {
        init();
        // TODO N-E1: verify the position in the HUD, NeoForge's registerAboveAll() puts the layer above all vanilla elements
        HudElementRegistry.addLast(Utils.id("block_interact"), new BlockInteractOverlayLayer());
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloader(
                LISTENER_ID, (ResourceManagerReloadListener) BlockInteractOverlayLayer::onResourceReload
        );
    }

    private static void init()
    {
        Map<String, BlockInteractOverlay> overlays = new HashMap<>();
        ModEvents.post(new RegisterBlockInteractOverlaysEvent((name, overlay) ->
        {
            BlockInteractOverlay prevOverlay = overlays.put(name, overlay);
            if (prevOverlay != null)
            {
                throw new IllegalStateException(String.format(
                        Locale.ROOT, "Duplicate overlay registration for name: %s (old: %s, new: %s)", name, prevOverlay, overlay
                ));
            }
            OVERLAYS.add(new BlockInteractOverlayWrapper(name, overlay));
        }
        ));
    }

    public static void onResourceReload(@SuppressWarnings("unused") ResourceManager manager)
    {
        OVERLAYS.forEach(overlay -> overlay.textWidthValid = false);
    }
}
