package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.stream.Stream;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/** Injected into {@code EntityType}. */
public interface IEntityTypeExtension {

    default Stream<TagKey<EntityType<?>>> getTags() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.wrapAsHolder((EntityType<?>) this).tags();
    }
}
