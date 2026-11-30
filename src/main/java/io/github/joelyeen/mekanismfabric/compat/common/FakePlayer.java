package io.github.joelyeen.mekanismfabric.compat.common;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** A server player that is not backed by a connection, like NeoForge's {@code FakePlayer}. */
public class FakePlayer extends ServerPlayer {

    public FakePlayer(ServerLevel level, GameProfile profile) {
        super(level.getServer(), level, profile, ClientInformation.createDefault());
    }

    @Override
    public void tick() {
        //Fake players do not tick
    }
}
