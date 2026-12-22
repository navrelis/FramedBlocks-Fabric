package io.github.xfacthd.framedblocks.gametest.util;

/**
 * Task of a chain of tasks which are run with a delay of {@link #getDuration()} ticks, see
 * {@link TestUtils#chainTasks(net.minecraft.gametest.framework.GameTestHelper, java.util.List)}
 */
@FunctionalInterface
public interface TestRunnable extends Runnable
{
    default int getDuration()
    {
        return 1;
    }
}
