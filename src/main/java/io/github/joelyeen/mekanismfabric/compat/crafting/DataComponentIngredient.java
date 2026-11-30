package io.github.joelyeen.mekanismfabric.compat.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * Matches items from a set whose components match a patch. When {@code strict}, the stack's patch must equal the given
 * one; otherwise it only has to contain every given component value (and lack every removed component).
 */
public record DataComponentIngredient(HolderSet<Item> itemSet, DataComponentPatch components, boolean strict) implements CustomIngredient {

    public static final Serializer SERIALIZER = new Serializer();

    @SafeVarargs
    public static Ingredient of(boolean strict, DataComponentPatch components, Holder<Item>... items) {
        return new DataComponentIngredient(HolderSet.direct(items), components, strict).toVanilla();
    }

    /** {@return whether the components have to match exactly} */
    public boolean componentsExhaustive() {
        return strict;
    }

    @Override
    public boolean test(ItemStack stack) {
        if (!itemSet.contains(stack.typeHolder())) {
            return false;
        }
        DataComponentPatch actual = stack.getComponentsPatch();
        if (strict) {
            return actual.equals(components);
        }
        DataComponentPatch.SplitResult split = components.split();
        for (TypedDataComponent<?> component : split.added()) {
            if (!component.value().equals(stack.get(component.type()))) {
                return false;
            }
        }
        for (DataComponentType<?> removed : split.removed()) {
            if (stack.get(removed) != null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Stream<Holder<Item>> items() {
        return itemSet.stream();
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    public static final class Serializer implements CustomIngredientSerializer<DataComponentIngredient> {

        private static final Identifier ID = Identifier.fromNamespaceAndPath("neoforge", "components");
        private static final MapCodec<DataComponentIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Ingredient.NON_AIR_HOLDER_SET_CODEC.fieldOf("items").forGetter(DataComponentIngredient::itemSet),
              DataComponentPatch.CODEC.fieldOf("components").forGetter(DataComponentIngredient::components),
              com.mojang.serialization.Codec.BOOL.optionalFieldOf("strict", false).forGetter(DataComponentIngredient::strict)
        ).apply(instance, DataComponentIngredient::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, DataComponentIngredient> STREAM_CODEC = StreamCodec.composite(
              ByteBufCodecs.holderSet(Registries.ITEM), DataComponentIngredient::itemSet,
              DataComponentPatch.STREAM_CODEC, DataComponentIngredient::components,
              ByteBufCodecs.BOOL, DataComponentIngredient::strict,
              DataComponentIngredient::new);

        @Override
        public Identifier getIdentifier() {
            return ID;
        }

        @Override
        public MapCodec<DataComponentIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DataComponentIngredient> getStreamCodec() {
            return STREAM_CODEC;
        }
    }
}
