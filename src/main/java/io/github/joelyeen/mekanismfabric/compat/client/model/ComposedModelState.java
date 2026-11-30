package io.github.joelyeen.mekanismfabric.compat.client.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.block.dispatch.ModelState;

/** Combination of two model states, as NeoForge's ComposedModelState. */
public record ComposedModelState(ModelState first, Transformation extra) implements ModelState {

    @Override
    public Transformation transformation() {
        return first.transformation().compose(extra);
    }
}
