package io.github.joelyeen.mekanismfabric.client;

import io.github.joelyeen.mekanismfabric.compat.network.ClientPayloads;
import net.fabricmc.api.ClientModInitializer;

public class MekanismClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        //The common entrypoint has registered all payload types by now, so the client receivers can be attached
        ClientPayloads.registerAll();
        //Registers the Fabric ModelLoadingPlugin that posts ModelEvent.RegisterStandalone on each reload; must happen before the first reload
        io.github.joelyeen.mekanismfabric.compat.client.model.standalone.StandaloneModelLoader.init();
        //Connected textures: dynamic block state model (8 neighbours per face, diagonals) for the casing/multiblock blocks, see CtmClient; also before the first reload
        io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.init();
        //Addon mods (Mekanism Generators): their client mod class and the @EventBusSubscriber(Dist.CLIENT) classes they need registered, before any client event is posted
        io.github.joelyeen.mekanismfabric.Mekanism.runAddons("mekanism_addon_client");
        io.github.joelyeen.mekanismfabric.compat.client.ClientBootstrap.init();
    }
}
