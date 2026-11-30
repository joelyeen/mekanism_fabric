package io.github.joelyeen.mekanismfabric.compat.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;

/** Entities that send extra data when they spawn. The spawn packet hook is a TODO (docs/PORTING.md). */
public interface IEntityWithComplexSpawn {

    void writeSpawnData(RegistryFriendlyByteBuf buffer);

    void readSpawnData(RegistryFriendlyByteBuf additionalData);
}
