package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.common.damagesource.DamageContainer;
import io.github.joelyeen.mekanismfabric.compat.events.LivingDeathEvent;
import io.github.joelyeen.mekanismfabric.compat.events.LivingEvent;
import io.github.joelyeen.mekanismfabric.compat.events.LivingFallEvent;
import io.github.joelyeen.mekanismfabric.compat.events.LivingIncomingDamageEvent;
import java.util.ArrayDeque;
import java.util.Deque;
import io.github.joelyeen.mekanismfabric.compat.events.EntityEventHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Living entity events: death, fall, jump and the damage pipeline ({@link DamageContainer}).
 * <p>
 * The protected damage helpers ({@code getDamageAfterArmorAbsorb}, {@code getDamageAfterMagicAbsorb}, {@code actuallyHurt}) are
 * matched by name only, so they are the first thing to check if the game fails to start after a Minecraft update.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin {

    @Shadow
    protected boolean dead;

    /** One container per active {@code hurtServer} call; a stack because damage can trigger more damage. */
    @Unique
    private final Deque<DamageContainer> mekanism$containers = new ArrayDeque<>();
    @Unique
    private DamageContainer mekanism$reentryContainer;
    @Unique
    private boolean mekanism$fallReentry;

    @Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
    private void mekanism$incomingDamage(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        DamageContainer container;
        if (mekanism$reentryContainer != null) {
            //We were re-invoked with the amount a listener changed, the event has already been handled
            container = mekanism$reentryContainer;
            mekanism$reentryContainer = null;
        } else {
            container = new DamageContainer(source, amount);
            LivingIncomingDamageEvent event = NeoForge.EVENT_BUS.post(new LivingIncomingDamageEvent(self, container));
            if (event.isCanceled()) {
                cir.setReturnValue(false);
                return;
            }
            float newDamage = container.getNewDamage();
            if (newDamage != amount) {
                //Listeners changed the amount. We can't change a parameter from an injector, so run the method again with the new value
                mekanism$reentryContainer = container;
                try {
                    cir.setReturnValue(self.hurtServer(level, source, newDamage));
                } finally {
                    mekanism$reentryContainer = null;
                }
                return;
            }
        }
        mekanism$containers.push(container);
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void mekanism$incomingDamageDone(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        mekanism$containers.poll();
    }

    @Inject(method = "getDamageAfterArmorAbsorb", at = @At("RETURN"), cancellable = true)
    private void mekanism$armorReduction(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        DamageContainer container = mekanism$containers.peek();
        if (container != null) {
            float reduction = amount - cir.getReturnValueF();
            float modified = container.applyReduction(DamageContainer.Reduction.ARMOR, reduction);
            if (modified != reduction) {
                cir.setReturnValue(Math.max(0, amount - modified));
            }
        }
    }

    @Inject(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private void mekanism$magicReduction(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        DamageContainer container = mekanism$containers.peek();
        if (container != null) {
            //Mob effect and enchantment modifiers are not supported yet, so just keep the container's damage in sync
            container.setNewDamage(cir.getReturnValueF());
        }
    }

    @Inject(method = "actuallyHurt", at = @At("TAIL"))
    private void mekanism$damageTaken(ServerLevel level, DamageSource source, float amount, CallbackInfo ci) {
        DamageContainer container = mekanism$containers.peek();
        if (container != null && container.getNewDamage() > 0) {
            ((LivingEntity) (Object) this).onDamageTaken(container);
        }
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void mekanism$die(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.isRemoved() && !dead && NeoForge.EVENT_BUS.post(new LivingDeathEvent(self, source)).isCanceled()) {
            ci.cancel();
        }
    }

    @Inject(method = "causeFallDamage", at = @At("HEAD"), cancellable = true)
    private void mekanism$fall(double distance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (mekanism$fallReentry) {
            return;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        LivingFallEvent event = NeoForge.EVENT_BUS.post(new LivingFallEvent(self, distance, damageMultiplier, source));
        if (event.isCanceled()) {
            cir.setReturnValue(false);
        } else if (event.getDistance() != distance || event.getDamageMultiplier() != damageMultiplier) {
            mekanism$fallReentry = true;
            try {
                cir.setReturnValue(self.causeFallDamage(event.getDistance(), event.getDamageMultiplier(), source));
            } finally {
                mekanism$fallReentry = false;
            }
        }
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void mekanism$jump(CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new LivingEvent.LivingJumpEvent((LivingEntity) (Object) this));
    }

    @Inject(method = "isInvulnerableTo", at = @At("RETURN"), cancellable = true)
    private void mekanism$invulnerable(ServerLevel level, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(EntityEventHooks.checkInvulnerable((LivingEntity) (Object) this, level, source, cir.getReturnValueZ()));
    }
}
