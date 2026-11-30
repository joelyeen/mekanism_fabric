package io.github.joelyeen.mekanismfabric.compat.client;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds vanilla baked {@link FluidModel}s for the fluids in {@link FluidTextureFallback}, served by
 * {@code FluidStateModelSetMixin} so placed Mekanism fluids render with their still/flowing textures and tint.
 * <p>
 * The baked {@code FluidModel} / {@code Material.Baked} constructors are private API whose exact shape is not visible from this repo
 * (only {@code stillMaterial().sprite()}, {@code flowingMaterial().sprite()} and {@code tintSource()} are used elsewhere), so
 * the instances are built by a reflective constructor filler that matches parameters by type and logs on failure.
 */
public final class FluidModelFactory {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/fluid-model");
    private static final Identifier OVERLAY = Identifier.withDefaultNamespace("block/water_overlay");

    private record Cached(TextureAtlasSprite still, FluidModel model) {
    }

    private static final Map<Fluid, Cached> CACHE = new IdentityHashMap<>();
    private static final Map<Fluid, Boolean> FAILED = new IdentityHashMap<>();

    private FluidModelFactory() {
    }

    /** @return the model for the fluid, or null if it is not a registered Mekanism fluid or the model could not be built. */
    public static @Nullable FluidModel get(Fluid fluid) {
        FluidTextureFallback.Entry entry = FluidTextureFallback.get(fluid);
        if (entry == null || FAILED.containsKey(fluid)) {
            return null;
        }
        try {
            var atlas = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS);
            TextureAtlasSprite still = atlas.getSprite(entry.still());
            Cached cached = CACHE.get(fluid);
            if (cached != null && cached.still() == still) {
                return cached.model();
            }
            TextureAtlasSprite flowing = atlas.getSprite(entry.flowing());
            TextureAtlasSprite overlay = atlas.getSprite(OVERLAY);
            FluidModel model = build(still, flowing, overlay, entry.color());
            if (model == null) {
                FAILED.put(fluid, Boolean.TRUE);
                return null;
            }
            CACHE.put(fluid, new Cached(still, model));
            return model;
        } catch (RuntimeException | LinkageError e) {
            LOGGER.error("Failed to build fluid model for {}", fluid, e);
            FAILED.put(fluid, Boolean.TRUE);
            return null;
        }
    }

    private static @Nullable FluidModel build(TextureAtlasSprite still, TextureAtlasSprite flowing, TextureAtlasSprite overlay, int color) {
        BlockTintSource tint = _ -> color;
        Constructor<?>[] constructors = FluidModel.class.getDeclaredConstructors();
        //Prefer the constructor with the most parameters (all components of the record)
        java.util.Arrays.sort(constructors, (a, b) -> Integer.compare(b.getParameterCount(), a.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            try {
                Parameter[] params = constructor.getParameters();
                Object[] args = new Object[params.length];
                TextureAtlasSprite[] sprites = {still, flowing, overlay};
                int materialIndex = 0;
                for (int i = 0; i < params.length; i++) {
                    Class<?> type = params[i].getType();
                    if (type.isAssignableFrom(BlockTintSource.class) && type != Object.class) {
                        args[i] = tint;
                    } else if (type == TextureAtlasSprite.class) {
                        args[i] = sprites[Math.min(materialIndex++, 2)];
                    } else if (type.isEnum()) {
                        //ChunkSectionLayer (must not be null): translucent like water, else the first constant
                        Object[] constants = type.getEnumConstants();
                        args[i] = constants[0];
                        for (Object constant : constants) {
                            if (constant.toString().equals("TRANSLUCENT")) {
                                args[i] = constant;
                            }
                        }
                    } else if (type.isPrimitive()) {
                        args[i] = defaultPrimitive(type);
                    } else if (type.getName().contains("Material")) {
                        //Material.Baked-like holder: first = still, second = flowing, third = overlay
                        args[i] = buildMaterial(type, sprites[Math.min(materialIndex++, 2)]);
                        if (args[i] == null) {
                            throw new IllegalStateException("cannot build " + type.getName());
                        }
                    } else {
                        args[i] = null;
                    }
                }
                constructor.setAccessible(true);
                return (FluidModel) constructor.newInstance(args);
            } catch (ReflectiveOperationException | RuntimeException e) {
                LOGGER.warn("FluidModel constructor {} not usable: {}", constructor, e.toString());
            }
        }
        LOGGER.error("Could not construct a vanilla FluidModel; placed Mekanism fluids will not render");
        return null;
    }

    private static @Nullable Object buildMaterial(Class<?> type, TextureAtlasSprite sprite) {
        Constructor<?>[] constructors = type.getDeclaredConstructors();
        java.util.Arrays.sort(constructors, (a, b) -> Integer.compare(b.getParameterCount(), a.getParameterCount()));
        for (Constructor<?> constructor : constructors) {
            try {
                Parameter[] params = constructor.getParameters();
                Object[] args = new Object[params.length];
                boolean hasSprite = false;
                for (int i = 0; i < params.length; i++) {
                    Class<?> p = params[i].getType();
                    if (p == TextureAtlasSprite.class) {
                        args[i] = sprite;
                        hasSprite = true;
                    } else if (p.isPrimitive()) {
                        args[i] = defaultPrimitive(p);
                    } else {
                        args[i] = null;
                    }
                }
                if (!hasSprite) {
                    continue;
                }
                constructor.setAccessible(true);
                return constructor.newInstance(args);
            } catch (ReflectiveOperationException | RuntimeException ignored) {
                //try next
            }
        }
        LOGGER.warn("No usable constructor for {}", type.getName());
        return null;
    }

    private static Object defaultPrimitive(Class<?> type) {
        if (type == boolean.class) {
            return false;
        } else if (type == int.class) {
            return 0;
        } else if (type == float.class) {
            return 0F;
        } else if (type == double.class) {
            return 0D;
        } else if (type == long.class) {
            return 0L;
        } else if (type == short.class) {
            return (short) 0;
        } else if (type == byte.class) {
            return (byte) 0;
        }
        return '\0';
    }
}
