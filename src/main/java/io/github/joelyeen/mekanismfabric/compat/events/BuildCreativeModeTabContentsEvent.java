package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Posted on the mod bus for every creative tab after its contents are built (from {@code CreativeModeTabMixin}). */
public class BuildCreativeModeTabContentsEvent extends Event implements CreativeModeTab.Output {

    private final CreativeModeTab tab;
    private final ResourceKey<CreativeModeTab> tabKey;
    private final CreativeModeTab.ItemDisplayParameters parameters;

    public BuildCreativeModeTabContentsEvent(CreativeModeTab tab, ResourceKey<CreativeModeTab> tabKey, CreativeModeTab.ItemDisplayParameters parameters) {
        this.tab = tab;
        this.tabKey = tabKey;
        this.parameters = parameters;
    }

    public CreativeModeTab getTab() {
        return tab;
    }

    public ResourceKey<CreativeModeTab> getTabKey() {
        return tabKey;
    }

    public CreativeModeTab.ItemDisplayParameters getParameters() {
        return parameters;
    }

    @Override
    public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) {
        if (visibility != CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY) {
            tab.getDisplayItems().add(stack);
        }
        if (visibility != CreativeModeTab.TabVisibility.PARENT_TAB_ONLY) {
            tab.getSearchTabDisplayItems().add(stack);
        }
    }
}
