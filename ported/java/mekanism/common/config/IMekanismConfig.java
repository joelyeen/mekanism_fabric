package mekanism.common.config;

import mekanism.common.config.value.CachedValue;
import io.github.joelyeen.mekanismfabric.compat.config.ModConfig;
import io.github.joelyeen.mekanismfabric.compat.config.ModConfigSpec;

public interface IMekanismConfig {

    String getFileName();

    String getTranslation();

    ModConfigSpec getConfigSpec();

    default boolean isLoaded() {
        return getConfigSpec().isLoaded();
    }

    ModConfig.Type getConfigType();

    void save();

    void clearCache(boolean unloading);

    void addCachedValue(CachedValue<?> configValue);
}