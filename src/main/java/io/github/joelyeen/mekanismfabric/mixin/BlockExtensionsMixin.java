package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlockExtension;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Block really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Block.class)
public abstract class BlockExtensionsMixin implements IBlockExtension {
}
