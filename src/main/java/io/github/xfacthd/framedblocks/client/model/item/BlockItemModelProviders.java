package io.github.xfacthd.framedblocks.client.model.item;

import com.mojang.serialization.Codec;
import io.github.xfacthd.framedblocks.api.model.item.block.BlockItemModelProvider;
import io.github.xfacthd.framedblocks.api.model.item.block.RegisterBlockItemModelProvidersEvent;
import io.github.xfacthd.framedblocks.platform.event.ModEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

public final class BlockItemModelProviders
{
    private static final ExtraCodecs.LateBoundIdMapper<ResourceLocation, BlockItemModelProvider> MODEL_PROVIDERS = new ExtraCodecs.LateBoundIdMapper<>();
    public static final Codec<BlockItemModelProvider> CODEC = MODEL_PROVIDERS.codec(ResourceLocation.CODEC);

    public static void init()
    {
        ModEvents.post(new RegisterBlockItemModelProvidersEvent(MODEL_PROVIDERS::put));
    }



    private BlockItemModelProviders() { }
}
