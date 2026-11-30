package io.github.joelyeen.mekanismfabric.compat.client.effects;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.client.ClientBootstrap;
import io.github.joelyeen.mekanismfabric.compat.client.CustomBlockOutlineRenderer;
import io.github.joelyeen.mekanismfabric.compat.client.IItemDecorator;
import io.github.joelyeen.mekanismfabric.compat.client.event.ExtractBlockOutlineRenderStateEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterFeatureRenderersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterItemDecorationsEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterParticleGroupsEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterParticleProvidersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.event.RegisterPictureInPictureRenderersEvent;
import io.github.joelyeen.mekanismfabric.compat.client.renderstate.RegisterRenderStateModifiersEvent;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ExtractItemDecorationsCallback;
import net.fabricmc.fabric.api.client.rendering.v1.FeatureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.PictureInPictureRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Wires the client effect registrations that nothing posted or applied before: item decorations, particle providers and
 * groups, feature renderers (bolts, lasers, billboards, outlines), picture-in-picture renderers, render state modifiers and
 * custom block outlines.
 * <p>
 * Every hook below was checked against the 26.3 API dump / javap of the merged jar and fabric-rendering-v1 27.3.2 /
 * fabric-particles-v1 5.0.29:
 * <ul>
 *   <li>feature renderers: {@code FeatureRendererRegistry.register(FeatureRendererType, Supplier)}; Fabric's FeatureRenderDispatcherMixin
 *       copies them into the dispatcher's {@code FeatureRendererMap} at construction (so this MUST run during client init).</li>
 *   <li>submits: {@link SpecialSubmits} -> {@code OrderedSubmitNodeCollector#submitCustom(SubmitRenderPhases.X, node)}.</li>
 *   <li>PiP: {@code PictureInPictureRendererRegistry.register(Factory)} (also needs to run before the GuiRenderer is built).</li>
 *   <li>item decorations: {@code ExtractItemDecorationsCallback.EVENT}.</li>
 *   <li>block outlines: {@code LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION} + {@code LevelRenderEvents.BEFORE_BLOCK_OUTLINE}.</li>
 *   <li>particle groups / render state modifiers: no Fabric API, see ParticleEngineGroupsMixin / EntityStateModifiersMixin.</li>
 * </ul>
 * Call {@link #init()} once from {@code ClientBootstrap.init()} AFTER the {@code MekanismClient} construction / particle provider
 * event (it reads {@code ClientBootstrap.particleProviders}).
 */
public final class ClientEffects {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/client-effects");

    private static final List<RegisterFeatureRenderersEvent.Entry> FEATURE_RENDERERS = new ArrayList<>();
    private static final List<RegisterParticleGroupsEvent.Entry> PARTICLE_GROUPS = new ArrayList<>();
    private static final List<RegisterPictureInPictureRenderersEvent.Entry> PIPS = new ArrayList<>();
    private static final List<RegisterRenderStateModifiersEvent.Entry> STATE_MODIFIERS = new ArrayList<>();
    private static final Map<Item, List<IItemDecorator>> DECORATORS = new LinkedHashMap<>();
    /** Custom block outline renderers collected during the last outline extraction. */
    private static final List<CustomBlockOutlineRenderer> PENDING_OUTLINES = new ArrayList<>();
    private static List<ParticleRenderType> particleOrder;
    private static boolean modifierWarned;
    private static boolean initialized;

    private ClientEffects() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        RegisterFeatureRenderersEvent features = new RegisterFeatureRenderersEvent();
        CompatBootstrap.MOD_BUS.post(features);
        FEATURE_RENDERERS.addAll(features.entries());

        RegisterParticleGroupsEvent groups = new RegisterParticleGroupsEvent();
        CompatBootstrap.MOD_BUS.post(groups);
        PARTICLE_GROUPS.addAll(groups.entries());

        RegisterPictureInPictureRenderersEvent pips = new RegisterPictureInPictureRenderersEvent();
        CompatBootstrap.MOD_BUS.post(pips);
        PIPS.addAll(pips.entries());

        RegisterRenderStateModifiersEvent modifiers = new RegisterRenderStateModifiersEvent();
        CompatBootstrap.MOD_BUS.post(modifiers);
        STATE_MODIFIERS.addAll(modifiers.entries());

        RegisterItemDecorationsEvent decorations = new RegisterItemDecorationsEvent();
        CompatBootstrap.MOD_BUS.post(decorations);
        for (RegisterItemDecorationsEvent.Entry entry : decorations.entries()) {
            DECORATORS.computeIfAbsent(entry.item().asItem(), _ -> new ArrayList<>()).add(entry.decorator());
        }

        registerFeatureRenderers();
        applyParticleProviders(ClientBootstrap.particleProviders);
        registerPips();
        if (!DECORATORS.isEmpty()) {
            ExtractItemDecorationsCallback.EVENT.register(ClientEffects::decorate);
        }
        registerOutlineHooks();
        LOGGER.info("Client effects: {} feature renderers, {} particle groups, {} PiPs, {} state modifiers, {} decorated items",
              FEATURE_RENDERERS.size(), PARTICLE_GROUPS.size(), PIPS.size(), STATE_MODIFIERS.size(), DECORATORS.size());
    }

    // ---------------------------------------------------------------- feature renderers

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerFeatureRenderers() {
        for (RegisterFeatureRenderersEvent.Entry entry : FEATURE_RENDERERS) {
            try {
                //Fabric calls the supplier once per FeatureRenderDispatcher (FeatureRenderDispatcher.<init>) and the dispatcher closes its
                //renderers with itself, so hand out the registered instance first and fresh no-arg instances for any later dispatcher.
                boolean[] used = {false};
                Supplier<net.minecraft.client.renderer.feature.FeatureRenderer> supplier = () -> {
                    net.minecraft.client.renderer.feature.FeatureRenderer first = (net.minecraft.client.renderer.feature.FeatureRenderer) entry.renderer();
                    if (!used[0]) {
                        used[0] = true;
                        return first;
                    }
                    try {
                        return (net.minecraft.client.renderer.feature.FeatureRenderer) first.getClass().getDeclaredConstructor().newInstance();
                    } catch (ReflectiveOperationException | RuntimeException e) {
                        LOGGER.warn("Second FeatureRenderDispatcher: reusing the {} instance (no accessible no-arg constructor)", first.getClass().getSimpleName());
                        return first;
                    }
                };
                FeatureRendererRegistry.register((net.minecraft.client.renderer.feature.FeatureRendererType) entry.type(), (Supplier) supplier);
            } catch (RuntimeException e) {
                LOGGER.error("Could not register feature renderer {}", entry.renderer(), e);
            }
        }
    }

    // ---------------------------------------------------------------- item decorations (ExtractItemDecorationsCallback)

    public static void decorate(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x, int y) {
        if (stack.isEmpty() || DECORATORS.isEmpty()) {
            return;
        }
        List<IItemDecorator> list = DECORATORS.get(stack.getItem());
        if (list != null) {
            for (IItemDecorator decorator : list) {
                decorator.render(graphics, font, stack, x, y);
            }
        }
    }

    // ---------------------------------------------------------------- particle groups (called from ParticleEngineGroupsMixin)

    /** @return the group for the render type, or null if it is not a mod type. */
    public static ParticleGroup<?> createParticleGroup(Object renderType, ParticleEngine engine) {
        for (RegisterParticleGroupsEvent.Entry entry : PARTICLE_GROUPS) {
            if (entry.type() == renderType || entry.type().equals(renderType)) {
                return (ParticleGroup<?>) entry.factory().apply(engine);
            }
        }
        return null;
    }

    /**
     * ParticleEngine.extract only walks the immutable static RENDER_ORDER list (SINGLE_QUADS, ITEM_PICKUP, ELDER_GUARDIANS), so a mod
     * group would be ticked but never extracted. The mixin redirects that read to this list (vanilla order + mod types).
     */
    public static List<ParticleRenderType> particleRenderOrder(List<ParticleRenderType> vanilla) {
        if (PARTICLE_GROUPS.isEmpty()) {
            return vanilla;
        }
        List<ParticleRenderType> order = particleOrder;
        if (order == null || order.size() < vanilla.size()) {
            order = new ArrayList<>(vanilla);
            for (RegisterParticleGroupsEvent.Entry entry : PARTICLE_GROUPS) {
                if (entry.type() instanceof ParticleRenderType type && !order.contains(type)) {
                    order.add(type);
                }
            }
            particleOrder = order;
        }
        return order;
    }

    // ---------------------------------------------------------------- render state modifiers (called from EntityStateModifiersMixin)

    public static void applyStateModifiers(Entity entity, EntityRenderState state) {
        if (STATE_MODIFIERS.isEmpty() || state == null) {
            return;
        }
        if (state instanceof io.github.joelyeen.mekanismfabric.compat.client.inject.IEntityRenderStateExtension ext) {
            try {
                //Render states may be reused, so drop part visibility overrides from a previous extraction
                ext.getModelPartVisibilityOverrides().clear();
            } catch (UnsupportedOperationException ignored) {
            }
        }
        for (RegisterRenderStateModifiersEvent.Entry entry : STATE_MODIFIERS) {
            String raw = entry.rendererType().getRawType().getSimpleName();
            //Only living entity renderers are registered upstream; other renderer types would need the renderer instance
            if (!raw.equals("LivingEntityRenderer") && !raw.equals("EntityRenderer")) {
                if (!modifierWarned) {
                    modifierWarned = true;
                    LOGGER.warn("Render state modifier for {} is not supported yet", raw);
                }
                continue;
            }
            if (entity instanceof LivingEntity && state instanceof LivingEntityRenderState) {
                try {
                    @SuppressWarnings("unchecked")
                    java.util.function.BiConsumer<Object, Object> modifier = (java.util.function.BiConsumer<Object, Object>) entry.modifier();
                    modifier.accept(entity, state);
                } catch (ClassCastException ignored) {
                    //modifier targets a more specific entity/state type
                }
            }
        }
    }

    // ---------------------------------------------------------------- block outlines

    private static void registerOutlineHooks() {
        //Runs on every return of LevelExtractor.extractBlockOutline(Camera, LevelRenderState); levelState().blockOutlineRenderState is
        //null when nothing is targeted (miss, air, outside the world border).
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((context, hit) -> {
            PENDING_OUTLINES.clear();
            LevelRenderState levelState = context.levelState();
            BlockOutlineRenderState outline = levelState.blockOutlineRenderState;
            if (outline == null || !(hit instanceof BlockHitResult blockHit)) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            BlockPos pos = outline.pos();
            ExtractBlockOutlineRenderStateEvent event = new ExtractBlockOutlineRenderStateEvent(minecraft.levelExtractor, context.level(), pos,
                  context.level().getBlockState(pos), blockHit, CollisionContext.of(context.camera().entity()), outline.isTranslucent(),
                  outline.highContrast(), context.camera(), levelState);
            if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
                //Cancelling means no outline at all
                levelState.blockOutlineRenderState = null;
            } else {
                PENDING_OUTLINES.addAll(event.getCustomRenderers());
            }
        });
        //Runs at the head of LevelRenderer.submitBlockOutline(PoseStack, SubmitNodeCollector, LevelRenderState) with the camera-relative (untranslated)
        //pose stack, which is what the ported renderers expect (they translate by pos - camera themselves). Return false cancels vanilla's outline.
        LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, state) -> {
            if (state == null || PENDING_OUTLINES.isEmpty()) {
                return true;
            }
            return !runCustomOutlines(context.poseStack(), context.submitNodeCollector(), state, context.levelState());
        });
    }

    public static void setPendingOutlines(List<CustomBlockOutlineRenderer> renderers) {
        PENDING_OUTLINES.clear();
        PENDING_OUTLINES.addAll(renderers);
    }

    /** @return true if vanilla's own outline should be skipped. */
    public static boolean runCustomOutlines(com.mojang.blaze3d.vertex.PoseStack poseStack, net.minecraft.client.renderer.SubmitNodeCollector collector,
          BlockOutlineRenderState state, LevelRenderState levelState) {
        boolean cancel = false;
        for (CustomBlockOutlineRenderer renderer : PENDING_OUTLINES) {
            cancel |= renderer.render(state, collector, poseStack, levelState);
        }
        return cancel;
    }

    // ---------------------------------------------------------------- particle providers (fabric-particles-v1 ParticleProviderRegistry)

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void applyParticleProviders(RegisterParticleProvidersEvent event) {
        if (event == null || event.entries().isEmpty()) {
            return;
        }
        ParticleProviderRegistry registry = ParticleProviderRegistry.getInstance();
        for (RegisterParticleProvidersEvent.Entry<?> entry : event.entries()) {
            RegisterParticleProvidersEvent.Entry raw = entry;
            //FabricSpriteSet extends SpriteSet
            registry.register(raw.type(), (ParticleProviderRegistry.PendingParticleProvider) sprites -> raw.registration().create(sprites));
        }
        LOGGER.info("Registered {} particle providers", event.entries().size());
    }

    // ---------------------------------------------------------------- picture in picture (fabric-rendering-v1 PictureInPictureRendererRegistry)

    private static void registerPips() {
        for (RegisterPictureInPictureRenderersEvent.Entry entry : PIPS) {
            //Upstream renderers have no-arg constructors; the Fabric context (Minecraft) is not needed
            PictureInPictureRendererRegistry.register(_ -> (PictureInPictureRenderer<?>) entry.factory().get());
        }
        if (!PIPS.isEmpty()) {
            LOGGER.info("Registered {} picture-in-picture renderers", PIPS.size());
        }
    }
}
