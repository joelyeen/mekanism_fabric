package io.github.joelyeen.mekanismfabric.compat.client.model.standalone;

import io.github.joelyeen.mekanismfabric.compat.client.event.ModelEvent;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ResolvableModel;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bridges NeoForge's {@code ModelEvent.RegisterStandalone}/{@code BakingCompleted} to Fabric's extra model API (fabric-model-loading-api-v1 8.x).
 * <p>
 * The dump only contains {@code ExtraModelKey} of that API (the other classes came from a stale 2.1.0 jar), so everything else is reached reflectively
 * and any miss is logged with the methods that were found:
 * <ul>
 * <li>{@code ModelLoadingPlugin.register(plugin)} (plugin is a dynamic proxy, its single abstract method receives the {@code Context})</li>
 * <li>{@code Context.<T>addExtraModel(ExtraModelKey<T>, UnbakedExtraModel<T>)} (looked up by "xtraModel" in the name and the first parameter type)</li>
 * <li>{@code UnbakedExtraModel} (dynamic proxy: {@code resolveDependencies(Resolver)} and {@code bake(ModelBaker[, ModelDebugName])})</li>
 * <li>{@code ModelManager.getExtraModel(ExtraModelKey)} (FabricModelManager, looked up the same way)</li>
 * </ul>
 * The plugin's initialize runs at the start of every model reload, which is where {@link ModelEvent.RegisterStandalone} is posted. {@link #afterBake} is called by
 * {@code ModelManagerBakedMixin} at the end of {@code ModelManager.apply} and posts {@link ModelEvent.BakingCompleted}.
 */
public final class StandaloneModelLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/StandaloneModelLoader");
    private static final String API = "net.fabricmc.fabric.api.client.model.loading.v1.";

    private static final Map<StandaloneModelKey<?>, ExtraModelKey<?>> EXTRA_KEYS = new IdentityHashMap<>();
    private static volatile List<StandaloneModelKey<?>> registered = List.of();
    private static volatile @Nullable ModelBakery lastBakery;
    private static @Nullable Method getExtraModel;
    private static boolean getExtraModelSearched;
    private static boolean initialized;

    private StandaloneModelLoader() {
    }

    /** Registers the Fabric model loading plugin. Must be called during client init, before the first resource reload. */
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            ClassLoader loader = StandaloneModelLoader.class.getClassLoader();
            Class<?> pluginClass = Class.forName(API + "ModelLoadingPlugin", false, loader);
            Object plugin = Proxy.newProxyInstance(loader, new Class<?>[]{pluginClass}, (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    return objectMethod(proxy, method, args, "MekanismStandaloneModelPlugin");
                }
                if (method.isDefault()) {
                    return InvocationHandler.invokeDefault(proxy, method, args);
                }
                if (args != null && args.length == 1) {
                    //the single abstract method (initialize / onInitializeModelLoader) receiving the Context
                    try {
                        onInitializeModelLoader(args[0]);
                    } catch (Throwable t) {
                        LOGGER.error("Failed to register Mekanism standalone models with Fabric", t);
                    }
                }
                return null;
            });
            Method register = pluginClass.getMethod("register", pluginClass);
            register.invoke(null, plugin);
            LOGGER.info("Registered Mekanism standalone model loading plugin");
        } catch (Throwable t) {
            LOGGER.error("Could not register a Fabric ModelLoadingPlugin; standalone models (energy cube core, QIO drives, ...) will be missing", t);
        }
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args, String name) {
        return switch (method.getName()) {
            case "hashCode" -> System.identityHashCode(proxy);
            case "equals" -> proxy == args[0];
            default -> name;
        };
    }

    private static void onInitializeModelLoader(Object context) throws Exception {
        ModelEvent.RegisterStandalone event = new ModelEvent.RegisterStandalone();
        CompatBootstrap.MOD_BUS.post(event);
        Method add = null;
        for (Method m : net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin.Context.class.getMethods()) {
            if (m.getName().equals("addModel") && m.getParameterCount() == 2 && m.getParameterTypes()[0] == ExtraModelKey.class) {
                add = m;
                break;
            }
        }
        if (add == null) {
            LOGGER.error("No Context.addExtraModel(ExtraModelKey, UnbakedExtraModel) found on {}; methods: {}", context.getClass().getName(), describe(context.getClass().getMethods()));
            return;
        }
        Class<?> unbakedType = add.getParameterTypes()[1];
        List<StandaloneModelKey<?>> keys = new ArrayList<>();
        for (Map.Entry<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> entry : event.models().entrySet()) {
            StandaloneModelKey<?> key = entry.getKey();
            ExtraModelKey<?> extra;
            synchronized (EXTRA_KEYS) {
                extra = EXTRA_KEYS.computeIfAbsent(key, k -> ExtraModelKey.create(k::toString));
            }
            try {
                add.invoke(context, extra, createUnbaked(unbakedType, key, entry.getValue()));
                keys.add(key);
            } catch (InvocationTargetException e) {
                LOGGER.error("Failed to add extra model {}", key, e.getCause());
            }
        }
        registered = List.copyOf(keys);
        LOGGER.info("Registered {} standalone models with Fabric", keys.size());
    }

    private static Object createUnbaked(Class<?> unbakedType, StandaloneModelKey<?> key, UnbakedStandaloneModel<?> model) {
        return Proxy.newProxyInstance(StandaloneModelLoader.class.getClassLoader(), new Class<?>[]{unbakedType}, (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return objectMethod(proxy, method, args, "UnbakedStandalone[" + key + "]");
            }
            String name = method.getName();
            if (name.equals("resolveDependencies") && args != null && args.length == 1) {
                model.resolveDependencies((ResolvableModel.Resolver) args[0]);
                return null;
            }
            if (name.equals("bake") && args != null) {
                ModelBaker baker = null;
                ModelDebugName debugName = key.name();
                for (Object arg : args) {
                    if (arg instanceof ModelBaker b) {
                        baker = b;
                    } else if (arg instanceof ModelDebugName d) {
                        debugName = d;
                    }
                }
                if (baker == null) {
                    throw new IllegalStateException("UnbakedExtraModel.bake without a ModelBaker argument: " + method);
                }
                try {
                    return model.bake(baker, debugName);
                } catch (Throwable t) {
                    LOGGER.error("Failed to bake standalone model {}", key, t);
                    return baker.missingBlockModelPart();
                }
            }
            if (method.isDefault()) {
                return InvocationHandler.invokeDefault(proxy, method, args);
            }
            LOGGER.warn("Unhandled UnbakedExtraModel method {}", method);
            return null;
        });
    }

    /** Called by the ModelBakery constructor mixin so {@link ModelEvent.BakingCompleted#getModelBakery()} works. */
    public static void captureBakery(ModelBakery bakery) {
        lastBakery = bakery;
    }

    /** Called at the end of {@code ModelManager.apply}: fills the baked standalone models and posts {@link ModelEvent.BakingCompleted}. */
    public static void afterBake(ModelManager manager) {
        ModelEvent.BakingCompleted event = new ModelEvent.BakingCompleted(lastBakery);
        lastBakery = null;
        try {
            Method get = findGetExtraModel(manager);
            int found = 0;
            List<StandaloneModelKey<?>> keys = registered;
            if (get != null) {
                for (StandaloneModelKey<?> key : keys) {
                    ExtraModelKey<?> extra;
                    synchronized (EXTRA_KEYS) {
                        extra = EXTRA_KEYS.get(key);
                    }
                    Object baked = extra == null ? null : get.invoke(manager, extra);
                    if (baked != null) {
                        put(event, key, baked);
                        found++;
                    } else {
                        LOGGER.warn("Standalone model {} was not baked", key);
                    }
                }
            }
            LOGGER.info("Standalone models available after bake: {}/{}", found, keys.size());
        } catch (Throwable t) {
            LOGGER.error("Failed to collect baked standalone models", t);
        }
        try {
            CompatBootstrap.MOD_BUS.post(event);
        } catch (Throwable t) {
            LOGGER.error("Error while handling ModelEvent.BakingCompleted", t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void put(ModelEvent.BakingCompleted event, StandaloneModelKey key, Object baked) {
        event.getBakingResult().standaloneModels().put(key, baked);
    }

    private static @Nullable Method findGetExtraModel(ModelManager manager) {
        if (!getExtraModelSearched) {
            getExtraModelSearched = true;
            for (Method m : net.fabricmc.fabric.api.client.model.loading.v1.FabricModelManager.class.getMethods()) {
                if (!Modifier.isStatic(m.getModifiers()) && m.getName().equals("getModel") && m.getParameterCount() == 1 && m.getParameterTypes()[0] == ExtraModelKey.class) {
                    getExtraModel = m;
                    break;
                }
            }
            if (getExtraModel == null) {
                LOGGER.error("No ModelManager.getExtraModel(ExtraModelKey) found (is the model manager a FabricModelManager?); methods: {}", describe(manager.getClass().getMethods()));
            }
        }
        return getExtraModel;
    }

    private static String describe(Method[] methods) {
        StringBuilder sb = new StringBuilder();
        for (Method m : methods) {
            if (m.getDeclaringClass() != Object.class) {
                sb.append("\n  ").append(m);
            }
        }
        return sb.toString();
    }
}
