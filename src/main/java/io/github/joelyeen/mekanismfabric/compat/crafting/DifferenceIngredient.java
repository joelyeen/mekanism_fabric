package io.github.joelyeen.mekanismfabric.compat.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Matches {@code base} but not {@code subtracted}. */
public record DifferenceIngredient(Ingredient base, Ingredient subtracted) implements CustomIngredient {

    public static final Serializer SERIALIZER = new Serializer();

    public static Ingredient of(Ingredient base, Ingredient subtracted) {
        return new DifferenceIngredient(base, subtracted).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        return base.test(stack) && !subtracted.test(stack);
    }

    @Override
    public Stream<Holder<Item>> items() {
        return base.items().filter(holder -> !subtracted.acceptsItem(holder));
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    public static final class Serializer implements CustomIngredientSerializer<DifferenceIngredient> {

        private static final Identifier ID = Identifier.fromNamespaceAndPath("neoforge", "difference");
        private static final MapCodec<DifferenceIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Ingredient.CODEC.fieldOf("base").forGetter(DifferenceIngredient::base),
              Ingredient.CODEC.fieldOf("subtracted").forGetter(DifferenceIngredient::subtracted)
        ).apply(instance, DifferenceIngredient::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, DifferenceIngredient> STREAM_CODEC = StreamCodec.composite(
              Ingredient.CONTENTS_STREAM_CODEC, DifferenceIngredient::base,
              Ingredient.CONTENTS_STREAM_CODEC, DifferenceIngredient::subtracted,
              DifferenceIngredient::new);

        @Override
        public Identifier getIdentifier() {
            return ID;
        }

        @Override
        public MapCodec<DifferenceIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DifferenceIngredient> getStreamCodec() {
            return STREAM_CODEC;
        }
    }
}
