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
     * Replacement for NeoForge's {@code PlayerInteractEvent.RightClickBlock} handler, which forced the use of the block
     * ({@code setUseBlock(TRUE)}) and prevented the use of the item ({@code setUseItem(FALSE)}) when right-clicking a
     * framed block with a brush. Fabric's {@code UseBlockCallback} cannot express this, the two vanilla use paths
     * ({@code ServerPlayerGameMode#useItemOn()} and {@code MultiPlayerGameMode#performUseItemOn()}) query this method
     * from {@code MixinServerPlayerGameMode} and {@code MixinMultiPlayerGameMode} instead
     *
     * @return true if the use of the block must be forced (even while sneaking) and the use of the item must be suppressed
     */
    public static boolean isBrushUsedOnFramedBlock(ItemStack stack, Level level, BlockPos pos)
    {
        return stack.is(Items.BRUSH) && level.getBlockState(pos).getBlock() instanceof IFramedBlock;
    }

    public static void onServerShutdown(@SuppressWarnings("unused") MinecraftServer server)
    {
        FramingSawRecipeCache.get(false).clear();
    }



    private EventHandler() { }
}
