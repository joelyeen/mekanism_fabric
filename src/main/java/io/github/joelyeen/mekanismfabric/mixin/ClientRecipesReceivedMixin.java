package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.client.event.RecipesReceivedEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundUpdateRecipesPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@link RecipesReceivedEvent} after the client got the recipe update. Vanilla only sends display/property data, so the
 * full recipe map is only available when playing on the integrated server; on a dedicated server it is {@link RecipeMap#EMPTY}
 * (recipes are not synced to clients yet, see OnDatapackSyncEvent#sendRecipes).
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientRecipesReceivedMixin {

    @Inject(method = "handleUpdateRecipes(Lnet/minecraft/network/protocol/game/ClientboundUpdateRecipesPacket;)V", at = @At("TAIL"))
    private void mekanism$recipes(ClientboundUpdateRecipesPacket packet, CallbackInfo ci) {
        MinecraftServer server = Minecraft.getInstance().getSingleplayerServer();
        RecipeMap map = server == null ? RecipeMap.EMPTY : server.getRecipeManager().recipeMap();
        NeoForge.EVENT_BUS.post(new RecipesReceivedEvent(map));
    }
}
