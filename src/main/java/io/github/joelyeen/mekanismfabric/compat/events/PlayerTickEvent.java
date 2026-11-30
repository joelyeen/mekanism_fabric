package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.world.entity.player.Player;

public abstract class PlayerTickEvent extends Event {

    private final Player player;

    protected PlayerTickEvent(Player player) {
        this.player = player;
    }

    public Player getEntity() {
        return player;
    }

    public static class Pre extends PlayerTickEvent {

        public Pre(Player player) {
            super(player);
        }
    }

    public static class Post extends PlayerTickEvent {

        public Post(Player player) {
            super(player);
        }
    }
}
