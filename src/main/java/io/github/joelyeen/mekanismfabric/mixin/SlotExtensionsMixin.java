package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.ISlotExtension;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Implements the injected slot extension, including the empty-slot icon that NeoForge lets a slot override. */
@Mixin(Slot.class)
public abstract class SlotExtensionsMixin implements ISlotExtension {

    @Unique
    @Nullable
    private Identifier mekanism$background;

    @Override
    public void setBackground(Identifier icon) {
        this.mekanism$background = icon;
    }

    @Inject(method = "getNoItemIcon", at = @At("HEAD"), cancellable = true)
    private void mekanism$background(CallbackInfoReturnable<Identifier> cir) {
        if (mekanism$background != null) {
            cir.setReturnValue(mekanism$background);
        }
    }
}
