package io.github.joelyeen.mekanismfabric.compat.util;

import com.mojang.serialization.Codec;
import java.util.function.Supplier;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

public final class SavedDataTypes {

    private SavedDataTypes() {
    }

    /**
     * NeoForge lets a {@link SavedDataType} be created without a data fix type. Vanilla needs one, so this uses a command storage
     * one: it only matters when data written by an older game version is loaded, and Mekanism's data is plain codec output.
     */
    public static <T extends SavedData> SavedDataType<T> create(Identifier id, Supplier<T> constructor, Codec<T> codec) {
        return new SavedDataType<>(id, constructor, codec, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    }
}
