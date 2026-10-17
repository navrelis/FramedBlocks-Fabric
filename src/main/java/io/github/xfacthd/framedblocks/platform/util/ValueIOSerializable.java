package io.github.xfacthd.framedblocks.platform.util;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stand-in for NeoForge's {@code ValueIOSerializable}: objects which can write their state to a {@link ValueOutput} and read it back from a {@link ValueInput}
 */
public interface ValueIOSerializable
{
    void serialize(ValueOutput output);

    void deserialize(ValueInput input);
}
