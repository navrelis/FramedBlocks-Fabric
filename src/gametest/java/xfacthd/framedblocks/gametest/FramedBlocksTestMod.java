package xfacthd.framedblocks.gametest;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.gametest.framework.GameTestRegistry;
import net.minecraft.gametest.framework.GlobalTestReporter;
import xfacthd.framedblocks.gametest.cmdtests.SpecialTestCommand;
import xfacthd.framedblocks.gametest.cmdtests.tests.ChunkBanTest;
import xfacthd.framedblocks.gametest.selftest.SelfTest;
import xfacthd.framedblocks.gametest.util.VerboseLogTestReporter;

import java.util.Set;

public final class FramedBlocksTestMod implements ModInitializer
{
    private static final Set<String> KNOWN_FAILING_TESTS = Set.of(
            "occlusiontests.testbottom_slopeslab_bottomhalftop",
            "occlusiontests.testbottom_slopeslab_tophalfbottom",
            "occlusiontests.testtop_slopeslab_bottomhalftop",
            "occlusiontests.testtop_slopeslab_tophalfbottom",
            "occlusiontests.test_centeredpanel",
            "occlusiontests.test_centeredslab",
            "occlusiontests.test_compoundslopepanel",
            "occlusiontests.test_compoundslopeslab",
            "occlusiontests.test_flatinnerslopepanelcorner_fronthalfnorth",
            "occlusiontests.test_flatinnerslopepanelcorner_fronthalfsouth",
            "occlusiontests.test_flatinnerslopeslabcorner_bottomhalftop",
            "occlusiontests.test_flatinnerslopeslabcorner_tophalfbottom",
            "occlusiontests.test_flatinversedoubleslopepanelcorner",
            "occlusiontests.test_flatinversedoubleslopeslabcorner",
            "occlusiontests.test_flatslopepanelcorner_fronthalfnorth",
            "occlusiontests.test_flatslopepanelcorner_fronthalfsouth",
            "occlusiontests.test_flatslopeslabcorner_bottomhalftop",
            "occlusiontests.test_flatslopeslabcorner_tophalfbottom",
            "occlusiontests.test_horizontalpane",
            "occlusiontests.test_invdoubleslopepanel",
            "occlusiontests.test_invdoubleslopeslab",
            "occlusiontests.test_inversedoublecornerslopepanelwall",
            "occlusiontests.test_inversedoublecornerslopepanel_bottom",
            "occlusiontests.test_inversedoublecornerslopepanel_top",
            "occlusiontests.test_slopepanel_fronthalfnorth",
            "occlusiontests.test_slopepanel_fronthalfsouth",
            "interactiontests.testsigndying"
    );

    private static void skipKnownFailingTests()
    {
        var tests = GameTestRegistry.getAllTestFunctions();
        int total = tests.size();
        tests.removeIf(test -> !test.isRequired() && KNOWN_FAILING_TESTS.contains(test.getTestName()));
        LogUtils.getLogger().info("Skipped {} known failing tests (run them with -Pall_tests=true)", total - tests.size());
    }

    @Override
    public void onInitialize()
    {
        if (Boolean.getBoolean("fabric-api.gametest"))
        {
            // The vanilla reporter only logs the message of a failed test, which hides where the failure originated
            GlobalTestReporter.replaceWith(new VerboseLogTestReporter());
        }

        ServerLifecycleEvents.SERVER_STARTED.register(SelfTest::onServerStarted);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SelfTest.onFirstPlayerJoin(server));

        if (System.getProperty("fabric-api.gametest") != null && !Boolean.getBoolean("framedblocks.alltests"))
        {
            skipKnownFailingTests();
        }

        CommandRegistrationCallback.EVENT.register(SpecialTestCommand::registerCommands);
        ServerTickEvents.START_WORLD_TICK.register(ChunkBanTest::onLevelTick);
    }
}
