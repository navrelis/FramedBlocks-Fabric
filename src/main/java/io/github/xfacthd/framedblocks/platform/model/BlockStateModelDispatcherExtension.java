package io.github.xfacthd.framedblocks.platform.model;

import org.jspecify.annotations.Nullable;

/**
 * Duck interface implemented on the vanilla {@link net.minecraft.client.renderer.block.model.BlockStateModelDispatcher}
 * record by {@code mixin.client.render.MixinBlockModelDefinition}, carries a {@link CustomBlockModelDefinition}.
 * Do not use directly, go through {@link CustomBlockModelDefinitions}
 * <p>
 * Owner: N-B1
 */
public interface BlockStateModelDispatcherExtension
{
    @Nullable
    CustomBlockModelDefinition framedblocks$getCustomDefinition();

    void framedblocks$setCustomDefinition(CustomBlockModelDefinition definition);
}
