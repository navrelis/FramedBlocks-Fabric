package io.github.xfacthd.framedblocks.gametest.clienttest;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Attaches the log capture as early as possible so that warnings emitted during mod loading are recorded too
 */
public final class ClientTestPreLaunch implements PreLaunchEntrypoint
{
    @Override
    public void onPreLaunch()
    {
        if (ClientTestConfig.isEnabled())
        {
            LogCapture.attach();
            mute();
        }
    }

    /**
     * Writes master volume 0 into the options file before the game reads it, so that no sound is ever played
     */
    private static void mute()
    {
        Path options = FabricLoader.getInstance().getGameDir().resolve("options.txt");
        try
        {
            List<String> lines = new ArrayList<>(Files.exists(options) ? Files.readAllLines(options) : List.of());
            lines.removeIf(line -> line.startsWith("soundCategory_master:"));
            lines.add("soundCategory_master:0.0");
            Files.write(options, lines);
        }
        catch (IOException e)
        {
            throw new UncheckedIOException("Failed to mute the client test", e);
        }
    }
}
