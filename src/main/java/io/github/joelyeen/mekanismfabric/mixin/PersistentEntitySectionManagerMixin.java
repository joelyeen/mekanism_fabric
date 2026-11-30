package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.EntityJoinLevelEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fires {@link EntityJoinLevelEvent} for every entity added to a server level, whether new or loaded from disk. */
@Mixin(PersistentEntitySectionManager.class)
public abstract class PersistentEntitySectionManagerMixin {

    @Inject(method = "addEntity(Lnet/minecraft/world/level/entity/EntityAccess;Z)Z", at = @At("HEAD"), cancellable = true)
    private void mekanism$entityJoin(EntityAccess entityAccess, boolean worldGenSpawned, CallbackInfoReturnable<Boolean> cir) {
        if (entityAccess instanceof Entity entity && NeoForge.EVENT_BUS.post(new EntityJoinLevelEvent(entity, entity.level(), false)).isCanceled()) {
            cir.setReturnValue(false);
        }
    }
}
