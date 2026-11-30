package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.MainEntityModels;
import io.github.joelyeen.mekanismfabric.compat.client.inject.IEntityRenderStateExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies {@code EntityRenderState#overrideModelPartVisibility}: models are set up and drawn here (deferred), so after {@code Model#setupAnim} the
 * named root parts of the entity renderer's own model are hidden, and restored once the model has been drawn (the model instance is shared).
 */
@Mixin(ModelFeatureRenderer.class)
public abstract class ModelPartVisibilityMixin {

    @Unique
    private final List<ModelPart> mekanism$hiddenParts = new ArrayList<>();
    @Unique
    private final List<Boolean> mekanism$previous = new ArrayList<>();

    @Inject(method = "prepareModel(Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$Submit;)V",
          at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/Model;setupAnim(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
    private void mekanism$hideParts(ModelFeatureRenderer.Submit<?> submit, CallbackInfo ci) {
        mekanism$hiddenParts.clear();
        mekanism$previous.clear();
        if (!(submit.state() instanceof IEntityRenderStateExtension ext)) {
            return;
        }
        Map<String, Boolean> overrides = ext.getModelPartVisibilityOverrides();
        Model<?> model = submit.model();
        if (overrides.isEmpty() || !MainEntityModels.isMain(model)) {
            return;
        }
        ModelPart root = model.root();
        for (Map.Entry<String, Boolean> entry : overrides.entrySet()) {
            if (root.hasChild(entry.getKey())) {
                ModelPart part = root.getChild(entry.getKey());
                mekanism$hiddenParts.add(part);
                mekanism$previous.add(part.visible);
                part.visible = entry.getValue();
            }
        }
    }

    @Inject(method = "prepareModel(Lnet/minecraft/client/renderer/feature/ModelFeatureRenderer$Submit;)V", at = @At("RETURN"))
    private void mekanism$restoreParts(ModelFeatureRenderer.Submit<?> submit, CallbackInfo ci) {
        for (int i = 0; i < mekanism$hiddenParts.size(); i++) {
            mekanism$hiddenParts.get(i).visible = mekanism$previous.get(i);
        }
        mekanism$hiddenParts.clear();
        mekanism$previous.clear();
    }
}
