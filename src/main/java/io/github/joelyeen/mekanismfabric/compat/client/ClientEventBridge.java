package io.github.joelyeen.mekanismfabric.compat.client;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterRenderPipelinesEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterTextureAtlasesEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RenderGuiLayerEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.sound.SoundEngineLoadEvent;
import io.github.joelyeen.mekanismfabric.compat.client.gui.VanillaGuiLayers;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.oit.OitPipelineSet;
import net.minecraft.client.resources.model.sprite.AtlasManager;
import net.minecraft.client.sounds.SoundEngine;
import org.jspecify.annotations.Nullable;

/**
 * Client-side event hooks that are not plain mixin posts: render pipelines, the crosshair layer event, and the
 * state the mixins need (sound engine created before {@link #init()} ran, texture atlas registration).
 * Call {@link #init()} once from {@code ClientBootstrap.init()} after {@code AutoSubscribers.registerClient()}
 * and after the mod client constructor ran (so the mod bus listeners exist).
 */
public final class ClientEventBridge {

    private static boolean ready;
    @Nullable
    private static SoundEngine pendingEngine;
    @Nullable
    private static List<AtlasManager.AtlasConfig> extraAtlases;

    private ClientEventBridge() {
    }

    public static void init() {
        ready = true;
        postRenderPipelines();
        registerCrosshairHook();
        SoundEngine engine = pendingEngine;
        if (engine != null) {
            pendingEngine = null;
            CompatBootstrap.MOD_BUS.post(new SoundEngineLoadEvent(engine));
        }
    }

    public static boolean isReady() {
        return ready;
    }

    /** Called by the SoundEngine constructor mixin. Posts at once when listeners exist, otherwise from {@link #init()}. */
    public static void soundEngineCreated(SoundEngine engine) {
        if (ready) {
            CompatBootstrap.MOD_BUS.post(new SoundEngineLoadEvent(engine));
        } else {
            pendingEngine = engine;
        }
    }

    /** Called by the AtlasManager constructor mixin with vanilla's atlas list; returns the list including mod atlases. */
    public static List<AtlasManager.AtlasConfig> withModAtlases(List<AtlasManager.AtlasConfig> vanilla) {
        if (extraAtlases == null) {
            RegisterTextureAtlasesEvent event = new RegisterTextureAtlasesEvent();
            CompatBootstrap.MOD_BUS.post(event);
            extraAtlases = List.copyOf(event.atlases());
        }
        if (extraAtlases.isEmpty()) {
            return vanilla;
        }
        List<AtlasManager.AtlasConfig> all = new ArrayList<>(vanilla);
        for (AtlasManager.AtlasConfig config : extraAtlases) {
            if (all.stream().noneMatch(existing -> existing.textureId().equals(config.textureId()))) {
                all.add(config);
            }
        }
        return all;
    }

    /** Vanilla's pipeline registry is a plain map that the shader manager reads on the first resource reload. */
    private static void postRenderPipelines() {
        RegisterRenderPipelinesEvent event = new RegisterRenderPipelinesEvent();
        CompatBootstrap.MOD_BUS.post(event);
        for (RenderPipeline pipeline : event.pipelines()) {
            RenderPipelines.register(pipeline);
        }
        for (OitPipelineSet set : event.oitSets()) {
            RenderPipelines.register(set);
        }
    }

    private static void registerCrosshairHook() {
        try {
            HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, original -> (graphics, tracker) -> {
                if (!NeoForge.EVENT_BUS.post(new RenderGuiLayerEvent.Pre(VanillaGuiLayers.CROSSHAIR)).isCanceled()) {
                    original.extractRenderState(graphics, tracker);
                }
            });
        } catch (RuntimeException e) {
            io.github.joelyeen.mekanismfabric.Mekanism.LOGGER.warn("Could not hook the crosshair HUD element", e);
        }
    }
}
