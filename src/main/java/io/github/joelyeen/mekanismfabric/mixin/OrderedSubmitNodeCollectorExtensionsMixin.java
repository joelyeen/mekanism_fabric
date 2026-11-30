package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.inject.ISubmitNodeCollectorExtension;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;

/** Makes OrderedSubmitNodeCollector really implement the injected interface; Loom only injects it at compile time. */
@Mixin(OrderedSubmitNodeCollector.class)
public interface OrderedSubmitNodeCollectorExtensionsMixin extends ISubmitNodeCollectorExtension {
}
