package io.github.joelyeen.mekanismfabric.compat.client.inject;

import io.github.joelyeen.mekanismfabric.compat.client.settings.IKeyConflictContext;
import io.github.joelyeen.mekanismfabric.compat.client.settings.KeyConflictContext;
import io.github.joelyeen.mekanismfabric.compat.client.settings.KeyModifier;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;

/** Injected into {@code KeyMapping}; {@link io.github.joelyeen.mekanismfabric.compat.client.settings.ConflictKeyMapping} overrides the context and modifier. */
public interface IKeyMappingExtension {

    default IKeyConflictContext getKeyConflictContext() {
        return KeyConflictContext.UNIVERSAL;
    }

    default KeyModifier getKeyModifier() {
        return KeyModifier.NONE;
    }

    default InputConstants.Key getKey() {
        return KeyMappingHelper.getBoundKeyOf((KeyMapping) this);
    }

    default boolean isConflictContextAndModifierActive() {
        return getKeyConflictContext().isActive() && getKeyModifier().isActive(getKeyConflictContext());
    }
}
