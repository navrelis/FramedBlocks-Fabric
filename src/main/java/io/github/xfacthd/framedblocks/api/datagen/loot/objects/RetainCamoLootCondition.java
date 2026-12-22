package io.github.xfacthd.framedblocks.api.datagen.loot.objects;

import net.minecraft.world.item.ItemInstance;
import com.mojang.serialization.MapCodec;
import io.github.xfacthd.framedblocks.api.block.blockentity.IFramedBlockEntity;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.Nullable;

public final class RetainCamoLootCondition implements LootItemCondition
{
    public static final RetainCamoLootCondition INSTANCE = new RetainCamoLootCondition();
    public static final MapCodec<RetainCamoLootCondition> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final LootItemCondition.Builder BUILDER = () -> INSTANCE;

    private RetainCamoLootCondition() { }

    @Override
    public void validate(net.minecraft.world.level.storage.loot.ValidationContext context) { }

    @Override
    @Nullable
    public Boolean constantValue(ConstantConditionEvaluationContext context)
    {
        return null;
    }

    @Override
    public boolean test(LootContext ctx)
    {
        if (ctx.getOptional(LootContextParams.BLOCK_ENTITY) instanceof IFramedBlockEntity be)
        {
            return !be.canTriviallyDropAllCamos();
        }
        return false;
    }

    @Override
    public MapCodec<RetainCamoLootCondition> codec()
    {
        return MAP_CODEC;
    }
}
