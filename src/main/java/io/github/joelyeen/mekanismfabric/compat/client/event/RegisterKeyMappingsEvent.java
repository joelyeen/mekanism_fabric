package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.KeyMapping;

public class RegisterKeyMappingsEvent extends Event implements IModBusEvent {

    private final List<KeyMapping> mappings = new ArrayList<>();

    public void register(KeyMapping mapping) {
        mappings.add(mapping);
    }

    /** Categories are registered when created ({@code KeyMapping.Category.register}), so there is nothing to do. */
    public void registerCategory(KeyMapping.Category category) {
    }

    public List<KeyMapping> mappings() {
        return mappings;
    }
}
