package io.github.xfacthd.framedblocks.mixin;

import com.google.common.base.Preconditions;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.cache.StateCache;
import io.github.xfacthd.framedblocks.api.internal.duck.StateCacheAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Objects;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class MixinBlockStateBase implements StateCacheAccessor
{
    @Unique
    @Nullable
    private StateCache framedblocks$cache = null;

    @Shadow
    protected abstract BlockState asState();

    @Override
    public void framedblocks$initCache(StateCache cache)
    {
        Preconditions.checkState(
                asState().getBlock() instanceof IFramedBlock,
                "IStateCacheAccessor#initCache() must only be called on blocks implementing IFramedBlock"
        );
        framedblocks$cache = cache;
    }

    @Override
    public StateCache framedblocks$getCache()
    {
        return Objects.requireNonNull(framedblocks$cache, "IStateCacheAccessor#framedblocks$getCache() called too early");
    }

    /**
     * Replacement for NeoForge's {@code IBlockExtension#getMapColor()}, which NeoForge calls from
     * {@code BlockStateBase#getMapColor()} with the map colour configured in the block properties as default
     */
    @ModifyReturnValue(method = "getMapColor", at = @At("RETURN"))
    private MapColor framedblocks$getFramedMapColor(MapColor defaultColor, BlockGetter level, BlockPos pos)
    {
        BlockState state = asState();
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getMapColor(state, level, pos, defaultColor);
        }
        return defaultColor;
    }
}
