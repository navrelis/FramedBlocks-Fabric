package xfacthd.framedblocks.common.data.property;

import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.List;
import java.util.Optional;

/**
 * Reads the values {@code top_corner} and {@code bottom_corner} that older worlds saved for vertical stairs as
 * {@code top_both} and {@code bottom_both}
 */
public final class StairsTypeProperty extends EnumProperty<StairsType>
{
    private StairsTypeProperty(String name)
    {
        super(name, StairsType.class, List.of(StairsType.values()));
    }

    public static StairsTypeProperty create(String name)
    {
        return new StairsTypeProperty(name);
    }

    @Override
    public Optional<StairsType> getValue(String name)
    {
        return switch (name)
        {
            case "top_corner" -> Optional.of(StairsType.TOP_BOTH);
            case "bottom_corner" -> Optional.of(StairsType.BOTTOM_BOTH);
            default -> super.getValue(name);
        };
    }
}
