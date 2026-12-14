package io.github.xfacthd.framedblocks.mixin.client.render;

import com.mojang.serialization.Codec;
import io.github.xfacthd.framedblocks.platform.model.BlockStateModelDispatcherExtension;
import io.github.xfacthd.framedblocks.platform.model.CustomBlockModelDefinition;
import io.github.xfacthd.framedblocks.platform.model.CustomBlockModelDefinitions;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.function.Supplier;

/**
 * Replaces NeoForge's custom blockstate definition support (see {@link CustomBlockModelDefinitions}): the vanilla
 * definition codec is wrapped with a dispatch on {@code neoforge:definition_type} and definitions carrying a custom
 * definition instantiate that one
 */
@Mixin(BlockStateModelDispatcher.class)
public abstract class MixinBlockStateModelDispatcher implements BlockStateModelDispatcherExtension
{
    @Shadow
    @Final
    @Mutable
    public static Codec<BlockStateModelDispatcher> CODEC;

    @Unique
    @Nullable
    private CustomBlockModelDefinition framedblocks$customDefinition;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void framedblocks$wrapDefinitionCodec(CallbackInfo ci)
    {
        CODEC = CustomBlockModelDefinitions.wrapCodec(CODEC);
    }

    @Inject(method = "instantiate", at = @At("HEAD"), cancellable = true)
    private void framedblocks$instantiateCustomDefinition(
            StateDefinition<Block, BlockState> stateDefinition,
            Supplier<String> sourceSupplier,
            CallbackInfoReturnable<Map<BlockState, BlockStateModel.UnbakedRoot>> cir
    )
    {
        CustomBlockModelDefinition custom = framedblocks$customDefinition;
        if (custom != null)
        {
            cir.setReturnValue(custom.instantiate(stateDefinition, sourceSupplier));
        }
    }

    @Override
    @Nullable
    public CustomBlockModelDefinition framedblocks$getCustomDefinition()
    {
        return framedblocks$customDefinition;
    }

    @Override
    public void framedblocks$setCustomDefinition(CustomBlockModelDefinition definition)
    {
        this.framedblocks$customDefinition = definition;
    }
}
