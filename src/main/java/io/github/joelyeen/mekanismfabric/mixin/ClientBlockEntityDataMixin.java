package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBlockEntityExtension;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * NeoForge routes the client side block entity sync packet through {@code onDataPacket} (which defaults to
 * {@code handleUpdateTag}); vanilla calls {@code loadWithComponents}, which for Mekanism decodes an update tag with the save codecs.
 */
@Mixin(ClientPacketListener.class)
public abstract class ClientBlockEntityDataMixin {

    @Redirect(method = "lambda$handleBlockEntityData$0", require = 0,
          at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;loadWithComponents(Lnet/minecraft/world/level/storage/ValueInput;)V"))
    private void mekanism$onDataPacket(BlockEntity blockEntity, ValueInput input) {
        ((IBlockEntityExtension) blockEntity).onDataPacket(null, input);
    }
}
