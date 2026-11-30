package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.item.crafting.RecipeType;
import org.jspecify.annotations.Nullable;

/** Fired when data pack data is sent to a player (or to everyone, when player is null). Nothing posts it yet (docs/PORTING.md). */
public class OnDatapackSyncEvent extends Event {

    private final PlayerList playerList;
    @Nullable
    private final ServerPlayer player;

    public OnDatapackSyncEvent(PlayerList playerList, @Nullable ServerPlayer player) {
        this.playerList = playerList;
        this.player = player;
    }

    public PlayerList getPlayerList() {
        return playerList;
    }

    @Nullable
    public ServerPlayer getPlayer() {
        return player;
    }

    public Stream<ServerPlayer> getRelevantPlayers() {
        return player == null ? playerList.getPlayers().stream() : Stream.of(player);
    }

    /** Would send the recipes of a type to the clients. Vanilla syncs what it needs, so this does nothing yet. */
    public void sendRecipes(RecipeType<?> type) {
    }
}
