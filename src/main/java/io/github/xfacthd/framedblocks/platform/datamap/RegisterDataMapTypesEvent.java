package io.github.xfacthd.framedblocks.platform.datamap;

import java.util.ArrayList;
import java.util.List;

/**
 * Stand-in for NeoForge's {@code RegisterDataMapTypesEvent}, dispatched through
 * {@link io.github.xfacthd.framedblocks.platform.event.ModEvents} by {@link DataMapSetup}
 * <p>
 * Owner: N-C2
 */
public final class RegisterDataMapTypesEvent
{
    private final List<DataMapType<?, ?>> types = new ArrayList<>();

    public void register(DataMapType<?, ?> type)
    {
        types.add(type);
    }

    public List<DataMapType<?, ?>> getTypes()
    {
        return types;
    }
}
