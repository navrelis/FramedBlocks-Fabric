package io.github.xfacthd.framedblocks.common.data;

import io.github.xfacthd.framedblocks.api.camo.CamoContainerFactory;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class FramedRegistries
{
    public static final Registry<CamoContainerFactory<?>> CAMO_CONTAINER_FACTORIES = create(
            FramedConstants.CAMO_CONTAINER_FACTORY_REGISTRY_KEY,
            true
    );

    private static <T> Registry<T> create(ResourceKey<Registry<T>> key, boolean sync)
    {
        FabricRegistryBuilder<T, ?> builder = FabricRegistryBuilder.createSimple(key);
        if (sync)
        {
            builder.attribute(RegistryAttribute.SYNCED);
        }
        return builder.buildAndRegister();
    }

    /**
     * Creates the registries by loading the class, must be called before {@code FBContent.init()}
     */
    public static void init() { }

    private FramedRegistries() { }
}
