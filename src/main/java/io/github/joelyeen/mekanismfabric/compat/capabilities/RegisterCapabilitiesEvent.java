package io.github.joelyeen.mekanismfabric.compat.capabilities;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Fired once, after all registries are populated, for mods to register capability providers.
 */
public class RegisterCapabilitiesEvent extends Event {

    public <T, C> void registerBlock(BlockCapability<T, C> capability, IBlockCapabilityProvider<T, C> provider, Block... blocks) {
        if (blocks.length == 0) {
            throw new IllegalArgumentException("At least one block must be given");
        }
        for (Block block : blocks) {
            CapabilityRegistry.addBlock(capability, provider, block);
        }
    }

    public <T, C, BE extends BlockEntity> void registerBlockEntity(BlockCapability<T, C> capability, BlockEntityType<BE> type,
          ICapabilityProvider<? super BE, C, T> provider) {
        CapabilityRegistry.addBlockEntity(capability, provider, type);
    }

    public <T, C> void registerItem(ItemCapability<T, C> capability, ICapabilityProvider<net.minecraft.world.item.ItemStack, C, T> provider, ItemLike... items) {
        if (items.length == 0) {
            throw new IllegalArgumentException("At least one item must be given");
        }
        for (ItemLike item : items) {
            CapabilityRegistry.addItem(capability, provider, item);
        }
    }

    @SuppressWarnings("unchecked")
    public <T, C, E extends Entity> void registerEntity(EntityCapability<T, C> capability, EntityType<E> type, ICapabilityProvider<? super E, C, T> provider) {
        CapabilityRegistry.addEntity(capability, (ICapabilityProvider<Entity, C, T>) provider, type);
    }

    /**
     * Marks a block capability as one that can be safely proxied (a proxying block entity forwards queries to another position).
     */
    public void setProxyable(BlockCapability<?, ?> capability) {
        CapabilityRegistry.markProxyable(capability);
    }
}
