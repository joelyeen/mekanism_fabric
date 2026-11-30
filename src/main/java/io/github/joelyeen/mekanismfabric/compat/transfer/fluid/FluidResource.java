package io.github.joelyeen.mekanismfabric.compat.transfer.fluid;

import io.github.joelyeen.mekanismfabric.compat.transfer.resource.RegisteredResource;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * An immutable fluid type plus optional data components, without an amount. Fluids have no default components, so the
 * patch is the full set of components.
 */
public final class FluidResource implements RegisteredResource<Fluid>, DataComponentGetter {

    public static final FluidResource EMPTY = new FluidResource(Fluids.EMPTY.builtInRegistryHolder(), DataComponentPatch.EMPTY);

    private static final Codec<FluidResource> RAW_CODEC = RecordCodecBuilder.create(instance -> instance.group(
          io.github.joelyeen.mekanismfabric.compat.registry.HolderCodecs.byName(BuiltInRegistries.FLUID).fieldOf("id").forGetter(FluidResource::typeHolder),
          DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidResource::getComponentsPatch)
    ).apply(instance, FluidResource::new));

    /** Same format as {@link #CODEC}, but also accepts the empty resource. */
    public static final Codec<FluidResource> OPTIONAL_CODEC = RAW_CODEC;

    /** Codec for a non-empty resource. */
    public static final Codec<FluidResource> CODEC = RAW_CODEC.validate(
          resource -> resource.isEmpty() ? DataResult.error(() -> "Fluid must not be empty") : DataResult.success(resource));

    /** Accepts the empty resource. */
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidResource> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.holderRegistry(Registries.FLUID), FluidResource::typeHolder,
          DataComponentPatch.STREAM_CODEC, FluidResource::getComponentsPatch,
          FluidResource::new);

    public static FluidResource of(io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack stack) {
        return of(stack.getFluidHolder(), stack.getComponentsPatch());
    }

    public static FluidResource of(io.github.joelyeen.mekanismfabric.compat.fluids.FluidStackTemplate template) {
        return of(template.typeHolder(), template.getComponentsPatch());
    }

    public static FluidResource of(Fluid fluid) {
        return of(fluid, DataComponentPatch.EMPTY);
    }

    public static FluidResource of(Fluid fluid, DataComponentPatch patch) {
        return fluid == Fluids.EMPTY ? EMPTY : new FluidResource(fluid.builtInRegistryHolder(), patch);
    }

    public static FluidResource of(Holder<Fluid> fluid) {
        return of(fluid, DataComponentPatch.EMPTY);
    }

    public static FluidResource of(Holder<Fluid> fluid, DataComponentPatch patch) {
        return fluid.value() == Fluids.EMPTY ? EMPTY : new FluidResource(fluid, patch);
    }

    private final Holder<Fluid> fluid;
    private final DataComponentPatch patch;

    private FluidResource(Holder<Fluid> fluid, DataComponentPatch patch) {
        this.fluid = fluid;
        this.patch = patch;
    }

    @Override
    public boolean isEmpty() {
        return fluid.value() == Fluids.EMPTY;
    }

    @Override
    public Holder<Fluid> typeHolder() {
        return fluid;
    }

    public Fluid getFluid() {
        return fluid.value();
    }

    public DataComponentPatch getComponentsPatch() {
        return patch;
    }

    @Override
    public <T> T get(DataComponentType<? extends T> type) {
        return patch.get(DataComponentMap.EMPTY, type);
    }

    public <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return get(type.get());
    }

    public FluidType getFluidType() {
        return FluidTypes.of(getFluid());
    }

    /** {@return a stack of this fluid with the given amount, or the empty stack if the amount is not positive} */
    public FluidStack toStack(int amount) {
        return amount <= 0 || isEmpty() ? FluidStack.EMPTY : new FluidStack(fluid, amount, patch);
    }

    public Component getHoverName() {
        return getFluidType().getDescription(toStack(1));
    }

    /** {@return whether the stack has the same fluid and components as this resource}. The amount is ignored. */
    public boolean matches(FluidStack stack) {
        return !stack.isEmpty() && stack.getFluid() == getFluid() && stack.getComponentsPatch().equals(patch);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return obj instanceof FluidResource other && fluid.value() == other.fluid.value() && patch.equals(other.patch);
    }

    @Override
    public int hashCode() {
        return 31 * System.identityHashCode(fluid.value()) + patch.hashCode();
    }

    @Override
    public String toString() {
        return isEmpty() ? "FluidResource{empty}" : "FluidResource{" + fluid.getRegisteredName() + (patch.isEmpty() ? "" : " " + patch) + "}";
    }
}
