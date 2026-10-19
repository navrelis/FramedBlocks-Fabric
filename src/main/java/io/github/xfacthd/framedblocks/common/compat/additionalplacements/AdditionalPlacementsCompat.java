package io.github.xfacthd.framedblocks.common.compat.additionalplacements;

import com.firemerald.additionalplacements.generation.IBlockBlacklister;
import com.firemerald.additionalplacements.generation.RegistrationInitializer;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import net.minecraft.world.level.block.Block;

import java.util.function.Consumer;

/**
 * Entry point of the {@code additional-placements-generators} entrypoint declared in {@code fabric.mod.json}.
 * Only loaded by Additional Placements itself (it invokes the entrypoint with {@code FabricLoader#invokeEntrypoints},
 * see {@code RegistrationImpl#gatherTypes()}), so no guard is necessary.
 * <p>
 * The global blacklister is consulted by {@code Registration#tryApply()} for every block that is already in the block
 * registry when Additional Placements initializes as well as for every block registered afterwards, which makes the
 * result independent of the mod initialization order
 */
public final class AdditionalPlacementsCompat implements RegistrationInitializer
{
    @Override
    public void addGlobalBlacklisters(Consumer<IBlockBlacklister<Block>> register)
    {
        register.accept((block, blockId) -> block instanceof IFramedBlock);
    }
}
