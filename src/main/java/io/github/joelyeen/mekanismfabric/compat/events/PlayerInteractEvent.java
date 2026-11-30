package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public abstract class PlayerInteractEvent extends PlayerEvent {

    private final InteractionHand hand;
    private final BlockPos pos;
    private final Level level;

    protected PlayerInteractEvent(Player player, InteractionHand hand, BlockPos pos, Level level) {
        super(player);
        this.hand = hand;
        this.pos = pos;
        this.level = level;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public ItemStack getItemStack() {
        return getEntity().getItemInHand(hand);
    }

    public BlockPos getPos() {
        return pos;
    }

    public Level getLevel() {
        return level;
    }

    /**
     * Fired from {@code UseBlockCallback}, before vanilla handles the interaction. {@link #setUseBlock(TriState)} with {@link TriState#TRUE}
     * forces the block to be used even if the player is sneaking with an item; {@link #setUseItem(TriState)} with {@link TriState#FALSE}
     * stops the held item from being used afterwards.
     */
    public static class RightClickBlock extends PlayerInteractEvent implements ICancellableEvent {

        private final BlockHitResult hitVec;
        private TriState useBlock = TriState.DEFAULT;
        private TriState useItem = TriState.DEFAULT;

        public RightClickBlock(Player player, InteractionHand hand, BlockPos pos, BlockHitResult hitVec, Level level) {
            super(player, hand, pos, level);
            this.hitVec = hitVec;
        }

        public BlockHitResult getHitVec() {
            return hitVec;
        }

        public Direction getFace() {
            return hitVec.getDirection();
        }

        public TriState getUseBlock() {
            return useBlock;
        }

        public TriState getUseItem() {
            return useItem;
        }

        public void setUseBlock(TriState triggerBlock) {
            this.useBlock = triggerBlock;
        }

        public void setUseItem(TriState triggerItem) {
            this.useItem = triggerItem;
        }
    }
}
