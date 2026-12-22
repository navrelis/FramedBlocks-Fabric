package io.github.xfacthd.framedblocks.api.block.item;

import io.github.xfacthd.framedblocks.api.block.blockentity.FramedDoubleBlockEntity;
import io.github.xfacthd.framedblocks.api.block.blockentity.IFramedBlockEntity;
import io.github.xfacthd.framedblocks.api.camo.CamoContent;
import io.github.xfacthd.framedblocks.api.camo.CamoPrinter;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.api.util.sound.SoundEventType;
import io.github.xfacthd.framedblocks.api.util.sound.SoundUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.Optional;

public interface IFramedBlockItem
{
    @ApiStatus.NonExtendable
    default InteractionResult handlePlace(BlockPlaceContext context, Function<BlockPlaceContext, InteractionResult> superHandler)
    {
        InteractionResult result = superHandler.apply(context);
        if (result == InteractionResult.SUCCESS)
        {
            playPlaceSound(context);
        }
        return result;
    }

    @ApiStatus.OverrideOnly
    default void playPlaceSound(BlockPlaceContext context)
    {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof IFramedBlockEntity be)) return;

        BlockSoundSet soundOne = SoundUtils.resolve(level, resolveSound(be.getCamo().getContent()));
        SoundUtils.playPlaceSound(context, soundOne, false);

        if (!(be instanceof FramedDoubleBlockEntity dbe)) return;

        BlockSoundSet soundTwo = SoundUtils.resolve(level, resolveSound(dbe.getCamoTwo().getContent()));
        if (soundTwo != null && !SoundUtils.isSameSound(soundOne, soundTwo, SoundEventType.PLACE))
        {
            SoundUtils.playPlaceSound(context, soundTwo, false);
        }
    }

    default boolean useCustomEmptyPlaceSound()
    {
        return false;
    }

    @SuppressWarnings("deprecation")
    private Optional<ResourceKey<BlockSoundSet>> resolveSound(CamoContent<?> camo)
    {
        if (useCustomEmptyPlaceSound() && camo.isEmpty())
        {
            return ((BlockItem) this).getBlock().defaultBlockState().getSounds();
        }
        return camo.getSounds();
    }

    /**
     * Replacement for the camo-dependent override of NeoForge's {@code BlockItem#getPlaceSound(BlockState, Level, BlockPos, Player)}.
     * Vanilla only knows {@code getPlaceSound(BlockState)}, the call in {@code BlockItem#place} is diverted to this method
     * by {@code MixinBlockItem} (through {@link io.github.xfacthd.framedblocks.platform.util.BlockHooks#getPlaceSound})
     */
    @ApiStatus.NonExtendable
    @Nullable
    default Holder<SoundEvent> getCamoPlaceSound(BlockState state, Level level, BlockPos pos, @Nullable Player player, PlaceSoundGetter superGetter)
    {
        if (level.getBlockEntity(pos) instanceof IFramedBlockEntity)
        {
            // Dummy out the automatically played place sound
            return null;
        }
        return superGetter.get(state, level, pos, player);
    }

    static void appendCamoHoverText(ItemStack stack, Consumer<Component> appender)
    {
        CamoPrinter.printCamoList(appender, stack.get(Utils.DC_TYPE_CAMO_LIST.value()), false);
    }

    interface PlaceSoundGetter
    {
        @Nullable
        Holder<SoundEvent> get(BlockState state, Level level, BlockPos pos, @Nullable Player player);
    }
}
