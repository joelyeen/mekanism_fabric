package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.Optional;
import net.minecraft.util.Util;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Injected into {@code Level}. */
public interface ILevelExtension {

    /** {@return the holder for the key from this level's registries} */
    default <T> Optional<Holder.Reference<T>> holder(ResourceKey<T> key) {
        return ((Level) this).registryAccess().holder(key);
    }

    /** {@return a readable name for the dimension} */
    default Component getDescription() {
        return Component.translatable(Util.makeDescriptionId("dimension", ((Level) this).dimension().identifier()));
    }
}
