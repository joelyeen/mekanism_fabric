package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.network.MenuDataPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Sends the menu's client side data (see {@link MenuDataPayload}) right after the menu is created, which is just before vanilla sends the open screen packet. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerOpenMenuMixin {

    @ModifyVariable(method = "openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;", at = @At("HEAD"), argsOnly = true)
    private @Nullable MenuProvider mekanism$sendMenuData(@Nullable MenuProvider provider) {
        if (provider == null) {
            return null;
        }
        ServerPlayer self = (ServerPlayer) (Object) this;
        return new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
                AbstractContainerMenu menu = provider.createMenu(containerId, inventory, player);
                if (menu != null) {
                    MenuDataPayload.send(self, provider, menu);
                }
                return menu;
            }
        };
    }
}
