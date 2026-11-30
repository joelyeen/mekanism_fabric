package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.client.event.InputEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link InputEvent.MouseScrollingEvent} (used for shift+scroll item mode changes). */
@Mixin(MouseHandler.class)
public abstract class MouseScrollMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void mekanism$scroll(long window, double xOffset, double yOffset, CallbackInfo ci) {
        if (Minecraft.getInstance().gui.screen() == null && Minecraft.getInstance().player != null) {
            InputEvent.MouseScrollingEvent event = NeoForge.EVENT_BUS.post(new InputEvent.MouseScrollingEvent(xOffset, yOffset));
            if (event.isCanceled()) {
                ci.cancel();
            }
        }
    }
}
