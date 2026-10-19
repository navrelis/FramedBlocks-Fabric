package io.github.xfacthd.framedblocks.platform.datamap;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/**
 * Replacement for the data map query methods which NeoForge added to {@link Registry} and {@link Holder}
 * <p>
 * Owner: N-C2
 */
public final class DataMapAccess
{
    /**
     * Replacement for NeoForge's {@code Holder#getData(DataMapType)}
     * @return the value attached to the given entry or null if there is none
     */
    @Nullable
    public static <R, T> T getData(Holder<R> holder, DataMapType<R, T> type)
    {
        ResourceKey<R> key = holder.unwrapKey().orElse(null);
        return key != null ? DataMapManager.getValues(type).get(key) : null;
    }

    /**
     * Replacement for NeoForge's {@code Registry#getDataMap(DataMapType)}
     * @return all values of the given data map by entry key
     */
    public static <R, T> Map<ResourceKey<R>, T> getDataMap(Registry<R> registry, DataMapType<R, T> type)
    {
        return DataMapManager.getValues(type);
    }

    private DataMapAccess() { }
}
