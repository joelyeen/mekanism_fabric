package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.inject.IBlockStateModelExtension;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockStateModel.class)
public interface BlockStateModelExtensionsMixin extends IBlockStateModelExtension {
}
