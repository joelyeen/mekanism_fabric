package io.github.joelyeen.mekanismfabric.compat.config;

import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** A config file that belongs to a mod. */
public final class ModConfig {

    public enum Type {
        /** Shared settings, loaded on both sides. */
        COMMON,
        /** Settings only for the client. */
        CLIENT,
        /** Settings stored per world, loaded when a server starts. */
        SERVER,
        /** Like {@link #SERVER}, but also meant to be synced to clients. Syncing is not implemented here. */
        SYNCED,
        /** Like {@link #SERVER}, but never synced to clients. */
        LOCAL,
        /** Settings needed very early, loaded like common ones. */
        STARTUP
    }

    private final String modId;
    private final Type type;
    private final ModConfigSpec spec;
    private final String fileName;

    ModConfig(String modId, Type type, ModConfigSpec spec, String fileName) {
        this.modId = modId;
        this.type = type;
        this.spec = spec;
        this.fileName = fileName;
    }

    public String getModId() {
        return modId;
    }

    public Type getType() {
        return type;
    }

    public ModConfigSpec getSpec() {
        return spec;
    }

    public String getFileName() {
        return fileName;
    }

    /** {@return the path of the file, or null for a per world config that is not loaded} */
    Path path(Path serverConfigDir) {
        return type == Type.SERVER || type == Type.SYNCED || type == Type.LOCAL ? (serverConfigDir == null ? null : serverConfigDir.resolve(fileName)) : FabricLoader.getInstance().getConfigDir().resolve(fileName);
    }
}
