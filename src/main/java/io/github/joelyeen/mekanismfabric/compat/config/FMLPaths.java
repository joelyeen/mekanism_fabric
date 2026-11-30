package io.github.joelyeen.mekanismfabric.compat.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

public enum FMLPaths {
    GAMEDIR,
    MODSDIR,
    CONFIGDIR;

    public Path get() {
        FabricLoader loader = FabricLoader.getInstance();
        return switch (this) {
            case GAMEDIR -> loader.getGameDir();
            case MODSDIR -> loader.getGameDir().resolve("mods");
            case CONFIGDIR -> loader.getConfigDir();
        };
    }

    /** Creates the directory (and parents) if needed and returns it. A relative path is resolved against the game directory. */
    public static Path getOrCreateGameRelativePath(Path path) {
        Path resolved = path.isAbsolute() ? path : GAMEDIR.get().resolve(path);
        try {
            Files.createDirectories(resolved);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return resolved;
    }
}
