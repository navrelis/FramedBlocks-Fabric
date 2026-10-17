package io.github.xfacthd.framedblocks.common.compat.additionalplacements;

import com.firemerald.additionalplacements.generation.IBlockBlacklister;
import com.firemerald.additionalplacements.generation.RegistrationInitializer;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Entry point of the {@code additional-placements-generators} entrypoint declared in {@code fabric.mod.json}.
 * Only loaded by Additional Placements itself
 */
// TODO N-K: verify the blacklister is applied
public final class AdditionalPlacementsCompat implements RegistrationInitializer
{
    @Override
    public void addGlobalBlacklisters(Consumer<IBlockBlacklister<Block>> register)
    {
        register.accept((block, blockId) -> block instanceof IFramedBlock);
    }
}
