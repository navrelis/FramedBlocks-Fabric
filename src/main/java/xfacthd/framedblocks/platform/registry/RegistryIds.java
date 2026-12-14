package xfacthd.framedblocks.platform.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

/**
 * Blocks and items need their registry key in their properties before construction. {@link DeferredRegister} provides
 * the key of the entry being registered, the property factories here apply it
 */
public final class RegistryIds
{
    @Nullable
    private static ResourceKey<?> current;

    static void setCurrent(@Nullable ResourceKey<?> key)
    {
        current = key;
    }

    public static BlockBehaviour.Properties blockProps()
    {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
        if (current != null)
        {
            props.setId(ResourceKey.create(Registries.BLOCK, current.location()));
        }
        return props;
    }

    public static Item.Properties itemProps()
    {
        Item.Properties props = new Item.Properties();
        if (current != null)
        {
            props.setId(ResourceKey.create(Registries.ITEM, current.location()));
        }
        return props;
    }

    public static Item.Properties blockItemProps()
    {
        return itemProps().useBlockDescriptionPrefix();
    }

    private RegistryIds() { }
}
