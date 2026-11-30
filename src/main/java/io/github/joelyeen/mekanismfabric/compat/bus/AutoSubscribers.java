package io.github.joelyeen.mekanismfabric.compat.bus;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Registers the classes that NeoForge would have found by scanning for {@link EventBusSubscriber}. */
public final class AutoSubscribers {

    private static final Logger LOGGER = LoggerFactory.getLogger("Mekanism/AutoSubscribers");

    private static final List<String> CLASSES = List.of(
          "mekanism.common.world.QueuedRegenLevelData",
          "mekanism.common.lib.transmitter.TransmitterNetworkRegistry",
          "mekanism.common.lib.inventory.personalstorage.PersonalStorageManager",
          "mekanism.common.lib.radiation.PlayerExposure",
          "mekanism.common.lib.radiation.MeltdownLevelData",
          "mekanism.common.lib.multiblock.MultiblockManager"
    );

    private static final List<String> CLIENT_CLASSES = List.of(
          "mekanism.client.ClientRegistration",
          "mekanism.client.MekanismClient",
          "mekanism.client.render.MekanismRenderPipelines",
          "mekanism.client.render.MekanismRenderer",
          "mekanism.client.render.outline.Outlines",
          "mekanism.client.sound.SoundHandler"
    );

    private AutoSubscribers() {
    }

    /** Registers the static event methods of each listed class that exists. Safe to call before the upstream code is wired in. */
    public static void registerAll() {
        registerAll(CLASSES);
    }

    /** Registers the {@code Dist.CLIENT} subscribers. Call before any client event is posted. */
    public static void registerClient() {
        registerAll(CLIENT_CLASSES);
    }

    /** Subscriber classes mix game bus and mod bus events, so they go on both; each bus only dispatches the events posted to it. */
    private static void registerAll(List<String> names) {
        for (String name : names) {
            try {
                Class<?> clazz = Class.forName(name);
                NeoForge.EVENT_BUS.register(clazz);
                io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap.MOD_BUS.register(clazz);
            } catch (ClassNotFoundException e) {
                LOGGER.debug("{} is not part of this build yet", name);
            }
        }
    }
}
