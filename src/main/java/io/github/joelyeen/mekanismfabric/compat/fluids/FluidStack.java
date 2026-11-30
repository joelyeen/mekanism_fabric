package io.github.joelyeen.mekanismfabric.compat.fluids;

import io.github.joelyeen.mekanismfabric.compat.transfer.fluid.FluidResource;
import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * A fluid with a mutable amount (in millibuckets) and optional data components. Like an item stack, an empty stack is any
 * stack with no amount or the empty fluid.
 */
public final class FluidStack implements FluidInstance, net.minecraft.core.component.DataComponentHolder {

    public static final FluidStack EMPTY = new FluidStack(Fluids.EMPTY.builtInRegistryHolder(), 0, DataComponentPatch.EMPTY);

    /** {@return whether both stacks have the same fluid, components and amount, treating all empty stacks as equal} */
    public static boolean matches(FluidStack first, FluidStack second) {
        if (first == second) {
            return true;
        } else if (first.isEmpty() || second.isEmpty()) {
            return first.isEmpty() && second.isEmpty();
        }
        return first.amount == second.amount && isSameFluidSameComponents(first, second);
    }

    public static boolean isSameFluid(FluidStack first, FluidStack second) {
        return first.getFluid() == second.getFluid();
    }

    public static boolean isSameFluidSameComponents(FluidStack first, FluidStack second) {
        if (first.isEmpty() || second.isEmpty()) {
            return first.isEmpty() && second.isEmpty();
        }
        return first.getFluid() == second.getFluid() && first.patch.equals(second.patch);
    }

    public static int hashFluidAndComponents(FluidStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        return 31 * System.identityHashCode(stack.getFluid()) + stack.patch.hashCode();
    }

    private final Holder<Fluid> holder;
    private final DataComponentPatch patch;
    private int amount;

    public FluidStack(Fluid fluid, int amount) {
        this(fluid.builtInRegistryHolder(), amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Holder<Fluid> holder, int amount) {
        this(holder, amount, DataComponentPatch.EMPTY);
    }

    public FluidStack(Holder<Fluid> holder, int amount, DataComponentPatch patch) {
        this.holder = Objects.requireNonNull(holder, "holder");
        this.patch = patch;
        this.amount = amount;
    }

    public FluidStack(FluidResource resource, int amount) {
        this(resource.typeHolder(), amount, resource.getComponentsPatch());
    }

    @Override
    public Holder<Fluid> typeHolder() {
        return holder;
    }

    public Holder<Fluid> getFluidHolder() {
        return holder;
    }

    @Override
    public int amount() {
        return isEmpty() ? 0 : amount;
    }

    public int getAmount() {
        return amount();
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void grow(int amount) {
        this.amount += amount;
    }

    public void shrink(int amount) {
        this.amount -= amount;
    }

    @Override
    public DataComponentPatch getComponentsPatch() {
        return patch;
    }

    @Override
    public boolean isEmpty() {
        return amount <= 0 || holder.value() == Fluids.EMPTY;
    }

    public FluidStack copy() {
        return isEmpty() ? EMPTY : new FluidStack(holder, amount, patch);
    }

    public FluidStack copyWithAmount(int amount) {
        return amount <= 0 || holder.value() == Fluids.EMPTY ? EMPTY : new FluidStack(holder, amount, patch);
    }

    public FluidType getFluidType() {
        return FluidTypes.of(getFluid());
    }

    public FluidResource toResource() {
        return FluidResource.of(holder, patch);
    }

    /** NeoForge returns the hover name plus any component-provided lines; we only have the name. */
    public java.util.List<Component> getTooltipLines(net.minecraft.world.item.Item.TooltipContext context, net.minecraft.world.entity.player.Player player,
          net.minecraft.world.item.TooltipFlag flag) {
        java.util.List<Component> lines = new java.util.ArrayList<>();
        lines.add(getHoverName());
        return lines;
    }

    public Component getHoverName() {
        return getFluidType().getDescription(this);
    }

    public String getDescriptionId() {
        return getFluidType().getDescriptionId(this);
    }

    @Override
    public DataComponentMap getComponents() {
        return net.minecraft.core.component.PatchedDataComponentMap.fromPatch(DataComponentMap.EMPTY, patch);
    }

    @Override
    public <T> T get(DataComponentType<? extends T> type) {
        return patch.get(DataComponentMap.EMPTY, type);
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof FluidStack other && matches(this, other);
    }

    @Override
    public int hashCode() {
        return 31 * hashFluidAndComponents(this) + amount();
    }

    @Override
    public String toString() {
        return isEmpty() ? "FluidStack{empty}" : amount + " " + holder.getRegisteredName();
    }
}
