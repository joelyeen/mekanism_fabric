package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlockEntityExtension;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Chunk packets carry block entity update tags, so they have to go through {@code handleUpdateTag} like NeoForge does. */
@Mixin(LevelChunk.class)
public abstract class LevelChunkUpdateTagMixin {

    @Redirect(method = "lambda$replaceWithPacketData$0", require = 0,
          at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/world/level/storage/ValueInput;)V"))
    private void mekanism$handleUpdateTag(BlockEntity blockEntity, ValueInput input) {
        ((IBlockEntityExtension) blockEntity).handleUpdateTag(input);
    }
}
