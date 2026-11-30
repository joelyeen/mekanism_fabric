package io.github.joelyeen.mekanismfabric.compat.registry;

import com.mojang.serialization.MapCodec;
import io.github.joelyeen.mekanismfabric.compat.attachment.AttachmentType;
import io.github.joelyeen.mekanismfabric.compat.common.conditions.ICondition;
import io.github.joelyeen.mekanismfabric.compat.world.BiomeModifier;
import io.github.joelyeen.mekanismfabric.compat.world.StructureModifier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class NeoForgeRegistries {

    private NeoForgeRegistries() {
    }

    /** Forces the registries below to be created. */
    public static void init() {
    }

    public static final class Keys {

        private Keys() {
        }

        private static <T> ResourceKey<Registry<T>> key(String path) {
            return ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath("neoforge", path));
        }

        public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = key("attachment_types");
        public static final ResourceKey<Registry<io.github.joelyeen.mekanismfabric.compat.fluids.FluidType>> FLUID_TYPES = key("fluid_type");
        public static final ResourceKey<Registry<net.minecraft.network.syncher.EntityDataSerializer<?>>> ENTITY_DATA_SERIALIZERS = key("entity_data_serializers");
        public static final ResourceKey<Registry<MapCodec<? extends ICondition>>> CONDITION_CODECS = key("condition_codecs");
        public static final ResourceKey<Registry<MapCodec<? extends BiomeModifier>>> BIOME_MODIFIER_SERIALIZERS = key("biome_modifier_serializers");
        public static final ResourceKey<Registry<MapCodec<? extends StructureModifier>>> STRUCTURE_MODIFIER_SERIALIZERS = key("structure_modifier_serializers");
        public static final ResourceKey<Registry<BiomeModifier>> BIOME_MODIFIERS = key("biome_modifier");
        public static final ResourceKey<Registry<StructureModifier>> STRUCTURE_MODIFIERS = key("structure_modifier");
    }

    public static final Registry<AttachmentType<?>> ATTACHMENT_TYPES = new RegistryBuilder<>(Keys.ATTACHMENT_TYPES).create();
    public static final Registry<MapCodec<? extends ICondition>> CONDITION_SERIALIZERS = new RegistryBuilder<>(Keys.CONDITION_CODECS).create();

    public static final Registry<io.github.joelyeen.mekanismfabric.compat.fluids.FluidType> FLUID_TYPES = new RegistryBuilder<>(Keys.FLUID_TYPES).create();
    /** Entries are handed to vanilla's {@code EntityDataSerializers} by {@link CompatBootstrap} once registration is done. */
    public static final Registry<net.minecraft.network.syncher.EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = new RegistryBuilder<>(Keys.ENTITY_DATA_SERIALIZERS).create();
}
