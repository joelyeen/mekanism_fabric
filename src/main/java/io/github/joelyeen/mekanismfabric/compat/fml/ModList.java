package io.github.joelyeen.mekanismfabric.compat.fml;

import io.github.joelyeen.mekanismfabric.compat.fml.scan.ModFileScanData;
import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import io.github.joelyeen.mekanismfabric.compat.config.ModContainer;

public final class ModList {

    private static final ModList INSTANCE = new ModList();

    private ModList() {
    }

    public static ModList get() {
        return INSTANCE;
    }

    public boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    /** {@return the Fabric container of the mod, if loaded} */
    public Optional<ModContainer> getModContainerById(String modId) {
        return FabricLoader.getInstance().getModContainer(modId).map(container -> new ModContainer(modId));
    }

    /** {@return the scan data of this mod, gathered once from its class files} */
    public synchronized List<ModFileScanData> getAllScanData() {
        if (scanData == null) {
            List<ModFileScanData> found = new java.util.ArrayList<>();
            for (net.fabricmc.loader.api.ModContainer container : FabricLoader.getInstance().getAllMods()) {
                net.fabricmc.loader.api.metadata.ModMetadata metadata = container.getMetadata();
                if (metadata.getId().equals("mekanism") || metadata.containsCustomValue("mekanism:scan")) {
                    found.add(ModFileScanData.scan(container));
                }
            }
            scanData = List.copyOf(found);
        }
        return scanData;
    }

    private List<ModFileScanData> scanData;
}
