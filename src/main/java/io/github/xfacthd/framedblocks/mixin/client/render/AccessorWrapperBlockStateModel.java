package io.github.xfacthd.framedblocks.mixin.client.render;

import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Access to the model wrapped by Fabric's {@link WrapperBlockStateModel}, used by
 * {@code ModelHelper#unwrap()} to find own models wrapped by other mods
 */
@Mixin(value = WrapperBlockStateModel.class, remap = false)
public interface AccessorWrapperBlockStateModel
{
    @Nullable
    @Accessor("wrapped")
    BlockStateModel framedblocks$getWrapped();
}
