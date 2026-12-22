package io.github.xfacthd.framedblocks.gametest;

import net.minecraft.network.chat.Component;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.common.blockentity.special.PoweredFramingSawBlockEntity;
import io.github.xfacthd.framedblocks.common.capability.energy.EntityAwareEnergyHandler;
import io.github.xfacthd.framedblocks.common.config.ServerConfig;
import io.github.xfacthd.framedblocks.platform.transfer.Transaction;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import team.reborn.energy.api.EnergyStorage;

import java.util.Objects;

/**
 * Team Reborn Energy integration of the Powered Framing Saw: side rules and transaction semantics of the adapter and of
 * the energy buffer behind it. The saw adds energy on its own while ticking in development environments, all checks on
 * a real saw therefore run synchronously within the test method
 */
public class EnergyTests
{
    @GameTest
    public void sawEnergyExposedExceptOnTop(GameTestHelper helper)
    {
        PoweredFramingSawBlockEntity saw = placeSaw(helper);
        BlockPos pos = saw.getBlockPos();

        for (Direction side : Direction.values())
        {
            EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), pos, side);
            if (side == Direction.UP)
            {
                helper.assertTrue(storage == null, Component.literal("Energy storage present on top side"));
            }
            else
            {
                helper.assertTrue(storage != null, Component.literal("Energy storage missing on side " + side));
            }
        }
        helper.assertTrue(EnergyStorage.SIDED.find(helper.getLevel(), pos, null) != null, Component.literal("Energy storage missing for null side"));

        EnergyStorage storage = lookup(helper, saw);
        helper.assertTrue(storage.supportsInsertion(), Component.literal("Storage does not support insertion"));
        helper.assertFalse(storage.supportsExtraction(), Component.literal("Storage supports extraction"));
        check(helper, storage.getCapacity(), (long) saw.getEnergyCapacity(), "capacity");

        helper.succeed();
    }

    @GameTest
    public void sawEnergyInsertCommit(GameTestHelper helper)
    {
        PoweredFramingSawBlockEntity saw = placeSaw(helper);
        EntityAwareEnergyHandler internal = internal(saw);
        int maxReceive = internal.getMaxReceive();
        helper.assertTrue(maxReceive > 1 && internal.getCapacity() >= 3 * maxReceive, Component.literal("Unexpected default energy configuration"));
        int half = maxReceive / 2;
        EnergyStorage storage = lookup(helper, saw);

        try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            check(helper, storage.insert(Long.MAX_VALUE, tx), (long) maxReceive, "first inserted amount");
            check(helper, storage.insert(half, tx), (long) half, "second inserted amount");
            check(helper, storage.getAmount(), (long) (maxReceive + half), "amount while transaction is open");
            tx.commit();
        }
        check(helper, internal.getAmountAsInt(), maxReceive + half, "stored energy after commit");
        check(helper, storage.getAmount(), (long) (maxReceive + half), "adapter amount after commit");

        internal.setEnergySilently(internal.getCapacity() - 1);
        try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            check(helper, storage.insert(Long.MAX_VALUE, tx), 1L, "inserted amount near capacity");
            check(helper, storage.insert(Long.MAX_VALUE, tx), 0L, "inserted amount at capacity");
            tx.commit();
        }
        check(helper, internal.getAmountAsInt(), internal.getCapacity(), "stored energy at capacity");

        helper.succeed();
    }

    @GameTest
    public void energyHandlerNotifiesOnlyOnFinalCommit(GameTestHelper helper)
    {
        int[] notifications = { 0 };
        EntityAwareEnergyHandler internal = new EntityAwareEnergyHandler(1000, 100, 0, () -> notifications[0]++);

        try (Transaction tx = Transaction.openRoot())
        {
            internal.insert(100, tx);
            check(helper, notifications[0], 0, "notifications while transaction is open");
            tx.commit();
        }
        check(helper, notifications[0], 1, "notifications after commit");
        check(helper, internal.getAmountAsInt(), 100, "stored energy after commit");

        try (Transaction tx = Transaction.openRoot())
        {
            internal.insert(100, tx);
            internal.insert(100, tx);
            tx.commit();
        }
        check(helper, notifications[0], 2, "notifications after commit with two inserts");
        check(helper, internal.getAmountAsInt(), 300, "stored energy after commit with two inserts");

        try (Transaction tx = Transaction.openRoot())
        {
            internal.insert(100, tx);
            tx.abort();
        }
        check(helper, notifications[0], 2, "notifications after abort");
        check(helper, internal.getAmountAsInt(), 300, "stored energy after abort");

        try (Transaction outer = Transaction.openRoot())
        {
            try (Transaction nested = Transaction.open(outer))
            {
                internal.insert(100, nested);
                nested.commit();
            }
            check(helper, notifications[0], 2, "notifications after nested commit");
            outer.abort();
        }
        check(helper, notifications[0], 2, "notifications after nested commit in aborted outer");
        check(helper, internal.getAmountAsInt(), 300, "stored energy after nested commit in aborted outer");

        notifications[0] = 0;
        internal.setEnergySilently(1000);
        try (Transaction tx = Transaction.openRoot())
        {
            check(helper, internal.insert(100, tx), 0, "inserted amount into full storage");
            tx.commit();
        }
        check(helper, notifications[0], 0, "notifications after inserting into full storage");

        // Internal consumption bypasses transactions and notifies right away
        internal.extractEnergyInternal(300);
        check(helper, notifications[0], 1, "notifications after internal consumption");
        check(helper, internal.getAmountAsInt(), 700, "stored energy after internal consumption");

        helper.succeed();
    }

    @GameTest
    public void sawEnergyInsertAbort(GameTestHelper helper)
    {
        PoweredFramingSawBlockEntity saw = placeSaw(helper);
        EntityAwareEnergyHandler internal = internal(saw);
        EnergyStorage storage = lookup(helper, saw);

        try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            check(helper, storage.insert(Long.MAX_VALUE, tx), (long) internal.getMaxReceive(), "inserted amount");
            tx.abort();
        }
        check(helper, internal.getAmountAsInt(), 0, "stored energy after abort");
        check(helper, storage.getAmount(), 0L, "adapter amount after abort");

        helper.succeed();
    }

    @GameTest
    public void sawEnergyNestedTransactions(GameTestHelper helper)
    {
        PoweredFramingSawBlockEntity saw = placeSaw(helper);
        EntityAwareEnergyHandler internal = internal(saw);
        int maxReceive = internal.getMaxReceive();
        EnergyStorage storage = lookup(helper, saw);

        try (var outer = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            try (var nested = outer.openNested())
            {
                check(helper, storage.insert(maxReceive, nested), (long) maxReceive, "inserted amount");
                nested.commit();
            }
            outer.abort();
        }
        check(helper, internal.getAmountAsInt(), 0, "stored energy after nested commit in aborted outer");

        try (var outer = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            storage.insert(maxReceive, outer);
            try (var nested = outer.openNested())
            {
                storage.insert(maxReceive, nested);
                nested.abort();
            }
            check(helper, storage.getAmount(), (long) maxReceive, "amount after nested abort");
            outer.commit();
        }
        check(helper, internal.getAmountAsInt(), maxReceive, "stored energy after nested abort in committed outer");

        // Two adapters of the same saw in one transaction roll back together
        try (var outer = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            EnergyStorage other = lookup(helper, saw);
            storage.insert(maxReceive, outer);
            other.insert(maxReceive, outer);
            check(helper, internal.getAmountAsInt(), 3 * maxReceive, "stored energy with two adapters in one transaction");
            outer.abort();
        }
        check(helper, internal.getAmountAsInt(), maxReceive, "stored energy after abort with two adapters");

        helper.succeed();
    }

    @GameTest
    public void sawEnergyExtractionReturnsNothing(GameTestHelper helper)
    {
        PoweredFramingSawBlockEntity saw = placeSaw(helper);
        EntityAwareEnergyHandler internal = internal(saw);
        internal.setEnergySilently(internal.getMaxReceive());
        EnergyStorage storage = lookup(helper, saw);

        try (var tx = net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter())
        {
            check(helper, storage.extract(Long.MAX_VALUE, tx), 0L, "extracted amount");
            tx.commit();
        }
        check(helper, internal.getAmountAsInt(), internal.getMaxReceive(), "stored energy after extraction");

        helper.succeed();
    }

    @GameTest
    public void sawDoesNotRequireEnergyByDefault(GameTestHelper helper)
    {
        PoweredFramingSawBlockEntity saw = placeSaw(helper);
        helper.assertFalse(ServerConfig.VIEW.doesPoweredSawRequireEnergy(), Component.literal("poweredSawRequiresEnergy is true by default"));
        check(helper, saw.getEnergy(), saw.getEnergyCapacity(), "displayed energy of a saw without energy");
        helper.succeed();
    }

    private static PoweredFramingSawBlockEntity placeSaw(GameTestHelper helper)
    {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos, FBContent.BLOCK_POWERED_FRAMING_SAW.value().defaultBlockState());
        PoweredFramingSawBlockEntity saw = helper.getBlockEntity(pos, PoweredFramingSawBlockEntity.class);
        internal(saw).setEnergySilently(0);
        return saw;
    }

    private static EntityAwareEnergyHandler internal(PoweredFramingSawBlockEntity saw)
    {
        return (EntityAwareEnergyHandler) saw.getEnergyStorage();
    }

    private static EnergyStorage lookup(GameTestHelper helper, PoweredFramingSawBlockEntity saw)
    {
        EnergyStorage storage = EnergyStorage.SIDED.find(helper.getLevel(), saw.getBlockPos(), Direction.NORTH);
        if (storage == null)
        {
            helper.fail(Component.literal("Energy storage lookup returned null"));
            throw new IllegalStateException();
        }
        return storage;
    }

    private static <T> void check(GameTestHelper helper, T actual, T expected, String name)
    {
        if (!Objects.equals(actual, expected))
        {
            helper.fail(Component.literal("Expected " + name + " to be " + expected + " but was " + actual));
        }
    }
}
