package io.github.xfacthd.framedblocks.platform.net;

/**
 * Stand-in for NeoForge's {@code RegisterPayloadHandlersEvent}, dispatched through
 * {@link io.github.xfacthd.framedblocks.platform.event.ModEvents} by {@link NetworkSetup}
 * <p>
 * Owner: N-C2
 */
public final class RegisterPayloadHandlersEvent
{
    /**
     * @param version The protocol version, Fabric has no per-mod protocol versioning and ignores it
     */
    public PayloadRegistrar registrar(String version)
    {
        return new PayloadRegistrar();
    }
}
