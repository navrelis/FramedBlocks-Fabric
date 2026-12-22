package io.github.xfacthd.framedblocks.api.datagen.loot.objects;

import net.minecraft.core.Holder;
import java.util.Optional;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.xfacthd.framedblocks.api.camo.CamoContainer;
import io.github.xfacthd.framedblocks.api.camo.CamoList;
import io.github.xfacthd.framedblocks.api.camo.empty.EmptyCamoContainer;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.List;

public final class SplitCamoLootFunction extends LootItemConditionalFunction
{
    public static final MapCodec<SplitCamoLootFunction> MAP_CODEC = RecordCodecBuilder.mapCodec(inst -> commonFields(inst).and(
            Codec.intRange(0, Integer.MAX_VALUE).fieldOf("camo_index").forGetter(func -> func.camoIndex)
    ).apply(inst, SplitCamoLootFunction::new));

    private final int camoIndex;

    private SplitCamoLootFunction(Optional<Holder<LootItemCondition>> condition, int camoIndex)
    {
        super(condition);
        this.camoIndex = camoIndex;
    }

    @Override
    protected void validateCustom(ValidationContext context) { }

    @Override
    protected ItemStack run(ItemStack stack, LootContext ctx)
    {
        CamoList camoList = stack.remove(Utils.DC_TYPE_CAMO_LIST.value());
        if (camoList != null && !camoList.isEmpty())
        {
            CamoContainer<?, ?> camo = camoList.getCamo(camoIndex);
            if (camo != EmptyCamoContainer.EMPTY)
            {
                stack.set(Utils.DC_TYPE_CAMO_LIST.value(), CamoList.of(camo));
            }
        }
        return stack;
    }

    @Override
    protected void validateCustom(ValidationContext context) { }

    @Override
    public MapCodec<SplitCamoLootFunction> codec()
    {
        return MAP_CODEC;
    }

    public static SplitCamoLootFunction.Builder split(int camoIndex)
    {
        return new Builder(camoIndex);
    }

    public static final class Builder extends LootItemConditionalFunction.Builder<Builder>
    {
        private final int camoIndex;

        private Builder(int camoIndex)
        {
            this.camoIndex = camoIndex;
        }

        @Override
    protected void validateCustom(ValidationContext context) { }

    @Override
        protected Builder getThis()
        {
            return this;
        }

        @Override
        public LootItemFunction build()
        {
            return new SplitCamoLootFunction(getCondition(), camoIndex);
        }
    }
}
