package io.github.xfacthd.framedblocks.platform.client;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Registry for the {@link IClientBlockEffects} of blocks, replaces NeoForge's {@code RegisterClientExtensionsEvent}.
 * The handlers are to be queried by mixins into the vanilla particle and level event code.
 * Blocks without a registered handler keep the vanilla behaviour
 * <p>
 * Owner: N-E2 (mixins and the lookup used by them, see {@link ClientEffectsSetup})
 */
public final class ClientBlockEffects
{
    private static final IClientBlockEffects VANILLA = new IClientBlockEffects() { };
    private static final Map<Block, IClientBlockEffects> EFFECTS = new IdentityHashMap<>();

    public static void register(IClientBlockEffects effects, Block... blocks)
    {
        for (Block block : blocks)
        {
            if (EFFECTS.put(block, effects) != null)
            {
                throw new IllegalStateException("Client block effects for '" + block + "' already registered");
            }
        }
    }

    public static IClientBlockEffects of(BlockState state)
    {
        return EFFECTS.getOrDefault(state.getBlock(), VANILLA);
    }

    private ClientBlockEffects() { }
}
