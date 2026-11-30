package io.github.joelyeen.mekanismfabric.compat.client.model;

import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;

/** Context keys NeoForge adds for model baking. Nothing reads these in this port yet. */
public final class NeoForgeModelProperties {

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final ContextKey<Map<String, Boolean>> PART_VISIBILITY = new ContextKey(Identifier.fromNamespaceAndPath("neoforge", "part_visibility"));

    private NeoForgeModelProperties() {
    }
}
