package io.github.xfacthd.framedblocks.gametest;

import net.minecraft.network.chat.Component;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedChestBlockEntity;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedHopperBlockEntity;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedStorageBlockEntity;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedTankBlockEntity;
import io.github.xfacthd.framedblocks.common.blockentity.special.PoweredFramingSawBlockEntity;
import io.github.xfacthd.framedblocks.common.capability.fluid.TankFluidResourceHandler;
import io.github.xfacthd.framedblocks.common.data.camo.fluid.FluidCamoContainer;
import io.github.xfacthd.framedblocks.common.menu.FramedStorageMenu;
import io.github.xfacthd.framedblocks.common.menu.FramingSawMenu;
import io.github.xfacthd.framedblocks.platform.transfer.Capabilities;
import io.github.xfacthd.framedblocks.platform.transfer.FabricFluidStorageHandler;
import io.github.xfacthd.framedblocks.platform.transfer.FluidResource;
import io.github.xfacthd.framedblocks.platform.transfer.FluidResourceHandlerStorage;
import io.github.xfacthd.framedblocks.platform.transfer.FluidStack;
import io.github.xfacthd.framedblocks.platform.transfer.FluidType;
import io.github.xfacthd.framedblocks.platform.transfer.FluidUtil;
import io.github.xfacthd.framedblocks.platform.transfer.ItemAccess;
import io.github.xfacthd.framedblocks.platform.transfer.ItemCapabilityHelper;
import io.github.xfacthd.framedblocks.platform.transfer.ItemResource;
import io.github.xfacthd.framedblocks.platform.transfer.ItemResourceHandlerStorage;
import io.github.xfacthd.framedblocks.platform.transfer.ItemStacksResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceHandlerSlot;
import io.github.xfacthd.framedblocks.platform.transfer.SimpleFluidContent;
import io.github.xfacthd.framedblocks.platform.transfer.Transaction;
import io.github.xfacthd.framedblocks.platform.transfer.VanillaContainerWrapper;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;

/**
 * Transaction semantics of the transfer stand-ins and their adapters to the Fabric Transfer API: notifications only on
 * final commit, consistent rollback of nested transactions, no duplication or loss across the halves of a double chest,
 * through hoppers, menus and bucket interactions, and the millibucket/droplet conversion rules
 */
public class TransferTests
{
    private static final FluidResource WATER = FluidResource.of(Fluids.WATER);
    private static final FluidResource LAVA = FluidResource.of(Fluids.LAVA);
    private static final FluidVariant WATER_VARIANT = FluidVariant.of(Fluids.WATER);
    private static final ItemResource STONE = ItemResource.of(Items.STONE);
    private static final ItemResource DIAMOND = ItemResource.of(Items.DIAMOND);
    private static final ItemVariant STONE_VARIANT = ItemVariant.of(Items.STONE);
    private static final ItemVariant DIAMOND_VARIANT = ItemVariant.of(Items.DIAMOND);

    // ---------------------------------------------------------------------------------------------------- fluids

    @GameTest
    public void tankNotifiesOnlyOnFinalCommit(GameTestHelper helper)
    {
        CountingTank tank = new CountingTank(helper.absolutePos(new BlockPos(1, 1, 1)));
        ResourceHandler<FluidResource> handler = tank.getFluidHandler();

        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, handler.insert(WATER, 1000, tx), 1000, "simulated insert amount");
        }
        check(helper, tank.notifications, 0, "notifications after simulation");
        check(helper, tank.amount(), 0, "amount after simulation");

        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, handler.insert(WATER, 1000, tx), 1000, "inserted amount");
            check(helper, handler.insert(WATER, 1000, tx), 1000, "second inserted amount");
            check(helper, tank.notifications, 0, "notifications while transaction is open");
            tx.commit();
        }
        check(helper, tank.notifications, 1, "notifications after commit");
        check(helper, tank.amount(), 2000, "amount after commit");

        tank.notifications = 0;
        try (Transaction tx = Transaction.openRoot())
        {
            handler.insert(WATER, 1000, tx);
            handler.extract(WATER, 3000, tx);
            tx.abort();
        }
        check(helper, tank.notifications, 0, "notifications after abort");
        check(helper, tank.amount(), 2000, "amount after abort");

        try (Transaction outer = Transaction.openRoot())
        {
            try (Transaction nested = Transaction.open(outer))
            {
                handler.extract(WATER, 1000, nested);
                nested.abort();
            }
            outer.commit();
        }
        check(helper, tank.notifications, 0, "notifications after nested abort in committed outer");
        check(helper, tank.amount(), 2000, "amount after nested abort in committed outer");

        try (Transaction outer = Transaction.openRoot())
        {
            try (Transaction nested = Transaction.open(outer))
            {
                handler.extract(WATER, 1000, nested);
                nested.commit();
            }
            outer.abort();
        }
        check(helper, tank.notifications, 0, "notifications after nested commit in aborted outer");
        check(helper, tank.amount(), 2000, "amount after nested commit in aborted outer");

        try (Transaction outer = Transaction.openRoot())
        {
            try (Transaction nested = Transaction.open(outer))
            {
                handler.extract(WATER, 1000, nested);
                nested.commit();
            }
            outer.commit();
        }
        check(helper, tank.notifications, 1, "notifications after nested commit in committed outer");
        check(helper, tank.amount(), 1000, "amount after nested commit in committed outer");

        // A transaction which ends with the same content it started with changes nothing and notifies nobody
        tank.notifications = 0;
        try (Transaction tx = Transaction.openRoot())
        {
            handler.insert(WATER, 500, tx);
            handler.extract(WATER, 500, tx);
            tx.commit();
        }
        check(helper, tank.notifications, 0, "notifications after a net-zero transaction");

        tank.setFluid(new FluidStack(Fluids.WATER, 500));
        check(helper, tank.notifications, 1, "notifications after direct modification");

        // A root transaction opened inside a Fabric transaction nests into it and is committed with it
        tank.notifications = 0;
        try (var fabric = outer())
        {
            try (Transaction nested = Transaction.openRoot())
            {
                handler.insert(WATER, 100, nested);
                nested.commit();
            }
            check(helper, tank.notifications, 0, "notifications after root transaction inside a Fabric transaction");
            fabric.abort();
        }
        check(helper, tank.amount(), 500, "amount after aborted Fabric transaction around a root transaction");
        check(helper, tank.notifications, 0, "notifications after aborted Fabric transaction around a root transaction");

        helper.succeed();
    }

    @GameTest
    public void tankDropletRounding(GameTestHelper helper)
    {
        CountingTank tank = new CountingTank(helper.absolutePos(new BlockPos(1, 1, 1)));
        Storage<FluidVariant> storage = Objects.requireNonNull(FluidResourceHandlerStorage.of(tank.getFluidHandler()));

        check(helper, insert(storage, WATER_VARIANT, 80), 0L, "inserted droplets below one millibucket");
        check(helper, tank.amount(), 0, "amount after inserting 80 droplets");
        check(helper, insert(storage, WATER_VARIANT, 81), 81L, "inserted droplets for one millibucket");
        check(helper, insert(storage, WATER_VARIANT, 100), 81L, "inserted droplets are floored");
        check(helper, tank.amount(), 2, "amount after inserting 81 and 100 droplets");
        check(helper, insert(storage, WATER_VARIANT, FluidConstants.BUCKET + 80), FluidConstants.BUCKET, "inserted droplets for a bucket plus a fraction");
        check(helper, tank.amount(), 1002, "amount after inserting a bucket plus a fraction");

        check(helper, extract(storage, WATER_VARIANT, 80), 0L, "extracted droplets below one millibucket");
        check(helper, extract(storage, WATER_VARIANT, 82), 81L, "extracted droplets are floored");
        check(helper, tank.amount(), 1001, "amount after extraction");

        for (StorageView<FluidVariant> view : storage)
        {
            check(helper, view.getAmount() % FluidType.DROPLETS_PER_MB, 0L, "view amount modulo droplets per millibucket");
            check(helper, view.getCapacity(), FluidType.toDroplets(TankFluidResourceHandler.CAPACITY), "view capacity");
        }

        // Capacity is honored in millibuckets
        check(helper, insert(storage, WATER_VARIANT, FluidType.toDroplets(TankFluidResourceHandler.CAPACITY + 5)), FluidType.toDroplets(TankFluidResourceHandler.CAPACITY - 1001), "inserted droplets into the remaining capacity");
        check(helper, tank.amount(), TankFluidResourceHandler.CAPACITY, "amount of a full tank");
        check(helper, insert(storage, FluidVariant.of(Fluids.LAVA), 8100), 0L, "inserted lava into a full water tank");
        check(helper, insert(storage, WATER_VARIANT, 8100), 0L, "inserted water into a full tank");

        // Consuming a Fabric storage which moves a fraction of a millibucket must not destroy or create fluid
        ItemStack bottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        Storage<FluidVariant> bottleStorage = ContainerItemContext.withConstant(bottle).find(FluidStorage.ITEM);
        helper.assertTrue(bottleStorage != null, Component.literal("Water bottle has no fluid storage"));
        FabricFluidStorageHandler bottleHandler = new FabricFluidStorageHandler(bottleStorage);
        check(helper, bottleHandler.getResource(0), WATER, "resource in a water bottle");
        check(helper, bottleHandler.getAmountAsLong(0), 333L, "amount in a water bottle");
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, bottleHandler.extract(WATER, FluidType.BUCKET_VOLUME, tx), 0, "extracted from a water bottle");
            check(helper, bottleHandler.extract(0, WATER, 333, tx), 0, "extracted 333 mB from a water bottle");
            tx.commit();
        }
        helper.assertTrue(bottleHandler.size() >= 1, Component.literal("A wrapped Fabric storage has to expose at least one tank"));

        // An empty bucket exposes an empty tank and never a blank variant
        ItemStack emptyBucket = new ItemStack(Items.BUCKET);
        Storage<FluidVariant> bucketStorage = ContainerItemContext.withConstant(emptyBucket).find(FluidStorage.ITEM);
        helper.assertTrue(bucketStorage != null, Component.literal("Empty bucket has no fluid storage"));
        FabricFluidStorageHandler bucketHandler = new FabricFluidStorageHandler(bucketStorage);
        helper.assertTrue(bucketHandler.size() >= 1, Component.literal("Empty bucket exposes no tank"));
        helper.assertTrue(bucketHandler.getResource(0).isEmpty(), Component.literal("Empty bucket exposes a non-empty resource"));
        check(helper, bucketHandler.getAmountAsLong(0), 0L, "amount in an empty bucket");

        helper.succeed();
    }

    @GameTest
    public void tankBucketInteractionNotifiesOnce(GameTestHelper helper)
    {
        CountingTank tank = new CountingTank(helper.absolutePos(new BlockPos(1, 1, 1)));
        ResourceHandler<FluidResource> handler = tank.getFluidHandler();
        BlockPos pos = tank.getBlockPos();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.assertFalse(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Empty bucket on empty tank moved fluid"));
        check(helper, tank.notifications, 0, "notifications after failed bucket fill");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Water bucket was not emptied into tank"));
        check(helper, tank.notifications, 1, "notifications after emptying bucket");
        check(helper, tank.amount(), 1000, "amount after emptying bucket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.BUCKET, "hand item after emptying bucket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getCount(), 1, "hand count after emptying bucket");

        tank.notifications = 0;
        helper.assertTrue(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Empty bucket was not filled from tank"));
        check(helper, tank.notifications, 1, "notifications after filling bucket");
        check(helper, tank.amount(), 0, "amount after filling bucket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.WATER_BUCKET, "hand item after filling bucket");

        tank.setFluid(new FluidStack(Fluids.WATER, TankFluidResourceHandler.CAPACITY));
        tank.notifications = 0;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LAVA_BUCKET));
        helper.assertFalse(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Lava bucket was emptied into full water tank"));
        check(helper, tank.notifications, 0, "notifications after failed bucket emptying");
        check(helper, tank.amount(), TankFluidResourceHandler.CAPACITY, "amount after failed bucket emptying");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.LAVA_BUCKET, "hand item after failed bucket emptying");

        // Taking one bucket from a tank with 1500 mB leaves exactly 500 mB
        tank.setFluid(new FluidStack(Fluids.WATER, 1500));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.assertTrue(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Empty bucket was not filled from a tank with 1500 mB"));
        check(helper, tank.amount(), 500, "amount after taking a bucket from 1500 mB");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.WATER_BUCKET, "hand item after taking a bucket from 1500 mB");

        // A bucket needs a whole bucket: 999 mB are not enough
        tank.setFluid(new FluidStack(Fluids.WATER, 999));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        helper.assertFalse(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Empty bucket was filled from a tank with 999 mB"));
        check(helper, tank.amount(), 999, "amount after the failed bucket fill");

        // A water bottle holds 333.33 mB, it can neither be filled from nor be emptied into a millibucket tank
        tank.setFluid(new FluidStack(Fluids.WATER, 500));
        ItemStack bottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        player.setItemInHand(InteractionHand.MAIN_HAND, bottle.copy());
        helper.assertFalse(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("A water bottle was emptied into the tank"));
        check(helper, tank.amount(), 500, "amount after the bottle interaction");
        helper.assertTrue(ItemStack.isSameItemSameComponents(bottle, player.getItemInHand(InteractionHand.MAIN_HAND)), Component.literal("The water bottle was modified"));

        helper.succeed();
    }

    @GameTest
    public void tankItemFillsAndDrainsTank(GameTestHelper helper)
    {
        CountingTank tank = new CountingTank(helper.absolutePos(new BlockPos(1, 1, 1)));
        ResourceHandler<FluidResource> handler = tank.getFluidHandler();
        BlockPos pos = tank.getBlockPos();
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        ItemStack tankItem = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        tankItem.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 5000)));
        player.setItemInHand(InteractionHand.MAIN_HAND, tankItem);

        // Item to block: the tank item is the source
        helper.assertTrue(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Tank item was not emptied into the tank"));
        int fromItem = tank.amount();
        int left = tankContent(player.getItemInHand(InteractionHand.MAIN_HAND));
        check(helper, fromItem + left, 5000, "fluid in tank and item after the interaction");
        helper.assertTrue(fromItem > 0, Component.literal("No fluid reached the tank"));
        check(helper, tank.notifications, 1, "notifications after moving fluid from the item");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getCount(), 1, "tank item count");

        // The capability on the item behaves like a regular fluid handler
        ItemAccess access = ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND);
        ResourceHandler<FluidResource> itemHandler = ItemCapabilityHelper.getCapability(player.getItemInHand(InteractionHand.MAIN_HAND), Capabilities.Fluid.ITEM, access);
        helper.assertTrue(itemHandler != null, Component.literal("Tank item has no fluid capability"));
        check(helper, itemHandler.size(), 1, "tank count of the tank item");
        check(helper, itemHandler.getAmountAsInt(0), left, "amount in the tank item");
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, itemHandler.insert(0, LAVA, 100, tx), left > 0 ? 0 : 100, "inserted lava into a tank item with water");
            tx.abort();
        }
        check(helper, itemHandler.getAmountAsInt(0), left, "amount in the tank item after the lava probe");
        try (Transaction tx = Transaction.openRoot())
        {
            int space = TankFluidResourceHandler.CAPACITY - left;
            check(helper, itemHandler.insert(0, WATER, TankFluidResourceHandler.CAPACITY, tx), space, "inserted water up to the capacity");
            check(helper, itemHandler.getAmountAsInt(0), TankFluidResourceHandler.CAPACITY, "amount in the tank item inside the transaction");
            tx.abort();
        }
        check(helper, itemHandler.getAmountAsInt(0), left, "amount in the tank item after abort");
        check(helper, tankContent(player.getItemInHand(InteractionHand.MAIN_HAND)), left, "amount in the hand stack after abort");

        // Block to item: an empty tank item is filled from the tank
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(FBContent.BLOCK_FRAMED_TANK.value()));
        tank.setFluid(new FluidStack(Fluids.WATER, 3000));
        tank.notifications = 0;
        helper.assertTrue(FluidUtil.interactWithFluidHandler(player, InteractionHand.MAIN_HAND, pos, handler), Component.literal("Tank item was not filled from the tank"));
        int inItem = tankContent(player.getItemInHand(InteractionHand.MAIN_HAND));
        check(helper, inItem + tank.amount(), 3000, "fluid in tank and item after filling the item");

        // Draining the item completely restores the stack of a fresh tank item
        ItemStack drained = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        drained.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 1000)));
        player.setItemInHand(InteractionHand.MAIN_HAND, drained);
        ResourceHandler<FluidResource> drainHandler = ItemCapabilityHelper.getCapability(
                drained, Capabilities.Fluid.ITEM, ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND)
        );
        helper.assertTrue(drainHandler != null, Component.literal("Tank item has no fluid capability"));
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, drainHandler.extract(0, WATER, 5000, tx), 1000, "extracted from the tank item");
            tx.commit();
        }
        ItemStack fresh = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        ItemStack inHand = player.getItemInHand(InteractionHand.MAIN_HAND);
        helper.assertTrue(ItemStack.isSameItemSameComponents(inHand, fresh), Component.literal("A drained tank item differs from a fresh tank item: " + inHand));

        helper.succeed();
    }

    @GameTest
    public void fluidCamoFromContainersDoesNotDupe(GameTestHelper helper)
    {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var factory = FBContent.FACTORY_FLUID.value();

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        FluidCamoContainer camo = factory.applyCamo(helper.getLevel(), pos, player, ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND));
        helper.assertTrue(camo != null, Component.literal("No camo was created from a water bucket"));
        check(helper, camo.getFluid(), Fluids.WATER, "camo fluid");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.BUCKET, "hand item after applying the camo");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getCount(), 1, "hand count after applying the camo");
        check(helper, countItems(player.getInventory(), Items.WATER_BUCKET), 0, "water buckets in the inventory after applying the camo");

        boolean removed = factory.removeCamo(helper.getLevel(), pos, player, ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND), camo);
        helper.assertTrue(removed, Component.literal("Camo was not removed into an empty bucket"));
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.WATER_BUCKET, "hand item after removing the camo");
        check(helper, countItems(player.getInventory(), Items.BUCKET), 0, "empty buckets in the inventory after removing the camo");

        // Not enough fluid for a camo: nothing is consumed and nothing is created
        player.setItemInHand(InteractionHand.MAIN_HAND, PotionContents.createItemStack(Items.POTION, Potions.WATER));
        ItemStack bottle = player.getItemInHand(InteractionHand.MAIN_HAND).copy();
        helper.assertTrue(factory.applyCamo(helper.getLevel(), pos, player, ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND)) == null, Component.literal("A camo was created from a water bottle"));
        helper.assertTrue(ItemStack.isSameItemSameComponents(bottle, player.getItemInHand(InteractionHand.MAIN_HAND)), Component.literal("The water bottle was modified"));

        ItemStack smallTank = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        smallTank.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 999)));
        player.setItemInHand(InteractionHand.MAIN_HAND, smallTank.copy());
        helper.assertTrue(factory.applyCamo(helper.getLevel(), pos, player, ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND)) == null, Component.literal("A camo was created from 999 mB"));
        helper.assertTrue(ItemStack.isSameItemSameComponents(smallTank, player.getItemInHand(InteractionHand.MAIN_HAND)), Component.literal("The tank item with 999 mB was modified"));

        // Enough fluid: exactly one bucket is taken from the tank item
        ItemStack bigTank = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        bigTank.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 2500)));
        player.setItemInHand(InteractionHand.MAIN_HAND, bigTank);
        helper.assertTrue(factory.applyCamo(helper.getLevel(), pos, player, ItemAccess.forPlayerInteraction(player, InteractionHand.MAIN_HAND)) != null, Component.literal("No camo was created from 2500 mB"));
        check(helper, tankContent(player.getItemInHand(InteractionHand.MAIN_HAND)), 1500, "fluid in the tank item after applying the camo");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getCount(), 1, "tank item count after applying the camo");

        // Creative players never consume anything
        Player creative = helper.makeMockPlayer(GameType.CREATIVE);
        creative.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        helper.assertTrue(factory.applyCamo(helper.getLevel(), pos, creative, ItemAccess.forPlayerInteraction(creative, InteractionHand.MAIN_HAND)) != null, Component.literal("No camo was created for a creative player"));
        check(helper, creative.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.WATER_BUCKET, "creative hand item after applying the camo");

        helper.succeed();
    }

    @GameTest
    public void stackItemAccessDrainToEmptyYieldsEmptyTank(GameTestHelper helper)
    {
        ItemStack fresh = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        ItemStack stack = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        stack.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 1000)));
        ItemAccess access = ItemAccess.forStack(stack);
        ResourceHandler<FluidResource> handler = ItemCapabilityHelper.getCapability(stack, Capabilities.Fluid.ITEM, access);
        helper.assertTrue(handler != null, Component.literal("Tank item has no fluid capability"));

        // Aborted drain: the stack is empty (count 0) when the snapshot is restored and has to get its fluid back
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, handler.extract(0, WATER, 1000, tx), 1000, "extracted from the tank item");
            tx.abort();
        }
        check(helper, stack.getCount(), 1, "stack count after the aborted drain");
        check(helper, tankContent(stack), 1000, "fluid in the stack after the aborted drain");

        // Committed drain to exactly empty: the new stack must not keep the old fluid
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, handler.extract(0, WATER, 1000, tx), 1000, "extracted from the tank item");
            tx.commit();
        }
        check(helper, stack.getCount(), 1, "stack count after the drain");
        check(helper, tankContent(stack), 0, "fluid in the stack after draining it completely");
        helper.assertTrue(ItemStack.isSameItemSameComponents(stack, fresh), Component.literal("A drained tank item differs from a fresh tank item: " + stack));

        // And back: filling the empty item again works on the same in-place stack
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, handler.insert(0, LAVA, 700, tx), 700, "inserted into the drained tank item");
            tx.commit();
        }
        check(helper, tankContent(stack), 700, "fluid in the stack after refilling it");
        check(helper, stack.get(FBContent.DC_TYPE_TANK_CONTENTS.value()).getFluid(), Fluids.LAVA, "fluid type in the stack after refilling it");

        helper.succeed();
    }

    @GameTest
    public void fluidCamoCraftingRemainderConsumesExactlyOneBucket(GameTestHelper helper)
    {
        var crafting = FBContent.FACTORY_FLUID.value().getCraftingHandler();
        ItemStack fresh = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());

        ItemStack exact = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        exact.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 1000)));
        ItemStack exactCopy = exact.copy();
        helper.assertTrue(crafting.canApply(exact, true), Component.literal("A tank item with 1000 mB cannot be used as camo in crafting"));
        ItemStack remainder = crafting.getRemainder(exact, true);
        helper.assertTrue(ItemStack.isSameItemSameComponents(remainder, fresh), Component.literal("The remainder of a tank item with exactly 1000 mB is not an empty tank: " + remainder));
        check(helper, remainder.getCount(), 1, "remainder count");
        helper.assertTrue(ItemStack.isSameItemSameComponents(exact, exactCopy) && exact.getCount() == 1, Component.literal("The crafting input stack was modified"));

        ItemStack big = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        big.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 2500)));
        check(helper, tankContent(crafting.getRemainder(big, true)), 1500, "fluid in the remainder of a tank item with 2500 mB");
        check(helper, tankContent(big), 2500, "fluid in the crafting input after computing the remainder");

        ItemStack small = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        small.set(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 999)));
        helper.assertFalse(crafting.canApply(small, true), Component.literal("A tank item with 999 mB can be used as camo in crafting"));

        ItemStack bucket = new ItemStack(Items.WATER_BUCKET);
        helper.assertTrue(crafting.canApply(bucket, true), Component.literal("A water bucket cannot be used as camo in crafting"));
        check(helper, crafting.getRemainder(bucket, true).getItem(), Items.BUCKET, "remainder of a water bucket");

        helper.succeed();
    }

    @GameTest
    public void sidedWorldlyContainerWrapperMapsSlots(GameTestHelper helper)
    {
        SideRestrictedContainer container = new SideRestrictedContainer();
        VanillaContainerWrapper wrapper = VanillaContainerWrapper.of(container, Direction.NORTH);
        check(helper, wrapper.size(), 2, "slots exposed on the north face");
        check(helper, wrapper.isValid(0, DIAMOND), true, "diamond valid in north slot 0 (container slot 2)");
        check(helper, wrapper.isValid(1, DIAMOND), false, "diamond valid in north slot 1 (container slot 3, diamonds forbidden)");
        check(helper, wrapper.isValid(0, STONE), true, "stone valid in north slot 0");

        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, wrapper.insert(0, STONE, 5, tx), 5, "inserted into north slot 0");
            tx.commit();
        }
        helper.assertTrue(container.getItem(2).is(Items.STONE) && container.getItem(2).getCount() == 5, Component.literal("Item did not land in container slot 2: " + container.getItem(2)));
        helper.assertTrue(container.getItem(0).isEmpty(), Component.literal("Item landed in container slot 0: " + container.getItem(0)));
        check(helper, wrapper.getAmountAsLong(0), 5L, "amount in north slot 0");

        VanillaContainerWrapper unsided = VanillaContainerWrapper.of(container);
        check(helper, unsided.size(), 4, "slots exposed without side");
        check(helper, unsided.isValid(2, DIAMOND), true, "diamond valid in unsided slot 2");
        check(helper, unsided.isValid(3, DIAMOND), false, "diamond valid in unsided slot 3");

        helper.succeed();
    }

    // ---------------------------------------------------------------------------------------------------- items

    @GameTest
    public void itemHandlerNotifiesOncePerSlotOnFinalCommit(GameTestHelper helper)
    {
        CountingItemHandler handler = new CountingItemHandler(3);
        Storage<ItemVariant> storage = ItemResourceHandlerStorage.of(handler);

        check(helper, StorageUtil.simulateInsert(storage, STONE_VARIANT, 100, null), 100L, "simulated insert amount");
        check(helper, handler.notifications, 0, "notifications after simulation");

        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, handler.insert(STONE, 100, tx), 100, "inserted amount");
            check(helper, handler.extract(STONE, 10, tx), 10, "extracted amount");
            check(helper, handler.notifications, 0, "notifications while transaction is open");
            tx.commit();
        }
        check(helper, handler.notifications, 2, "notifications after commit (two slots touched)");
        check(helper, handler.total(), 90, "item count after commit");

        handler.notifications = 0;
        try (Transaction outer = Transaction.openRoot())
        {
            try (Transaction nested = Transaction.open(outer))
            {
                handler.insert(STONE, 64, nested);
                nested.abort();
            }
            try (Transaction nested = Transaction.open(outer))
            {
                handler.extract(STONE, 90, nested);
                nested.commit();
            }
            outer.abort();
        }
        check(helper, handler.notifications, 0, "notifications after aborted transactions");
        check(helper, handler.total(), 90, "item count after aborted transactions");

        // Through the Fabric adapter
        try (var tx = outer())
        {
            check(helper, storage.insert(DIAMOND_VARIANT, 5, tx), 5L, "inserted diamonds through Fabric");
            check(helper, storage.extract(STONE_VARIANT, 20, tx), 20L, "extracted stone through Fabric");
            check(helper, handler.notifications, 0, "notifications while a Fabric transaction is open");
        }
        check(helper, handler.notifications, 0, "notifications after aborted Fabric transaction");
        check(helper, handler.total(), 90, "item count after aborted Fabric transaction");
        try (var tx = outer())
        {
            storage.insert(DIAMOND_VARIANT, 5, tx);
            tx.commit();
        }
        check(helper, handler.total(), 95, "item count after committed Fabric transaction");
        check(helper, handler.notifications, 1, "notifications after committed Fabric transaction");

        handler.notifications = 0;
        handler.set(2, DIAMOND, 1);
        check(helper, handler.notifications, 1, "notifications after direct modification");

        // Probing a slot with a menu slot does not modify the handler
        handler.notifications = 0;
        ResourceHandlerSlot slot = new ResourceHandlerSlot(handler, handler::set, 0, 0, 0);
        check(helper, slot.getMaxStackSize(new ItemStack(Items.STONE)), 64, "max stack size of slot");
        slot.getItem();
        slot.setChanged();
        check(helper, handler.notifications, 0, "notifications after probing a menu slot");

        helper.succeed();
    }

    @GameTest
    public void resourceHandlerSlotWritesBackInPlaceChanges(GameTestHelper helper)
    {
        CountingItemHandler handler = new CountingItemHandler(2);
        ResourceHandlerSlot slot = new ResourceHandlerSlot(handler, handler::set, 0, 0, 0);

        slot.set(new ItemStack(Items.STONE, 10));
        check(helper, handler.total(), 10, "item count after set");

        ItemStack stack = slot.getItem();
        check(helper, stack.getCount(), 10, "slot stack count");
        stack.grow(5);
        slot.setChanged();
        check(helper, handler.getAmountAsInt(0), 15, "handler count after in-place growth and setChanged");

        stack = slot.getItem();
        stack.shrink(15);
        slot.setChanged();
        check(helper, handler.getAmountAsInt(0), 0, "handler count after in-place shrink and setChanged");
        helper.assertTrue(!slot.hasItem(), Component.literal("Slot still has an item"));

        // Changes made to the handler from elsewhere are visible and are not overwritten by an unmodified cached stack
        slot.set(new ItemStack(Items.STONE, 4));
        slot.getItem();
        handler.set(0, DIAMOND, 7);
        slot.setChanged();
        check(helper, handler.getAmountAsInt(0), 7, "handler count after an external change and an unmodified setChanged");
        check(helper, slot.getItem().getItem(), Items.DIAMOND, "slot item after an external change");

        // remove() takes from the handler and returns the taken part
        ItemStack taken = slot.remove(3);
        check(helper, taken.getCount(), 3, "removed count");
        check(helper, handler.getAmountAsInt(0), 4, "handler count after remove");

        helper.succeed();
    }

    @GameTest
    public void storageMenuShiftClickMovesWithoutLossOrDuplication(GameTestHelper helper)
    {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        var itemHandler = FramedStorageBlockEntity.createItemHandler(null, false);
        FramedStorageMenu menu = FramedStorageMenu.createSingle(1, player.getInventory(), itemHandler);
        int chestSlots = itemHandler.size();

        for (int i = 0; i < 4; i++)
        {
            player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
        }
        player.getInventory().setItem(4, new ItemStack(Items.DIAMOND, 17));

        // Hotbar slots come after the 27 main inventory slots
        int hotbarStart = chestSlots + 27;
        for (int i = 0; i < 5; i++)
        {
            menu.quickMoveStack(player, hotbarStart + i);
        }
        check(helper, countItems(itemHandler, Items.STONE), 4 * 64, "stone in the chest after shift-clicking from the inventory");
        check(helper, countItems(itemHandler, Items.DIAMOND), 17, "diamonds in the chest after shift-clicking from the inventory");
        check(helper, countItems(player.getInventory(), Items.STONE), 0, "stone in the inventory after shift-clicking into the chest");
        check(helper, countItems(player.getInventory(), Items.DIAMOND), 0, "diamonds in the inventory after shift-clicking into the chest");

        for (int i = 0; i < chestSlots; i++)
        {
            if (itemHandler.getAmountAsInt(i) > 0)
            {
                menu.quickMoveStack(player, i);
            }
        }
        check(helper, countItems(itemHandler, Items.STONE), 0, "stone in the chest after shift-clicking out");
        check(helper, countItems(itemHandler, Items.DIAMOND), 0, "diamonds in the chest after shift-clicking out");
        check(helper, countItems(player.getInventory(), Items.STONE), 4 * 64, "stone in the inventory after shift-clicking out");
        check(helper, countItems(player.getInventory(), Items.DIAMOND), 17, "diamonds in the inventory after shift-clicking out");

        helper.succeed();
    }

    @GameTest
    public void doubleChestRollbackAcrossHalves(GameTestHelper helper)
    {
        // Facing north, the left half connects to the east; the right half is the first half of the combined inventory
        BlockPos posA = new BlockPos(2, 1, 1);
        BlockPos posB = new BlockPos(1, 1, 1);
        BlockState chest = FBContent.BLOCK_FRAMED_CHEST.value().defaultBlockState()
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        helper.setBlock(posB, chest.setValue(BlockStateProperties.CHEST_TYPE, ChestType.LEFT));
        helper.setBlock(posA, chest.setValue(BlockStateProperties.CHEST_TYPE, ChestType.RIGHT));
        check(helper, helper.getBlockState(posA).getValue(BlockStateProperties.CHEST_TYPE), ChestType.RIGHT, "chest type of first half");
        check(helper, helper.getBlockState(posB).getValue(BlockStateProperties.CHEST_TYPE), ChestType.LEFT, "chest type of second half");

        CountingChest chestA = replaceWithCountingChest(helper, posA);
        CountingChest chestB = replaceWithCountingChest(helper, posB);
        SlottedStorage<ItemVariant> storageA = lookupSlotted(helper, posA, null);
        SlottedStorage<ItemVariant> storageB = lookupSlotted(helper, posB, null);

        check(helper, storageA.getSlotCount(), 54, "slot count seen from first half");
        check(helper, storageB.getSlotCount(), 54, "slot count seen from second half");

        // Insert through both halves into the same slot of the second half, commit nested, abort outer
        List<CountingChest> chunks = List.of(chestA, chestB);
        resetChanges(chunks);
        try (var outer = outer())
        {
            try (var nested = outer.openNested())
            {
                check(helper, storageA.getSlot(30).insert(STONE_VARIANT, 10, nested), 10L, "inserted through first half");
                check(helper, storageB.getSlot(30).insert(STONE_VARIANT, 5, nested), 5L, "inserted through second half");
                nested.commit();
            }
            outer.abort();
        }
        check(helper, chestB.getItemHandler().getAmountAsInt(3), 0, "item count in slot after outer abort");
        helper.assertFalse(hasChanges(chunks), Component.literal("Aborted transaction marked the chest as changed"));

        // Extract through both halves from the same slot of the first half, commit nested, abort outer
        chestA.getItemHandler().getIndexModifier().set(5, DIAMOND, 20);
        resetChanges(chunks);
        try (var outer = outer())
        {
            try (var nested = outer.openNested())
            {
                check(helper, storageB.getSlot(5).extract(DIAMOND_VARIANT, 8, nested), 8L, "extracted through second half");
                check(helper, storageA.getSlot(5).extract(DIAMOND_VARIANT, 4, nested), 4L, "extracted through first half");
                nested.commit();
            }
            outer.abort();
        }
        check(helper, chestA.getItemHandler().getAmountAsInt(5), 20, "item count in slot after outer abort");
        helper.assertFalse(hasChanges(chunks), Component.literal("Aborted transaction marked the chest as changed"));

        // Nested abort inside a committed outer transaction leaves everything untouched
        try (var outer = outer())
        {
            try (var nested = outer.openNested())
            {
                storageB.extract(DIAMOND_VARIANT, 20, nested);
                storageA.insert(STONE_VARIANT, 64, nested);
                nested.abort();
            }
            outer.commit();
        }
        check(helper, chestA.getItemHandler().getAmountAsInt(5), 20, "item count after nested abort");
        check(helper, countItems(storageA, STONE_VARIANT), 0L, "stone count after nested abort");
        helper.assertFalse(hasChanges(chunks), Component.literal("Nested abort marked the chest as changed"));

        // Committed insertion and extraction spanning both halves
        try (var tx = outer())
        {
            check(helper, storageB.insert(STONE_VARIANT, 64 * 30, tx), 64L * 30, "inserted across both halves");
            tx.commit();
        }
        helper.assertTrue(hasChanges(chunks), Component.literal("Committed transaction did not mark the chest as changed"));
        check(helper, countItems(storageA, STONE_VARIANT), 64L * 30, "stone count after commit");
        // 26 free slots in the first half (slot 5 holds diamonds), the remaining 4 stacks go to the second half
        check(helper, chestA.getItemHandler().getAmountAsInt(26), 64, "item count in last slot of first half");
        check(helper, chestB.getItemHandler().getAmountAsInt(3), 64, "item count in slot 3 of second half");
        check(helper, chestB.getItemHandler().getAmountAsInt(4), 0, "item count in slot 4 of second half");

        try (var tx = outer())
        {
            check(helper, storageA.extract(STONE_VARIANT, 1000, tx), 1000L, "extracted across both halves");
            check(helper, storageB.extract(DIAMOND_VARIANT, 20, tx), 20L, "extracted diamonds");
            tx.commit();
        }
        check(helper, countItems(storageB, STONE_VARIANT), 64L * 30 - 1000, "stone count after extraction");
        check(helper, countItems(storageB, DIAMOND_VARIANT), 0L, "diamond count after extraction");

        helper.succeed();
    }

    @GameTest
    public void blockLookupsAreRegistered(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos abs = helper.absolutePos(pos);

        helper.setBlock(pos, FBContent.BLOCK_FRAMED_SECRET_STORAGE.value().defaultBlockState());
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, null) != null, Component.literal("Secret storage has no item storage"));
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.NORTH) != null, Component.literal("Secret storage has no item storage on a side"));

        helper.setBlock(pos, FBContent.BLOCK_FRAMED_CHEST.value().defaultBlockState());
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.UP) != null, Component.literal("Chest has no item storage"));

        helper.setBlock(pos, FBContent.BLOCK_FRAMED_HOPPER.value().defaultBlockState());
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.UP) != null, Component.literal("Hopper has no item storage"));

        helper.setBlock(pos, FBContent.BLOCK_FRAMED_CHISELED_BOOKSHELF.value().defaultBlockState());
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.UP) != null, Component.literal("Chiseled bookshelf has no item storage"));

        helper.setBlock(pos, FBContent.BLOCK_FRAMED_TANK.value().defaultBlockState());
        helper.assertTrue(FluidStorage.SIDED.find(helper.getLevel(), abs, Direction.UP) != null, Component.literal("Tank has no fluid storage"));
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.UP) == null, Component.literal("Tank has an item storage"));

        helper.setBlock(pos, FBContent.BLOCK_POWERED_FRAMING_SAW.value().defaultBlockState());
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, Direction.UP) == null, Component.literal("Powered saw has an item storage on top"));
        for (Direction side : Direction.values())
        {
            if (side != Direction.UP)
            {
                helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, side) != null, Component.literal("Powered saw has no item storage on side " + side));
            }
        }

        ItemStack tankStack = new ItemStack(FBContent.BLOCK_FRAMED_TANK.value());
        helper.assertTrue(ContainerItemContext.withConstant(tankStack).find(FluidStorage.ITEM) != null, Component.literal("Tank item has no fluid storage"));
        helper.assertTrue(ContainerItemContext.withConstant(new ItemStack(Items.WATER_BUCKET)).find(FluidStorage.ITEM) != null, Component.literal("Bucket has no fluid storage"));

        // Lookups of a removed block entity return nothing
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_SECRET_STORAGE.value().defaultBlockState());
        FramedStorageBlockEntity be = helper.getBlockEntity(pos, FramedStorageBlockEntity.class);
        helper.setBlock(pos, Blocks.AIR.defaultBlockState());
        helper.assertTrue(be.isRemoved(), Component.literal("Block entity was not removed"));
        helper.assertTrue(ItemStorage.SIDED.find(helper.getLevel(), abs, null) == null, Component.literal("Removed storage still has an item storage"));

        helper.succeed();
    }

    @GameTest
    public void sawExternalHandlerOnlyExposesTheResult(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, FBContent.BLOCK_POWERED_FRAMING_SAW.value().defaultBlockState());
        PoweredFramingSawBlockEntity saw = helper.getBlockEntity(pos, PoweredFramingSawBlockEntity.class);
        var internal = saw.getItemHandler();
        internal.set(FramingSawMenu.SLOT_INPUT, STONE, 20);
        internal.set(FramingSawMenu.SLOT_ADDITIVE_FIRST, DIAMOND, 3);
        internal.set(FramingSawMenu.SLOT_RESULT, ItemResource.of(Items.DIRT), 7);

        SlottedStorage<ItemVariant> storage = lookupSlotted(helper, pos, Direction.NORTH);

        // Neither the index-less nor the slot-wise extraction may reach the input or additive slots
        try (var tx = outer())
        {
            check(helper, storage.extract(STONE_VARIANT, 20, tx), 0L, "extracted from the input slot");
            check(helper, storage.extract(DIAMOND_VARIANT, 3, tx), 0L, "extracted from the additive slot");
            for (StorageView<ItemVariant> view : storage)
            {
                if (view.getResource().isOf(Items.STONE) || view.getResource().isOf(Items.DIAMOND))
                {
                    check(helper, view.extract(view.getResource(), 64, tx), 0L, "extracted through the view of " + view.getResource());
                }
            }
            check(helper, storage.extract(ItemVariant.of(Items.DIRT), 10, tx), 7L, "extracted from the result slot");
            tx.commit();
        }
        check(helper, internal.getAmountAsInt(FramingSawMenu.SLOT_INPUT), 20, "input count after extraction attempts");
        check(helper, internal.getAmountAsInt(FramingSawMenu.SLOT_ADDITIVE_FIRST), 3, "additive count after extraction attempts");
        check(helper, internal.getAmountAsInt(FramingSawMenu.SLOT_RESULT), 0, "result count after extraction");

        // The result slot cannot be filled from outside
        try (var tx = outer())
        {
            check(helper, storage.getSlot(FramingSawMenu.SLOT_RESULT).insert(ItemVariant.of(Items.DIRT), 5, tx), 0L, "inserted into the result slot");
            tx.commit();
        }
        check(helper, internal.getAmountAsInt(FramingSawMenu.SLOT_RESULT), 0, "result count after insertion attempt");

        helper.succeed();
    }

    @GameTest
    public void bookshelfAndHopperUseFabricInventoryStorage(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_CHISELED_BOOKSHELF.value().defaultBlockState());
        Storage<ItemVariant> shelf = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), Direction.NORTH);
        helper.assertTrue(shelf != null, Component.literal("Bookshelf has no item storage"));
        ItemVariant book = ItemVariant.of(Items.BOOK);

        try (var tx = outer())
        {
            check(helper, shelf.insert(STONE_VARIANT, 1, tx), 0L, "inserted stone into a bookshelf");
            check(helper, shelf.insert(book, 1, tx), 1L, "inserted a book into a bookshelf");
            tx.abort();
        }
        check(helper, countItems(shelf, book), 0L, "books in the bookshelf after abort");
        try (var tx = outer())
        {
            shelf.insert(book, 1, tx);
            tx.commit();
        }
        check(helper, countItems(shelf, book), 1L, "books in the bookshelf after commit");
        try (var tx = outer())
        {
            check(helper, shelf.extract(book, 5, tx), 1L, "extracted books");
            tx.commit();
        }
        check(helper, countItems(shelf, book), 0L, "books in the bookshelf after extraction");

        BlockPos hopperPos = new BlockPos(3, 1, 1);
        helper.setBlock(hopperPos, FBContent.BLOCK_FRAMED_HOPPER.value().defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        Storage<ItemVariant> hopper = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(hopperPos), null);
        helper.assertTrue(hopper != null, Component.literal("Hopper has no item storage"));
        try (var outer = outer())
        {
            try (var nested = outer.openNested())
            {
                check(helper, hopper.insert(STONE_VARIANT, 200, nested), 200L, "inserted stone into a hopper");
                nested.commit();
            }
            outer.abort();
        }
        check(helper, countItems(hopper, STONE_VARIANT), 0L, "stone in the hopper after outer abort");
        try (var tx = outer())
        {
            check(helper, hopper.insert(STONE_VARIANT, 200, tx), 200L, "inserted stone into a hopper");
            tx.commit();
        }
        check(helper, countItems(hopper, STONE_VARIANT), 200L, "stone in the hopper after commit");
        FramedHopperBlockEntity hopperBe = helper.getBlockEntity(hopperPos, FramedHopperBlockEntity.class);
        check(helper, countItems(hopperBe, Items.STONE), 200, "stone in the hopper container");

        helper.succeed();
    }

    @GameTest(maxTicks = 400)
    public void hopperChainSplitsAndJoinsWithoutLoss(GameTestHelper helper)
    {
        // storage (y=3) -> hopper (y=2) -> storage (y=1)
        BlockPos topPos = new BlockPos(1, 3, 1);
        BlockPos hopperPos = new BlockPos(1, 2, 1);
        BlockPos bottomPos = new BlockPos(1, 1, 1);
        helper.setBlock(topPos, FBContent.BLOCK_FRAMED_SECRET_STORAGE.value().defaultBlockState());
        helper.setBlock(hopperPos, FBContent.BLOCK_FRAMED_HOPPER.value().defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        helper.setBlock(bottomPos, FBContent.BLOCK_FRAMED_SECRET_STORAGE.value().defaultBlockState());
        FramedStorageBlockEntity top = helper.getBlockEntity(topPos, FramedStorageBlockEntity.class);
        FramedStorageBlockEntity bottom = helper.getBlockEntity(bottomPos, FramedStorageBlockEntity.class);
        FramedHopperBlockEntity hopper = helper.getBlockEntity(hopperPos, FramedHopperBlockEntity.class);

        top.getItemHandler().getIndexModifier().set(0, STONE, 3);
        top.getItemHandler().getIndexModifier().set(1, DIAMOND, 2);
        int expectedStone = 3;
        int expectedDiamond = 2;

        helper.onEachTick(() ->
        {
            // No tick may ever show more or fewer items than were put in (an item in flight is held by exactly one inventory)
            int stone = countItems(top.getItemHandler(), Items.STONE) + countItems(bottom.getItemHandler(), Items.STONE) + countItems(hopper, Items.STONE);
            int diamond = countItems(top.getItemHandler(), Items.DIAMOND) + countItems(bottom.getItemHandler(), Items.DIAMOND) + countItems(hopper, Items.DIAMOND);
            if (stone != expectedStone || diamond != expectedDiamond)
            {
                helper.fail(Component.literal("Items were lost or duplicated: " + stone + " stone, " + diamond + " diamonds"));
            }
            if (countItems(bottom.getItemHandler(), Items.STONE) == expectedStone && countItems(bottom.getItemHandler(), Items.DIAMOND) == expectedDiamond)
            {
                helper.succeed();
            }
        });
    }

    // ---------------------------------------------------------------------------------------------------- helpers

    private static net.fabricmc.fabric.api.transfer.v1.transaction.Transaction outer()
    {
        return net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter();
    }

    private static int tankContent(ItemStack stack)
    {
        return stack.getOrDefault(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.EMPTY).getAmount();
    }

    private static long insert(Storage<FluidVariant> storage, FluidVariant variant, long droplets)
    {
        try (var tx = outer())
        {
            long inserted = storage.insert(variant, droplets, tx);
            tx.commit();
            return inserted;
        }
    }

    private static long extract(Storage<FluidVariant> storage, FluidVariant variant, long droplets)
    {
        try (var tx = outer())
        {
            long extracted = storage.extract(variant, droplets, tx);
            tx.commit();
            return extracted;
        }
    }

    private static SlottedStorage<ItemVariant> lookupSlotted(GameTestHelper helper, BlockPos pos, Direction side)
    {
        Storage<ItemVariant> storage = ItemStorage.SIDED.find(helper.getLevel(), helper.absolutePos(pos), side);
        if (!(storage instanceof SlottedStorage<ItemVariant> slotted))
        {
            helper.fail(Component.literal("Item storage at " + pos + " is missing or not slotted: " + storage));
            throw new IllegalStateException();
        }
        return slotted;
    }

    private static long countItems(Storage<ItemVariant> storage, ItemVariant variant)
    {
        long count = 0;
        for (StorageView<ItemVariant> view : storage)
        {
            if (view.getResource().equals(variant))
            {
                count += view.getAmount();
            }
        }
        return count;
    }

    private static int countItems(ResourceHandler<ItemResource> handler, Item item)
    {
        int count = 0;
        for (int i = 0; i < handler.size(); i++)
        {
            if (handler.getResource(i).is(item))
            {
                count += handler.getAmountAsInt(i);
            }
        }
        return count;
    }

    private static int countItems(Container container, Item item)
    {
        int count = 0;
        for (int i = 0; i < container.getContainerSize(); i++)
        {
            if (container.getItem(i).is(item))
            {
                count += container.getItem(i).getCount();
            }
        }
        return count;
    }

    private static CountingChest replaceWithCountingChest(GameTestHelper helper, BlockPos relPos)
    {
        BlockPos pos = helper.absolutePos(relPos);
        CountingChest chest = new CountingChest(pos, helper.getLevel().getBlockState(pos));
        helper.getLevel().setBlockEntity(chest);
        return chest;
    }

    private static void resetChanges(List<CountingChest> chests)
    {
        chests.forEach(chest -> chest.changes = 0);
    }

    private static boolean hasChanges(List<CountingChest> chests)
    {
        return chests.stream().anyMatch(chest -> chest.changes > 0);
    }

    private static <T> void check(GameTestHelper helper, T actual, T expected, String name)
    {
        if (!Objects.equals(actual, expected))
        {
            helper.fail(Component.literal("Expected " + name + " to be " + expected + " but was " + actual));
        }
    }

    /**
     * A chest which counts how often it is marked as changed (which is what a committed modification has to do)
     */
    /**
     * Four slots, the north face only sees slots 2 and 3, slot 3 does not accept diamonds
     */
    private static final class SideRestrictedContainer extends SimpleContainer implements WorldlyContainer
    {
        private static final int[] NORTH_SLOTS = { 2, 3 };
        private static final int[] OTHER_SLOTS = { 0, 1 };

        private SideRestrictedContainer()
        {
            super(4);
        }

        @Override
        public int[] getSlotsForFace(Direction side)
        {
            return side == Direction.NORTH ? NORTH_SLOTS : OTHER_SLOTS;
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side)
        {
            return true;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side)
        {
            return true;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack)
        {
            return slot != 3 || !stack.is(Items.DIAMOND);
        }
    }

    private static final class CountingChest extends FramedChestBlockEntity
    {
        private int changes = 0;

        private CountingChest(BlockPos pos, BlockState state)
        {
            super(pos, state);
        }

        @Override
        public void setChanged()
        {
            changes++;
            super.setChanged();
        }
    }

    private static final class CountingTank extends FramedTankBlockEntity
    {
        private int notifications = 0;

        private CountingTank(BlockPos pos)
        {
            super(pos, FBContent.BLOCK_FRAMED_TANK.value().defaultBlockState());
        }

        @Override
        public void onTankContentsChanged()
        {
            notifications++;
            super.onTankContentsChanged();
        }

        private int amount()
        {
            return getContents().getAmount();
        }

        private void setFluid(FluidStack stack)
        {
            ((TankFluidResourceHandler) getFluidHandler()).setContent(SimpleFluidContent.copyOf(stack));
        }
    }

    private static final class CountingItemHandler extends ItemStacksResourceHandler
    {
        private int notifications = 0;

        private CountingItemHandler(int size)
        {
            super(size);
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents)
        {
            notifications++;
        }

        private int total()
        {
            int total = 0;
            for (int i = 0; i < size(); i++)
            {
                total += getAmountAsInt(i);
            }
            return total;
        }
    }
}
