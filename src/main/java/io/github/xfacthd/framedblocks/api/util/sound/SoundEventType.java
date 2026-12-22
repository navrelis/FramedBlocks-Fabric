package io.github.xfacthd.framedblocks.api.util.sound;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import org.jspecify.annotations.Nullable;

import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

public enum SoundEventType implements StringRepresentable
{
    BREAK(BlockSoundSet::breakSound),
    STEP(BlockSoundSet::stepSound),
    PLACE(BlockSoundSet::placeSound),
    HIT(BlockSoundSet::hitSound),
    FALL(BlockSoundSet::fallSound),
    ;

    public static final Codec<SoundEventType> CODEC = StringRepresentable.fromEnum(SoundEventType::values);

    private final String name = toString().toLowerCase(Locale.ROOT);
    private final Function<BlockSoundSet, Optional<Holder<SoundEvent>>> eventResolver;

    SoundEventType(Function<BlockSoundSet, Optional<Holder<SoundEvent>>> eventResolver)
    {
        this.eventResolver = eventResolver;
    }

    @Nullable
    public Holder<SoundEvent> resolve(BlockSoundSet type)
    {
        return eventResolver.apply(type).orElse(null);
    }

    @Override
    public String getSerializedName()
    {
        return name;
    }
}
