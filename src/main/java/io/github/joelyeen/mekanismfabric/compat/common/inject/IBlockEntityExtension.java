package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.model.data.ModelData;
import net.minecraft.network.Connection;
import net.minecraft.world.level.storage.ValueInput;

/** Injected into {@code BlockEntity}. The defaults are placeholders until the load/sync hooks are written. */
public interface IBlockEntityExtension {

    default void onLoad() {
    }

    default void onChunkUnloaded() {
    }

    default void handleUpdateTag(ValueInput input) {
        //Matches NeoForge: by default the update tag is just the regular save data
        if (this instanceof net.minecraft.world.level.block.entity.BlockEntity blockEntity) {
            blockEntity.loadWithComponents(input);
        }
    }

    default void onDataPacket(Connection connection, ValueInput input) {
        handleUpdateTag(input);
    }

    default ModelData getModelData() {
        return ModelData.EMPTY;
    }

    /** Asks the renderer to refresh. Does nothing until the client rendering port exists. */
    default void requestModelDataUpdate() {
    }
}
