package io.github.xfacthd.framedblocks.platform.transfer;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/**
 * Stand-in for NeoForge's {@code ItemResource}: an {@link Item} with a {@link DataComponentPatch}, without a count.
 * Fabric counterpart: {@code ItemVariant}
 * <p>
 * Owner: N-C3
 */
public final class ItemResource implements Resource
{
    public static final ItemResource EMPTY = new ItemResource(Items.AIR, DataComponentPatch.EMPTY);
    public static final Codec<ItemResource> CODEC = ItemStack.SINGLE_ITEM_CODEC.xmap(ItemResource::of, resource -> resource.toStack());
    public static final Codec<ItemResource> OPTIONAL_CODEC = ExtraCodecs.optionalEmptyMap(CODEC).xmap(
            opt -> opt.orElse(EMPTY), resource -> resource.isEmpty() ? Optional.empty() : Optional.of(resource)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemResource> STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.map(
            ItemResource::of, resource -> resource.toStack()
    );

    private final Item item;
    private final DataComponentPatch patch;
    private final int hash;

    private ItemResource(Item item, DataComponentPatch patch)
    {
        this.item = item;
        this.patch = patch;
        this.hash = Objects.hash(item, patch);
    }

    public static ItemResource of(ItemLike item)
    {
        return of(item, DataComponentPatch.EMPTY);
    }

    public static ItemResource of(ItemLike item, DataComponentPatch patch)
    {
        if (item.asItem() == Items.AIR)
        {
            return EMPTY;
        }
        return new ItemResource(item.asItem(), patch);
    }

    public static ItemResource of(Holder<Item> item)
    {
        return of(item.value());
    }

    public static ItemResource of(Holder<Item> item, DataComponentPatch patch)
    {
        return of(item.value(), patch);
    }

    /**
     * {@return the resource equivalent to the given Fabric variant}
     */
    public static ItemResource of(ItemVariant variant)
    {
        return variant.isBlank() ? EMPTY : new ItemResource(variant.getItem(), variant.getComponents());
    }

    public static ItemResource of(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return EMPTY;
        }
        return new ItemResource(stack.getItem(), stack.getComponentsPatch());
    }

    @Override
    public boolean isEmpty()
    {
        return item == Items.AIR;
    }

    public Item getItem()
    {
        return item;
    }

    public DataComponentPatch getComponentsPatch()
    {
        return patch;
    }

    public boolean isComponentsPatchEmpty()
    {
        return patch.isEmpty();
    }

    @Nullable
    public <T> T get(DataComponentType<? extends T> type)
    {
        return toStack().get(type);
    }

    public <T> T getOrDefault(DataComponentType<? extends T> type, T fallback)
    {
        return toStack().getOrDefault(type, fallback);
    }

    public boolean has(DataComponentType<?> type)
    {
        return toStack().has(type);
    }

    public boolean is(ItemLike item)
    {
        return this.item == item.asItem();
    }

    public boolean is(TagKey<Item> tag)
    {
        return item.builtInRegistryHolder().is(tag);
    }

    public boolean is(Holder<Item> holder)
    {
        return item.builtInRegistryHolder().is(holder);
    }

    public boolean matches(ItemStack stack)
    {
        return stack.is(item) && patch.equals(stack.getComponentsPatch());
    }

    public int getMaxStackSize()
    {
        return toStack().getOrDefault(DataComponents.MAX_STACK_SIZE, 64);
    }

    /**
     * {@return the Fabric variant equivalent to this resource}
     */
    public ItemVariant toVariant()
    {
        return isEmpty() ? ItemVariant.blank() : ItemVariant.of(item, patch);
    }

    public ItemStack toStack()
    {
        return toStack(1);
    }

    public ItemStack toStack(int count)
    {
        if (isEmpty() || count <= 0)
        {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item.builtInRegistryHolder(), count, patch);
    }

    @Override
    public boolean equals(Object obj)
    {
        return obj == this || (obj instanceof ItemResource other && item == other.item && patch.equals(other.patch));
    }

    @Override
    public int hashCode()
    {
        return hash;
    }

    @Override
    public String toString()
    {
        return "ItemResource{" + item + ", " + patch + "}";
    }
}
