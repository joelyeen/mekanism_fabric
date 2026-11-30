package io.github.joelyeen.mekanismfabric.compat.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jspecify.annotations.Nullable;

/**
 * A menu factory that also receives the extra data the server wrote when opening the menu.
 * <p>
 * Vanilla's menu opening packet carries no extra data, so it arrives in a {@link MenuDataPayload} sent just before it; the buffer is
 * {@code null} when none was sent.
 */
@FunctionalInterface
public interface IContainerFactory<T extends AbstractContainerMenu> extends MenuType.MenuSupplier<T> {

    T create(int windowId, Inventory inv, @Nullable RegistryFriendlyByteBuf data);

    @Override
    default T create(int windowId, Inventory inv) {
        return create(windowId, inv, MenuDataPayload.take(windowId, inv));
    }
}
