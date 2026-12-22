package io.github.xfacthd.framedblocks.gametest.util;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.event.registry.DynamicRegistrySetupCallback;
import net.fabricmc.fabric.api.event.registry.DynamicRegistryView;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Replacement for the {@code @GameTestGenerator} of the pre-1.21.5 game test API: Fabric's game test API only registers
 * annotated methods, one test instance per method. Tests which have to be generated at startup (one test per block type)
 * are registered here instead, in the same way Fabric does it: the test function goes into the static
 * {@link Registries#TEST_FUNCTION} registry during mod initialization and the {@link FunctionGameTestInstance} into the
 * dynamic {@link Registries#TEST_INSTANCE} registry right before the dynamic registries are loaded.
 * <p>
 * The ids of the generated tests are in the namespace of the game test mod and use the lowercase name of the suite and
 * the name of the generated test, e.g. {@code framedblocks_fabric_gametest:beacontinttests.test_framed_cube}
 */
public final class GeneratedTests
{
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FABRIC_GAMETEST_PROPERTY = "fabric-api.gametest";
    private static final Identifier DEFAULT_ENVIRONMENT = Identifier.withDefaultNamespace("default");
    private static final Identifier DEFAULT_STRUCTURE = Identifier.fromNamespaceAndPath("fabric-gametest-api-v1", "empty");
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static boolean registered = false;

    /**
     * Describes one generated test, mirrors the values of {@code net.fabricmc.fabric.api.gametest.v1.GameTest}
     */
    public record Entry(Identifier id, Identifier structure, int maxTicks, int setupTicks, boolean required, Consumer<GameTestHelper> function)
    {
        public Entry(Identifier id, Identifier structure, int maxTicks, boolean required, Consumer<GameTestHelper> function)
        {
            this(id, structure, maxTicks, 0, required, function);
        }

        public Entry(Identifier id, int maxTicks, boolean required, Consumer<GameTestHelper> function)
        {
            this(id, DEFAULT_STRUCTURE, maxTicks, 0, required, function);
        }
    }

    /**
     * Creates the id of a generated test in the namespace of the test mod
     */
    public static Identifier id(String modId, String testName)
    {
        return Identifier.fromNamespaceAndPath(modId, testName.toLowerCase(Locale.ROOT));
    }

    /**
     * Registers the given generated tests. Must be called from the main entrypoint of the game test mod, before the
     * built-in registries are frozen
     */
    public static void register(List<Entry> entries)
    {
        if (!FabricLoader.getInstance().isDevelopmentEnvironment() && System.getProperty(FABRIC_GAMETEST_PROPERTY) == null)
        {
            // Same condition as Fabric's own registration of annotated tests
            return;
        }

        for (Entry entry : entries)
        {
            Registry.register(BuiltInRegistries.TEST_FUNCTION, entry.id(), entry.function());
        }
        ENTRIES.addAll(entries);

        if (!registered)
        {
            registered = true;
            DynamicRegistrySetupCallback.EVENT.register(GeneratedTests::registerInstances);
        }
    }

    private static void registerInstances(DynamicRegistryView view)
    {
        // The test instance registry is only part of the loading layer of the game test server and of the singleplayer
        // world loading, other layers do not contain it
        Registry<GameTestInstance> instances = view.<GameTestInstance>getOptional(Registries.TEST_INSTANCE).orElse(null);
        Registry<TestEnvironmentDefinition<?>> environments = view.<TestEnvironmentDefinition<?>>getOptional(Registries.TEST_ENVIRONMENT).orElse(null);
        if (instances == null || environments == null)
        {
            return;
        }

        // The environment entries are loaded after this callback, the registration lookup hands out a reference holder
        // that is bound once the entry gets loaded
        if (!(environments instanceof MappedRegistry<TestEnvironmentDefinition<?>> mappedEnvironments))
        {
            throw new IllegalStateException("Unexpected test environment registry type: " + environments.getClass());
        }
        HolderGetter<TestEnvironmentDefinition<?>> environmentLookup = mappedEnvironments.createRegistrationLookup();
        Holder<TestEnvironmentDefinition<?>> defaultEnvironment = environmentLookup.getOrThrow(
                ResourceKey.create(Registries.TEST_ENVIRONMENT, DEFAULT_ENVIRONMENT)
        );

        for (Entry entry : ENTRIES)
        {
            ResourceKey<Consumer<GameTestHelper>> functionKey = ResourceKey.create(Registries.TEST_FUNCTION, entry.id());
            TestData<Holder<TestEnvironmentDefinition<?>>> data = new TestData<>(
                    defaultEnvironment,
                    Level.OVERWORLD,
                    entry.structure(),
                    entry.maxTicks(),
                    entry.setupTicks(),
                    entry.required(),
                    Rotation.NONE,
                    false,
                    1,
                    1,
                    false,
                    0
            );
            if (instances.containsKey(entry.id()))
            {
                continue;
            }
            Registry.register(instances, entry.id(), new FunctionGameTestInstance(functionKey, data));
        }
        LOGGER.debug("Registered {} generated game tests", ENTRIES.size());
    }

    private GeneratedTests() { }
}
