package io.github.joelyeen.mekanismfabric.compat.crafting;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.world.level.material.Fluid;

/**
 * Matches fluids from a set whose components match a predicate. Not serializable yet (there is no JSON form wired up).
 */
public final class DataComponentFluidIngredient extends FluidIngredient {

    private final HolderSet<Fluid> fluidSet;
    private final DataComponentExactPredicate components;
    private final boolean strict;

    public DataComponentFluidIngredient(HolderSet<Fluid> fluidSet, DataComponentExactPredicate components, boolean strict) {
        this.fluidSet = fluidSet;
        this.components = components;
        this.strict = strict;
    }

    @SafeVarargs
    public static DataComponentFluidIngredient of(boolean strict, DataComponentExactPredicate components, Holder<Fluid>... fluids) {
        return new DataComponentFluidIngredient(HolderSet.direct(fluids), components, strict);
    }

    public HolderSet<Fluid> fluidSet() {
        return fluidSet;
    }

    public DataComponentExactPredicate components() {
        return components;
    }

    public boolean isStrict() {
        return strict;
    }

    @Override
    public boolean test(FluidStack stack) {
        if (!fluidSet.contains(stack.typeHolder())) {
            return false;
        }
        if (strict) {
            return components.test(stack);
        }
        return components.test(stack);
    }

    @Override
    public List<Holder<Fluid>> fluids() {
        return fluidSet.stream().toList();
    }

    @Override
    public boolean isSimple() {
        return false;
    }
}
