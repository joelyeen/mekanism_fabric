package mekanism.client.render.armor;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMaps;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import mekanism.api.gear.IModule;
import mekanism.api.gear.IModuleContainer;
import mekanism.api.gear.IModuleHelper;
import mekanism.api.gear.ModuleData;
import mekanism.client.model.BaseModelCache.OBJModelData;
import io.github.joelyeen.mekanismfabric.compat.client.model.obj.ObjArmorModels;
import io.github.joelyeen.mekanismfabric.compat.client.model.obj.ObjArmorModels.Quad;
import mekanism.client.model.MekanismModelCache;
import mekanism.client.render.MekanismRenderType;
import mekanism.client.render.lib.QuickHash;
import mekanism.client.render.lib.effect.BoltFeatureRenderer;
import mekanism.client.render.lib.effect.BoltFeatureRenderer.BoltRenderState;
import mekanism.client.render.lib.effect.BoltRenderer;
import mekanism.common.Mekanism;
import mekanism.common.content.gear.shared.ModuleColorModulationUnit;
import mekanism.common.item.gear.ItemMekaSuitArmor;
import mekanism.common.item.gear.ItemMekaTool;
import mekanism.common.lib.effect.BoltEffect;
import mekanism.common.lib.effect.BoltEffect.BoltRenderInfo;
import mekanism.common.lib.effect.BoltEffect.SpawnFunction;
import mekanism.common.registries.MekanismModules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.feature.BlockModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import io.github.joelyeen.mekanismfabric.compat.client.event.ModelEvent.BakingCompleted;
import io.github.joelyeen.mekanismfabric.compat.client.submit.RenderPhaseKeys;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.Unmodifiable;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class MekaSuitArmor implements ICustomArmor, ISpecialGear {

    private static final String INACTIVE_TAG = "inactive_";
    public static final String OVERRIDDEN_TAG = "override_";
    private static final String EXCLUSIVE_TAG = "excl_";
    private static final String SHARED_TAG = "shared_";
    private static final String GLASS_TAG = "glass";
    private static final String EMISSIVE_TAG = "_led";

    public static final MekaSuitArmor HELMET = new MekaSuitArmor(EquipmentSlot.HEAD, EquipmentSlot.CHEST);
    public static final MekaSuitArmor BODYARMOR = new MekaSuitArmor(EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    public static final MekaSuitArmor PANTS = new MekaSuitArmor(EquipmentSlot.LEGS, EquipmentSlot.FEET);
    public static final MekaSuitArmor BOOTS = new MekaSuitArmor(EquipmentSlot.FEET, EquipmentSlot.LEGS);

    private static final Table<EquipmentSlot, Holder<ModuleData<?>>, ModuleModelSpec> moduleModelSpec = HashBasedTable.create();

    private static final Map<UUID, BoltRenderer> boltRenderMap = new Object2ObjectOpenHashMap<>();
    private static final BoltEffect LEFT_GRAV_BOLT = new BoltEffect(BoltRenderInfo.ELECTRICITY, new Vector3f(-0.01F, 0.35F, 0.37F),
          new Vector3f(-0.01F, 0.15F, 0.37F), 10).size(0.012F).lifespan(6).spawn(SpawnFunction.noise(3, 1));
    private static final BoltEffect RIGHT_GRAV_BOLT = new BoltEffect(BoltRenderInfo.ELECTRICITY, new Vector3f(0.025F, 0.35F, 0.37F),
          new Vector3f(0.025F, 0.15F, 0.37F), 10).size(0.012F).lifespan(6).spawn(SpawnFunction.noise(3, 1));
    public static final ContextKey<UUID> UUID_CONTEXT = new ContextKey<>(Mekanism.rl("uuid"));
    public static final ContextKey<Float> WING_SCALE = new ContextKey<>(Mekanism.rl("wing_scale"));

    private static final Vector3fc BASE_TRANSLATION = new Vector3f(-1, 0.5F, 0);
    private static final Map<Boolean, Set<String>> MEKATOOL_OVERRIDES = new java.util.concurrent.ConcurrentHashMap<>();

    /// Parts of the suit that are replaced by the Meka-Tool's own model (read from the tool's OBJ, as upstream did from the baked item model).
    private static Set<String> mekaToolOverrides(boolean left) {
        return MEKATOOL_OVERRIDES.computeIfAbsent(left, _ -> {
            Set<String> overridden = new HashSet<>();
            for (String partName : ObjArmorModels.objPartNames(Mekanism.rl("models/entity/" + (left ? "mekatool_left" : "mekatool_right") + ".obj"))) {
                if (partName.contains(OVERRIDDEN_TAG)) {
                    overridden.add(processOverrideName(partName, "mekatool"));
                }
            }
            return overridden;
        });
    }

    private static final Identifier MEKASUIT_MODEL_ID = Mekanism.rl("entity/mekasuit");

    /// Resolves the OBJ model backing an upstream model holder. Fabric has no OBJ loader, so these are read by [ObjArmorModels] directly.
    private static ObjArmorModels.Model modelOf(OBJModelData data) {
        return ObjArmorModels.get(data instanceof ModuleOBJModelData module ? module.modelId() : MEKASUIT_MODEL_ID);
    }

    private final LoadingCache<QuickHash, Map<ModelPos, PartData>> cache = CacheBuilder.newBuilder().build(new CacheLoader<>() {
        @Override
        @SuppressWarnings("unchecked")
        public Map<ModelPos, PartData> load(QuickHash key) {
            return createQuads((Object2BooleanMap<ModuleModelSpec>) key.objs()[0], (Set<EquipmentSlot>) key.objs()[1], (boolean) key.objs()[2], (boolean) key.objs()[3]);
        }
    });

    private final EquipmentSlot type;
    private final EquipmentSlot adjacentType;

    private MekaSuitArmor(EquipmentSlot type, EquipmentSlot adjacentType) {
        this.type = type;
        this.adjacentType = adjacentType;
        MekanismModelCache.INSTANCE.reloadCallback(cache::invalidateAll);
    }

    private static int getColor(ItemStack stack) {
        IModule<ModuleColorModulationUnit> colorUnit = IModuleHelper.INSTANCE.getModule(stack, MekanismModules.COLOR_MODULATION_UNIT);
        return colorUnit == null ? CommonColors.WHITE : colorUnit.getCustomInstance().color();
    }

    public void renderArm(AvatarRenderState avatarRenderState, ModelPart armPart, PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords, boolean rightHand) {
        ModelPos armPos = rightHand ? ModelPos.RIGHT_ARM : ModelPos.LEFT_ARM;
        Map<ModelPos, PartData> armorQuads = cache.getUnchecked(key(avatarRenderState));
        PartData armData = armorQuads.get(armPos);
        if (armData != null) {
            poseStack.pushPose();
            armPart.translateAndRotate(poseStack);
            armPos.translateModel(poseStack);
            armData.render(poseStack, nodeCollector, lightCoords, avatarRenderState.outlineColor, getColor(avatarRenderState.chestEquipment), avatarRenderState.chestEquipment.hasFoil());
            poseStack.popPose();
        }
    }

    @Override
    public <STATE extends HumanoidRenderState> boolean isVisible(HumanoidModel<STATE> baseModel, STATE state) {
        //We hide the parts, so they will be invisible, so we always want to render this regardless
        return true;
    }

    @Override
    public <STATE extends HumanoidRenderState> void render(HumanoidModel<STATE> baseModel, PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords,
          STATE state, boolean isBaby, ItemStack stack) {
        Map<ModelPos, PartData> armorQuads = cache.getUnchecked(key(state));
        boolean renderFoil = stack.hasFoil();

        if (!armorQuads.isEmpty()) {
            int tintColor = getColor(stack);
            for (Map.Entry<ModelPos, PartData> entry : armorQuads.entrySet()) {
                ModelPos modelPos = entry.getKey();
                poseStack.pushPose();
                modelPos.translate(baseModel, poseStack, state);
                if (isBaby) {
                    modelPos.scaleBaby(poseStack, state);
                }
                modelPos.translateModel(poseStack);
                entry.getValue().render(poseStack, nodeCollector, lightCoords, state.outlineColor, tintColor, renderFoil);
                poseStack.popPose();
            }
        }


        if (type == EquipmentSlot.CHEST) {
            UUID entityUUID = state.getRenderData(UUID_CONTEXT);
            if (entityUUID != null) {
                long gameTime = Minecraft.getInstance().level == null ? 0L : Minecraft.getInstance().level.getGameTime();
                BoltRenderer boltRenderer = boltRenderMap.computeIfAbsent(entityUUID, _ -> new BoltRenderer());
                if (IModuleHelper.INSTANCE.isEnabled(state.chestEquipment, MekanismModules.GRAVITATIONAL_MODULATING_UNIT)) {
                    boltRenderer.update(0, LEFT_GRAV_BOLT, gameTime, net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
                    boltRenderer.update(1, RIGHT_GRAV_BOLT, gameTime, net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
                }
                List<BoltRenderState> boltRenderStates = boltRenderer.collectBoltStates(gameTime, net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
                if (!boltRenderStates.isEmpty()) {
                    //Adjust the poseStack so that we render the lightning in the correct spot if the player is crouching
                    poseStack.pushPose();
                    ModelPos.BODY.translate(baseModel, poseStack, state);
                    PoseStack.Pose pose = poseStack.last().copy();
                    for (BoltRenderState boltState : boltRenderStates) {
                        nodeCollector.submitSpecial(RenderPhaseKeys.TRANSLUCENT_CUSTOM_GEOMETRY, new BoltFeatureRenderer.Submit(pose, boltState));
                    }
                    poseStack.popPose();
                }
            }
        }
    }

    @Override
    public ICustomArmor gearModel() {
        return this;
    }

    public enum ModelPos {
        HEAD(BASE_TRANSLATION, s -> s.contains("head")),
        BODY(BASE_TRANSLATION, s -> s.contains("body")),
        LEFT_ARM(BASE_TRANSLATION.add(-0.3125F, -0.125F, 0, new Vector3f()), s -> s.contains("left_arm")),
        RIGHT_ARM(BASE_TRANSLATION.add(0.3125F, -0.125F, 0, new Vector3f()), s -> s.contains("right_arm")),
        LEFT_LEG(BASE_TRANSLATION.add(-0.125F, -0.75F, 0, new Vector3f()), s -> s.contains("left_leg")),
        RIGHT_LEG(BASE_TRANSLATION.add(0.125F, -0.75F, 0, new Vector3f()), s -> s.contains("right_leg")),
        LEFT_WING(BASE_TRANSLATION, s -> s.contains("left_wing")),
        RIGHT_WING(BASE_TRANSLATION, s -> s.contains("right_wing"));

        /// Cached value of [ModelPos#values()].
        @Unmodifiable
        public static final List<ModelPos> VALUES = List.of(values());

        private static final float EXPANDED_WING_X = 1;
        private static final float EXPANDED_WING_Y = -2.5F;
        private static final float EXPANDED_WING_Z = 5;
        public static final float EXPANDED_WING_Y_ROT = 45;
        private static final float EXPANDED_WING_Z_ROT = 25;

        private final Vector3fc transform;
        private final Predicate<String> modelSpec;

        ModelPos(Vector3fc transform, Predicate<String> modelSpec) {
            this.transform = transform;
            this.modelSpec = modelSpec;
        }

        public boolean contains(String s) {
            return modelSpec.test(s);
        }

        @Nullable
        public static ModelPos get(String name) {
            name = name.toLowerCase(Locale.ROOT);
            for (ModelPos pos : VALUES) {
                if (pos.contains(name)) {
                    return pos;
                }
            }
            return null;
        }

        public <STATE extends HumanoidRenderState> void scaleBaby(PoseStack poseStack, STATE state) {
            if (this != HEAD) {
                poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
            }
            switch (this) {
                case BODY -> poseStack.translate(0, -0.55, 0);
                case LEFT_ARM, LEFT_WING -> poseStack.translate(-0.15625, 0, 0);
                case RIGHT_ARM, RIGHT_WING -> poseStack.translate(0.15625, 0, 0);
                case LEFT_LEG -> poseStack.translate(-0.0625, -0.25, 0);
                case RIGHT_LEG -> poseStack.translate(0.0625, -0.25, 0);
            }
        }

        public void translateModel(PoseStack poseStack) {
            poseStack.translate(transform.x(), transform.y(), transform.z());
        }

        public <STATE extends HumanoidRenderState> void translate(HumanoidModel<STATE> baseModel, PoseStack poseStack, STATE state) {
            switch (this) {
                case HEAD -> baseModel.head.translateAndRotate(poseStack);
                case BODY -> baseModel.body.translateAndRotate(poseStack);
                case LEFT_ARM -> baseModel.leftArm.translateAndRotate(poseStack);
                case RIGHT_ARM -> baseModel.rightArm.translateAndRotate(poseStack);
                case LEFT_LEG -> baseModel.leftLeg.translateAndRotate(poseStack);
                case RIGHT_LEG -> baseModel.rightLeg.translateAndRotate(poseStack);
                case LEFT_WING, RIGHT_WING -> translateWings(baseModel, poseStack, state);
            }
        }

        private <STATE extends HumanoidRenderState> void translateWings(HumanoidModel<STATE> baseModel, PoseStack poseStack, STATE state) {
            baseModel.body.translateAndRotate(poseStack);
            float scale = state.getRenderDataOrDefault(WING_SCALE, 0F);
            // if we don't have any upwards momentum, and we are pointing steeply into the sky then we just fold the wings
            float x = EXPANDED_WING_X * scale;
            float y = EXPANDED_WING_Y * scale;
            float z = EXPANDED_WING_Z * scale;
            float yRot = EXPANDED_WING_Y_ROT * scale;
            float zRot = EXPANDED_WING_Z_ROT * scale;
            if (this == RIGHT_WING) {
                //Invert things that need to be inverted for the right wing to mirror it properly
                x = -x;
                yRot = -yRot;
                zRot = -zRot;
            }
            poseStack.translate(x / 16, y / 16, z / 16);
            if (yRot != 0.0F) {
                poseStack.rotateDegrees(Axis.YP, yRot);
            }
            if (zRot != 0.0F) {
                poseStack.rotateDegrees(Axis.ZP, zRot);
            }
        }
    }

    private record OverrideData(OBJModelData modelData, String name) {
    }

    private Map<ModelPos, PartData> createQuads(Object2BooleanMap<ModuleModelSpec> modules, Set<EquipmentSlot> wornParts, boolean hasMekaToolLeft, boolean hasMekaToolRight) {
        Map<OBJModelData, Map<ModelPos, Set<String>>> specialQuadsToRender = new Object2ObjectOpenHashMap<>();
        // map of normal model part name to overwritten model part name (i.e. helmet_head_center1 -> override_solar_helmet_helmet_head_center1)
        Map<String, OverrideData> overrides = new Object2ObjectOpenHashMap<>();
        Set<String> ignored = new HashSet<>();

        if (!modules.isEmpty()) {
            Map<OBJModelData, Set<String>> allMatchedParts = new Object2ObjectOpenHashMap<>();
            for (ModuleOBJModelData modelData : MekanismModelCache.INSTANCE.MEKASUIT_MODULES) {
                Set<String> matchedParts = allMatchedParts.computeIfAbsent(modelData, _ -> new HashSet<>());
                for (ObjectIterator<Object2BooleanMap.Entry<ModuleModelSpec>> iterator = Object2BooleanMaps.fastIterator(modules); iterator.hasNext(); ) {
                    Object2BooleanMap.Entry<ModuleModelSpec> entry = iterator.next();
                    ModuleModelSpec spec = entry.getKey();
                    for (String name : modelData.getPartsForSpec(spec, entry.getBooleanValue())) {
                        if (name.contains(OVERRIDDEN_TAG)) {
                            overrides.put(spec.processOverrideName(name), new OverrideData(modelData, name));
                        }
                        // if this armor unit controls rendering of this module
                        if (type == spec.slotType) {
                            // then add the part as one we will need to add to render, this way we can ensure
                            // we respect any overrides that might be in a later model part
                            matchedParts.add(name);
                        }
                    }
                }
            }
            for (Map.Entry<OBJModelData, Set<String>> entry : allMatchedParts.entrySet()) {
                Set<String> matchedParts = entry.getValue();
                if (!matchedParts.isEmpty()) {
                    OBJModelData modelData = entry.getKey();
                    Map<ModelPos, Set<String>> quadsToRender = specialQuadsToRender.computeIfAbsent(modelData, _ -> new EnumMap<>(ModelPos.class));
                    //For all the parts we matched, go through and try adding them, while respecting any overrides we might have
                    for (String name : matchedParts) {
                        ModelPos pos = ModelPos.get(name);
                        if (pos == null) {
                            Mekanism.logger.warn("MekaSuit part '{}' is invalid from modules model. Ignoring.", name);
                        } else {
                            //Note: Currently the special quads here for overrides will likely point to our module quads to render
                            // but for consistency and future proofing it is better to make sure we look it up in case overrides gets other stuff
                            // added to it at some point
                            addQuadsToRender(pos, name, overrides, quadsToRender, specialQuadsToRender);
                        }
                    }
                }
            }
        }

        // handle mekatool overrides
        if (type == EquipmentSlot.CHEST) {
            if (hasMekaToolLeft) {
                ignored.addAll(mekaToolOverrides(true));
            }
            if (hasMekaToolRight) {
                ignored.addAll(mekaToolOverrides(false));
            }
        }

        Map<ModelPos, Set<String>> armorQuadsToRender = new EnumMap<>(ModelPos.class);
        for (String name : modelOf(MekanismModelCache.INSTANCE.MEKASUIT).partNames()) {
            if (!checkEquipment(type, name)) {
                // skip if it's the wrong equipment type
                continue;
            } else if (name.startsWith(EXCLUSIVE_TAG)) {
                if (wornParts.contains(adjacentType)) {
                    // skip if the part is exclusive and the adjacent part is present
                    continue;
                }
            } else if (name.startsWith(SHARED_TAG) && wornParts.contains(adjacentType) && adjacentType.ordinal() > type.ordinal()) {
                // skip if the part is shared and the shared part already rendered
                continue;
            }
            ModelPos pos = ModelPos.get(name);
            if (pos == null) {
                Mekanism.logger.warn("MekaSuit part '{}' is invalid. Ignoring.", name);
            } else if (!ignored.contains(name)) {
                addQuadsToRender(pos, name, overrides, armorQuadsToRender, specialQuadsToRender);
            }
        }

        Map<ModelPos, PartData> armorQuads = new EnumMap<>(ModelPos.class);
        for (ModelPos pos : ModelPos.VALUES) {
            for (OBJModelData modelData : MekanismModelCache.INSTANCE.MEKASUIT_MODULES) {
                parseTransparency(modelData, pos, armorQuads, specialQuadsToRender.getOrDefault(modelData, Collections.emptyMap()));
            }
            parseTransparency(MekanismModelCache.INSTANCE.MEKASUIT, pos, armorQuads, armorQuadsToRender);
        }
        return armorQuads.isEmpty() ? Collections.emptyMap() : armorQuads;
    }

    private static void addQuadsToRender(ModelPos pos, String name, Map<String, OverrideData> overrides, Map<MekaSuitArmor.ModelPos, Set<String>> quadsToRender,
          Map<OBJModelData, Map<ModelPos, Set<String>>> specialQuadsToRender) {
        OverrideData override = overrides.get(name);
        if (override != null) {
            //Update the name and the target quads if there is an override
            name = override.name();
            // Note: In theory the special quads should have our model data corresponding
            // to a map already, but on the off chance they don't compute and add it
            OBJModelData overrideData = override.modelData();
            quadsToRender = specialQuadsToRender.computeIfAbsent(overrideData, _ -> new EnumMap<>(ModelPos.class));
        }
        quadsToRender.computeIfAbsent(pos, _ -> new HashSet<>()).add(name);
    }

    private static void parseTransparency(OBJModelData modelData, ModelPos pos, Map<ModelPos, PartData> armorQuads, Map<ModelPos, Set<String>> regularQuads) {
        Set<String> allQuads = regularQuads.getOrDefault(pos, Collections.emptySet());
        if (!allQuads.isEmpty()) {
            Set<String> opaqueQuads = new HashSet<>();
            Set<String> opaqueEmissiveQuads = new HashSet<>();
            Set<String> translucentQuads = new HashSet<>();
            PartData partData = armorQuads.computeIfAbsent(pos, _ -> new PartData());
            for (String quad : allQuads) {
                if (quad.contains(GLASS_TAG)) {
                    translucentQuads.add(quad);
                } else if (quad.contains(EMISSIVE_TAG)) {
                    opaqueEmissiveQuads.add(quad);
                } else {
                    opaqueQuads.add(quad);
                }
            }
            //Only add a new entry to our map if we will have any parts. Our getParts method will return empty if there are no quads
            ObjArmorModels.Model model = modelOf(modelData);
            List<Quad> opaqueParts = model.quads(opaqueQuads);
            List<Quad> opaqueEmissiveParts = model.quads(opaqueEmissiveQuads);
            List<Quad> translucentParts = model.quads(translucentQuads);
            if (!opaqueParts.isEmpty()) {
                partData.addOpaque(opaqueParts);
            }
            if (!opaqueEmissiveParts.isEmpty()) {
                partData.addEmissive(opaqueEmissiveParts);
            }
            if (!translucentParts.isEmpty()) {
                partData.addTranslucent(translucentParts);
            }
        }
    }

    private static boolean checkEquipment(EquipmentSlot type, String text) {
        return switch (type) {
            case HEAD -> text.contains("helmet");
            case CHEST -> text.contains("chest");
            case LEGS -> text.contains("leggings");
            case FEET -> text.contains("boots");
            default -> false;
        };
    }

    /// Quads grouped by texture, rendered as custom geometry (the baked block model path of upstream needs NeoForge's OBJ loader).
    private static final class PartData {

        private final Map<Identifier, List<Quad>> opaque = new LinkedHashMap<>();
        private final Map<Identifier, List<Quad>> emissive = new LinkedHashMap<>();
        private final Map<Identifier, List<Quad>> translucent = new LinkedHashMap<>();

        private static void add(Map<Identifier, List<Quad>> map, List<Quad> quads) {
            for (Quad quad : quads) {
                map.computeIfAbsent(quad.texture(), _ -> new ArrayList<>()).add(quad);
            }
        }

        void addOpaque(List<Quad> quads) {
            add(opaque, quads);
        }

        void addEmissive(List<Quad> quads) {
            add(emissive, quads);
        }

        void addTranslucent(List<Quad> quads) {
            add(translucent, quads);
        }

        public void render(PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords, int outlineColor, int tintColor, boolean renderFoil) {
            //UNVERIFIED: the entity outline (glowing) is not drawn for custom geometry
            int color = ARGB.alpha(tintColor) == 0 ? CommonColors.WHITE : (tintColor | 0xFF000000);
            for (Map.Entry<Identifier, List<Quad>> entry : opaque.entrySet()) {
                submit(nodeCollector, poseStack, RenderTypes.armorCutoutNoCull(entry.getKey()), entry.getValue(), lightCoords, color);
                if (renderFoil) {
                    //UNVERIFIED: glint render type with a texture argument, as used upstream with the item atlas
                    submit(nodeCollector.order(1), poseStack, RenderTypes.armorCutoutNoCullGlint(entry.getKey()), entry.getValue(), lightCoords, CommonColors.WHITE);
                }
            }
            for (Map.Entry<Identifier, List<Quad>> entry : emissive.entrySet()) {
                submit(nodeCollector, poseStack, RenderTypes.eyes(entry.getKey()), entry.getValue(), LightCoordsUtil.FULL_BRIGHT, CommonColors.WHITE);
                if (renderFoil) {
                    submit(nodeCollector.order(1), poseStack, RenderTypes.armorCutoutNoCullGlint(entry.getKey()), entry.getValue(), lightCoords, CommonColors.WHITE);
                }
            }
            for (Map.Entry<Identifier, List<Quad>> entry : translucent.entrySet()) {
                submit(nodeCollector, poseStack, RenderTypes.entityTranslucent(entry.getKey()), entry.getValue(), lightCoords, CommonColors.WHITE);
                if (renderFoil) {
                    submit(nodeCollector.order(1), poseStack, RenderTypes.armorCutoutNoCullGlint(entry.getKey()), entry.getValue(), lightCoords, CommonColors.WHITE);
                }
            }
        }

        private static void submit(OrderedSubmitNodeCollector collector, PoseStack poseStack, RenderType renderType, List<Quad> quads, int light, int color) {
            collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
                org.joml.Matrix4f matrix = pose.pose();
                Vector3f normal = new Vector3f();
                for (Quad q : quads) {
                    pose.transformNormal(new Vector3f(q.nx(), q.ny(), q.nz()), normal);
                    for (int i = 0; i < 4; i++) {
                        buffer.addVertex(matrix, q.x()[i], q.y()[i], q.z()[i])
                              .setColor(color)
                              .setUv(q.u()[i], q.v()[i])
                              .setOverlay(OverlayTexture.NO_OVERLAY)
                              .setLight(light)
                              .setNormal(normal.x(), normal.y(), normal.z());
                    }
                }
            });
        }
    }

    private record ModuleModelSpec(ModuleData<?> module, EquipmentSlot slotType, String name, Predicate<HumanoidRenderState> isActive) {

        /// Score closest to zero is considered best, negative one for no match at all.
        public int score(String name) {
            return name.indexOf(this.name + "_");
        }

        public boolean isActive(HumanoidRenderState state) {
            return isActive.test(state);
        }

        public String processOverrideName(String part) {
            return MekaSuitArmor.processOverrideName(part, name);
        }
    }

    public static String processOverrideName(String part, String name) {
        return part.replaceFirst(OVERRIDDEN_TAG, "").replaceFirst(name + "_", "");
    }

    /// Call via [mekanism.api.gear.IClientModuleHelper#addMekaSuitModuleModelSpec(String, Holder, EquipmentSlot, Predicate)].
    @Internal
    public static void registerModule(String name, Holder<ModuleData<?>> moduleData, EquipmentSlot slotType, Predicate<HumanoidRenderState> isActive) {
        moduleModelSpec.put(slotType, moduleData, new ModuleModelSpec(moduleData.value(), slotType, name, isActive));
    }

    private static ItemStack getItemBySlot(HumanoidRenderState state, EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> state.mainArm == HumanoidArm.RIGHT ? state.rightHandItemStack : state.leftHandItemStack;
            case OFFHAND -> state.mainArm == HumanoidArm.RIGHT ? state.leftHandItemStack : state.rightHandItemStack;
            case FEET -> state.feetEquipment;
            case LEGS -> state.legsEquipment;
            case CHEST -> state.chestEquipment;
            case HEAD -> state.headEquipment;
            default -> ItemStack.EMPTY;
        };
    }

    public QuickHash key(HumanoidRenderState state) {
        Object2BooleanMap<ModuleModelSpec> modules = new Object2BooleanOpenHashMap<>();
        Set<EquipmentSlot> wornParts = EnumSet.noneOf(EquipmentSlot.class);
        for (EquipmentSlot slotType : EquipmentSlotGroup.ARMOR) {
            ItemStack stack = getItemBySlot(state, slotType);
            if (stack.getItem() instanceof ItemMekaSuitArmor) {
                IModuleContainer container = IModuleHelper.INSTANCE.getModuleContainer(stack);
                if (container != null) {
                    wornParts.add(slotType);
                    for (Entry<Holder<ModuleData<?>>, ModuleModelSpec> entry : moduleModelSpec.row(slotType).entrySet()) {
                        if (container.hasEnabled(entry.getKey())) {
                            ModuleModelSpec spec = entry.getValue();
                            modules.put(spec, spec.isActive(state));
                        }
                    }
                }
            }
        }
        return new QuickHash(modules.isEmpty() ? Object2BooleanMaps.emptyMap() : modules, wornParts.isEmpty() ? Collections.emptySet() : wornParts,
              getItemBySlot(state, state.mainArm == HumanoidArm.LEFT ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND).getItem() instanceof ItemMekaTool,
              getItemBySlot(state, state.mainArm == HumanoidArm.RIGHT ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND).getItem() instanceof ItemMekaTool);
    }

    public static class ModuleOBJModelData extends OBJModelData {

        private record SpecData(Set<String> active, Set<String> inactive) {
        }

        private final Map<ModuleModelSpec, SpecData> specParts = new Object2ObjectOpenHashMap<>();

        private boolean specsComputed;

        public ModuleOBJModelData(Identifier rl) {
            super(rl);
        }

        public Identifier modelId() {
            return rl;
        }

        @Override
        public Set<String> getPartNames() {
            return ObjArmorModels.get(rl).partNames();
        }

        private Set<String> getPartsForSpec(ModuleModelSpec spec, boolean active) {
            if (!specsComputed) {
                //The baking event that upstream used for this is not posted on Fabric; compute on first use (after all specs were registered)
                specsComputed = true;
                reload(null);
            }
            SpecData specData = specParts.get(spec);
            if (specData == null) {
                return Collections.emptySet();
            }
            return active ? specData.active() : specData.inactive();
        }

        @Override
        protected void reload(@Nullable BakingCompleted evt) {
            specsComputed = true;
            Collection<ModuleModelSpec> modules = moduleModelSpec.values();
            for (String name : getPartNames()) {
                //Find the "best" spec by checking all the specs and finding out which one is listed first
                // this way if we are overriding another module, then we just put the module that is overriding
                // the other one first in the name so that it gets the spec matched to it
                ModuleModelSpec matchingSpec = null;
                int bestScore = -1;
                for (ModuleModelSpec spec : modules) {
                    int score = spec.score(name);
                    if (score != -1 && (bestScore == -1 || score < bestScore)) {
                        bestScore = score;
                        matchingSpec = spec;
                    }
                }
                if (matchingSpec != null) {
                    SpecData specData = specParts.computeIfAbsent(matchingSpec, _ -> new SpecData(new HashSet<>(), new HashSet<>()));
                    if (name.contains(INACTIVE_TAG + matchingSpec.name + "_")) {
                        specData.inactive().add(name);
                    } else {
                        specData.active().add(name);
                    }
                }
            }
            //Update entries to reclaim some memory for empty sets
            for (Map.Entry<ModuleModelSpec, SpecData> entry : specParts.entrySet()) {
                SpecData specData = entry.getValue();
                if (specData.active().isEmpty()) {
                    entry.setValue(new SpecData(Collections.emptySet(), specData.inactive()));
                } else if (specData.inactive().isEmpty()) {
                    entry.setValue(new SpecData(specData.active(), Collections.emptySet()));
                }
            }
        }
    }
}