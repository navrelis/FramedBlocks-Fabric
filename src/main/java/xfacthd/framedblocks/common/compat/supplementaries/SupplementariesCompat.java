package xfacthd.framedblocks.common.compat.supplementaries;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;

public final class SupplementariesCompat
{
    public static final ResourceLocation HANGING_MODEL_LOCATION = new ResourceLocation("supplementaries", "block/hanging_flower_pot_rope");
    private static boolean loaded = false;

    // Supplementaries has no Fabric build for Minecraft 1.19.3, the integration stays inactive
    public static void init() { }

    public static boolean isLoaded()
    {
        return false;
    }

    public static boolean canSurviveHanging(LevelReader level, BlockPos pos)
    {
        return false;
    }



    private SupplementariesCompat() { }
}
