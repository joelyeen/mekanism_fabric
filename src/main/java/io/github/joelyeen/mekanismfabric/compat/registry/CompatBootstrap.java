package io.github.joelyeen.mekanismfabric.compat.registry;

import io.github.joelyeen.mekanismfabric.compat.bus.IEventBus;
import io.github.joelyeen.mekanismfabric.compat.capabilities.RegisterCapabilitiesEvent;
import io.github.joelyeen.mekanismfabric.compat.bus.SimpleEventBus;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Drives registration. The mod bus plays the role of NeoForge's mod event bus: ported code adds its listeners to
 * {@link #MOD_BUS}, and the Fabric entrypoint calls {@link #fireRegistration()} once everything is wired up.
 */
public final class CompatBootstrap {

    public static final IEventBus MOD_BUS = new SimpleEventBus();

    /**
     * Registries that must be populated first, because later registries build on them
     * (a BlockItem needs its Block, block entities need blocks, and so on).
     * Mekanism's own registries (chemicals and so on) get added in front once they are ported.
     */
    private static final List<ResourceKey<? extends Registry<?>>> FIRST = List.of(
          NeoForgeRegistries.Keys.FLUID_TYPES,
          Registries.SOUND_EVENT,
          //Item properties and block properties read these while the objects are being constructed
          Registries.DATA_COMPONENT_TYPE,
          Registries.MOB_EFFECT,
          Registries.ATTRIBUTE,
          Registries.FLUID,
          Registries.BLOCK,
          Registries.ITEM
    );

    private CompatBootstrap() {
    }

    public static void fireRegistration() {
        NeoForgeRegistries.init();
        io.github.joelyeen.mekanismfabric.compat.common.NeoForgeMod.init();
        io.github.joelyeen.mekanismfabric.compat.fluids.display.FluidSlotDisplays.register(MOD_BUS);
        MOD_BUS.post(new NewRegistryEvent());
        MOD_BUS.post(new NewDatapackRegistryEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.datamaps.RegisterDataMapTypesEvent());
        Set<Identifier> fired = new HashSet<>();
        //Registries that are not vanilla ones (Mekanism's own, and NeoForge stand-ins other than the fluid types) come first, like NeoForge does for mod registries
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
            String namespace = registry.key().identifier().getNamespace();
            if (!namespace.equals("minecraft") && !registry.key().equals(NeoForgeRegistries.Keys.FLUID_TYPES) && fired.add(registry.key().identifier())) {
                fire(registry);
            }
        }
        for (ResourceKey<? extends Registry<?>> key : FIRST) {
            Registry<?> registry = BuiltInRegistries.REGISTRY.getValue(key.identifier());
            if (registry != null && fired.add(key.identifier())) {
                fire(registry);
            }
        }
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
            if (fired.add(registry.key().identifier())) {
                fire(registry);
            }
        }
        for (net.minecraft.network.syncher.EntityDataSerializer<?> serializer : NeoForgeRegistries.ENTITY_DATA_SERIALIZERS) {
            //Fabric rejects EntityDataSerializers.registerSerializer, it wants its own registry so that the ids can be synced
            net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry.register(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS.getKey(serializer), serializer);
        }
        for (io.github.joelyeen.mekanismfabric.compat.attachment.AttachmentType<?> type : NeoForgeRegistries.ATTACHMENT_TYPES) {
            type.bind(NeoForgeRegistries.ATTACHMENT_TYPES.getKey(type));
        }
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.events.RegisterSpawnPlacementsEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.events.EntityAttributeCreationEvent());
        net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer.register(io.github.joelyeen.mekanismfabric.compat.crafting.CompoundIngredient.SERIALIZER);
        net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer.register(io.github.joelyeen.mekanismfabric.compat.crafting.DifferenceIngredient.SERIALIZER);
        net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer.register(io.github.joelyeen.mekanismfabric.compat.crafting.DataComponentIngredient.SERIALIZER);
        //Capabilities are registered once everything else exists, like NeoForge does
        MOD_BUS.post(new RegisterCapabilitiesEvent());
        io.github.joelyeen.mekanismfabric.compat.capabilities.CapabilityRegistry.logChemicalSummary();
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.network.RegisterPayloadHandlersEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.events.RegisterTooltipAppendersEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.fml.FMLCommonSetupEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.fml.InterModEnqueueEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.common.world.chunk.RegisterTicketControllersEvent());
        MOD_BUS.post(new io.github.joelyeen.mekanismfabric.compat.events.RegisterCauldronInteractionEvent.Interaction());
        io.github.joelyeen.mekanismfabric.compat.NeoForge.EVENT_BUS.post(new io.github.joelyeen.mekanismfabric.compat.permission.PermissionGatherEvent.Nodes());
        io.github.joelyeen.mekanismfabric.compat.events.ServerEventBridge.init();
        //Mekanism creates its recipe cache manager in common setup, so the reload listeners can only be collected afterwards
        io.github.joelyeen.mekanismfabric.compat.NeoForge.EVENT_BUS.post(new io.github.joelyeen.mekanismfabric.compat.events.AddServerReloadListenersEvent());
    }

    private static void fire(Registry<?> registry) {
        MOD_BUS.post(new RegisterEvent(registry.key(), registry));
    }
}
