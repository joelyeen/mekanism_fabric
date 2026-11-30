package io.github.joelyeen.mekanismfabric.compat.transfer.fluid;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/** Placing and picking up fluids in the world, like NeoForge's {@code FluidUtil}. Waterlogging and fluid vaporization are not handled yet. */
public final class FluidUtil {

    private FluidUtil() {
    }

    /** Places a source block of the fluid if the position can take it. */
    public static boolean tryPlaceFluid(FluidResource resource, @Nullable Player player, Level level, BlockPos pos, boolean doPlace) {
        Fluid fluid = resource.getFluid();
        if (resource.isEmpty() || !fluid.isSource(fluid.defaultFluidState()) && !(fluid instanceof FlowingFluid)) {
            return false;
        }
        BlockState existing = level.getBlockState(pos);
        if (!existing.isAir() && !existing.canBeReplaced(fluid)) {
            return false;
        }
        if (!resource.getFluidType().canBePlacedInLevel(level, pos, resource.toStack(FluidType.BUCKET_VOLUME))) {
            return false;
        }
        if (doPlace) {
            Fluid source = fluid instanceof FlowingFluid flowing ? flowing.getSource() : fluid;
            if (!level.isClientSide() && !existing.isAir() && existing.getFluidState().isEmpty()) {
                level.destroyBlock(pos, true);
            }
            return level.setBlock(pos, source.defaultFluidState().createLegacyBlock(), Block.UPDATE_ALL_IMMEDIATE);
        }
        return true;
    }

    /** Takes a bucket of fluid from the handler and places it, returning what was placed. */
    public static FluidStack tryPlaceFluid(ResourceHandler<FluidResource> handler, @Nullable Player player, Level level, BlockPos pos, boolean doPlace,
          @Nullable TransactionContext transaction) {
        try (Transaction nested = transaction == null ? Transaction.openRoot() : Transaction.open(transaction)) {
            for (int i = 0; i < handler.size(); i++) {
                FluidResource resource = handler.getResource(i);
                if (resource.isEmpty() || handler.getAmountAsLong(i) < FluidType.BUCKET_VOLUME) {
                    continue;
                }
                if (!tryPlaceFluid(resource, player, level, pos, false)) {
                    continue;
                }
                if (handler.extract(i, resource, FluidType.BUCKET_VOLUME, nested) != FluidType.BUCKET_VOLUME) {
                    continue;
                }
                if (doPlace && !tryPlaceFluid(resource, player, level, pos, true)) {
                    continue;
                }
                nested.commit();
                return resource.toStack(FluidType.BUCKET_VOLUME);
            }
        }
        return FluidStack.EMPTY;
    }

    /** Picks up a source fluid block into the handler, returning what was picked up. */
    public static FluidStack tryPickupFluid(ResourceHandler<FluidResource> handler, @Nullable Player player, Level level, BlockPos pos,
          @Nullable TransactionContext transaction) {
        FluidState fluidState = level.getFluidState(pos);
        if (fluidState.isEmpty() || !fluidState.isSource()) {
            return FluidStack.EMPTY;
        }
        FluidResource resource = FluidResource.of(fluidState.getType());
        try (Transaction nested = transaction == null ? Transaction.openRoot() : Transaction.open(transaction)) {
            if (handler.insert(resource, FluidType.BUCKET_VOLUME, nested) != FluidType.BUCKET_VOLUME) {
                return FluidStack.EMPTY;
            }
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof BucketPickup pickup) {
                if (pickup.pickupBlock(player, level, pos, state).isEmpty()) {
                    return FluidStack.EMPTY;
                }
            } else if (!level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL_IMMEDIATE)) {
                return FluidStack.EMPTY;
            }
            nested.commit();
        }
        return resource.toStack(FluidType.BUCKET_VOLUME);
    }

    /** Moves fluid between the held item and the handler. Not implemented yet, so buckets cannot be used on tanks this way. */
    public static boolean interactWithFluidHandler(Player player, InteractionHand hand, @Nullable BlockPos pos, ResourceHandler<FluidResource> handler,
          @Nullable TransactionContext transaction) {
        return false;
    }
}
