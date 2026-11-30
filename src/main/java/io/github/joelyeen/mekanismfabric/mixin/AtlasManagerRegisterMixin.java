package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.ClientEventBridge;
import io.github.joelyeen.mekanismfabric.compat.client.event.TextureAtlasStitchedEvent;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * RegisterTextureAtlasesEvent: the constructor iterates the static KNOWN_ATLASES list; we iterate a copy with the mod atlases.
 * TextureAtlasStitchedEvent: posted for every atlas after each reload has uploaded the stitched sprites.
 */
@Mixin(AtlasManager.class)
public abstract class AtlasManagerRegisterMixin {

    @Redirect(method = "<init>(Lnet/minecraft/client/renderer/texture/TextureManager;I)V",
          at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private Iterator<AtlasManager.AtlasConfig> mekanism$modAtlases(List<AtlasManager.AtlasConfig> vanilla) {
        return ClientEventBridge.withModAtlases(vanilla).iterator();
    }

    @Inject(method = "updateSpriteMaps(Lnet/minecraft/client/resources/model/sprite/AtlasManager$PendingStitchResults;)V", at = @At("TAIL"))
    private void mekanism$stitched(CallbackInfo ci) {
        //Handler omits the (non-public) PendingStitchResults argument, which Mixin allows
        ((AtlasManager) (Object) this).forEach((id, atlas) -> CompatBootstrap.MOD_BUS.post(new TextureAtlasStitchedEvent(atlas)));
    }
}
