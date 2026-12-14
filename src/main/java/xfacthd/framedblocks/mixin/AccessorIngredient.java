package xfacthd.framedblocks.mixin;

import net.minecraft.world.item.Item;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Ingredient.class)
public interface AccessorIngredient
{
    @Accessor("values")
    HolderSet<Item> framedblocks$getValues();
}
