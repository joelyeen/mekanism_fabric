package io.github.joelyeen.mekanismfabric.compat.common.tooltip;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jspecify.annotations.Nullable;

/** Stand-in for NeoForge's {@code TooltipAppender}: adds lines for one data component to an item tooltip. */
@FunctionalInterface
public interface TooltipAppender {

    void addToTooltip(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> builder);
}
