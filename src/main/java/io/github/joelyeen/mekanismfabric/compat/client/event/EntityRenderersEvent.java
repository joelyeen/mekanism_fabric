package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.player.PlayerModelType;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public abstract class EntityRenderersEvent extends Event implements IModBusEvent {

    public static class RegisterRenderers extends EntityRenderersEvent {

        public record EntityEntry<T extends Entity>(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        }

        public record BlockEntityEntry<T extends BlockEntity, S extends BlockEntityRenderState>(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
        }

        private final List<EntityEntry<?>> entities = new ArrayList<>();
        private final List<BlockEntityEntry<?, ?>> blockEntities = new ArrayList<>();

        public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
            entities.add(new EntityEntry<>(type, provider));
        }

        public <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T, S> provider) {
            blockEntities.add(new BlockEntityEntry<>(type, provider));
        }

        public List<EntityEntry<?>> entities() {
            return entities;
        }

        public List<BlockEntityEntry<?, ?>> blockEntities() {
            return blockEntities;
        }
    }

    public static class RegisterLayerDefinitions extends EntityRenderersEvent {

        /** Fabric's model layer registry moved between versions, so it is found reflectively. */
        private static void registerWithFabric(ModelLayerLocation layer, Supplier<LayerDefinition> supplier) {
            for (String name : new String[]{"net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry", "net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry"}) {
                try {
                    Class<?> registry = Class.forName(name);
                    for (java.lang.reflect.Method method : registry.getMethods()) {
                        if (method.getName().equals("registerModelLayer") && method.getParameterCount() == 2) {
                            Class<?> provider = method.getParameterTypes()[1];
                            Object proxy = java.lang.reflect.Proxy.newProxyInstance(provider.getClassLoader(), new Class<?>[]{provider}, (_, m, _) -> m.isDefault() ? null : supplier.get());
                            method.invoke(null, layer, proxy);
                            return;
                        }
                    }
                } catch (ClassNotFoundException ignored) {
                    //try the next name
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException("Failed to register model layer " + layer, e);
                }
            }
            org.slf4j.LoggerFactory.getLogger("mekanism/layers").warn("No Fabric model layer registry found, {} will be missing", layer);
        }

        private final List<Runnable> pending = new ArrayList<>();

        public void registerLayerDefinition(ModelLayerLocation layer, Supplier<LayerDefinition> supplier) {
            LayerDefinitions.add(layer, supplier);
            registerWithFabric(layer, supplier);
        }
    }

    /** Collected layer definitions. Wiring into the model baker is still to do. */
    public static final class LayerDefinitions {

        private static final java.util.Map<ModelLayerLocation, Supplier<LayerDefinition>> DEFINITIONS = new java.util.LinkedHashMap<>();

        private LayerDefinitions() {
        }

        static void add(ModelLayerLocation layer, Supplier<LayerDefinition> supplier) {
            DEFINITIONS.put(layer, supplier);
        }

        public static java.util.Map<ModelLayerLocation, Supplier<LayerDefinition>> all() {
            return DEFINITIONS;
        }
    }

    /** Fired after the renderers exist so mods can append layers. Not posted yet. */
    public static class AddLayers extends EntityRenderersEvent {

        private final java.util.Set<PlayerModelType> skins;
        private final java.util.Set<EntityType<?>> entityTypes;
        private final java.util.function.Function<PlayerModelType, AvatarRenderer<AbstractClientPlayer>> playerRenderers;
        private final java.util.function.Function<EntityType<?>, EntityRenderer<?, ?>> renderers;
        private final EntityRendererProvider.Context context;

        public AddLayers(java.util.Set<PlayerModelType> skins, java.util.Set<EntityType<?>> entityTypes,
              java.util.function.Function<PlayerModelType, AvatarRenderer<AbstractClientPlayer>> playerRenderers,
              java.util.function.Function<EntityType<?>, EntityRenderer<?, ?>> renderers, EntityRendererProvider.Context context) {
            this.skins = skins;
            this.entityTypes = entityTypes;
            this.playerRenderers = playerRenderers;
            this.renderers = renderers;
            this.context = context;
        }

        public java.util.Set<PlayerModelType> getSkins() {
            return skins;
        }

        public java.util.Set<EntityType<?>> getEntityTypes() {
            return entityTypes;
        }

        @Nullable
        public AvatarRenderer<AbstractClientPlayer> getPlayerRenderer(PlayerModelType skin) {
            return playerRenderers.apply(skin);
        }

        @Nullable
        public EntityRenderer<?, ?> getRenderer(EntityType<?> type) {
            return renderers.apply(type);
        }

        public EntityRendererProvider.Context getContext() {
            return context;
        }
    }
}
