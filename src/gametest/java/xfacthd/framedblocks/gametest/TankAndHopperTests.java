package xfacthd.framedblocks.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorageUtil;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import xfacthd.framedblocks.common.data.PropertyHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.common.blockentity.special.FramedHopperBlockEntity;
import xfacthd.framedblocks.common.blockentity.special.FramedTankBlockEntity;
import xfacthd.framedblocks.common.capability.TankFluidHandler;
import xfacthd.framedblocks.platform.transfer.FluidStack;

import java.util.List;

/**
 * Transaction semantics and persistence of the framed tank and hopper, legacy vertical stairs state values
 */
public class TankAndHopperTests implements FabricGameTest
{
    private static final FluidVariant WATER = FluidVariant.of(Fluids.WATER);
    private static final ItemVariant STONE = ItemVariant.of(Items.STONE);

    @GameTest(template = EMPTY_STRUCTURE)
    public void tankNotifiesOnlyOnFinalCommit(GameTestHelper helper)
    {
        CountingTank tank = new CountingTank(helper.absolutePos(new BlockPos(1, 1, 1)));
        Storage<FluidVariant> storage = tank.getFluidStorage();

        long simulated = simulateInsert(storage, WATER, FluidConstants.BUCKET, null);
        check(helper, simulated, FluidConstants.BUCKET, "simulated insert amount");
        check(helper, tank.notifications, 0, "notifications after simulation");
        check(helper, tank.amount(), 0, "amount after simulation");

        try (Transaction tx = Transaction.openOuter())
        {
            check(helper, storage.insert(WATER, FluidConstants.BUCKET, tx), FluidConstants.BUCKET, "inserted amount");
            check(helper, storage.insert(WATER, FluidConstants.BUCKET, tx), FluidConstants.BUCKET, "second inserted amount");
            check(helper, tank.notifications, 0, "notifications while transaction is open");
            tx.commit();
        }
        check(helper, tank.notifications, 1, "notifications after commit");
        check(helper, tank.amount(), 2000, "amount after commit");

        tank.notifications = 0;
        try (Transaction tx = Transaction.openOuter())
        {
            storage.insert(WATER, FluidConstants.BUCKET, tx);
            storage.extract(WATER, 3 * FluidConstants.BUCKET, tx);
            tx.abort();
        }
        check(helper, tank.notifications, 0, "notifications after abort");
        check(helper, tank.amount(), 2000, "amount after abort");

        try (Transaction outer = Transaction.openOuter())
        {
            try (Transaction nested = outer.openNested())
            {
                storage.extract(WATER, FluidConstants.BUCKET, nested);
                nested.abort();
            }
            outer.commit();
        }
        check(helper, tank.notifications, 0, "notifications after nested abort in committed outer");
        check(helper, tank.amount(), 2000, "amount after nested abort in committed outer");

        try (Transaction outer = Transaction.openOuter())
        {
            try (Transaction nested = outer.openNested())
            {
                storage.extract(WATER, FluidConstants.BUCKET, nested);
                nested.commit();
            }
            outer.abort();
        }
        check(helper, tank.notifications, 0, "notifications after nested commit in aborted outer");
        check(helper, tank.amount(), 2000, "amount after nested commit in aborted outer");

        try (Transaction outer = Transaction.openOuter())
        {
            try (Transaction nested = outer.openNested())
            {
                storage.extract(WATER, FluidConstants.BUCKET, nested);
                nested.commit();
            }
            outer.commit();
        }
        check(helper, tank.notifications, 1, "notifications after nested commit in committed outer");
        check(helper, tank.amount(), 1000, "amount after nested commit in committed outer");

        tank.getFluidHandlerModifiable().setFluid(tank.getContents().copyWithAmount(500));
        check(helper, tank.notifications, 2, "notifications after direct modification");

        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void tankBucketInteractionNotifiesOnce(GameTestHelper helper)
    {
        CountingTank tank = new CountingTank(helper.absolutePos(new BlockPos(1, 1, 1)));
        Storage<FluidVariant> storage = tank.getFluidStorage();
        Player player = helper.makeMockPlayer();

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, !(FluidStorageUtil.interactWithFluidStorage(storage, player, InteractionHand.MAIN_HAND)), "Empty bucket on empty tank moved fluid");
        check(helper, tank.notifications, 0, "notifications after failed bucket fill");

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, FluidStorageUtil.interactWithFluidStorage(storage, player, InteractionHand.MAIN_HAND), "Water bucket was not emptied into tank");
        check(helper, tank.notifications, 1, "notifications after emptying bucket");
        check(helper, tank.amount(), 1000, "amount after emptying bucket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.BUCKET, "hand item after emptying bucket");

        tank.notifications = 0;
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, FluidStorageUtil.interactWithFluidStorage(storage, player, InteractionHand.MAIN_HAND), "Empty bucket was not filled from tank");
        check(helper, tank.notifications, 1, "notifications after filling bucket");
        check(helper, tank.amount(), 0, "amount after filling bucket");
        check(helper, player.getItemInHand(InteractionHand.MAIN_HAND).getItem(), Items.WATER_BUCKET, "hand item after filling bucket");

        tank.getFluidHandlerModifiable().setFluid(new FluidStack(Fluids.WATER, TankFluidHandler.CAPACITY));
        tank.notifications = 0;
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LAVA_BUCKET));
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, !(FluidStorageUtil.interactWithFluidStorage(storage, player, InteractionHand.MAIN_HAND)), "Lava bucket was emptied into full water tank");
        check(helper, tank.notifications, 0, "notifications after failed bucket emptying");
        check(helper, tank.amount(), TankFluidHandler.CAPACITY, "amount after failed bucket emptying");

        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void tankContentsSurviveSaveAndLoad(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_TANK.get());
        FramedTankBlockEntity tank = (FramedTankBlockEntity) helper.getBlockEntity(pos);
        tank.getFluidHandler().fill(new FluidStack(Fluids.WATER, 7000), xfacthd.framedblocks.platform.transfer.IFluidHandler.FluidAction.EXECUTE);
        check(helper, tank.getContents().getAmount(), 7000, "amount before save");

        CompoundTag saved = tank.saveWithoutMetadata();
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_TANK.get());
        FramedTankBlockEntity fresh = (FramedTankBlockEntity) helper.getBlockEntity(pos);
        check(helper, fresh.getContents().getAmount(), 0, "amount of fresh tank");
        fresh.load(saved);
        check(helper, fresh.getContents().getAmount(), 7000, "amount after load");
        check(helper, fresh.getContents().getFluid(), Fluids.WATER, "fluid after load");

        CompoundTag update = tank.getUpdateTag();
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_TANK.get());
        FramedTankBlockEntity synced = (FramedTankBlockEntity) helper.getBlockEntity(pos);
        synced.handleUpdateTag(update);
        check(helper, synced.getContents().getAmount(), 7000, "amount after update tag");

        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void tankContentsSurviveBreakAndPlace(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos other = new BlockPos(3, 1, 1);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_TANK.get());
        FramedTankBlockEntity tank = (FramedTankBlockEntity) helper.getBlockEntity(pos);
        tank.getFluidHandler().fill(new FluidStack(Fluids.WATER, 7000), xfacthd.framedblocks.platform.transfer.IFluidHandler.FluidAction.EXECUTE);

        ServerLevel level = helper.getLevel();
        BlockPos abs = helper.absolutePos(pos);
        BlockState state = level.getBlockState(abs);
        List<ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(state, level, abs, tank);
        check(helper, drops.size(), 1, "number of drops");
        ItemStack drop = drops.get(0);
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, drop.getItem() == FBContent.BLOCK_FRAMED_TANK.get().asItem(), "Drop is not a framed tank");

        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(other, FBContent.BLOCK_FRAMED_TANK.get());
        BlockItem.updateCustomBlockEntityTag(level, null, helper.absolutePos(other), drop);
        FramedTankBlockEntity placed = (FramedTankBlockEntity) helper.getBlockEntity(other);
        check(helper, placed.getContents().getAmount(), 7000, "amount after placing dropped item");
        check(helper, placed.getContents().getFluid(), Fluids.WATER, "fluid after placing dropped item");

        // An empty tank must not drop any contents
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_TANK.get());
        FramedTankBlockEntity empty = (FramedTankBlockEntity) helper.getBlockEntity(pos);
        List<ItemStack> emptyDrops = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(abs), level, abs, empty);
        check(helper, TankFluidHandler.readFromItem(emptyDrops.get(0)).isEmpty(), true, "empty tank drop is empty");

        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void hopperCooldownOnlyForCommittedInsert(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_HOPPER.get().defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        FramedHopperBlockEntity hopper = (FramedHopperBlockEntity) helper.getBlockEntity(pos);
        Storage<ItemVariant> storage = hopper.getItemStorage();
        int initialCooldown = cooldown(hopper);
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, initialCooldown <= 0, "Hopper starts on cooldown");

        try (Transaction outer = Transaction.openOuter())
        {
            try (Transaction nested = outer.openNested())
            {
                check(helper, storage.insert(STONE, 1, nested), 1L, "inserted amount");
                nested.abort();
            }
            check(helper, simulateInsert(storage, STONE, 1, outer), 1L, "simulated insert amount");
            outer.commit();
        }
        check(helper, cooldown(hopper), initialCooldown, "cooldown after rolled back inserts");
        xfacthd.framedblocks.gametest.util.TestUtils.assertTrue(helper, hopper.isEmpty(), "Hopper is not empty after rolled back inserts");

        try (Transaction outer = Transaction.openOuter())
        {
            try (Transaction nested = outer.openNested())
            {
                storage.insert(STONE, 1, nested);
                nested.commit();
            }
            outer.abort();
        }
        check(helper, cooldown(hopper), initialCooldown, "cooldown after aborted outer transaction");

        try (Transaction outer = Transaction.openOuter())
        {
            try (Transaction nested = outer.openNested())
            {
                storage.insert(STONE, 1, nested);
                nested.commit();
            }
            outer.commit();
        }
        check(helper, cooldown(hopper), 8, "cooldown after committed insert");
        check(helper, hopper.getItem(0).getCount(), 1, "item count after committed insert");

        CompoundTag saved = hopper.saveWithoutMetadata();
        helper.setBlock(pos, Blocks.AIR);
        helper.setBlock(pos, FBContent.BLOCK_FRAMED_HOPPER.get().defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        FramedHopperBlockEntity loaded = (FramedHopperBlockEntity) helper.getBlockEntity(pos);
        loaded.load(saved);
        check(helper, loaded.getItem(0).getItem(), Items.STONE, "item after load");
        check(helper, loaded.getItem(0).getCount(), 1, "item count after load");

        helper.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void legacyVerticalStairsValuesAreMigrated(GameTestHelper helper)
    {
        for (String[] pair : new String[][] { { "top_corner", "top_both" }, { "bottom_corner", "bottom_both" }, { "vertical", "vertical" }, { "top_fwd", "top_fwd" } })
        {
            CompoundTag props = new CompoundTag();
            props.putString("type", pair[0]);
            CompoundTag tag = new CompoundTag();
            tag.putString("Name", FBContent.BLOCK_FRAMED_VERTICAL_STAIRS.getId().toString());
            tag.put("Properties", props);
            BlockState state = NbtUtils.readBlockState(tag);
            check(helper, state.getValue(PropertyHolder.STAIRS_TYPE).getSerializedName(), pair[1], "type read from " + pair[0]);
        }
        helper.succeed();
    }

    private static int cooldown(FramedHopperBlockEntity hopper)
    {
        return hopper.saveWithoutMetadata().getInt(FramedHopperBlockEntity.COOLDOWN_NBT_KEY);
    }

    private static <T> void check(GameTestHelper helper, T actual, T expected, String name)
    {
        if (!actual.equals(expected))
        {
            helper.fail("Expected " + name + " to be " + expected + " but was " + actual);
        }
    }



    private static final class CountingTank extends FramedTankBlockEntity
    {
        private int notifications = 0;

        private CountingTank(BlockPos pos)
        {
            super(pos, FBContent.BLOCK_FRAMED_TANK.get().defaultBlockState());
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

        private TankFluidHandler getFluidHandlerModifiable()
        {
            return (TankFluidHandler) getFluidHandler();
        }
    }

    private static <T extends net.fabricmc.fabric.api.transfer.v1.storage.TransferVariant<?>> long simulateInsert(net.fabricmc.fabric.api.transfer.v1.storage.Storage<T> storage, T variant, long amount, Transaction outer)
    {
        try (Transaction tx = outer != null ? outer.openNested() : Transaction.openOuter())
        {
            return storage.insert(variant, amount, tx);
        }
    }
}
