package io.github.joelyeen.mekanismfabric.compat.client.renderstate;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import com.google.common.reflect.TypeToken;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/** Registers modifiers that run while an entity render state is extracted. Not wired yet. */
public class RegisterRenderStateModifiersEvent extends Event implements IModBusEvent {

    public record Entry(TypeToken<?> rendererType, BiConsumer<?, ?> modifier) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public <R, E, S> void registerEntityModifier(TypeToken<R> rendererType, BiConsumer<E, S> modifier) {
        entries.add(new Entry(rendererType, modifier));
    }

    public List<Entry> entries() {
        return entries;
    }
}
