package io.github.joelyeen.mekanismfabric.compat.capabilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Holds every registered capability provider and answers queries. Providers are asked in registration order and the
 * first non-null answer wins. For blocks, providers registered for the block are asked before providers registered for
 * the block entity type.
 * <p>
 * Registration only happens through {@link RegisterCapabilitiesEvent}, which is fired once by
 * {@code CompatBootstrap.fireRegistration()}.
 */
public final class CapabilityRegistry {

    private static final Map<BlockCapability<?, ?>, Map<Block, List<IBlockCapabilityProvider<?, ?>>>> BLOCK_PROVIDERS = new IdentityHashMap<>();
    private static final Map<BlockCapability<?, ?>, Map<BlockEntityType<?>, List<ICapabilityProvider<?, ?, ?>>>> BLOCK_ENTITY_PROVIDERS = new IdentityHashMap<>();
    private static final Map<ItemCapability<?, ?>, Map<Item, List<ICapabilityProvider<ItemStack, ?, ?>>>> ITEM_PROVIDERS = new IdentityHashMap<>();
    private static final Map<EntityCapability<?, ?>, Map<EntityType<?>, List<ICapabilityProvider<Entity, ?, ?>>>> ENTITY_PROVIDERS = new IdentityHashMap<>();
    private static final Set<BlockCapability<?, ?>> PROXYABLE = new HashSet<>();

    private CapabilityRegistry() {
    }

    // ---- registration (package-private, used by RegisterCapabilitiesEvent) ----

    static synchronized void addBlock(BlockCapability<?, ?> capability, IBlockCapabilityProvider<?, ?> provider, Block block) {
        BLOCK_PROVIDERS.computeIfAbsent(capability, key -> new HashMap<>()).computeIfAbsent(block, key -> new ArrayList<>()).add(provider);
    }

    static synchronized void addBlockEntity(BlockCapability<?, ?> capability, ICapabilityProvider<?, ?, ?> provider, BlockEntityType<?> type) {
        BLOCK_ENTITY_PROVIDERS.computeIfAbsent(capability, key -> new HashMap<>()).computeIfAbsent(type, key -> new ArrayList<>()).add(provider);
    }

    static synchronized void addItem(ItemCapability<?, ?> capability, ICapabilityProvider<ItemStack, ?, ?> provider, ItemLike item) {
        ITEM_PROVIDERS.computeIfAbsent(capability, key -> new HashMap<>()).computeIfAbsent(item.asItem(), key -> new ArrayList<>()).add(provider);
    }

    static synchronized void addEntity(EntityCapability<?, ?> capability, ICapabilityProvider<Entity, ?, ?> provider, EntityType<?> type) {
        ENTITY_PROVIDERS.computeIfAbsent(capability, key -> new HashMap<>()).computeIfAbsent(type, key -> new ArrayList<>()).add(provider);
    }

    static synchronized void markProxyable(BlockCapability<?, ?> capability) {
        PROXYABLE.add(capability);
    }

    public static synchronized boolean isProxyable(BlockCapability<?, ?> capability) {
        return PROXYABLE.contains(capability);
    }

    // ---- queries ----

    /**
     * Queries a block capability. {@code state} and {@code blockEntity} may be {@code null}, in which case they are looked up.
     *
     * @return the capability, or {@code null} if no provider supplies one
     */
    public static <T, C> T queryBlock(Level level, BlockCapability<T, C> capability, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
        if (state == null) {
            state = level.getBlockState(pos);
        }
        if (blockEntity == null && state.hasBlockEntity()) {
            blockEntity = level.getBlockEntity(pos);
        }
        T result = queryBlockResolved(level, capability, pos, state, blockEntity, context);
        if (blockEntity != null && CHEMICAL_PATH.equals(capability.name().getPath())) {
            diagChemicalQuery(capability, pos, blockEntity, context, result);
        }
        return result;
    }

    @SuppressWarnings("unchecked")
    private static <T, C> T queryBlockResolved(Level level, BlockCapability<T, C> capability, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
        List<IBlockCapabilityProvider<?, ?>> blockProviders;
        List<ICapabilityProvider<?, ?, ?>> entityProviders = List.of();
        synchronized (CapabilityRegistry.class) {
            Map<Block, List<IBlockCapabilityProvider<?, ?>>> byBlock = BLOCK_PROVIDERS.get(capability);
            blockProviders = byBlock == null ? List.of() : List.copyOf(byBlock.getOrDefault(state.getBlock(), List.of()));
            if (blockEntity != null) {
                Map<BlockEntityType<?>, List<ICapabilityProvider<?, ?, ?>>> byType = BLOCK_ENTITY_PROVIDERS.get(capability);
                if (byType != null) {
                    entityProviders = List.copyOf(byType.getOrDefault(blockEntity.getType(), List.of()));
                }
            }
        }
        boolean hasProviders = !blockProviders.isEmpty() || !entityProviders.isEmpty();
        for (IBlockCapabilityProvider<?, ?> provider : blockProviders) {
            T result = ((IBlockCapabilityProvider<T, C>) provider).getCapability(level, pos, state, blockEntity, context);
            if (result != null) {
                return result;
            }
        }
        for (ICapabilityProvider<?, ?, ?> provider : entityProviders) {
            T result = ((ICapabilityProvider<BlockEntity, C, T>) provider).getCapability(blockEntity, context);
            if (result != null) {
                return result;
            }
        }
        //Fallback for vanilla blocks (chests, composters, any Container block entity), NeoForge registers these itself.
        //Anything with explicitly registered providers keeps full control over its answer, including null
        return hasProviders ? null : VanillaCapabilities.queryBlock(level, capability, pos, state, blockEntity, context);
    }

    // ---- diagnostics ([mekanism-diag] in the logs) ----

    private static final String CHEMICAL_PATH = "chemical_handler";
    private static final Map<BlockEntityType<?>, String[]> DIAG_KEYS = new java.util.concurrent.ConcurrentHashMap<>();

    private static String diagKey(String prefix, BlockEntityType<?> type, Object context) {
        String[] keys = DIAG_KEYS.computeIfAbsent(type, t -> new String[14]);
        int index = (context instanceof net.minecraft.core.Direction direction ? direction.ordinal() : 6) + (prefix.equals("cap-chem-ok") ? 0 : 7);
        String key = keys[index];
        if (key == null) {
            key = prefix + ":" + net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type) + ":" + context;
            keys[index] = key;
        }
        return key;
    }

    /**
     * Logs the outcome of chemical handler lookups on block entities (rate limited per block entity type and side), so that a missing chemical
     * handler (no provider registered, side disabled by the side configuration, no containers on that side) can be told apart from a working one.
     */
    private static <T, C> void diagChemicalQuery(BlockCapability<T, C> capability, BlockPos pos, BlockEntity blockEntity, C context, T result) {
        BlockEntityType<?> type = blockEntity.getType();
        if (result != null) {
            int size = result instanceof io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler<?> handler ? handler.size() : -1;
            io.github.joelyeen.mekanismfabric.compat.Diag.log(diagKey("cap-chem-ok", type, context), "chemical handler found at {} ({}) side {}: {} with {} container(s)",
                  pos, net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), context, result.getClass().getSimpleName(), size);
            return;
        }
        int providers;
        synchronized (CapabilityRegistry.class) {
            Map<BlockEntityType<?>, List<ICapabilityProvider<?, ?, ?>>> byType = BLOCK_ENTITY_PROVIDERS.get(capability);
            providers = byType == null ? 0 : byType.getOrDefault(type, List.of()).size();
        }
        io.github.joelyeen.mekanismfabric.compat.Diag.log(diagKey("cap-chem-null", type, context),
              "no chemical handler at {} ({}) side {}: {} provider(s) registered for this block entity type (0 = never registered, otherwise the side is disabled in the side config or has no containers)",
              pos, net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), context, providers);
    }

    /** One time summary of which block entity types received a chemical handler provider, called once after capability registration. */
    public static void logChemicalSummary() {
        int types = 0;
        StringBuilder interesting = new StringBuilder();
        synchronized (CapabilityRegistry.class) {
            for (Map.Entry<BlockCapability<?, ?>, Map<BlockEntityType<?>, List<ICapabilityProvider<?, ?, ?>>>> entry : BLOCK_ENTITY_PROVIDERS.entrySet()) {
                if (!CHEMICAL_PATH.equals(entry.getKey().name().getPath())) {
                    continue;
                }
                types += entry.getValue().size();
                for (BlockEntityType<?> type : entry.getValue().keySet()) {
                    String id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type));
                    if (id.contains("chemical_tank") || id.contains("pressurized_tube") || id.contains("isotopic_centrifuge")) {
                        interesting.append(id).append(' ');
                    }
                }
            }
        }
        io.github.joelyeen.mekanismfabric.compat.Diag.log("cap-chem-summary", "chemical handler providers registered for {} block entity types; tanks/tubes/centrifuge among them: {}", types, interesting);
    }

    /**
     * Queries an entity capability.
     *
     * @return the capability, or {@code null} if no provider supplies one
     */
    @SuppressWarnings("unchecked")
    public static <T, C> T queryEntity(Entity entity, EntityCapability<T, C> capability, C context) {
        List<ICapabilityProvider<Entity, ?, ?>> providers;
        synchronized (CapabilityRegistry.class) {
            Map<EntityType<?>, List<ICapabilityProvider<Entity, ?, ?>>> byType = ENTITY_PROVIDERS.get(capability);
            providers = byType == null ? List.of() : List.copyOf(byType.getOrDefault(entity.getType(), List.of()));
        }
        for (ICapabilityProvider<Entity, ?, ?> provider : providers) {
            T result = ((ICapabilityProvider<Entity, C, T>) provider).getCapability(entity, context);
            if (result != null) {
                return result;
            }
        }
        //Fallback for vanilla entities (player inventories), NeoForge registers these itself
        return providers.isEmpty() ? VanillaCapabilities.queryEntity(entity, capability, context) : null;
    }

    /**
     * Queries an item capability. An empty stack never has capabilities.
     *
     * @return the capability, or {@code null} if no provider supplies one
     */
    @SuppressWarnings("unchecked")
    public static <T, C> T queryItem(ItemStack stack, ItemCapability<T, C> capability, C context) {
        if (stack.isEmpty()) {
            return null;
        }
        List<ICapabilityProvider<ItemStack, ?, ?>> providers;
        synchronized (CapabilityRegistry.class) {
            Map<Item, List<ICapabilityProvider<ItemStack, ?, ?>>> byItem = ITEM_PROVIDERS.get(capability);
            providers = byItem == null ? List.of() : List.copyOf(byItem.getOrDefault(stack.getItem(), List.of()));
        }
        for (ICapabilityProvider<ItemStack, ?, ?> provider : providers) {
            T result = ((ICapabilityProvider<ItemStack, C, T>) provider).getCapability(stack, context);
            if (result != null) {
                return result;
            }
        }
        return null;
    }
}
