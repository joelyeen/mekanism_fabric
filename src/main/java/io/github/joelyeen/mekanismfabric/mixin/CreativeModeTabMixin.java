package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.events.BuildCreativeModeTabContentsEvent;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link BuildCreativeModeTabContentsEvent} once a tab has built its contents. */
@Mixin(CreativeModeTab.class)
public abstract class CreativeModeTabMixin {

    @Inject(method = "buildContents", at = @At("TAIL"))
    private void mekanism$afterBuildContents(CreativeModeTab.ItemDisplayParameters parameters, CallbackInfo ci) {
        CreativeModeTab self = (CreativeModeTab) (Object) this;
        BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(self).ifPresent(key ->
              CompatBootstrap.MOD_BUS.post(new BuildCreativeModeTabContentsEvent(self, key, parameters)));
    }
}
