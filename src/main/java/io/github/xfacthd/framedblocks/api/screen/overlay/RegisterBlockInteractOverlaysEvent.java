package io.github.xfacthd.framedblocks.api.screen.overlay;

import org.jetbrains.annotations.ApiStatus;

import java.util.function.BiConsumer;

public final class RegisterBlockInteractOverlaysEvent
{
    private final BiConsumer<String, BlockInteractOverlay> registrar;

    @ApiStatus.Internal
    public RegisterBlockInteractOverlaysEvent(BiConsumer<String, BlockInteractOverlay> registrar)
    {
        this.registrar = registrar;
    }

    public void register(String name, BlockInteractOverlay overlay)
    {
        registrar.accept(name, overlay);
    }
}
