package io.github.xfacthd.framedblocks.platform.datamap;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Replacement for NeoForge's registry data maps. Each registered {@link DataMapType} is read from
 * {@code data/<type namespace>/data_maps/<registry>/<type path>.json} in every loaded data pack (NeoForge's file format,
 * {@code <registry>} is the path of the registry id for vanilla registries and {@code <namespace>/<path>} otherwise).
 * <p>
 * The raw files are collected by a server reload listener, the entries (including tag entries, which need bound tags) are
 * resolved once the tags are loaded. The resolved maps are synced to remote clients by {@link DataMapSetup}.
 * <p>
 * Owner: N-C2
 */
final class DataMapManager
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, DataMapType<?, ?>> TYPES = new LinkedHashMap<>();
    // Raw file contents per type in data pack order (lowest priority first). Written on the main thread by the reload listener
    private static volatile Map<ResourceLocation, List<Layer<?>>> layers = Map.of();
    // Resolved maps by type id. On a remote client this is what was received from the server
    private static volatile Map<ResourceLocation, Map<ResourceKey<?>, Object>> resolved = Map.of();
    @Nullable
    private static volatile DataMapSyncPayload syncPayload = null;

    static synchronized void registerTypes(List<DataMapType<?, ?>> types)
    {
        for (DataMapType<?, ?> type : types)
        {
            DataMapType<?, ?> prev = TYPES.put(type.id(), type);
            if (prev != null && prev != type)
            {
                LOGGER.error("Data map type '{}' was registered twice, replacing the previous registration", type.id());
            }
        }
    }

    static synchronized List<DataMapType<?, ?>> getTypes()
    {
        return List.copyOf(TYPES.values());
    }

    @Nullable
    static synchronized DataMapType<?, ?> getType(ResourceLocation id)
    {
        return TYPES.get(id);
    }

    @SuppressWarnings("unchecked")
    static <R, T> Map<ResourceKey<R>, T> getValues(DataMapType<R, T> type)
    {
        Map<ResourceKey<?>, Object> values = resolved.get(type.id());
        if (values == null)
        {
            return Map.of();
        }
        // Keys and values were checked against the type when the map was resolved or received
        return (Map<ResourceKey<R>, T>) (Map<?, ?>) values;
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Loading (server)
    // ---------------------------------------------------------------------------------------------------------------

    static void load(ResourceManager resourceManager)
    {
        Map<ResourceLocation, List<Layer<?>>> loaded = new HashMap<>();
        for (DataMapType<?, ?> type : getTypes())
        {
            loaded.put(type.id(), List.copyOf(loadLayers(resourceManager, type)));
        }
        layers = loaded;
    }

    static String getFilePath(DataMapType<?, ?> type)
    {
        ResourceLocation registryId = type.registryKey().location();
        String registryPath = registryId.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)
                ? registryId.getPath()
                : registryId.getNamespace() + "/" + registryId.getPath();
        return "data_maps/" + registryPath + "/" + type.id().getPath() + ".json";
    }

    private static <T> List<Layer<?>> loadLayers(ResourceManager resourceManager, DataMapType<?, T> type)
    {
        ResourceLocation file = ResourceLocation.fromNamespaceAndPath(type.id().getNamespace(), getFilePath(type));
        List<Layer<?>> result = new ArrayList<>();
        // Resources are ordered from the lowest to the highest priority pack
        for (Resource resource : resourceManager.getResourceStack(file))
        {
            try (BufferedReader reader = resource.openAsReader())
            {
                result.add(readLayer(type, file, resource.sourcePackId(), GsonHelper.parse(reader)));
            }
            catch (Exception e)
            {
                LOGGER.error("Failed to read data map '{}' from pack '{}'", file, resource.sourcePackId(), e);
            }
        }
        return result;
    }

    private static <T> Layer<T> readLayer(DataMapType<?, T> type, ResourceLocation file, String pack, JsonObject root)
    {
        boolean replace = GsonHelper.getAsBoolean(root, "replace", false);

        Map<ResourceLocation, T> entries = new LinkedHashMap<>();
        Map<ResourceLocation, T> tagEntries = new LinkedHashMap<>();
        if (root.has("values"))
        {
            for (Map.Entry<String, JsonElement> entry : GsonHelper.getAsJsonObject(root, "values").entrySet())
            {
                readValue(type, file, pack, entry.getKey(), entry.getValue(), entries, tagEntries);
            }
        }

        Set<ResourceLocation> removedEntries = new LinkedHashSet<>();
        Set<ResourceLocation> removedTags = new LinkedHashSet<>();
        if (root.has("remove"))
        {
            JsonElement remove = root.get("remove");
            if (remove.isJsonArray())
            {
                for (JsonElement element : remove.getAsJsonArray())
                {
                    readRemoval(file, pack, GsonHelper.convertToString(element, "remove entry"), removedEntries, removedTags);
                }
            }
            else
            {
                // Object form with additional remover data, which none of our data maps use
                for (String key : GsonHelper.convertToJsonObject(remove, "remove").keySet())
                {
                    readRemoval(file, pack, key, removedEntries, removedTags);
                }
            }
        }

        return new Layer<>(replace, entries, tagEntries, removedEntries, removedTags);
    }

    private static <T> void readValue(
            DataMapType<?, T> type,
            ResourceLocation file,
            String pack,
            String key,
            JsonElement element,
            Map<ResourceLocation, T> entries,
            Map<ResourceLocation, T> tagEntries
    )
    {
        boolean tag = key.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? key.substring(1) : key);
        if (id == null)
        {
            LOGGER.error("Invalid key '{}' in data map '{}' from pack '{}'", key, file, pack);
            return;
        }

        // Entries are either the plain value or an object containing the value and a "replace" flag (which has no
        // effect here, entries always replace existing ones)
        JsonElement valueElement = element;
        if (element.isJsonObject() && element.getAsJsonObject().has("value"))
        {
            valueElement = element.getAsJsonObject().get("value");
        }

        Map<ResourceLocation, T> target = tag ? tagEntries : entries;
        type.codec().parse(JsonOps.INSTANCE, valueElement)
                .ifSuccess(value -> target.put(id, value))
                .ifError(error -> LOGGER.error(
                        "Failed to parse value for key '{}' in data map '{}' from pack '{}': {}", key, file, pack, error.message()
                ));
    }

    private static void readRemoval(ResourceLocation file, String pack, String key, Set<ResourceLocation> entries, Set<ResourceLocation> tags)
    {
        boolean tag = key.startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? key.substring(1) : key);
        if (id == null)
        {
            LOGGER.error("Invalid removal '{}' in data map '{}' from pack '{}'", key, file, pack);
            return;
        }
        (tag ? tags : entries).add(id);
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Resolving (server)
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * Resolves the raw files read by the last reload against the given registries and publishes the result
     * @return the keys of the registries which have data maps
     */
    static Set<ResourceKey<? extends Registry<?>>> resolveAll(HolderLookup.Provider registries)
    {
        Map<ResourceLocation, List<Layer<?>>> rawLayers = layers;
        Map<ResourceLocation, Map<ResourceKey<?>, Object>> result = new HashMap<>();
        Set<ResourceKey<? extends Registry<?>>> registryKeys = new LinkedHashSet<>();
        for (DataMapType<?, ?> type : getTypes())
        {
            registryKeys.add(type.registryKey());
            List<Layer<?>> typeLayers = rawLayers.getOrDefault(type.id(), List.of());
            result.put(type.id(), resolve(registries, type, typeLayers));
        }
        resolved = result;
        syncPayload = null;
        return registryKeys;
    }

    @SuppressWarnings("unchecked")
    private static <R, T> Map<ResourceKey<?>, Object> resolve(HolderLookup.Provider registries, DataMapType<R, T> type, List<Layer<?>> rawLayers)
    {
        HolderLookup.RegistryLookup<R> lookup = registries.lookupOrThrow(type.registryKey());
        Map<ResourceKey<R>, T> result = new LinkedHashMap<>();
        for (Layer<?> rawLayer : rawLayers)
        {
            Layer<T> layer = (Layer<T>) rawLayer;
            if (layer.replace())
            {
                result.clear();
            }

            // Explicit entries win over tag entries
            layer.tagEntries().forEach((tagId, value) ->
            {
                for (Holder<R> holder : getTagContents(lookup, type, tagId))
                {
                    holder.unwrapKey().ifPresent(key -> result.put(key, value));
                }
            });
            layer.entries().forEach((id, value) ->
            {
                ResourceKey<R> key = ResourceKey.create(type.registryKey(), id);
                if (lookup.get(key).isPresent())
                {
                    result.put(key, value);
                }
                else
                {
                    LOGGER.debug("Ignoring value of data map '{}' for unknown entry '{}'", type.id(), id);
                }
            });

            // Removals run after additions
            for (ResourceLocation tagId : layer.removedTags())
            {
                for (Holder<R> holder : getTagContents(lookup, type, tagId))
                {
                    holder.unwrapKey().ifPresent(result::remove);
                }
            }
            for (ResourceLocation id : layer.removedEntries())
            {
                result.remove(ResourceKey.create(type.registryKey(), id));
            }
        }
        return (Map<ResourceKey<?>, Object>) (Map<?, ?>) Map.copyOf(result);
    }

    private static <R> List<Holder<R>> getTagContents(HolderLookup.RegistryLookup<R> lookup, DataMapType<R, ?> type, ResourceLocation tagId)
    {
        return lookup.get(TagKey.create(type.registryKey(), tagId))
                .map(set -> set.stream().toList())
                .orElse(List.of());
    }

    // ---------------------------------------------------------------------------------------------------------------
    // Sync
    // ---------------------------------------------------------------------------------------------------------------

    /**
     * {@return the payload containing all synced data maps, cached until the maps are resolved again}
     */
    static DataMapSyncPayload getSyncPayload()
    {
        DataMapSyncPayload payload = syncPayload;
        if (payload == null)
        {
            payload = encodeSyncPayload();
            syncPayload = payload;
        }
        return payload;
    }

    private static DataMapSyncPayload encodeSyncPayload()
    {
        Map<ResourceLocation, Map<ResourceLocation, Tag>> result = new LinkedHashMap<>();
        for (DataMapType<?, ?> type : getTypes())
        {
            if (type.networkCodec() != null)
            {
                result.put(type.id(), encodeValues(type));
            }
        }
        return new DataMapSyncPayload(result);
    }

    private static <R, T> Map<ResourceLocation, Tag> encodeValues(DataMapType<R, T> type)
    {
        Codec<T> codec = type.networkCodec();
        Map<ResourceLocation, Tag> encoded = new LinkedHashMap<>();
        getValues(type).forEach((key, value) -> codec.encodeStart(NbtOps.INSTANCE, value)
                .ifSuccess(tag -> encoded.put(key.location(), tag))
                .ifError(error -> LOGGER.error("Failed to encode value of data map '{}' for entry '{}': {}", type.id(), key.location(), error.message()))
        );
        return encoded;
    }

    /**
     * Applies the data maps received from the server. Must be called on the client thread
     * @return the keys of the registries which are affected
     */
    static Set<ResourceKey<? extends Registry<?>>> applySynced(DataMapSyncPayload payload)
    {
        Map<ResourceLocation, Map<ResourceKey<?>, Object>> result = new HashMap<>();
        Set<ResourceKey<? extends Registry<?>>> registryKeys = new LinkedHashSet<>();
        payload.maps().forEach((typeId, values) ->
        {
            DataMapType<?, ?> type = getType(typeId);
            if (type == null || type.networkCodec() == null)
            {
                LOGGER.warn("Received data map '{}' which is unknown on this side, ignoring", typeId);
                return;
            }
            registryKeys.add(type.registryKey());
            result.put(typeId, decodeValues(type, values));
        });

        // Types which the server did not sync keep an empty map
        Set<ResourceLocation> missing = new HashSet<>();
        for (DataMapType<?, ?> type : getTypes())
        {
            if (!result.containsKey(type.id()))
            {
                missing.add(type.id());
                registryKeys.add(type.registryKey());
                result.put(type.id(), Map.of());
            }
        }
        if (!missing.isEmpty())
        {
            LOGGER.debug("Server did not sync data maps {}", missing);
        }

        resolved = result;
        syncPayload = null;
        return registryKeys;
    }

    @SuppressWarnings("unchecked")
    private static <R, T> Map<ResourceKey<?>, Object> decodeValues(DataMapType<R, T> type, Map<ResourceLocation, Tag> encoded)
    {
        Codec<T> codec = type.networkCodec();
        Map<ResourceKey<R>, T> decoded = new LinkedHashMap<>();
        encoded.forEach((id, tag) -> codec.parse(NbtOps.INSTANCE, tag)
                .ifSuccess(value -> decoded.put(ResourceKey.create(type.registryKey(), id), value))
                .ifError(error -> LOGGER.error("Failed to decode synced value of data map '{}' for entry '{}': {}", type.id(), id, error.message()))
        );
        return (Map<ResourceKey<?>, Object>) (Map<?, ?>) Map.copyOf(decoded);
    }

    private record Layer<T>(
            boolean replace,
            Map<ResourceLocation, T> entries,
            Map<ResourceLocation, T> tagEntries,
            Set<ResourceLocation> removedEntries,
            Set<ResourceLocation> removedTags
    ) { }

    private DataMapManager() { }
}
