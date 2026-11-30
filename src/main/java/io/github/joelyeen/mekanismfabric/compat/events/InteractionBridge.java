package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

/** Turns {@link PlayerInteractEvent.RightClickBlock} results into something vanilla's {@code useItemOn} can follow. */
public final class InteractionBridge {

    private InteractionBridge() {
    }

    private static boolean sneakBypassesUse(ServerPlayer player, Level level, net.minecraft.core.BlockPos pos) {
        if (!player.isSecondaryUseActive()) {
            return false;
        }
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        if (main.isEmpty() && off.isEmpty()) {
            return false;
        }
        return (main.isEmpty() || bypasses(main, level, pos, player)) && (off.isEmpty() || bypasses(off, level, pos, player));
    }

    private static boolean bypasses(ItemStack stack, Level level, net.minecraft.core.BlockPos pos, ServerPlayer player) {
        return ((io.github.joelyeen.mekanismfabric.compat.common.inject.IItemExtension) stack.getItem()).doesSneakBypassUse(stack, level, pos, player);
    }

    /** @return the result vanilla should return immediately, or {@code null} to let vanilla carry on. */
    public static @Nullable InteractionResult rightClickBlock(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit) {
        PlayerInteractEvent.RightClickBlock event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos(), hit, level));
        if (event.isCanceled()) {
            return InteractionResult.FAIL;
        }
        TriState useBlock = event.getUseBlock();
        TriState useItem = event.getUseItem();
        if (!stack.isEmpty() && "mekanism".equals(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace())
            && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath().equals("configurator")) {
            io.github.joelyeen.mekanismfabric.compat.Diag.event("configurator-rightclick", "configurator right click on {} ({}): sneaking {}, event useBlock {}, useItem {}, sneak bypasses use {}",
                  hit.getBlockPos(), level.getBlockState(hit.getBlockPos()).getBlock(), player.isSecondaryUseActive(), useBlock, useItem,
                  sneakBypassesUse(player, level, hit.getBlockPos()));
        }
        if (useItem != TriState.FALSE && !stack.isEmpty()) {
            //NeoForge's Item#onItemUseFirst runs before any block interaction (cardboard box pickup); the compat default returns null/PASS
            InteractionResult first = ((io.github.joelyeen.mekanismfabric.compat.common.inject.IItemExtension) stack.getItem()).onItemUseFirst(stack, new UseOnContext(player, hand, hit));
            if (first != null && first != InteractionResult.PASS) {
                return first;
            }
        }
        if (useBlock == TriState.DEFAULT && sneakBypassesUse(player, level, hit.getBlockPos())) {
            //NeoForge's Item#doesSneakBypassUse (turbine blade, configurator): sneaking still uses the block
            useBlock = TriState.TRUE;
        }
        if (useBlock == TriState.DEFAULT && useItem == TriState.DEFAULT) {
            return null;
        }
        boolean sneakingWithItem = player.isSecondaryUseActive() && (!player.getMainHandItem().isEmpty() || !player.getOffhandItem().isEmpty());
        boolean blockUsed = useBlock == TriState.TRUE || useBlock == TriState.DEFAULT && !sneakingWithItem;
        if (useBlock == TriState.FALSE) {
            if (useItem == TriState.FALSE) {
                return InteractionResult.PASS;
            }
            //Block interaction is disabled, but the item can still be used on the block
            return stack.isEmpty() ? InteractionResult.PASS : stack.useOn(new UseOnContext(player, hand, hit));
        }
        if (blockUsed && (useBlock == TriState.TRUE && sneakingWithItem || useItem == TriState.FALSE)) {
            //Vanilla would either skip the block or go on to use the item, so do the block interaction ourselves
            BlockState state = level.getBlockState(hit.getBlockPos());
            InteractionResult result = state.useItemOn(stack, level, player, hand, hit);
            if (result == InteractionResult.TRY_WITH_EMPTY_HAND && hand == InteractionHand.MAIN_HAND) {
                result = state.useWithoutItem(level, player, hit);
            }
            if (result.consumesAction()) {
                return result;
            }
            return useItem == TriState.FALSE ? InteractionResult.PASS : null;
        }
        return useItem == TriState.FALSE ? InteractionResult.PASS : null;
    }
}
