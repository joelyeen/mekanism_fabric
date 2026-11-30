package io.github.joelyeen.mekanismfabric.compat.client.recipebook;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

public interface RecipeDisplayResultTooltipExtractor {

    @FunctionalInterface
    interface TooltipLines<T> {

        List<Component> get(T stack, Item.TooltipContext context, Player player, TooltipFlag flag);
    }

    static <T> RecipeDisplayResultTooltipExtractor forStack(Object factory, TooltipLines<T> tooltips) {
        return new RecipeDisplayResultTooltipExtractor() {
        };
    }
}
