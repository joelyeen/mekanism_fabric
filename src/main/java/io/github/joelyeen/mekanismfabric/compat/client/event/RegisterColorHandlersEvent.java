package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

public abstract class RegisterColorHandlersEvent extends Event implements IModBusEvent {

    public static class BlockTintSources extends RegisterColorHandlersEvent {

        public record Entry(List<BlockTintSource> sources, Block[] blocks) {
        }

        private final List<Entry> entries = new ArrayList<>();

        public void register(List<BlockTintSource> sources, Block... blocks) {
            entries.add(new Entry(sources, blocks));
        }

        public List<Entry> entries() {
            return entries;
        }
    }

    public static class ItemTintSources extends RegisterColorHandlersEvent {

        public record Entry(Identifier id, MapCodec<? extends ItemTintSource> codec) {
        }

        private final List<Entry> entries = new ArrayList<>();

        public void register(Identifier id, MapCodec<? extends ItemTintSource> codec) {
            entries.add(new Entry(id, codec));
        }

        public List<Entry> entries() {
            return entries;
        }
    }
}
