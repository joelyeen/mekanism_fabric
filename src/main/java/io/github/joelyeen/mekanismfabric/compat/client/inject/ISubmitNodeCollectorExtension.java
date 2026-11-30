package io.github.joelyeen.mekanismfabric.compat.client.inject;

import io.github.joelyeen.mekanismfabric.compat.client.submit.RenderPhaseKey;

/**
 * Injected into {@code OrderedSubmitNodeCollector}. NeoForge lets mods queue custom submits per render phase;
 * SpecialSubmits maps the phase key onto Fabric's SubmitRenderPhases and calls OrderedSubmitNodeCollector#submitCustom; the node's
 * FeatureRendererType picks the renderer registered through RegisterFeatureRenderersEvent (see ClientEffects).
 */
public interface ISubmitNodeCollectorExtension {

    default void submitSpecial(RenderPhaseKey<?> phase, Object submit) {
        io.github.joelyeen.mekanismfabric.compat.client.effects.SpecialSubmits.submit(this, phase, submit);
    }
}
