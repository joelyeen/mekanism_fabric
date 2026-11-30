package io.github.joelyeen.mekanismfabric.compat.common.inject;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** Injected into {@code BlockEntityRenderer}, parameterized by its block entity type. */
public interface IBlockEntityRendererExtension<T extends BlockEntity> {

    default AABB getRenderBoundingBox(T blockEntity) {
        return new AABB(blockEntity.getBlockPos());
    }
}
