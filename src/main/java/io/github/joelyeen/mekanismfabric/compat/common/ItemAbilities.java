package io.github.joelyeen.mekanismfabric.compat.common;

import java.util.Set;

/** The abilities NeoForge defines. */
public final class ItemAbilities {

    public static final ItemAbility SHEARS_HARVEST = ItemAbility.get("shears_harvest");
    public static final ItemAbility SHEARS_CARVE = ItemAbility.get("shears_carve");
    public static final ItemAbility SHEARS_DISARM = ItemAbility.get("shears_disarm");
    public static final ItemAbility SHEARS_DIG = ItemAbility.get("shears_dig");
    public static final ItemAbility SHEARS_TRIM = ItemAbility.get("shears_trim");
    public static final ItemAbility FIRESTARTER_LIGHT = ItemAbility.get("firestarter_light");
    public static final ItemAbility SHOVEL_DOUSE = ItemAbility.get("shovel_douse");
    public static final Set<ItemAbility> DEFAULT_SHEARS_ACTIONS = Set.of(SHEARS_HARVEST, SHEARS_CARVE, SHEARS_DISARM, SHEARS_DIG, SHEARS_TRIM);

    private ItemAbilities() {
    }
}
