package io.github.xfacthd.framedblocks.common.item;

import io.github.xfacthd.framedblocks.common.data.FramedToolType;
import io.github.xfacthd.framedblocks.platform.util.ItemAbility;
import io.github.xfacthd.framedblocks.platform.util.ItemAbilityProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.LevelReader;

public class FramedToolItem extends Item implements ItemAbilityProvider
{
    private final FramedToolType type;

    public FramedToolItem(FramedToolType type, Properties props)
    {
        super(props.stacksTo(1));
        this.type = type;
    }

    @Override
    public ItemStackTemplate getCraftingRemainder(ItemInstance inst)
    {
        // TODO: this sucks, the parameter should probably just be a stack instead of the super-interface
        DataComponentPatch patch = switch (inst)
        {
            case ItemStack stack -> stack.getComponentsPatch();
            case ItemStackTemplate template -> template.components();
            default -> DataComponentPatch.EMPTY;
        };
        return new ItemStackTemplate(inst.typeHolder(), 1, patch);
    }

    /**
     * Replacement for NeoForge's {@code Item#doesSneakBypassUse()}, queried through {@link #doItemsBypassSneak(Player, LevelReader, BlockPos)}
     * by the mixins into {@code ServerPlayerGameMode#useItemOn()} and {@code MultiPlayerGameMode#performUseItemOn()}
     */
    public boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player)
    {
        return true;
    }

    /**
     * Replacement for the NeoForge check in {@code ServerPlayerGameMode#useItemOn()} and {@code MultiPlayerGameMode#performUseItemOn()}:
     * Sneaking only skips the block use if at least one of the held stacks does not bypass the rule. Empty stacks bypass it,
     * items other than the framed tools use the NeoForge default (do not bypass)
     */
    public static boolean doItemsBypassSneak(Player player, LevelReader level, BlockPos pos)
    {
        return doesStackBypassSneak(player.getMainHandItem(), level, pos, player) &&
                doesStackBypassSneak(player.getOffhandItem(), level, pos, player);
    }

    private static boolean doesStackBypassSneak(ItemStack stack, LevelReader level, BlockPos pos, Player player)
    {
        return stack.isEmpty() || (stack.getItem() instanceof FramedToolItem tool && tool.doesSneakBypassUse(stack, level, pos, player));
    }

    @Override
    public boolean canPerformAction(ItemInstance stack, ItemAbility ability)
    {
        return type.hasAbility() && ability == type.getAbility();
    }

    public final FramedToolType getType()
    {
        return type;
    }
}
