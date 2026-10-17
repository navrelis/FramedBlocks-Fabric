package io.github.xfacthd.framedblocks.common.util;

import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.blockentity.IFramedBlockEntity;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.util.ClientAccess;
import io.github.xfacthd.framedblocks.common.config.ServerConfig;
import io.github.xfacthd.framedblocks.common.crafting.saw.FramingSawRecipeCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class EventHandler
{
    /**
     * Fabric callback replacing NeoForge's {@code PlayerInteractEvent.LeftClickBlock}, registered to {@code AttackBlockCallback}
     */
    public static InteractionResult onBlockLeftClick(Player player, Level level, InteractionHand hand, BlockPos pos, Direction side)
    {
        BlockState state = level.getBlockState(pos);

        if (state.getBlock() instanceof IFramedBlock block)
        {
            if (block.handleBlockLeftClick(state, level, pos, player))
            {
                if (Utils.CLIENT_DIST && level.isClientSide())
                {
                    ClientAccess.resetDestroyDelay();
                }
                return InteractionResult.SUCCESS;
            }

            if (ServerConfig.VIEW.enableIntangibility() && block.getBlockType().allowMakingIntangible())
            {
                if (level.getBlockEntity(pos) instanceof IFramedBlockEntity be && be.isIntangible(null))
                {
                    return InteractionResult.FAIL;
                }
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Fabric callback replacing NeoForge's {@code PlayerInteractEvent.RightClickBlock}, registered to {@code UseBlockCallback}
     * <p>
     * Upstream forces the use of the block (and prevents the use of the item) when right-clicking a framed block with a brush
     */
    public static InteractionResult onBlockRightClick(Player player, Level level, InteractionHand hand, BlockHitResult hit)
    {
        ItemStack itemInHand = player.getItemInHand(hand);
        if (!itemInHand.is(Items.BRUSH))
        {
            return InteractionResult.PASS;
        }

        if (level.getBlockState(hit.getBlockPos()).getBlock() instanceof IFramedBlock)
        {
            // TODO N-C4b: NeoForge's event allowed enabling block use while disabling item use, Fabric's callback cannot express this
        }
        return InteractionResult.PASS;
    }

    public static void onServerShutdown(@SuppressWarnings("unused") MinecraftServer server)
    {
        FramingSawRecipeCache.get(false).clear();
    }



    private EventHandler() { }
}
