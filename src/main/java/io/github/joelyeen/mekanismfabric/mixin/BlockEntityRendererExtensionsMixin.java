package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlockEntityRendererExtension;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Makes BlockEntityRenderer really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(BlockEntityRenderer.class)
public interface BlockEntityRendererExtensionsMixin<T extends BlockEntity> extends IBlockEntityRendererExtension<T> {
}
