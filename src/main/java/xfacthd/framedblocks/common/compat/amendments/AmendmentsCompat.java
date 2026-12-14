package xfacthd.framedblocks.common.compat.amendments;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.platform.model.ModelBridge;

public final class AmendmentsCompat
{
    private static final String MOD_ID = "amendments";
    private static boolean loaded = false;

    public static void init()
    {
        // Amendments has no build for Minecraft 1.20.5/1.20.6, the integration stays inactive
    }

    public static boolean isLoaded()
    {
        return loaded;
    }

    public static boolean canSurviveHanging(LevelReader level, BlockPos pos)
    {
        return false;
    }

    public static final class Client
    {
        public static final ModelResourceLocation HANGING_MODEL_LOCATION = ModelBridge.standalone(
                Utils.rl(MOD_ID, "block/hanging_flower_pot_rope")
        );



        private Client() { }
    }



    private AmendmentsCompat() { }
}
