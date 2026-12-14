package xfacthd.framedblocks.platform.model;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import org.slf4j.Logger;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Material handling for the renderer API of Fabric API 0.77 (fabric-renderer-api-v1 1.2.1).
 * <p>
 * That API generation has per sprite layer material properties ({@code blendMode(int, BlendMode)},
 * {@code disableAo(int, boolean)}, ...), can only <b>disable</b> ambient occlusion (there is no way to force it on)
 * and {@link RenderMaterial} exposes no getters apart from {@link RenderMaterial#spriteDepth()}. This class therefore
 * provides:
 * <ul>
 *     <li>the forward table of all materials used by the mod, indexed by blend mode, ambient occlusion and emissivity</li>
 *     <li>a reverse table from material instance to its properties, built by enumerating every combination of the
 *     single-layer properties through the active renderer's {@link MaterialFinder}. Indigo and Indium intern their
 *     materials (one instance per property combination), the reverse lookup is therefore exact for every material a
 *     model obtains from the finder. Unknown materials (renderers which don't intern materials, sprite depth > 1)
 *     are treated as the standard material</li>
 * </ul>
 * Built lazily on first use, at which point the renderer is guaranteed to be registered
 */
final class RendererMaterials
{
    private static final Logger LOGGER = LogUtils.getLogger();
    static final int AO_FALSE = 0;
    static final int AO_DEFAULT = 1;
    private static final int AO_MODES = 2;

    static final int FLAG_BLEND_MASK = 0b111;
    static final int FLAG_NO_COLOR_INDEX = 1 << 3;
    static final int FLAG_NO_DIFFUSE = 1 << 4;
    static final int FLAG_NO_AO = 1 << 5;
    static final int FLAG_EMISSIVE = 1 << 6;
    private static final int FLAG_COMBINATIONS = 1 << 7;

    private static final BlendMode[] BLEND_MODES = BlendMode.values();
    private static volatile Tables tables = null;
    private static volatile boolean unknownMaterialLogged = false;

    /**
     * {@return true if a renderer implementing the Fabric Rendering API is active} Without one (i.e. Sodium without
     * Indium), models are only ever rendered through their vanilla methods
     */
    static boolean hasRenderer()
    {
        return RendererAccess.INSTANCE.hasRenderer();
    }

    /**
     * {@return the material with the given blend mode ordinal, ambient occlusion mode and emissivity} Diffuse shading
     * and the color index are left enabled, the emitter disables diffuse shading for quads without shade on its own
     */
    static RenderMaterial get(int blendMode, int ambientOcclusion, boolean emissive)
    {
        return tables().forward[index(blendMode, ambientOcclusion, emissive)];
    }

    /**
     * {@return the property flags of the given material, see the {@code FLAG_*} constants}
     */
    static int flags(RenderMaterial material)
    {
        Integer flags = tables().reverse.get(material);
        if (flags == null)
        {
            if (!unknownMaterialLogged)
            {
                unknownMaterialLogged = true;
                LOGGER.warn(
                        "Encountered a render material ({}) which can't be resolved through the active renderer's material finder, " +
                        "it is treated as the standard material", material
                );
            }
            return 0;
        }
        return flags;
    }

    static BlendMode blendMode(int flags)
    {
        return BLEND_MODES[flags & FLAG_BLEND_MASK];
    }

    private static int index(int blendMode, int ambientOcclusion, boolean emissive)
    {
        return ((blendMode * AO_MODES) + ambientOcclusion) * 2 + (emissive ? 1 : 0);
    }

    private static Tables tables()
    {
        Tables tables = RendererMaterials.tables;
        if (tables == null)
        {
            synchronized (RendererMaterials.class)
            {
                tables = RendererMaterials.tables;
                if (tables == null)
                {
                    tables = build();
                    RendererMaterials.tables = tables;
                }
            }
        }
        return tables;
    }

    private static Tables build()
    {
        Renderer renderer = RendererAccess.INSTANCE.getRenderer();
        if (renderer == null)
        {
            throw new IllegalStateException("No renderer implementing the Fabric Rendering API is present");
        }
        MaterialFinder finder = renderer.materialFinder();

        RenderMaterial[] forward = new RenderMaterial[BLEND_MODES.length * AO_MODES * 2];
        for (BlendMode blendMode : BLEND_MODES)
        {
            for (int ao = 0; ao < AO_MODES; ao++)
            {
                for (int emissive = 0; emissive < 2; emissive++)
                {
                    forward[index(blendMode.ordinal(), ao, emissive == 1)] = finder.clear()
                            .blendMode(0, blendMode)
                            .disableAo(0, ao == AO_FALSE)
                            .emissive(0, emissive == 1)
                            .disableDiffuse(0, false)
                            .disableColorIndex(0, false)
                            .find();
                }
            }
        }

        Map<RenderMaterial, Integer> reverse = new IdentityHashMap<>();
        for (int flags = 0; flags < FLAG_COMBINATIONS; flags++)
        {
            int blend = flags & FLAG_BLEND_MASK;
            if (blend >= BLEND_MODES.length) continue;

            RenderMaterial material = finder.clear()
                    .blendMode(0, BLEND_MODES[blend])
                    .disableColorIndex(0, (flags & FLAG_NO_COLOR_INDEX) != 0)
                    .disableDiffuse(0, (flags & FLAG_NO_DIFFUSE) != 0)
                    .disableAo(0, (flags & FLAG_NO_AO) != 0)
                    .emissive(0, (flags & FLAG_EMISSIVE) != 0)
                    .find();
            // Keep the first (lowest) flag set if a renderer maps several combinations to the same instance
            reverse.putIfAbsent(material, flags);
        }
        return new Tables(forward, reverse);
    }

    private record Tables(RenderMaterial[] forward, Map<RenderMaterial, Integer> reverse) { }

    private RendererMaterials() { }
}
