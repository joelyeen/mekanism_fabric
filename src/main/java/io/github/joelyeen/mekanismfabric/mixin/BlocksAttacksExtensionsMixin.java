package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlocksAttacksExtension;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;

/** Makes BlocksAttacks really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(BlocksAttacks.class)
public abstract class BlocksAttacksExtensionsMixin implements IBlocksAttacksExtension {
}
