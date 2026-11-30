package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import io.github.joelyeen.mekanismfabric.compat.client.gui.GuiLayer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public class RegisterGuiLayersEvent extends Event implements IModBusEvent {

    public enum Position {BELOW_ALL, ABOVE_ALL, BELOW, ABOVE}

    public record Entry(Position position, @Nullable Identifier other, Identifier id, GuiLayer layer) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void registerBelowAll(Identifier id, GuiLayer layer) {
        entries.add(new Entry(Position.BELOW_ALL, null, id, layer));
    }

    public void registerAboveAll(Identifier id, GuiLayer layer) {
        entries.add(new Entry(Position.ABOVE_ALL, null, id, layer));
    }

    public void registerBelow(Identifier other, Identifier id, GuiLayer layer) {
        entries.add(new Entry(Position.BELOW, other, id, layer));
    }

    public void registerAbove(Identifier other, Identifier id, GuiLayer layer) {
        entries.add(new Entry(Position.ABOVE, other, id, layer));
    }

    public List<Entry> entries() {
        return entries;
    }
}
