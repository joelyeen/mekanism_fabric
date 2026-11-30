package io.github.joelyeen.mekanismfabric.compat.crafting;

import com.mojang.serialization.Codec;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.level.material.Fluid;

/** Matches if any child matches. */
public final class CompoundFluidIngredient extends FluidIngredient {

    public static final Codec<CompoundFluidIngredient> CODEC = Codec.lazyInitialized(() ->
          FluidIngredient.CODEC.listOf().xmap(CompoundFluidIngredient::new, CompoundFluidIngredient::children));

    private final List<FluidIngredient> children;

    public CompoundFluidIngredient(List<FluidIngredient> children) {
        this.children = List.copyOf(children);
    }

    public List<FluidIngredient> children() {
        return children;
    }

    @Override
    public boolean test(FluidStack stack) {
        for (FluidIngredient child : children) {
            if (child.test(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<Holder<Fluid>> fluids() {
        return children.stream().flatMap(child -> child.fluids().stream()).distinct().toList();
    }

    @Override
    public boolean isSimple() {
        return children.stream().allMatch(FluidIngredient::isSimple);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof CompoundFluidIngredient other && children.equals(other.children);
    }

    @Override
    public int hashCode() {
        return children.hashCode();
    }
}
