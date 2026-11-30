package io.github.joelyeen.mekanismfabric.compat.common.inject;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Injected into {@code MenuProvider}. */
public interface IMenuProviderExtension {

    default boolean shouldTriggerClientSideContainerClosingOnOpen() {
        return true;
    }

    default void writeClientSideData(ServerPlayer player, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {
    }
}
