package io.github.xfacthd.framedblocks.gametest;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import io.github.xfacthd.framedblocks.gametest.cmdtests.SpecialTestCommand;
import io.github.xfacthd.framedblocks.gametest.cmdtests.tests.ChunkBanTest;
import io.github.xfacthd.framedblocks.gametest.selftest.SelfTest;
import io.github.xfacthd.framedblocks.gametest.tests.BeaconTintTests;
import io.github.xfacthd.framedblocks.gametest.tests.IntangibilityTests;
import io.github.xfacthd.framedblocks.gametest.util.GeneratedTests;

import java.util.ArrayList;
import java.util.List;

public final class FramedBlocksTestMod implements ModInitializer
{
    public static final String MOD_ID = "framedblocks_fabric_gametest";

    @Override
    public void onInitialize()
    {
        // Fabric only registers annotated test methods, the per-block-type tests are generated and registered here
        List<GeneratedTests.Entry> generated = new ArrayList<>();
        generated.addAll(BeaconTintTests.generateTests(MOD_ID));
        generated.addAll(IntangibilityTests.generateTests(MOD_ID));
        GeneratedTests.register(generated);

        ServerLifecycleEvents.SERVER_STARTED.register(SelfTest::onServerStarted);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SelfTest.onFirstPlayerJoin(server));

        CommandRegistrationCallback.EVENT.register(SpecialTestCommand::registerCommands);
        ServerTickEvents.START_LEVEL_TICK.register(ChunkBanTest::onLevelTick);
    }
}
