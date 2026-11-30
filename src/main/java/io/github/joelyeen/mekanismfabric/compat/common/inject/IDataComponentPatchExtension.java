package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import org.jspecify.annotations.Nullable;

/** Injected into {@code DataComponentPatch}. */
public interface IDataComponentPatchExtension {

    /** {@return every component type the patch adds or removes} */
    default Set<DataComponentType<?>> keySet() {
        DataComponentPatch.SplitResult split = ((DataComponentPatch) this).split();
        Set<DataComponentType<?>> keys = new HashSet<>(split.added().keySet());
        keys.addAll(split.removed());
        return keys;
    }

    /** {@return the value the patch adds for the type, or null if it doesn't add one} */
    @Nullable
    default <T> T getPatch(DataComponentType<T> type) {
        return ((DataComponentPatch) this).split().added().get(type);
    }
}
