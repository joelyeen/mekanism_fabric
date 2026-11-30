package io.github.joelyeen.mekanismfabric.compat.crafting;

import com.mojang.serialization.Codec;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.material.Fluid;

/** A predicate on {@link FluidStack}s. */
public abstract class FluidIngredient {

    private static final Codec<FluidIngredient> BASE_CODEC = Codec.lazyInitialized(() -> Codec.either(SimpleFluidIngredient.CODEC, CompoundFluidIngredient.CODEC).xmap(
          either -> either.map(simple -> (FluidIngredient) simple, compound -> (FluidIngredient) compound),
          ingredient -> {
              if (ingredient instanceof SimpleFluidIngredient simple) {
                  return com.mojang.datafixers.util.Either.left(simple);
              } else if (ingredient instanceof CompoundFluidIngredient compound) {
                  return com.mojang.datafixers.util.Either.right(compound);
              }
              throw new IllegalStateException("Fluid ingredient type has no codec yet: " + ingredient.getClass().getName());
          }));
    /** Accepts a bare fluid id, {@code #tag}, or list of ids, like NeoForge's shorthand. */
    private static final Codec<FluidIngredient> SHORTHAND_CODEC = net.minecraft.core.registries.BuiltInRegistries.FLUID.holderByNameCodec().listOf().xmap(
          list -> (FluidIngredient) new SimpleFluidIngredient(HolderSet.direct(list)), FluidIngredient::fluidsAsList);
    private static final Codec<FluidIngredient> TAG_CODEC = net.minecraft.core.registries.codec.HolderSetCodec.create(net.minecraft.core.registries.Registries.FLUID,
          net.minecraft.core.registries.BuiltInRegistries.FLUID.holderByNameCodec(), false).xmap(
          set -> (FluidIngredient) new SimpleFluidIngredient(set), ingredient -> ((SimpleFluidIngredient) ingredient).fluidSet());
    public static final Codec<FluidIngredient> CODEC = Codec.withAlternative(Codec.withAlternative(BASE_CODEC, TAG_CODEC), SHORTHAND_CODEC);

    private java.util.List<Holder<Fluid>> fluidsAsList() {
        return fluids();
    }

    public static FluidIngredient of(HolderSet<Fluid> fluids) {
        return new SimpleFluidIngredient(fluids);
    }

    public static FluidIngredient of(Fluid... fluids) {
        return of(HolderSet.direct(Fluid::builtInRegistryHolder, fluids));
    }

    public static FluidIngredient empty() {
        return of(HolderSet.empty());
    }

    public abstract boolean test(FluidStack stack);

    /** {@return the fluids this ingredient can match, ignoring components} */
    public abstract List<Holder<Fluid>> fluids();

    /** {@return whether the ingredient only checks the fluid type} */
    public abstract boolean isSimple();

    /** {@return a slot display showing each matching fluid (amount 1; wrappers resize it)} */
    public net.minecraft.world.item.crafting.display.SlotDisplay display() {
        return new net.minecraft.world.item.crafting.display.SlotDisplay.Composite(fluids().stream()
              .<net.minecraft.world.item.crafting.display.SlotDisplay>map(holder -> new io.github.joelyeen.mekanismfabric.compat.fluids.display.FluidStackSlotDisplay(
                    new io.github.joelyeen.mekanismfabric.compat.fluids.FluidStackTemplate(holder, 1, net.minecraft.core.component.DataComponentPatch.EMPTY)))
              .toList());
    }

    public boolean isEmpty() {
        return fluids().isEmpty();
    }
}
