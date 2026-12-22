package io.github.xfacthd.framedblocks.gametest;

import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import io.github.xfacthd.framedblocks.gametest.cmdtests.SpecialTestCommand;
import io.github.xfacthd.framedblocks.platform.Platform;

public class TestCommandTests
{
    @GameTest(maxTicks = 100)
    public void commandRegistered(GameTestHelper helper)
    {
        CommandNode<?> root = getDispatcherRoot(helper).getChild(SpecialTestCommand.ROOT_NAME);
        helper.assertTrue(root != null, "Command '/" + SpecialTestCommand.ROOT_NAME + "' is not registered");

        assertChild(helper, root, "skippredicates", "errors");
        assertChild(helper, root, "skippredicates", "consistency");
        assertChild(helper, root, "skippredicates", "redundancy");
        assertChild(helper, root, "recipecollision");
        assertChild(helper, root, "chunkban", "confirm", "state");
        assertChild(helper, root, "stateinfo");

        boolean modelPerf = root.getChild("modelperf") != null;
        helper.assertTrue(
                modelPerf == Platform.isClient(),
                "Subcommand 'modelperf' must be registered only in a client environment, registered: " + modelPerf
        );

        helper.succeed();
    }

    private static CommandNode<?> getDispatcherRoot(GameTestHelper helper)
    {
        try
        {
            var field = net.minecraft.commands.CommandBox.class.getDeclaredField("dispatcher");
            field.setAccessible(true);
            var dispatcher = (com.mojang.brigadier.CommandDispatcher<?>) field.get(helper.getLevel().getServer().getCommands().parseBox());
            return dispatcher.getRoot();
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException(e);
        }
    }


    private static void assertChild(GameTestHelper helper, CommandNode<?> node, String... path)
    {
        CommandNode<?> current = node;
        for (String name : path)
        {
            current = current.getChild(name);
            helper.assertTrue(current != null, "Missing command node '" + name + "' in path " + String.join(" ", path));
        }
    }
}
