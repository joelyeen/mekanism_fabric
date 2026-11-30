package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlockStateExtension;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;

/** Makes BlockBehaviour.BlockStateBase really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockBehaviourBlockStateBaseExtensionsMixin implements IBlockStateExtension {
}
