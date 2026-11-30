package io.github.joelyeen.mekanismfabric.compat.crafting;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import java.util.List;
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

/** Matches if any child ingredient matches. */
public record CompoundIngredient(List<Ingredient> children) implements CustomIngredient {

    public static final Serializer SERIALIZER = new Serializer();

    public static Ingredient of(Ingredient... children) {
        if (children.length == 1) {
            return children[0];
        }
        return new CompoundIngredient(List.of(children)).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        for (Ingredient child : children) {
            if (child.test(stack)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public Stream<Holder<Item>> items() {
        return children.stream().flatMap(Ingredient::items).distinct();
    }

    @Override
    public boolean requiresTesting() {
        return children.stream().anyMatch(child -> !child.isSimple());
    }

    @Override
    public CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }

    public static final class Serializer implements CustomIngredientSerializer<CompoundIngredient> {

        private static final Identifier ID = Identifier.fromNamespaceAndPath("neoforge", "compound");
        private static final MapCodec<CompoundIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
              Ingredient.CODEC.listOf().fieldOf("children").forGetter(CompoundIngredient::children)
        ).apply(instance, CompoundIngredient::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, CompoundIngredient> STREAM_CODEC =
              Ingredient.CONTENTS_STREAM_CODEC.apply(net.minecraft.network.codec.ByteBufCodecs.list()).map(CompoundIngredient::new, CompoundIngredient::children);

        @Override
        public Identifier getIdentifier() {
            return ID;
        }

        @Override
        public MapCodec<CompoundIngredient> getCodec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CompoundIngredient> getStreamCodec() {
            return STREAM_CODEC;
        }
    }
}
