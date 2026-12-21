package xfacthd.framedblocks.common.block.cube;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariantAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import xfacthd.framedblocks.api.block.FramedProperties;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.common.block.FramedBlock;
import xfacthd.framedblocks.common.blockentity.special.FramedTankBlockEntity;
import xfacthd.framedblocks.common.capability.TankFluidHandler;
import xfacthd.framedblocks.common.data.BlockType;
import xfacthd.framedblocks.platform.transfer.FluidStack;
import xfacthd.framedblocks.platform.transfer.FluidUnits;

import javax.annotation.Nullable;
import java.util.List;

public class FramedTankBlock extends FramedBlock
{
    public static final String TANK_CONTENTS = Utils.translationKey("desc", "block.fluid_tank.contents");
    public static final Component EMPTY_FLUID = Utils.translate("desc", "block.fluid_tank.contents.empty").withStyle(ChatFormatting.ITALIC);

    public FramedTankBlock()
    {
        super(BlockType.FRAMED_TANK);
        registerDefaultState(defaultBlockState().setValue(FramedProperties.SOLID, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
        builder.add(FramedProperties.SOLID);
    }

    @Override
    public InteractionResult use(
            BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
    )
    {
        InteractionResult result = super.use(state, level, pos, player, hand, hit);
        if (result != InteractionResult.PASS)
        {
            return result;
        }

        if (level.getBlockEntity(pos) instanceof FramedTankBlockEntity be)
        {
            return be.handleTankInteraction(player, hand);
        }
        return InteractionResult.PASS;
    }

    @Override
    @SuppressWarnings("deprecation")
    public boolean hasAnalogOutputSignal(BlockState state)
    {
        return true;
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos)
    {
        if (level.getBlockEntity(pos) instanceof FramedTankBlockEntity be)
        {
            return be.getAnalogSignal();
        }
        return 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state)
    {
        return new FramedTankBlockEntity(pos, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable BlockGetter level, List<Component> lines, TooltipFlag flag)
    {
        super.appendHoverText(stack, level, lines, flag);

        Component name = EMPTY_FLUID;
        FluidStack content = TankFluidHandler.readFromItem(stack);
        if (!content.isEmpty())
        {
            name = FluidVariantAttributes.getName(FluidUnits.toVariant(content)).copy().withStyle(ChatFormatting.WHITE);
        }
        lines.add(Component.translatable(TANK_CONTENTS, name).withStyle(ChatFormatting.GOLD));
    }

    @Override
    public BlockState getItemModelSource()
    {
        return defaultBlockState();
    }
}
