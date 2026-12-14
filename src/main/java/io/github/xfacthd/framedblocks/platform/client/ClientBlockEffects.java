package io.github.xfacthd.framedblocks.platform.client;

import net.fabricmc.fabric.api.client.rendering.v1.BlockTintsFactory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Registry for the {@link IClientBlockEffects} of blocks, replaces NeoForge's {@code RegisterClientExtensionsEvent}.
 * The handlers are queried by the mixins in {@code io.github.xfacthd.framedblocks.mixin.client.effects}
 * (crack and destroy particles in {@code ClientLevel}, break sound in {@code LevelEventHandler}, hit sound in
 * {@code MultiPlayerGameMode}). Blocks without a registered handler keep the vanilla behaviour
 * <p>
 * Owner: N-E2 (see {@link ClientEffectsSetup})
 */
public final class ClientBlockEffects
{
    private static final IClientBlockEffects VANILLA = new IClientBlockEffects() { };
    private static final Map<Block, IClientBlockEffects> EFFECTS = new IdentityHashMap<>();

    public static final BlockTintsFactory TINTS_FACTORY =
            (state, level, pos, tintValues) -> of(state).collectDynamicTintValues(state, level, pos, tintValues);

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

    static boolean isRegistered(Block block)
    {
        return EFFECTS.containsKey(block);
    }

    private ClientBlockEffects() { }
}
