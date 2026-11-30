package io.github.joelyeen.mekanismfabric.compat.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Adds entries to vanilla's private, late-bound id mappers for item models, special renderers, tint sources and item model properties.
 * Done reflectively (Mojang names are stable in 26.x) so a changed class name only logs a warning instead of breaking startup.
 */
public final class ModelTypeRegistry {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/model-types");

    public static final String ITEM_MODELS = "net.minecraft.client.renderer.item.ItemModels";
    public static final String SPECIAL_RENDERERS = "net.minecraft.client.renderer.special.SpecialModelRenderers";
    public static final String TINT_SOURCES = "net.minecraft.client.color.item.ItemTintSources";
    public static final String[] SELECT_PROPERTIES = {
          "net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties"
    };
    public static final String[] CONDITIONAL_PROPERTIES = {
          "net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties"
    };

    private ModelTypeRegistry() {
    }

    public static void put(String className, Identifier id, Object value) {
        put(new String[]{className}, id, value);
    }

    public static void put(String[] classNames, Identifier id, Object value) {
        for (String className : classNames) {
            try {
                Class<?> clazz = Class.forName(className);
                for (Field field : clazz.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers()) && field.getType().getName().endsWith("LateBoundIdMapper")) {
                        field.setAccessible(true);
                        Object mapper = field.get(null);
                        for (Method method : mapper.getClass().getMethods()) {
                            if (method.getName().equals("put") && method.getParameterCount() == 2) {
                                method.invoke(mapper, id, value);
                                return;
                            }
                        }
                    }
                }
                LOGGER.warn("No id mapper found in {} while registering {}", className, id);
            } catch (ClassNotFoundException ignored) {
                //try the next candidate
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOGGER.error("Failed to register {} in {}", id, className, e);
                return;
            }
        }
        LOGGER.warn("None of {} exist, cannot register {}", String.join(",", classNames), id);
    }
}
