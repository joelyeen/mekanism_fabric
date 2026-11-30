package io.github.joelyeen.mekanismfabric.compat.capabilities;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.access.ItemAccess;
import io.github.joelyeen.mekanismfabric.compat.transfer.energy.EnergyHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.fluid.FluidResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

/**
 * Stand-in for NeoForge's built-in capabilities. The names match NeoForge's so queries stay the same shape.
 */
public final class Capabilities {

    private Capabilities() {
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("neoforge", path);
    }

    public static final class Energy {

        public static final BlockCapability<EnergyHandler, Direction> BLOCK = BlockCapability.createSided(id("energy"), EnergyHandler.class);
        public static final ItemCapability<EnergyHandler, ItemAccess> ITEM = ItemCapability.create(id("energy"), EnergyHandler.class, ItemAccess.class);
        public static final EntityCapability<EnergyHandler, Void> ENTITY = EntityCapability.createVoid(id("energy"), EnergyHandler.class);

        private Energy() {
        }
    }

    public static final class Fluid {

        public static final BlockCapability<ResourceHandler<FluidResource>, Direction> BLOCK = BlockCapability.createSided(id("fluid_handler"),
              ResourceHandler.<FluidResource>asClass());
        public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM = ItemCapability.create(id("fluid_handler"),
              ResourceHandler.<FluidResource>asClass(), ItemAccess.class);
        public static final EntityCapability<ResourceHandler<FluidResource>, Void> ENTITY = EntityCapability.createVoid(id("fluid_handler"),
              ResourceHandler.<FluidResource>asClass());

        private Fluid() {
        }
    }

    public static final class Item {

        public static final BlockCapability<ResourceHandler<ItemResource>, Direction> BLOCK = BlockCapability.createSided(id("item_handler"),
              ResourceHandler.<ItemResource>asClass());
        public static final ItemCapability<ResourceHandler<ItemResource>, ItemAccess> ITEM = ItemCapability.create(id("item_handler"),
              ResourceHandler.<ItemResource>asClass(), ItemAccess.class);
        public static final EntityCapability<ResourceHandler<ItemResource>, Void> ENTITY = EntityCapability.createVoid(id("item_handler"),
              ResourceHandler.<ItemResource>asClass());

        private Item() {
        }
    }
}
