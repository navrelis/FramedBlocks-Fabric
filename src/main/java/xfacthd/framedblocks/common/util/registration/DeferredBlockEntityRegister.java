package xfacthd.framedblocks.common.util.registration;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import xfacthd.framedblocks.platform.registry.DeferredHolder;
import xfacthd.framedblocks.platform.registry.DeferredRegister;
import xfacthd.framedblocks.api.util.registration.DeferredBlockEntity;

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
            ResourceKey<? extends Registry<BlockEntityType<?>>> registryKey, ResourceLocation key
    )
    {
        return (DeferredHolder<BlockEntityType<?>, I>) DeferredBlockEntity.createBlockEntity(ResourceKey.create(registryKey, key));
    }

    public <T extends BlockEntity> DeferredBlockEntity<T> registerBlockEntity(
            String name, FabricBlockEntityTypeBuilder.Factory<T> factory, Supplier<Block[]> blocks
    )
    {
        //noinspection ConstantConditions
        return (DeferredBlockEntity<T>) register(name, () -> FabricBlockEntityTypeBuilder.create(factory, blocks.get()).build(null));
    }



    public static DeferredBlockEntityRegister create(String namespace)
    {
        return new DeferredBlockEntityRegister(namespace);
    }
}
