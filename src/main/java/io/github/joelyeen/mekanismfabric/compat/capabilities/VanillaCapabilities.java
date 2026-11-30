package io.github.joelyeen.mekanismfabric.compat.capabilities;

import io.github.joelyeen.mekanismfabric.compat.transfer.item.ContainerResourceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stand-ins for the providers NeoForge registers for vanilla blocks ({@code CapabilityHooks.registerVanillaProviders}). They are used as a fallback
 * by {@link CapabilityRegistry#queryBlock} when no registered provider exists for the block or block entity type.
 * <p>
 * Done: item handlers for chests (double chests combined), {@link WorldlyContainerHolder} blocks (composter) and any {@link Container} block entity
 * (sided when it is a {@code WorldlyContainer}). Not done: cauldron and other vanilla fluid handlers, entity (minecart/boat) item handlers.
 */
final class VanillaCapabilities {

    private VanillaCapabilities() {
    }

    /**
     * NeoForge registers an item handler entity capability for players (their whole inventory including armor and offhand). Mekanism's chargepad
     * depends on it to charge worn and carried items.
     */
    @SuppressWarnings("unchecked")
    static <T, C> T queryEntity(net.minecraft.world.entity.Entity entity, EntityCapability<T, C> capability, C context) {
        if (capability == (EntityCapability<?, ?>) Capabilities.Item.ENTITY && entity instanceof net.minecraft.world.entity.player.Player player) {
            return (T) io.github.joelyeen.mekanismfabric.compat.transfer.access.PlayerInventoryWrapper.of(player).getAllSlots();
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    static <T, C> T queryBlock(Level level, BlockCapability<T, C> capability, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
        if (capability != (BlockCapability<?, ?>) Capabilities.Item.BLOCK) {
            return null;
        }
        Direction side = context instanceof Direction direction ? direction : null;
        Container container = null;
        if (state.getBlock() instanceof ChestBlock chest) {
            //true: ignore a block above the chest, like hoppers do
            container = ChestBlock.getContainer(chest, state, level, pos, true);
        } else if (state.getBlock() instanceof WorldlyContainerHolder holder) {
            container = holder.getContainer(state, level, pos);
        }
        if (container == null && blockEntity instanceof Container blockEntityContainer) {
            container = blockEntityContainer;
        }
        if (container == null || container.getContainerSize() == 0) {
            return null;
        }
        return (T) new ContainerResourceHandler(container, side);
    }
}
