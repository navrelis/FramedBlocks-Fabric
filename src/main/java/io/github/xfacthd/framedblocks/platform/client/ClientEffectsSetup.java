package io.github.xfacthd.framedblocks.platform.client;

import com.mojang.logging.LogUtils;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.common.FBContent;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;

/**
 * Entry point of the client block effects lane, called from {@code FBClient#onInitializeClient()}
 * <p>
 * The {@link IClientBlockEffects} of all framed blocks are registered in {@code FBClient#registerClientEffects()}
 * (step 3 of the client initialization), the hooks into the vanilla particle and sound code are the mixins in
 * {@code io.github.xfacthd.framedblocks.mixin.client.effects}, which only query {@link ClientBlockEffects#of}.
 * This setup runs after the registration and makes sure no framed block silently falls back to the vanilla
 * particles and sounds (i.e. shows the particles and plays the sounds of the block's default material instead of the camo)
 * <p>
 * Owner: N-E2
 */
public final class ClientEffectsSetup
{
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void init()
    {
        FBContent.getRegisteredBlocks()
                .stream()
                .map(Holder::value)
                .filter(IFramedBlock.class::isInstance)
                .filter(block -> !ClientBlockEffects.isRegistered(block))
                .forEach(ClientEffectsSetup::reportMissingEffects);
    }

    private static void reportMissingEffects(Block block)
    {
        LOGGER.error("Framed block '{}' has no client block effects registered, particles and sounds will not follow the camo", block);
    }

    private ClientEffectsSetup() { }
}
