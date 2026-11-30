package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jspecify.annotations.Nullable;

public class RegisterSpawnPlacementsEvent extends Event {

    public enum Operation {
        AND,
        OR,
        REPLACE
    }

    /** Operation is ignored: Mekanism only registers placements for its own entity types. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends net.minecraft.world.entity.LivingEntity> void register(EntityType<T> type, @Nullable SpawnPlacementType placementType,
          Heightmap.@Nullable Types heightmap, SpawnPlacements.SpawnPredicate<T> predicate, Operation operation) {
        SpawnPlacements.register((EntityType) type, placementType, heightmap, (SpawnPlacements.SpawnPredicate) predicate);
    }
}
