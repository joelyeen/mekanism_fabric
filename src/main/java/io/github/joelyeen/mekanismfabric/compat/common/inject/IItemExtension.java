package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.common.ItemAbility;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/** Injected into {@code Item}. Items override this to say which abilities they have. */
public interface IItemExtension {

    default boolean canPerformAction(ItemInstance instance, ItemAbility action) {
        return false;
    }

    //Note: these defaults only make the overrides compile. The game calls them once the matching mixins are written (see docs/PORTING.md)

    default boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer) {
        return stack.is(Items.LEATHER_BOOTS);
    }

    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        return enchantment.value().isSupportedItem(stack);
    }

    default int getEnchantmentLevel(ItemInstance instance, Holder<Enchantment> enchantment) {
        return instance instanceof ItemStack stack ? stack.getEnchantments().getLevel(enchantment) : 0;
    }

    default ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        return stack.getEnchantments();
    }

    default void onDestroyed(ItemEntity itemEntity, DamageSource damageSource) {
    }

    default boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        return !ItemStack.isSameItem(oldStack, newStack);
    }

    default boolean isNotReplaceableByPickAction(ItemStack stack, Player player, int inventorySlot) {
        return false;
    }

    /** Return null to continue with normal use handling. */
    @Nullable
    default InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return null;
    }

    default void clientInventoryTick(ItemStack stack, Level level, Entity entity, @Nullable EquipmentSlot slot) {
    }

    default void onGlideDamage(ItemStack stack, LivingEntity entity, EquipmentSlot slot) {
    }

    default boolean doesSneakBypassUse(ItemStack stack, LevelReader level, BlockPos pos, Player player) {
        return false;
    }

    default boolean isPiglinCurrency(ItemStack stack) {
        return false;
    }

    default boolean canEquip(ItemStack stack, EquipmentSlot slot, LivingEntity entity) {
        net.minecraft.world.item.equipment.Equippable equippable = stack.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot() == slot;
    }

    @Nullable
    default String getCreatorModId(HolderLookup.Provider registries, ItemStack stack) {
        net.minecraft.resources.Identifier key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key == null ? null : key.getNamespace();
    }
}
