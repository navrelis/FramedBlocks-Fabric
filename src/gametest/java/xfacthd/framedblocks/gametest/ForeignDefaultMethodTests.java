package xfacthd.framedblocks.gametest;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.common.block.IFramedDoubleBlock;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ForeignDefaultMethodTests implements FabricGameTest
{
    /**
     * Other mods inject interfaces with default methods into vanilla classes: Porting Lib (bundled with Create) adds
     * BlockExtensions with a default hidesNeighborFace() to Block, Forge layers add IForgeBlock. A class inheriting two
     * unrelated defaults with the same signature and no concrete implementation in its superclass chain crashes with an
     * IncompatibleClassChangeError ("Conflicting default methods") or AbstractMethodError. Therefore every IFramedBlock
     * default with a name Forge's IForgeBlock also uses must resolve to a class instead of an interface default.
     */
    private static final List<String> FORGE_BLOCK_DEFAULTS = List.of(
            "getAppearance",
            "getLightEmission",
            "getSoundType",
            "getFriction",
            "getExplosionResistance",
            "isFlammable",
            "getFlammability",
            "getFireSpreadSpeed",
            "isFireSource",
            "addRunningEffects",
            "addLandingEffects",
            "hidesNeighborFace",
            "onBlockStateChange",
            "getMapColor",
            "getBeaconColorMultiplier",
            "shouldDisplayFluidOverlay",
            "canEntityDestroy",
            "isLadder",
            "makesOpenTrapdoorAboveClimbable"
    );

    @GameTest(template = EMPTY_STRUCTURE)
    public void framedClassesDeclareConcreteForeignDefaults(GameTestHelper helper)
    {
        List<Method> refs = new ArrayList<>();
        for (String name : FORGE_BLOCK_DEFAULTS)
        {
            List<Method> found = Arrays.stream(IFramedBlock.class.getMethods())
                    .filter(m -> m.getName().equals(name) && m.isDefault())
                    .toList();
            if (found.size() != 1)
            {
                throw new IllegalStateException("Expected exactly one IFramedBlock default named " + name + ", found " + found.size());
            }
            refs.add(found.get(0));
        }
        List<String> doubleOverrides = Arrays.stream(IFramedDoubleBlock.class.getDeclaredMethods())
                .filter(m -> m.isDefault() && !Modifier.isStatic(m.getModifiers()) && FORGE_BLOCK_DEFAULTS.contains(m.getName()))
                .map(Method::getName)
                .toList();
        if (doubleOverrides.isEmpty())
        {
            throw new IllegalStateException("IFramedDoubleBlock overrides none of the checked hooks, the double block check is ineffective");
        }

        List<String> offenders = new ArrayList<>();
        int checked = 0;
        for (Block block : BuiltInRegistries.BLOCK)
        {
            if (!(block instanceof IFramedBlock))
            {
                continue;
            }
            checked++;

            Class<?> clazz = block.getClass();
            String name = BuiltInRegistries.BLOCK.getKey(block) + " (" + clazz.getName() + ")";
            for (Method ref : refs)
            {
                Method method = resolve(clazz, ref);
                if (method != null && method.getDeclaringClass().isInterface())
                {
                    offenders.add(name + ": " + ref.getName() + "() is only a default of " + method.getDeclaringClass().getSimpleName());
                }

                // Double blocks must keep their own hooks instead of inheriting an IFramedBlock-only override
                if (block instanceof IFramedDoubleBlock && doubleOverrides.contains(ref.getName()) &&
                        method != null && !method.getDeclaringClass().isInterface() &&
                        !Arrays.asList(method.getDeclaringClass().getInterfaces()).contains(IFramedDoubleBlock.class))
                {
                    offenders.add(
                            name + ": " + ref.getName() + "() is declared by " + method.getDeclaringClass().getSimpleName() +
                            " which doesn't implement IFramedDoubleBlock directly"
                    );
                }
            }
        }

        if (checked == 0)
        {
            throw new IllegalStateException("No framed blocks registered");
        }
        if (!offenders.isEmpty())
        {
            throw new IllegalStateException(
                    "Missing concrete overrides of methods that are also defined as defaults by other mods:\n" + String.join("\n", offenders)
            );
        }
        helper.succeed();
    }

    private static Method resolve(Class<?> clazz, Method ref)
    {
        try
        {
            return clazz.getMethod(ref.getName(), ref.getParameterTypes());
        }
        catch (NoSuchMethodException ignored)
        {
            return null;
        }
    }
}
