package io.github.joelyeen.mekanismfabric;

import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Mekanism implements ModInitializer {
	public static final String MOD_ID = "mekanism";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// This code runs as soon as Minecraft is in a mod-load-ready state.
		// However, some things (like resources) may still be uninitialized.
		// Proceed with mild caution.

		LOGGER.info("Mekanism (Fabric port) initializing");

		io.github.joelyeen.mekanismfabric.compat.network.ServerLifecycleHooks.init();
		io.github.joelyeen.mekanismfabric.compat.config.ConfigManager.init();
		io.github.joelyeen.mekanismfabric.compat.events.EventBridge.init();
		io.github.joelyeen.mekanismfabric.compat.network.ConfigurationTaskBridge.init();
		io.github.joelyeen.mekanismfabric.compat.network.MenuDataPayload.register();
		io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapLoader.init();
		io.github.joelyeen.mekanismfabric.compat.bus.AutoSubscribers.registerAll();
		//The upstream mod constructor adds its listeners to the mod bus, so it has to run before registration is fired
		new mekanism.common.Mekanism(new io.github.joelyeen.mekanismfabric.compat.config.ModContainer(MOD_ID), CompatBootstrap.MOD_BUS);
		//Addon mods (Mekanism Generators) construct their upstream mod class here: after Mekanism's constructor (their DeferredRegisters must listen
		//after Mekanism's own) and before registration fires
		runAddons("mekanism_addon");
		CompatBootstrap.fireRegistration();
	}

	/** Runs the {@code Runnable} entrypoints that other mods declared under {@code key} in their fabric.mod.json "entrypoints". */
	public static void runAddons(String key) {
		for (net.fabricmc.loader.api.entrypoint.EntrypointContainer<Runnable> addon : net.fabricmc.loader.api.FabricLoader.getInstance().getEntrypointContainers(key, Runnable.class)) {
			LOGGER.info("Running {} entrypoint of {}", key, addon.getProvider().getMetadata().getId());
			addon.getEntrypoint().run();
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
