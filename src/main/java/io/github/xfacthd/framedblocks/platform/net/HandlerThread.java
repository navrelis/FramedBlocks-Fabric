package io.github.xfacthd.framedblocks.platform.net;

/**
 * Stand-in for NeoForge's {@code HandlerThread}. Fabric always invokes play handlers on the main thread, the value is
 * only accepted for call site compatibility
 * <p>
 * Owner: N-C2
 */
public enum HandlerThread
{
    MAIN,
    NETWORK
}
