package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.attachment.inject.IAttachmentHolder;
import io.github.joelyeen.mekanismfabric.compat.common.inject.IEntityExtension;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Entity really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Entity.class)
public abstract class EntityExtensionsMixin implements IAttachmentHolder, IEntityExtension {
}
