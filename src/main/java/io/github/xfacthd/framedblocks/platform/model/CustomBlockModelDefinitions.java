package io.github.xfacthd.framedblocks.platform.model;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.block.model.BlockModelDefinition;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

/**
 * Fabric replacement for NeoForge's custom blockstate definition types ({@code RegisterBlockStateModels#registerDefinition}).
 * <p>
 * A blockstate file whose root object contains {@link #TYPE_KEY} with a registered type id is decoded with that type's
 * codec instead of the vanilla one. The result is carried through the vanilla blockstate loader inside an otherwise
 * empty {@link BlockModelDefinition} (see {@link #wrap(CustomBlockModelDefinition)}), whose
 * {@link BlockModelDefinition#instantiate} is redirected to the custom definition by
 * {@code mixin.client.render.MixinBlockModelDefinition}, which also installs {@link #wrapCodec(Codec)} as
 * {@link BlockModelDefinition#CODEC}.
 * <p>
 * Owner: N-B1
 */
public final class CustomBlockModelDefinitions
{
    /**
     * Key of the definition type in blockstate files, kept identical to NeoForge's to share the resources with upstream
     */
    public static final String TYPE_KEY = "neoforge:definition_type";
    /**
     * Map codec of the vanilla definition format ({@code variants} and/or {@code multipart} in the same object),
     * equivalent of NeoForge's {@code BlockModelDefinition.VANILLA_CODEC}
     */
    public static final MapCodec<BlockModelDefinition> VANILLA_MAP_CODEC = RecordCodecBuilder.<BlockModelDefinition>mapCodec(inst -> inst.group(
            BlockModelDefinition.SimpleModelSelectors.CODEC.optionalFieldOf("variants").forGetter(BlockModelDefinition::simpleModels),
            BlockModelDefinition.MultiPartDefinition.CODEC.optionalFieldOf("multipart").forGetter(BlockModelDefinition::multiPart)
    ).apply(inst, BlockModelDefinition::new)).validate(def -> def.simpleModels().isEmpty() && def.multiPart().isEmpty()
            ? DataResult.error(() -> "Neither 'variants' nor 'multipart' found")
            : DataResult.success(def)
    );
    private static final BiMap<ResourceLocation, MapCodec<? extends CustomBlockModelDefinition>> TYPES = Maps.synchronizedBiMap(HashBiMap.create());

    /**
     * Registers a custom definition type. Must be called during client initialization
     */
    public static void register(ResourceLocation id, MapCodec<? extends CustomBlockModelDefinition> codec)
    {
        if (TYPES.putIfAbsent(id, codec) != null)
        {
            throw new IllegalStateException("Duplicate custom block model definition type: " + id);
        }
    }

    /**
     * {@return a vanilla definition carrying the given custom definition} The vanilla definition instantiates the
     * custom one, see {@link BlockModelDefinition#instantiate}. Replacement for NeoForge's
     * {@code new BlockModelDefinition(CustomBlockModelDefinition)}
     */
    public static BlockModelDefinition wrap(CustomBlockModelDefinition custom)
    {
        BlockModelDefinition definition = new BlockModelDefinition(Optional.empty(), Optional.empty());
        ((BlockModelDefinitionExtension) (Object) definition).framedblocks$setCustomDefinition(custom);
        return definition;
    }

    /**
     * {@return the custom definition carried by the given vanilla definition or {@code null} if it is a plain vanilla one}
     */
    @Nullable
    public static CustomBlockModelDefinition getCustom(BlockModelDefinition definition)
    {
        return ((BlockModelDefinitionExtension) (Object) definition).framedblocks$getCustomDefinition();
    }

    /**
     * Wraps the vanilla blockstate definition codec with a dispatch on {@link #TYPE_KEY}. Unknown types fall through
     * to the vanilla codec
     */
    public static Codec<BlockModelDefinition> wrapCodec(Codec<BlockModelDefinition> vanillaCodec)
    {
        return new Codec<>()
        {
            @Override
            public <T> DataResult<Pair<BlockModelDefinition, T>> decode(DynamicOps<T> ops, T input)
            {
                DataResult<MapLike<T>> mapResult = ops.getMap(input);
                if (mapResult.isSuccess())
                {
                    MapLike<T> map = mapResult.getOrThrow();
                    T typeValue = map.get(TYPE_KEY);
                    if (typeValue != null)
                    {
                        Optional<ResourceLocation> typeId = ResourceLocation.CODEC.parse(ops, typeValue).result();
                        MapCodec<? extends CustomBlockModelDefinition> codec = typeId.map(TYPES::get).orElse(null);
                        if (codec != null)
                        {
                            return codec.decode(ops, map).map(custom -> Pair.of(wrap(custom), input));
                        }
                    }
                }
                return vanillaCodec.decode(ops, input);
            }

            @Override
            public <T> DataResult<T> encode(BlockModelDefinition definition, DynamicOps<T> ops, T prefix)
            {
                CustomBlockModelDefinition custom = getCustom(definition);
                if (custom == null)
                {
                    return vanillaCodec.encode(definition, ops, prefix);
                }
                return encodeCustom(custom, ops, prefix);
            }

            @Override
            public String toString()
            {
                return "FramedBlocksCustomDefinitionDispatch[" + vanillaCodec + "]";
            }
        };
    }

    @SuppressWarnings("unchecked")
    private static <C extends CustomBlockModelDefinition, T> DataResult<T> encodeCustom(CustomBlockModelDefinition custom, DynamicOps<T> ops, T prefix)
    {
        MapCodec<C> codec = (MapCodec<C>) custom.codec();
        ResourceLocation typeId = TYPES.inverse().get(codec);
        if (typeId == null)
        {
            return DataResult.error(() -> "Unregistered custom block model definition type: " + codec);
        }
        RecordBuilder<T> builder = codec.encode((C) custom, ops, ops.mapBuilder());
        builder.add(TYPE_KEY, ops.createString(typeId.toString()));
        return builder.build(prefix);
    }

    private CustomBlockModelDefinitions() { }
}
