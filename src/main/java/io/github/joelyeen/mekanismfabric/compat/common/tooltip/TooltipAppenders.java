package io.github.joelyeen.mekanismfabric.compat.common.tooltip;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

/**
 * Holds the appenders registered through {@code RegisterTooltipAppendersEvent} and applies them from the
 * {@code ItemStackTooltipMixin}. Appenders registered "before" something are shown ahead of vanilla's component tooltips,
 * ones registered "after" something behind them. Order between registered appenders follows their anchors.
 */
public final class TooltipAppenders {

    public enum Position {
        BEFORE, AFTER, BEFORE_ALL, AFTER_ALL
    }

    public record Entry(DataComponentType<?> type, @Nullable DataComponentType<?> anchor, Position position, TooltipAppender appender) {
    }

    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static List<Entry> head = List.of();
    private static List<Entry> tail = List.of();

    private TooltipAppenders() {
    }

    public static synchronized void register(Entry entry) {
        ENTRIES.removeIf(existing -> existing.type() == entry.type());
        ENTRIES.add(entry);
        resolve();
    }

    private static void resolve() {
        head = order(Position.BEFORE_ALL, Position.BEFORE, true);
        tail = order(Position.AFTER_ALL, Position.AFTER, false);
    }

    /** Roots (the "all" entries and entries anchored to a vanilla component) first, then every anchored entry next to its anchor. */
    private static List<Entry> order(Position all, Position relative, boolean before) {
        List<Entry> result = new ArrayList<>();
        List<Entry> pending = new ArrayList<>();
        for (Entry entry : ENTRIES) {
            if (entry.position() == all) {
                result.add(entry);
            } else if (entry.position() == relative) {
                pending.add(entry);
            }
        }
        int guard = pending.size() * pending.size() + 1;
        while (!pending.isEmpty() && guard-- > 0) {
            for (int i = 0; i < pending.size(); i++) {
                Entry entry = pending.get(i);
                int anchorIndex = indexOfType(result, entry.anchor());
                if (anchorIndex != -1) {
                    result.add(before ? anchorIndex : anchorIndex + 1, entry);
                    pending.remove(i--);
                } else if (!isRegistered(pending, entry.anchor())) {
                    //Anchored to something that is not one of ours (a vanilla component), so it is simply a root
                    result.add(entry);
                    pending.remove(i--);
                }
            }
        }
        result.addAll(pending);
        return List.copyOf(result);
    }

    private static int indexOfType(List<Entry> list, @Nullable DataComponentType<?> type) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).type() == type) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isRegistered(List<Entry> list, @Nullable DataComponentType<?> type) {
        return indexOfType(list, type) != -1;
    }

    public static void appendFirst(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag,
          Consumer<Component> builder) {
        for (Entry entry : head) {
            entry.appender().addToTooltip(stack, context, display, player, flag, builder);
        }
    }

    public static void appendLast(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag,
          Consumer<Component> builder) {
        for (Entry entry : tail) {
            entry.appender().addToTooltip(stack, context, display, player, flag, builder);
        }
    }
}
