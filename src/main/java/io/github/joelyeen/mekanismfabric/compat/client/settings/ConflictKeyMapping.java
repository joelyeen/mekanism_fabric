package io.github.joelyeen.mekanismfabric.compat.client.settings;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;

/** A {@link KeyMapping} with NeoForge's conflict context and modifier. The context is only used for activity checks here. */
public class ConflictKeyMapping extends KeyMapping implements io.github.joelyeen.mekanismfabric.compat.client.inject.IKeyMappingExtension {

    private final IKeyConflictContext conflictContext;
    private final KeyModifier modifier;

    public ConflictKeyMapping(String name, IKeyConflictContext conflictContext, KeyModifier modifier, InputConstants.Key key, KeyMapping.Category category) {
        super(name, key.getType(), key.getValue(), category);
        this.conflictContext = conflictContext;
        this.modifier = modifier;
    }

    @Override
    public IKeyConflictContext getKeyConflictContext() {
        return conflictContext;
    }

    @Override
    public KeyModifier getKeyModifier() {
        return modifier;
    }

    @Override
    public boolean isConflictContextAndModifierActive() {
        return conflictContext.isActive() && modifier.isActive(conflictContext);
    }
}
