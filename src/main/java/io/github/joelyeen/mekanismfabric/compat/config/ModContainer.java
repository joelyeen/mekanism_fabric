package io.github.joelyeen.mekanismfabric.compat.config;

/** Stand-in for NeoForge's mod container, which is where a mod registers its config files. */
public final class ModContainer {

    /** The part of NeoForge's mod info that Mekanism reads. */
    public static final class ModInfo {

        private final String modId;

        private ModInfo(String modId) {
            this.modId = modId;
        }

        public io.github.joelyeen.mekanismfabric.compat.fml.ArtifactVersion getVersion() {
            String version = net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(modId).map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("0.0.0");
            return new io.github.joelyeen.mekanismfabric.compat.fml.ArtifactVersion(version);
        }
    }

    public ModInfo getModInfo() {
        return new ModInfo(modId);
    }

    private final String modId;

    public ModContainer(String modId) {
        this.modId = modId;
    }

    public String getModId() {
        return modId;
    }

    public ModConfig registerConfig(ModConfig.Type type, ModConfigSpec spec, String fileName) {
        ModConfig config = new ModConfig(modId, type, spec, fileName);
        ConfigManager.register(config);
        return config;
    }

    private final java.util.Map<Class<?>, java.util.function.Supplier<?>> extensionPoints = new java.util.HashMap<>();

    /** Extension points are only stored; Mod Menu integration would read them. */
    public <T> void registerExtensionPoint(Class<T> point, T extension) {
        extensionPoints.put(point, () -> extension);
    }

    public <T> void registerExtensionPoint(Class<T> point, java.util.function.Supplier<? extends T> extension) {
        extensionPoints.put(point, extension);
    }
}
