package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.event.EntityRenderersEvent;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Serves layers registered through the compat {@code RegisterLayerDefinitions} event, whatever Fabric's own registry offers. */
@Mixin(EntityModelSet.class)
public abstract class EntityModelSetMixin {

    @Inject(method = "bakeLayer(Lnet/minecraft/client/model/geom/ModelLayerLocation;)Lnet/minecraft/client/model/geom/ModelPart;", at = @At("HEAD"), cancellable = true)
    private void mekanism$bakeCompatLayer(ModelLayerLocation layer, CallbackInfoReturnable<ModelPart> cir) {
        Supplier<LayerDefinition> supplier = EntityRenderersEvent.LayerDefinitions.all().get(layer);
        if (supplier != null) {
            cir.setReturnValue(supplier.get().bakeRoot());
        }
    }
}
