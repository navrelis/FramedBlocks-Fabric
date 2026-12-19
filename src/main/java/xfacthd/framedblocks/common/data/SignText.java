package xfacthd.framedblocks.common.data;

import net.minecraft.server.level.ServerPlayer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.*;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * One side of a framed sign. Stands in for vanilla's {@code SignText}, which only exists since 1.20 where signs have
 * two sides. The serialized form is the same
 */
public final class SignText
{
    private static final Codec<List<Component>> LINES_CODEC =
            Codec.STRING.<Component>xmap(Component.Serializer::fromJson, Component.Serializer::toJson).listOf();
    public static final Codec<SignText> DIRECT_CODEC = RecordCodecBuilder.create(inst -> inst.group(
            LINES_CODEC.fieldOf("messages").forGetter(text -> List.of(text.messages)),
            LINES_CODEC.optionalFieldOf("filtered_messages").forGetter(SignText::filteredIfDifferent),
            Codec.STRING.xmap(name -> DyeColor.byName(name, DyeColor.BLACK), DyeColor::getName).fieldOf("color").orElse(DyeColor.BLACK).forGetter(text -> text.color),
            Codec.BOOL.fieldOf("has_glowing_text").orElse(false).forGetter(text -> text.glowing)
    ).apply(inst, SignText::load));

    private final Component[] messages;
    private final Component[] filteredMessages;
    private final DyeColor color;
    private final boolean glowing;
    private FormattedCharSequence[] renderMessages;
    private boolean renderMessagesFiltered;

    public SignText()
    {
        this(emptyLines(), emptyLines(), DyeColor.BLACK, false);
    }

    private SignText(Component[] messages, Component[] filteredMessages, DyeColor color, boolean glowing)
    {
        this.messages = messages;
        this.filteredMessages = filteredMessages;
        this.color = color;
        this.glowing = glowing;
    }

    private static Component[] emptyLines()
    {
        return new Component[] { CommonComponents.EMPTY, CommonComponents.EMPTY, CommonComponents.EMPTY, CommonComponents.EMPTY };
    }

    private static SignText load(List<Component> messages, Optional<List<Component>> filtered, DyeColor color, boolean glowing)
    {
        Component[] lines = emptyLines();
        Component[] filteredLines = emptyLines();
        List<Component> filteredSource = filtered.orElse(messages);
        for (int i = 0; i < 4; i++)
        {
            if (i < messages.size())
            {
                lines[i] = messages.get(i);
            }
            if (i < filteredSource.size())
            {
                filteredLines[i] = filteredSource.get(i);
            }
        }
        return new SignText(lines, filteredLines, color, glowing);
    }

    private Optional<List<Component>> filteredIfDifferent()
    {
        return Arrays.equals(messages, filteredMessages) ? Optional.empty() : Optional.of(List.of(filteredMessages));
    }

    public Component getMessage(int line, boolean filtered)
    {
        return getMessages(filtered)[line];
    }

    public Component[] getMessages(boolean filtered)
    {
        return filtered ? filteredMessages : messages;
    }

    public SignText setMessage(int line, Component message)
    {
        return setMessage(line, message, message);
    }

    public SignText setMessage(int line, Component message, Component filtered)
    {
        Component[] lines = messages.clone();
        Component[] filteredLines = filteredMessages.clone();
        lines[line] = message;
        filteredLines[line] = filtered;
        return new SignText(lines, filteredLines, color, glowing);
    }

    public DyeColor getColor()
    {
        return color;
    }

    public SignText setColor(DyeColor color)
    {
        return color == this.color ? this : new SignText(messages, filteredMessages, color, glowing);
    }

    public boolean hasGlowingText()
    {
        return glowing;
    }

    public SignText setHasGlowingText(boolean glowing)
    {
        return glowing == this.glowing ? this : new SignText(messages, filteredMessages, color, glowing);
    }

    public FormattedCharSequence[] getRenderMessages(boolean filtered, Function<Component, FormattedCharSequence> converter)
    {
        if (renderMessages == null || renderMessagesFiltered != filtered)
        {
            renderMessagesFiltered = filtered;
            renderMessages = Arrays.stream(getMessages(filtered)).map(converter).toArray(FormattedCharSequence[]::new);
        }
        return renderMessages;
    }

    public boolean hasAnyClickCommands(Player player)
    {
        for (Component line : getMessages((player instanceof ServerPlayer sp && sp.isTextFilteringEnabled())))
        {
            ClickEvent event = line.getStyle().getClickEvent();
            if (event != null && event.getAction() == ClickEvent.Action.RUN_COMMAND)
            {
                return true;
            }
        }
        return false;
    }
}
