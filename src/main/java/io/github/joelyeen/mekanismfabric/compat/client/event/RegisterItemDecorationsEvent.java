package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import io.github.joelyeen.mekanismfabric.compat.client.IItemDecorator;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.ItemLike;

public class RegisterItemDecorationsEvent extends Event implements IModBusEvent {

    public record Entry(ItemLike item, IItemDecorator decorator) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(ItemLike item, IItemDecorator decorator) {
        entries.add(new Entry(item, decorator));
    }

    public List<Entry> entries() {
        return entries;
    }
}
