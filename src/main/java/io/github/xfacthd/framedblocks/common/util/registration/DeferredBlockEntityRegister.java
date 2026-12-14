package io.github.xfacthd.framedblocks.common.util.registration;

import com.google.common.collect.ImmutableSet;
import io.github.xfacthd.framedblocks.api.util.registration.DeferredBlockEntity;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import io.github.xfacthd.framedblocks.platform.registry.DeferredRegister;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityTypes;

import java.util.Set;
import java.util.function.Supplier;

public final class DeferredBlockEntityRegister extends DeferredRegister<BlockEntityType<?>>
{
    private DeferredBlockEntityRegister(String namespace)
    {
        super(Registries.BLOCK_ENTITY_TYPE, namespace);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected <I extends BlockEntityType<?>> DeferredHolder<BlockEntityType<?>, I> createHolder(
            ResourceKey<? extends Registry<BlockEntityType<?>>> registryKey, Identifier key
    )
    {
        return (DeferredHolder<BlockEntityType<?>, I>) DeferredBlockEntity.createBlockEntity(ResourceKey.create(registryKey, key));
    }

    public <T extends BlockEntity> DeferredBlockEntity<T> registerBlockEntity(
            String name, BlockEntityType.BlockEntitySupplier<T> factory, Supplier<Set<Block>> blocks, boolean opOnlyNbt
    )
    {
        return (DeferredBlockEntity<T>) register(name, () ->
        {
            BlockEntityType<T> type = new BlockEntityType<>(factory, blocks.get());
            if (opOnlyNbt)
            {
                // NeoForge's constructor takes the flag, on Fabric the set is replaced (see the access widener)
                BlockEntityTypes.OP_ONLY_CUSTOM_DATA = ImmutableSet.<BlockEntityType<?>>builder()
                        .addAll(BlockEntityTypes.OP_ONLY_CUSTOM_DATA)
                        .add(type)
                        .build();
            }
            return type;
        });
    }

    public static DeferredBlockEntityRegister create(String namespace)
    {
        return new DeferredBlockEntityRegister(namespace);
    }
}
