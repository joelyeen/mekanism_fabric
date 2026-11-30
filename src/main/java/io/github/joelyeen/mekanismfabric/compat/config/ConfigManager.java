package io.github.joelyeen.mekanismfabric.compat.config;

import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.storage.LevelResource;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loads and saves config files, and posts the load events. */
public final class ConfigManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("Mekanism/Config");
    private static final List<ModConfig> CONFIGS = new CopyOnWriteArrayList<>();
    private static volatile @Nullable Path serverConfigDir;

    private ConfigManager() {
    }

    /** Hooks per world configs to the server lifecycle. Call once from the common entrypoint. */
    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            serverConfigDir = server.getWorldPath(LevelResource.ROOT).resolve("serverconfig");
            for (ModConfig config : CONFIGS) {
                if (isPerWorld(config)) {
                    load(config);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            for (ModConfig config : CONFIGS) {
                if (isPerWorld(config) && config.getSpec().isLoaded()) {
                    config.getSpec().setLoaded(false);
                    CompatBootstrap.MOD_BUS.post(new ModConfigEvent.Unloading(config));
                    for (ModConfigSpec.ConfigValue<?> entry : config.getSpec().entries) {
                        entry.reset();
                    }
                }
            }
            serverConfigDir = null;
        });
    }

    private static boolean isPerWorld(ModConfig config) {
        return config.getType() == ModConfig.Type.SERVER || config.getType() == ModConfig.Type.SYNCED || config.getType() == ModConfig.Type.LOCAL;
    }

    static void register(ModConfig config) {
        config.getSpec().attach(config);
        CONFIGS.add(config);
        boolean clientConfigOnServer = config.getType() == ModConfig.Type.CLIENT && FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
        if (!isPerWorld(config) && !clientConfigOnServer) {
            load(config);
        }
    }

    private static void load(ModConfig config) {
        Path path = config.path(serverConfigDir);
        if (path == null) {
            return;
        }
        ModConfigSpec spec = config.getSpec();
        boolean corrected = false;
        Map<List<String>, Object> raw = Map.of();
        if (Files.exists(path)) {
            try {
                raw = Toml.read(Files.readAllLines(path, StandardCharsets.UTF_8));
            } catch (IOException e) {
                LOGGER.error("Failed to read config {}, using defaults", path, e);
                corrected = true;
            }
        } else {
            corrected = true;
        }
        for (ModConfigSpec.ConfigValue<?> entry : spec.entries) {
            Object value = raw.get(entry.path);
            if (!entry.accept(value)) {
                if (value != null) {
                    LOGGER.warn("Invalid value for {} in {}, resetting it to the default", String.join(".", entry.path), path.getFileName());
                }
                corrected = true;
            }
        }
        boolean wasLoaded = spec.isLoaded();
        spec.setLoaded(true);
        if (corrected) {
            write(config, path);
        }
        CompatBootstrap.MOD_BUS.post(wasLoaded ? new ModConfigEvent.Reloading(config) : new ModConfigEvent.Loading(config));
    }

    static void save(ModConfig config) {
        Path path = config.path(serverConfigDir);
        if (path != null) {
            write(config, path);
        }
    }

    private static synchronized void write(ModConfig config, Path path) {
        List<String> lines = new ArrayList<>();
        List<String> table = List.of();
        for (ModConfigSpec.ConfigValue<?> entry : config.getSpec().entries) {
            List<String> entryTable = entry.path.subList(0, entry.path.size() - 1);
            if (!entryTable.equals(table)) {
                if (!lines.isEmpty()) {
                    lines.add("");
                }
                if (!entryTable.isEmpty()) {
                    lines.add("[" + String.join(".", entryTable) + "]");
                }
                table = entryTable;
            }
            for (String commentLine : entry.comment) {
                lines.add("\t#" + commentLine);
            }
            if (entry.rangeDescription != null) {
                lines.add("\t#Range: " + entry.rangeDescription);
            }
            lines.add("\t#Default: " + Toml.format(entry.getDefault()));
            lines.add("\t" + entry.path.getLast() + " = " + Toml.format(entry.rawValue()));
            lines.add("");
        }
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException("Failed to write config " + path, e);
        }
    }
}
