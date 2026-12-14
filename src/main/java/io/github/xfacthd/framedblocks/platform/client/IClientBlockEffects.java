package io.github.xfacthd.framedblocks.platform.client;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/**
 * Client-side replacement for the particle and sound related parts of NeoForge's {@code IClientBlockExtensions}.
 * Implementations are registered per block through {@link ClientBlockEffects}
 * <p>
 * Owner: N-E2
 */
public interface IClientBlockEffects
{
    /**
     * Spawn the particles shown while the block is being broken
     * @return true if the vanilla particles are to be suppressed
     */
    default boolean addHitEffects(BlockState state, Level level, @Nullable HitResult target, ParticleEngine engine)
    {
        return false;
    }

    /**
     * Spawn the particles shown when the block was broken
     * @return true if the vanilla particles are to be suppressed
     */
    default boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine engine)
    {
        return false;
    }

    /**
     * Play the sound made while the block is being broken
     * @return true if the vanilla sound is to be suppressed
     */
    default boolean playHitSound(BlockState state, Level level, BlockPos pos, Direction hitFace, SoundManager soundManager)
    {
        return false;
    }

    /**
     * Play the sound made when the block was broken
     * @return true if the vanilla sound is to be suppressed
     */
    default boolean playBreakSound(BlockState state, Level level, BlockPos pos)
    {
        return false;
    }

    /**
     * Collect the tint colors of the block at the given position, indexed by the tint index of its model quads
     */
    default void collectDynamicTintValues(BlockState state, BlockAndTintGetter level, BlockPos pos, IntList tintValues) { }
}
