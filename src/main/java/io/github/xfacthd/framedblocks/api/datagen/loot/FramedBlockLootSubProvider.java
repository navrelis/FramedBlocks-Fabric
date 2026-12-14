package io.github.xfacthd.framedblocks.api.datagen.loot;

import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.datagen.loot.objects.RetainCamoLootCondition;
import io.github.xfacthd.framedblocks.api.datagen.loot.objects.SplitCamoLootFunction;
import io.github.xfacthd.framedblocks.api.util.Utils;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.DynamicLoot;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

import java.util.Set;
import java.util.function.Consumer;

public abstract class FramedBlockLootSubProvider extends BlockLootSubProvider
{
    protected FramedBlockLootSubProvider(LootTableSubProvider.Context context)
    {
        super(Set.of(), FeatureFlags.VANILLA_SET, context);
    }

    protected void dropSelfWithCamo(Block block)
    {
        dropWithCamo(block, block);
    }

    protected void dropSelfWithCamo(Block block, Consumer<UniformContainerBase.Builder<?>> itemModifier)
    {
        dropWithCamo(block, block, itemModifier);
    }

    protected void dropOtherWithCamo(Block block, Block drop)
    {
        dropWithCamo(block, drop);
    }

    @SuppressWarnings("SameParameterValue")
    protected void dropMultipleWithCamo(Block block, Block drop, int count)
    {
        add(block, _ ->
        {
            LootTable.Builder table = LootTable.lootTable();
            for (int i = 0; i < count; i++)
            {
                int index = i;
                table.withPool(createDropWithCamoPool(block, drop, builder ->
                        builder.apply(SplitCamoLootFunction.split(index).when(RetainCamoLootCondition.BUILDER))
                ));
            }
            return table.withPool(createDynamicDropPool(block));
        });
    }

    protected final void dropDoorWithCamo(Block block)
    {
        dropWithCamo(block, block, builder -> builder.when(
                MatchBlock.blockMatches(this.blocks, block, StatePropertiesPredicate.Builder.properties().hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER))
        ));
    }

    protected final void dropWithCamo(Block block, Block drop)
    {
        dropWithCamo(block, drop, _ -> {});
    }

    protected final void dropWithCamo(Block block, Block drop, Consumer<UniformContainerBase.Builder<?>> itemModifier)
    {
        add(block, funcBlock -> LootTable.lootTable()
                .withPool(createDropWithCamoPool(funcBlock, drop, itemModifier))
                .withPool(createDynamicDropPool(block))
        );
    }

    protected final LootPool.Builder createDropWithCamoPool(Block block)
    {
        return createDropWithCamoPool(block, block, _ -> {});
    }

    protected final LootPool.Builder createDropWithCamoPool(Block block, Block drop, Consumer<UniformContainerBase.Builder<?>> itemModifier)
    {
        UniformContainerBase.Builder<?> tableItem = LootItem.lootTableItem(drop)
                .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                        .include(Utils.DC_TYPE_CAMO_LIST.value())
                        .when(RetainCamoLootCondition.BUILDER)
                );
        itemModifier.accept(tableItem);
        return applyExplosionCondition(block, LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1))
                .add(applyExplosionDecay(block, tableItem))
        );
    }

    protected final LootPool.Builder createDynamicDropPool(Block block)
    {
        return applyExplosionCondition(block, LootPool.lootPool()
                .setRolls(ContextIntProviders.exactly(1))
                .add(applyExplosionDecay(block, DynamicLoot.dynamicEntry(IFramedBlock.DYNAMIC_DROPS)))
        );
    }
}
