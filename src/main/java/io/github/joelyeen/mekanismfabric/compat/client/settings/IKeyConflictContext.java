package io.github.joelyeen.mekanismfabric.compat.client.settings;

/** Mirrors NeoForge's key conflict context: decides when a key mapping is active and which mappings it may share a key with. */
public interface IKeyConflictContext {

    boolean isActive();

    boolean conflicts(IKeyConflictContext other);
}
