package io.github.joelyeen.mekanismfabric.compat.client.submit;

import net.minecraft.resources.Identifier;

/** Names a phase of the level renderer where custom submits may be queued. */
public record RenderPhaseKey<T>(Identifier id) {
}
