package io.github.xfacthd.framedblocks.gametest.util;

import io.github.xfacthd.framedblocks.common.config.ServerConfig;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInfo;
import net.minecraft.gametest.framework.GameTestListener;
import net.minecraft.gametest.framework.GameTestRunner;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Temporary overrides of server config values for the duration of individual game tests. The old game test API offered
 * per-batch setup and teardown hooks for this, the 1.21.5+ API has none, so the override is reference counted and
 * released by a listener which is attached to the test that requested it.
 * <p>
 * The backing fields in {@link ServerConfig} are set by reflection because the main code offers no override
 */
public final class ConfigOverrides
{
    private static final Field INTANGIBILITY_FIELD = findField(ServerConfig.class, "enableIntangibility");
    private static final Field TEST_INFO_FIELD = findField(GameTestHelper.class, "testInfo");
    private static int intangibilityUsers = 0;
    private static boolean intangibilityOriginal = false;

    /**
     * Forces the intangibility feature to be enabled until the given test has finished
     */
    public static void enableIntangibilityDuringTest(GameTestHelper helper)
    {
        if (intangibilityUsers++ == 0)
        {
            intangibilityOriginal = getBoolean(INTANGIBILITY_FIELD);
            setBoolean(INTANGIBILITY_FIELD, true);
        }

        AtomicBoolean released = new AtomicBoolean();
        Runnable release = () ->
        {
            if (released.compareAndSet(false, true) && --intangibilityUsers == 0)
            {
                setBoolean(INTANGIBILITY_FIELD, intangibilityOriginal);
            }
        };
        getTestInfo(helper).addListener(new GameTestListener()
        {
            @Override
            public void testStructureLoaded(GameTestInfo info) { }

            @Override
            public void testPassed(GameTestInfo info, GameTestRunner runner)
            {
                release.run();
            }

            @Override
            public void testFailed(GameTestInfo info, GameTestRunner runner)
            {
                release.run();
            }

            @Override
            public void testAddedForRerun(GameTestInfo oldInfo, GameTestInfo newInfo, GameTestRunner runner) { }
        });
    }

    private static GameTestInfo getTestInfo(GameTestHelper helper)
    {
        try
        {
            return (GameTestInfo) TEST_INFO_FIELD.get(helper);
        }
        catch (IllegalAccessException e)
        {
            throw new IllegalStateException("Failed to access the test info of the game test helper", e);
        }
    }

    private static boolean getBoolean(Field field)
    {
        try
        {
            return field.getBoolean(null);
        }
        catch (IllegalAccessException e)
        {
            throw new IllegalStateException("Failed to read " + field, e);
        }
    }

    private static void setBoolean(Field field, boolean value)
    {
        try
        {
            field.setBoolean(null, value);
        }
        catch (IllegalAccessException e)
        {
            throw new IllegalStateException("Failed to write " + field, e);
        }
    }

    private static Field findField(Class<?> owner, String name)
    {
        try
        {
            Field field = owner.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        }
        catch (ReflectiveOperationException e)
        {
            throw new IllegalStateException("Field " + name + " not found in " + owner.getName(), e);
        }
    }

    private ConfigOverrides() { }
}
