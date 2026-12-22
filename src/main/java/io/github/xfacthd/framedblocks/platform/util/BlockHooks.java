package io.github.xfacthd.framedblocks.platform.util;

import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.item.IFramedBlockItem;
import io.github.xfacthd.framedblocks.api.util.sound.SoundUtils;
import io.github.xfacthd.framedblocks.mixin.InvokerFireBlock;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.TriState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.WitherSkull;
import net.minecraft.world.item.BlockItem;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/**
 * Position-dependent block queries which NeoForge provided through {@code IBlockStateExtension}. Each method
 * dispatches to {@link IFramedBlock} for framed blocks and returns the NeoForge default for all other blocks.
 * <p>
 * The vanilla call sites are patched by the mixins in {@code io.github.xfacthd.framedblocks.mixin} (see
 * {@code docs/port/contracts/n-c4a.md} for the full table). Most of them only divert to this class for framed blocks
 * and leave the vanilla code untouched otherwise, the defaults are used by code which asks about other blocks
 * (i.e. the camo of a framed block)
 */
public final class BlockHooks
{
    public static BlockSoundSet getSounds(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            BlockSoundSet sounds = SoundUtils.resolve(level, block.getSounds(state, level, pos, entity));
            return sounds != null ? sounds : BlockSoundSet.EMPTY;
        }
        return state.getSounds(level);
    }

    public static float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getFriction(state, level, pos, entity);
        }
        return state.getBlock().getFriction();
    }

    /**
     * Replacement for the {@code Block#getFriction()} call on the block below an entity in the vanilla movement code
     * @param vanillaFriction The result of the original call, returned for all blocks which are not framed
     */
    public static float getFrictionBelow(Entity entity, Block block, float vanillaFriction)
    {
        if (block instanceof IFramedBlock framedBlock)
        {
            BlockPos pos = entity.getBlockPosBelowThatAffectsMyMovement();
            Level level = entity.level();
            return framedBlock.getFriction(level.getBlockState(pos), level, pos, entity);
        }
        return vanillaFriction;
    }

    public static float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getExplosionResistance(state, level, pos, explosion);
        }
        return state.getBlock().getExplosionResistance();
    }

    public static boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.isFlammable(state, level, pos, face);
        }
        // NeoForge default: flammability > 0
        return getFlammability(state, level, pos, face) > 0;
    }

    public static int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getFlammability(state, level, pos, face);
        }
        return ((InvokerFireBlock) Blocks.FIRE).framedblocks$callGetBurnOdds(state);
    }

    public static int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getFireSpreadSpeed(state, level, pos, face);
        }
        return ((InvokerFireBlock) Blocks.FIRE).framedblocks$callGetIgniteOdds(state);
    }

    public static boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction side)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.isFireSource(state, level, pos, side);
        }
        return state.is(level.dimensionType().infiniburn());
    }

    public static boolean ignitedByLava(BlockState state, BlockGetter level, BlockPos pos, Direction face)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.ignitedByLava(state, level, pos, face);
        }
        return defaultIgnitedByLava(state);
    }

    public static boolean defaultIgnitedByLava(BlockState state)
    {
        return state.ignitedByLava();
    }

    public static TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction side, BlockState plant)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.canSustainPlant(state, level, pos, side, plant);
        }
        return TriState.DEFAULT;
    }

    public static int getLightEmission(BlockState state, BlockGetter level, BlockPos pos)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getLightEmission(state, level, pos);
        }
        return state.getLightEmission();
    }

    public static boolean shouldDisplayFluidOverlay(BlockState state, BlockAndLightGetter level, BlockPos pos, FluidState fluid)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.shouldDisplayFluidOverlay(state, level, pos, fluid);
        }
        return state.getBlock() instanceof HalfTransparentBlock || state.getBlock() instanceof LeavesBlock;
    }

    public static boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.canEntityDestroy(state, level, pos, entity);
        }
        return defaultCanEntityDestroy(state, entity);
    }

    public static boolean defaultCanEntityDestroy(BlockState state, Entity entity)
    {
        if (entity instanceof EnderDragon)
        {
            return !state.is(BlockTags.DRAGON_IMMUNE);
        }
        if (entity instanceof WitherBoss || entity instanceof WitherSkull)
        {
            return state.isAir() || WitherBoss.canDestroy(state);
        }
        return true;
    }

    @Nullable
    public static Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.getBeaconColorMultiplier(state, level, pos, beaconPos);
        }
        if (state.getBlock() instanceof BeaconBeamBlock beamBlock)
        {
            return beamBlock.getColor().getTextureDiffuseColor();
        }
        return null;
    }

    public static boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.addRunningEffects(state, level, pos, entity);
        }
        return false;
    }

    public static boolean addLandingEffects(
            BlockState state, ServerLevel level, BlockPos pos, BlockState sameState, LivingEntity entity, int count
    )
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.addLandingEffects(state, level, pos, sameState, entity, count);
        }
        return false;
    }

    public static void playStepSound(
            BlockState state, Level level, BlockPos pos, Entity entity, float volumeMult, float pitchMult
    )
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            block.playStepSound(state, level, pos, entity, volumeMult, pitchMult);
            return;
        }
        SoundUtils.playStepSound(entity, state.getSounds(level), volumeMult, pitchMult);
    }

    public static void playFallSound(BlockState state, Level level, BlockPos pos, LivingEntity entity)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            block.playFallSound(state, level, pos, entity);
            return;
        }
        SoundUtils.playFallSound(entity, state.getSounds(level));
    }

    public static boolean isLadder(BlockState state, LevelReader level, BlockPos pos, @Nullable LivingEntity entity)
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.isLadder(state, level, pos, entity);
        }
        return state.is(BlockTags.CLIMBABLE);
    }

    public static boolean makesOpenTrapdoorAboveClimbable(
            BlockState state, LevelReader level, BlockPos pos, BlockState trapdoorState
    )
    {
        if (state.getBlock() instanceof IFramedBlock block)
        {
            return block.makesOpenTrapdoorAboveClimbable(state, level, pos, trapdoorState);
        }
        return state.getBlock() instanceof LadderBlock && state.getValue(LadderBlock.FACING) == trapdoorState.getValue(TrapDoorBlock.FACING);
    }

    /**
     * Replacement for NeoForge's {@code BlockItem#getPlaceSound(BlockState, Level, BlockPos, Player)}
     * @param vanillaSound Supplies the result of the original call
     */
    @Nullable
    public static Holder<SoundEvent> getPlaceSound(
            BlockItem item,
            BlockState state,
            Level level,
            BlockPos pos,
            @Nullable Player player,
            IFramedBlockItem.PlaceSoundGetter vanillaSound
    )
    {
        if (item instanceof IFramedBlockItem framedItem)
        {
            return framedItem.getCamoPlaceSound(state, level, pos, player, vanillaSound);
        }
        return vanillaSound.get(state, level, pos, player);
    }



    private BlockHooks() { }
}
