package io.github.xfacthd.framedblocks.platform.client;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.util.context.ContextKey;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Replacement for the {@code getRenderData()}/{@code setRenderData()} methods which NeoForge added to the vanilla
 * render state classes. Backed by Fabric's {@link RenderStateDataKey}, the vanilla {@link ContextKey}s used by
 * upstream are mapped to a data key each
 * <p>
 * Owner: N-B3
 */
public final class RenderStateData
{
    private static final Map<ContextKey<?>, RenderStateDataKey<?>> KEYS = new ConcurrentHashMap<>();

    @Nullable
    public static <T> T get(LevelRenderState state, ContextKey<T> key)
    {
        return state.getData(keyFor(key));
    }

    public static <T> void set(LevelRenderState state, ContextKey<T> key, @Nullable T value)
    {
        state.setData(keyFor(key), value);
    }

    @SuppressWarnings("unchecked")
    private static <T> RenderStateDataKey<T> keyFor(ContextKey<T> key)
    {
        return (RenderStateDataKey<T>) KEYS.computeIfAbsent(key, k -> RenderStateDataKey.create(k::toString));
    }

    private RenderStateData() { }
}
