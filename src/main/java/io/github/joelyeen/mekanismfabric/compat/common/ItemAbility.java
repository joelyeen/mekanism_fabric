package io.github.joelyeen.mekanismfabric.compat.common;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** A named thing an item can do, such as shearing or being used as a wrench. Instances are unique per name. */
public final class ItemAbility {

    private static final ConcurrentMap<String, ItemAbility> ABILITIES = new ConcurrentHashMap<>();

    public static ItemAbility get(String name) {
        return ABILITIES.computeIfAbsent(name, ItemAbility::new);
    }

    public static Collection<ItemAbility> getActions() {
        return ABILITIES.values();
    }

    private final String name;

    private ItemAbility(String name) {
        this.name = name;
    }

    public String name() {
        return name;
    }

    @Override
    public String toString() {
        return "ItemAbility[" + name + "]";
    }
}
