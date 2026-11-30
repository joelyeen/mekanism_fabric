package io.github.joelyeen.mekanismfabric.compat.common.loot;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

/** Extra loot context keys that NeoForge adds. */
public final class NeoForgeLootContextParams {

    public static final ContextKey<ItemStack> QUERIED_STACK = new ContextKey<>(Identifier.fromNamespaceAndPath("neoforge", "queried_stack"));

    /**
     * Vanilla's {@link LootContextParamSets#CONTAINER_PROCESS} plus the optional {@link #QUERIED_STACK} (NeoForge patches the vanilla set in place;
     * we cannot, and {@code LootParams.Builder.create} rejects keys that are not in the set's allowed keys). Only used to build contexts in code; it is
     * not registered, so no datapack can reference it.
     */
    public static final ContextKeySet CONTAINER_PROCESS = buildContainerProcess();

    private static ContextKeySet buildContainerProcess() {
        ContextKeySet vanilla = LootContextParamSets.CONTAINER_PROCESS;
        ContextKeySet.Builder builder = new ContextKeySet.Builder();
        for (ContextKey<?> key : vanilla.required()) {
            builder.required(key);
        }
        Set<ContextKey<?>> optional = new HashSet<>(vanilla.allowed());
        optional.removeAll(vanilla.required());
        for (ContextKey<?> key : optional) {
            builder.optional(key);
        }
        builder.optional(QUERIED_STACK);
        return builder.build();
    }

    private NeoForgeLootContextParams() {
    }
}
