package io.github.joelyeen.mekanismfabric.compat.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;

/** A {@link FluidIngredient} paired with a required amount in millibuckets. */
public record SizedFluidIngredient(FluidIngredient ingredient, int amount) {

    public static final Codec<SizedFluidIngredient> CODEC = RecordCodecBuilder.create(instance -> instance.group(
          FluidIngredient.CODEC.fieldOf("ingredient").forGetter(SizedFluidIngredient::ingredient),
          ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(SizedFluidIngredient::amount)
    ).apply(instance, SizedFluidIngredient::new));
    /** Network form: only simple and compound ingredients can be sent, as they are the only ones with a codec. */
    public static final StreamCodec<RegistryFriendlyByteBuf, SizedFluidIngredient> STREAM_CODEC = StreamCodec.composite(
          ByteBufCodecs.fromCodecWithRegistries(FluidIngredient.CODEC), SizedFluidIngredient::ingredient,
          ByteBufCodecs.VAR_INT, SizedFluidIngredient::amount,
          SizedFluidIngredient::new);

    public SizedFluidIngredient {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
    }

    public static SizedFluidIngredient of(Fluid fluid, int amount) {
        return new SizedFluidIngredient(FluidIngredient.of(fluid), amount);
    }

    public boolean test(FluidStack stack) {
        return ingredient.test(stack) && stack.getAmount() >= amount;
    }
}
