package io.github.joelyeen.mekanismfabric.compat.fluids;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;

/** An immutable fluid with an amount and components, used for recipe outputs. Create a mutable {@link FluidStack} with {@link #create()}. */
public record FluidStackTemplate(Holder<Fluid> typeHolder, int amount, DataComponentPatch getComponentsPatch) implements FluidInstance {

    public static final MapCodec<FluidStackTemplate> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
          io.github.joelyeen.mekanismfabric.compat.registry.HolderCodecs.byName(BuiltInRegistries.FLUID).fieldOf("id").forGetter(FluidStackTemplate::typeHolder),
          Codec.intRange(1, Integer.MAX_VALUE).fieldOf("amount").forGetter(FluidStackTemplate::amount),
          DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStackTemplate::getComponentsPatch)
    ).apply(instance, FluidStackTemplate::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStackTemplate> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.holderRegistry(Registries.FLUID), FluidStackTemplate::typeHolder,
          ByteBufCodecs.VAR_INT, FluidStackTemplate::amount,
          DataComponentPatch.STREAM_CODEC, FluidStackTemplate::getComponentsPatch,
          FluidStackTemplate::new);

    /** A codec for templates that always have the given amount, so the amount is not serialized. */
    public static MapCodec<FluidStackTemplate> fixedAmountCodec(int amount) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
              io.github.joelyeen.mekanismfabric.compat.registry.HolderCodecs.byName(BuiltInRegistries.FLUID).fieldOf("id").forGetter(FluidStackTemplate::typeHolder),
              DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidStackTemplate::getComponentsPatch)
        ).apply(instance, (holder, patch) -> new FluidStackTemplate(holder, amount, patch)));
    }

    public static StreamCodec<RegistryFriendlyByteBuf, FluidStackTemplate> fixedAmountStreamCodec(int amount) {
        return StreamCodec.composite(
              ByteBufCodecs.holderRegistry(Registries.FLUID), FluidStackTemplate::typeHolder,
              DataComponentPatch.STREAM_CODEC, FluidStackTemplate::getComponentsPatch,
              (holder, patch) -> new FluidStackTemplate(holder, amount, patch));
    }

    public FluidStackTemplate(Fluid fluid, int amount) {
        this(fluid.builtInRegistryHolder(), amount, DataComponentPatch.EMPTY);
    }

    public FluidStackTemplate(Holder<Fluid> holder, int amount) {
        this(holder, amount, DataComponentPatch.EMPTY);
    }

    public static FluidStackTemplate fromStack(FluidStack stack) {
        return new FluidStackTemplate(stack.typeHolder(), stack.amount(), stack.getComponentsPatch());
    }

    public FluidStack create() {
        return new FluidStack(typeHolder, amount, getComponentsPatch);
    }
}
