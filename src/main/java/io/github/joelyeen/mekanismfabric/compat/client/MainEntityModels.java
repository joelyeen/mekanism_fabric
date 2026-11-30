package io.github.joelyeen.mekanismfabric.compat.client;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.model.Model;

/** The models owned by living entity renderers (not armor/equipment models); model part visibility overrides only apply to these. */
public final class MainEntityModels {

    private static final Set<Model<?>> MODELS = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));

    private MainEntityModels() {
    }

    public static void register(Model<?> model) {
        if (model != null) {
            MODELS.add(model);
        }
    }

    public static boolean isMain(Model<?> model) {
        return MODELS.contains(model);
    }
}
