package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.resources.model.sprite.AtlasManager.AtlasConfig;

public class RegisterTextureAtlasesEvent extends Event implements IModBusEvent {

    private final List<AtlasConfig> atlases = new ArrayList<>();

    public void register(AtlasConfig config) {
        atlases.add(config);
    }

    public List<AtlasConfig> atlases() {
        return atlases;
    }
}
