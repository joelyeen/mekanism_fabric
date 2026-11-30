package io.github.joelyeen.mekanismfabric.compat.client.extensions.common;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;

public class RegisterClientExtensionsEvent extends Event implements IModBusEvent {

    public static final Map<Block, IClientBlockExtensions> BLOCKS = new IdentityHashMap<>();
    public static final Map<FluidType, IClientFluidTypeExtensions> FLUID_TYPES = new IdentityHashMap<>();

    public void registerItem(IClientItemExtensions extensions, ItemLike... items) {
        for (ItemLike item : items) {
            IClientItemExtensions.register(item.asItem(), extensions);
        }
    }

    @SafeVarargs
    public final void registerBlock(IClientBlockExtensions extensions, Holder<? extends Block>... blocks) {
        for (Holder<? extends Block> block : blocks) {
            BLOCKS.put(block.value(), extensions);
        }
    }

    public void registerFluidType(IClientFluidTypeExtensions extensions, FluidType... types) {
        for (FluidType type : types) {
            FLUID_TYPES.put(type, extensions);
        }
    }
}
