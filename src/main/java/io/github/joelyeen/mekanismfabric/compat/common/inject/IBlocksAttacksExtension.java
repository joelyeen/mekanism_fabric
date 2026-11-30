package io.github.joelyeen.mekanismfabric.compat.common.inject;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.Level;

/** Injected into {@code BlocksAttacks}. */
public interface IBlocksAttacksExtension {

    /** Damages the blocking item. NeoForge also passes the blocked damage, which vanilla's version does not need. */
    default void hurtBlockingItem(Level level, ItemStack stack, LivingEntity entity, InteractionHand hand, float damageBlocked, float shieldDamage) {
        ((BlocksAttacks) this).hurtBlockingItem(level, stack, entity, hand, shieldDamage);
    }
}
