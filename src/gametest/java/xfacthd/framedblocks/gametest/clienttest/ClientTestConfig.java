package xfacthd.framedblocks.gametest.clienttest;

import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class ClientTestConfig
{
    public static final String PROPERTY = "framedblocks.clienttest";
    public static final String WORLD_NAME = "fb_clienttest";
    public static final String WATCHDOG_PROPERTY = "framedblocks.clienttest.watchdog.ms";
    public static final int WATCHDOG_EXIT_CODE = 2;
    public static final int FAIL_EXIT_CODE = 1;
    public static final int FRAME_SAMPLES = 300;

    public static boolean isEnabled()
    {
        return Boolean.getBoolean(PROPERTY);
    }

    /**
     * @return whether to also run the meshing and frame time benchmarks, which check nothing about correctness
     */
    public static boolean isPerf()
    {
        return Boolean.getBoolean("framedblocks.clienttest.perf");
    }

    public static boolean saveShowcaseVariants()
    {
        return Boolean.getBoolean(SHOWCASE_VARIANTS_PROPERTY);
    }

    /**
     * @return the names of the showcase shots to take, empty to take all of them
     */
    public static List<String> showcaseOnly()
    {
        String value = System.getProperty(SHOWCASE_ONLY_PROPERTY, "").trim();
        if (value.isEmpty())
        {
            return List.of();
        }
        return Arrays.stream(value.split(",")).map(String::trim).filter(name -> !name.isEmpty()).toList();
    }

    public static long watchdogMillis()
    {
        return Long.getLong(WATCHDOG_PROPERTY, 10 * 60 * 1000L);
    }

    public static Path outputDir()
    {
        return FabricLoader.getInstance().getGameDir().resolve("clienttest");
    }



    private ClientTestConfig() { }
}
