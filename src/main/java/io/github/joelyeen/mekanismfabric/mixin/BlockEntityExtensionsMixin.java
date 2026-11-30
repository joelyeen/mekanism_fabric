package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.attachment.inject.IAttachmentHolder;
import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlockEntityExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Makes BlockEntity really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(BlockEntity.class)
public abstract class BlockEntityExtensionsMixin implements IBlockEntityExtension, IAttachmentHolder {
}
