package io.github.joelyeen.mekanismfabric.compat.client;

import io.github.joelyeen.mekanismfabric.compat.client.event.ClientTickEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.EntityRenderersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterColorHandlersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterGuiLayersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterKeyMappingsEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterMenuScreensEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterParticleProvidersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.events.ClientPlayerNetworkEvent;
import io.github.joelyeen.mekanismfabric.compat.client.gui.VanillaGuiLayers;
import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Posts NeoForge's client registration events on the mod bus and hands the results to Fabric.
 * Registrations that need a hook Fabric does not have (menu screens, HUD layers, particle providers, models,
 * item decorations, feature renderers and so on) are collected and are listed in docs/PORTING.md as not wired.
 */
public final class ClientBootstrap {

    /** Collected results for the registrations that are not applied to Fabric yet. */
    public static RegisterMenuScreensEvent menuScreens;
    public static RegisterGuiLayersEvent guiLayers;
    public static RegisterParticleProvidersEvent particleProviders;

    private ClientBootstrap() {
    }

    public static void init() {
        io.github.joelyeen.mekanismfabric.compat.bus.AutoSubscribers.registerClient();
        //Upstream constructs this for Dist.CLIENT; it registers extension points and more mod bus subscribers
        new mekanism.client.MekanismClient(new io.github.joelyeen.mekanismfabric.compat.config.ModContainer(io.github.joelyeen.mekanismfabric.Mekanism.MOD_ID), CompatBootstrap.MOD_BUS);
        io.github.joelyeen.mekanismfabric.compat.client.ClientEventBridge.init();
        RegisterKeyMappingsEvent keys = new RegisterKeyMappingsEvent();
        CompatBootstrap.MOD_BUS.post(keys);
        for (KeyMapping mapping : keys.mappings()) {
            KeyMappingHelper.registerKeyMapping(mapping);
        }

        EntityRenderersEvent.RegisterRenderers renderers = new EntityRenderersEvent.RegisterRenderers();
        CompatBootstrap.MOD_BUS.post(renderers);
        for (EntityRenderersEvent.RegisterRenderers.EntityEntry<?> entry : renderers.entities()) {
            registerEntity(entry);
        }
        for (EntityRenderersEvent.RegisterRenderers.BlockEntityEntry<?, ?> entry : renderers.blockEntities()) {
            registerBlockEntity(entry);
        }
        CompatBootstrap.MOD_BUS.post(new EntityRenderersEvent.RegisterLayerDefinitions());

        menuScreens = new RegisterMenuScreensEvent();
        CompatBootstrap.MOD_BUS.post(menuScreens);
        for (RegisterMenuScreensEvent.Entry<?, ?> entry : menuScreens.entries()) {
            registerScreen(entry);
        }
        guiLayers = new RegisterGuiLayersEvent();
        CompatBootstrap.MOD_BUS.post(guiLayers);
        for (RegisterGuiLayersEvent.Entry entry : guiLayers.entries()) {
            registerLayer(entry);
        }
        ClientPlayConnectionEvents.JOIN.register((handler, _, _) -> NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingIn(handler.getConnection())));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, _) -> NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(handler.getConnection())));
        particleProviders = new RegisterParticleProvidersEvent();
        CompatBootstrap.MOD_BUS.post(particleProviders);
        io.github.joelyeen.mekanismfabric.compat.client.effects.ClientEffects.init();

        registerModelTypes();
        io.github.joelyeen.mekanismfabric.compat.client.ArmorClientSupport.init();
        //Fills FluidTextureFallback (vanilla's fluid model set is not extended yet)
        CompatBootstrap.MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.client.event.RegisterFluidModelsEvent());
        //NeoForge's milk fluid has no textures of its own here: reuse Mekanism's tintable liquid sprite
        FluidTextureFallback.Entry milk = new FluidTextureFallback.Entry(net.minecraft.resources.Identifier.fromNamespaceAndPath("mekanism", "mek_liquid/liquid"),
              net.minecraft.resources.Identifier.fromNamespaceAndPath("mekanism", "mek_liquid/liquid_flow"), 0xFFF2F2EA);
        FluidTextureFallback.register(io.github.joelyeen.mekanismfabric.compat.common.NeoForgeMod.MILK.get(), milk);
        FluidTextureFallback.register(io.github.joelyeen.mekanismfabric.compat.common.NeoForgeMod.FLOWING_MILK.get(), milk);

        ClientTickEvents.START_CLIENT_TICK.register(_ -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()));
        ClientTickEvents.END_CLIENT_TICK.register(_ -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));

        //Block colors exist once the client has started
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            //Registers ClientTickHandler, RenderTickHandler and so on
            CompatBootstrap.MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.fml.FMLClientSetupEvent());
            RegisterColorHandlersEvent.BlockTintSources tints = new RegisterColorHandlersEvent.BlockTintSources();
            CompatBootstrap.MOD_BUS.post(tints);
            for (RegisterColorHandlersEvent.BlockTintSources.Entry entry : tints.entries()) {
                Minecraft.getInstance().getBlockColors().register(entry.sources(), entry.blocks());
            }
        });
    }

    /** Must run before the first resource reload parses item models and block states. */
    private static void registerModelTypes() {
        var items = new io.github.joelyeen.mekanismfabric.compat.client.event.RegisterItemModelsEvent();
        CompatBootstrap.MOD_BUS.post(items);
        items.entries().forEach(e -> ModelTypeRegistry.put(ModelTypeRegistry.ITEM_MODELS, e.id(), e.codec()));
        var special = new io.github.joelyeen.mekanismfabric.compat.client.event.RegisterSpecialModelRendererEvent();
        CompatBootstrap.MOD_BUS.post(special);
        special.entries().forEach(e -> ModelTypeRegistry.put(ModelTypeRegistry.SPECIAL_RENDERERS, e.id(), e.codec()));
        var tints = new RegisterColorHandlersEvent.ItemTintSources();
        CompatBootstrap.MOD_BUS.post(tints);
        tints.entries().forEach(e -> ModelTypeRegistry.put(ModelTypeRegistry.TINT_SOURCES, e.id(), e.codec()));
        var select = new io.github.joelyeen.mekanismfabric.compat.client.event.RegisterSelectItemModelPropertyEvent();
        CompatBootstrap.MOD_BUS.post(select);
        select.entries().forEach(e -> ModelTypeRegistry.put(ModelTypeRegistry.SELECT_PROPERTIES, e.id(), e.type()));
        var conditional = new io.github.joelyeen.mekanismfabric.compat.client.event.RegisterConditionalItemModelPropertyEvent();
        CompatBootstrap.MOD_BUS.post(conditional);
        conditional.entries().forEach(e -> ModelTypeRegistry.put(ModelTypeRegistry.CONDITIONAL_PROPERTIES, e.id(), e.codec()));
    }

    private static <M extends AbstractContainerMenu, U extends Screen & MenuAccess<M>> void registerScreen(RegisterMenuScreensEvent.Entry<M, U> entry) {
        MenuScreens.register(entry.type(), entry.constructor());
    }

    private static boolean hudResetRegistered;

    private static void registerLayer(RegisterGuiLayersEvent.Entry entry) {
        if (!hudResetRegistered) {
            hudResetRegistered = true;
            HudElementRegistry.addFirst(net.minecraft.resources.Identifier.fromNamespaceAndPath("mekanism", "hud_heights_reset"),
                  (graphics, tracker) -> io.github.joelyeen.mekanismfabric.compat.client.gui.HudHeights.reset());
        }
        HudElement element = entry.layer()::render;
        switch (entry.position()) {
            case BELOW_ALL -> HudElementRegistry.addFirst(entry.id(), element);
            case ABOVE_ALL -> HudElementRegistry.addLast(entry.id(), element);
            case BELOW -> HudElementRegistry.attachElementBefore(VanillaGuiLayers.fabricId(entry.other()), entry.id(), element);
            case ABOVE -> HudElementRegistry.attachElementAfter(VanillaGuiLayers.fabricId(entry.other()), entry.id(), element);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerEntity(EntityRenderersEvent.RegisterRenderers.EntityEntry<?> entry) {
        EntityRendererRegistry.register((net.minecraft.world.entity.EntityType) entry.type(), (net.minecraft.client.renderer.entity.EntityRendererProvider<Entity>) entry.provider());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerBlockEntity(EntityRenderersEvent.RegisterRenderers.BlockEntityEntry<?, ?> entry) {
        BlockEntityRendererRegistry.register((BlockEntityType<BlockEntity>) entry.type(),
              (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider<BlockEntity, BlockEntityRenderState>) (net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider) entry.provider());
    }
}
