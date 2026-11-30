package io.github.joelyeen.mekanismfabric.compat.client;

import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import io.github.joelyeen.mekanismfabric.compat.client.extensions.common.RegisterClientExtensionsEvent;
import io.github.joelyeen.mekanismfabric.compat.client.model.obj.ObjArmorModels;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import mekanism.client.render.layer.MekanismArmorLayer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Makes Mekanism's worn gear (MekaSuit, free runners, jetpack, scuba tank, armored variants) render:
 * <ul>
 *     <li>posts {@link RegisterClientExtensionsEvent} once the client started (fills {@code IClientItemExtensions}, which the armor layer reads),</li>
 *     <li>adds {@link MekanismArmorLayer} next to every vanilla {@link HumanoidArmorLayer} through Fabric's living entity layer registration callback
 *     (replaces the never posted {@code EntityRenderersEvent.AddLayers}).</li>
 * </ul>
 * Call {@link #init()} once from {@code ClientBootstrap.init()}, before the first resource reload (before entity renderers are created).
 */
public final class ArmorClientSupport {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/armor");
    private static boolean extensionsPosted;
    private static boolean initialized;

    private ArmorClientSupport() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        registerLayerCallback();
        ClientLifecycleEvents.CLIENT_STARTED.register(_ -> postClientExtensions());
    }

    /** Idempotent; also safe to call from elsewhere if another bootstrap already needs the extensions earlier. */
    public static synchronized void postClientExtensions() {
        if (extensionsPosted) {
            return;
        }
        extensionsPosted = true;
        CompatBootstrap.MOD_BUS.post(new RegisterClientExtensionsEvent());
    }

    /** Forget cached OBJ geometry, call when resources reload. */
    public static void onResourcesReloaded() {
        ObjArmorModels.clear();
    }

    /**
     * Uses reflection because the Fabric class is not part of the dump: {@code LivingEntityRenderLayerRegistrationCallback.EVENT.register(
     * (entityType, renderer, registrationHelper, context) -> ...)}. Arguments are found by type, so a different parameter order still works.
     */
    private static void registerLayerCallback() {
        try {
            Class<?> callback = Class.forName("net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback");
            Object event = callback.getField("EVENT").get(null);
            InvocationHandler handler = (proxy, method, args) -> {
                if (method.isDefault() || method.getDeclaringClass() == Object.class) {
                    return method.getName().equals("toString") ? "MekanismArmorLayers" : (method.getName().equals("hashCode") ? 0 : null);
                }
                try {
                    EntityRenderer<?, ?> renderer = null;
                    EntityRendererProvider.Context context = null;
                    for (Object arg : args) {
                        if (arg instanceof EntityRenderer<?, ?> r) {
                            renderer = r;
                        } else if (arg instanceof EntityRendererProvider.Context c) {
                            context = c;
                        }
                    }
                    if (renderer instanceof LivingEntityRenderer<?, ?, ?> living && context != null) {
                        addArmorLayer(living, context);
                    }
                } catch (Throwable t) {
                    LOGGER.error("Failed to add the Mekanism armor layer", t);
                }
                return null;
            };
            Object listener = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback}, handler);
            Method register = null;
            for (Method m : net.fabricmc.fabric.api.event.Event.class.getMethods()) {
                if (m.getName().equals("register") && m.getParameterCount() == 1) {
                    register = m;
                    break;
                }
            }
            if (register == null) {
                throw new NoSuchMethodException("Event.register");
            }
            register.invoke(event, listener);
        } catch (ReflectiveOperationException | LinkageError e) {
            LOGGER.warn("Fabric LivingEntityRenderLayerRegistrationCallback not usable, Mekanism armor will not render", e);
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void addArmorLayer(LivingEntityRenderer renderer, EntityRendererProvider.Context context) {
        HumanoidArmorLayer vanilla = null;
        for (Object layer : renderer.layers) {
            if (layer instanceof MekanismArmorLayer) {
                return;
            }
            //Only an exact class match, so modded entities with their own extended armor layer are left alone (as upstream)
            if (layer != null && layer.getClass() == HumanoidArmorLayer.class) {
                vanilla = (HumanoidArmorLayer) layer;
            }
        }
        if (vanilla != null) {
            renderer.addLayer((RenderLayer) new MekanismArmorLayer(renderer, vanilla, context));
        }
    }
}
