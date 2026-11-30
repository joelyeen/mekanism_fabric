package io.github.joelyeen.mekanismfabric.compat.fluids;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Bridges NeoForge's {@code FluidType} physics onto vanilla 26.3's tag based fluid handling ({@code EntityFluidInteraction}).
 * <ul>
 *   <li>Every {@link BaseFlowingFluid} (Mekanism fluids, milk) counts as {@code minecraft:water} for entity interaction only (see
 *   {@code EntityFluidInteractionMixin}): swimming, drowning/air bar, buoyancy, extinguishing and currents. The real fluid tag is untouched.</li>
 *   <li>The movement itself is replaced by {@link FluidType#move} (see {@code LivingEntityFluidMixin}), like NeoForge does.</li>
 * </ul>
 */
public final class FluidPhysics {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/fluid-physics");
    private static @Nullable Field INTERACTION;
    private static @Nullable Field TRACKERS;
    private static @Nullable Field TRACKER_FLUID;
    private static @Nullable Field TRACKER_HEIGHT;
    private static boolean failed;

    private FluidPhysics() {
    }

    /** Replacement for {@code Holder.is(tag)} inside {@code EntityFluidInteraction}. */
    public static boolean matches(Holder<?> holder, TagKey<?> tag) {
        @SuppressWarnings({"unchecked", "rawtypes"})
        boolean is = holder.is((TagKey) tag);
        return is || tag == FluidTags.WATER && holder.value() instanceof BaseFlowingFluid;
    }

    /** {@return the fluid type of the modded fluid the entity is deepest in, or null if vanilla water/lava is deeper or there is none} */
    public static @Nullable FluidType getModdedFluidType(Entity entity) {
        Fluid fluid = getDeepestFluid(entity, null);
        return fluid instanceof BaseFlowingFluid base ? base.getFluidType() : null;
    }

    /** {@return the maximum height of the entity inside fluids of the given type} */
    public static double getHeight(Entity entity, FluidType type) {
        double[] max = {0};
        getDeepestFluid(entity, fluid -> fluid.getFluidType() == type, max);
        return max[0];
    }

    private static @Nullable Fluid getDeepestFluid(Entity entity, @Nullable Predicate<Fluid> filter) {
        return getDeepestFluid(entity, filter, new double[1]);
    }

    private static @Nullable Fluid getDeepestFluid(Entity entity, @Nullable Predicate<Fluid> filter, double[] heightOut) {
        if (failed) {
            return null;
        }
        try {
            if (INTERACTION == null) {
                INTERACTION = field(Entity.class, "fluidInteraction");
                Class<?> interaction = INTERACTION.getType();
                TRACKERS = field(interaction, "fluidTrackers");
                Class<?> tracker = Class.forName("net.minecraft.world.entity.EntityFluidInteraction$Tracker");
                TRACKER_FLUID = field(tracker, "fluidType");
                TRACKER_HEIGHT = field(tracker, "height");
            }
            Object interaction = INTERACTION.get(entity);
            if (interaction == null) {
                return null;
            }
            Fluid best = null;
            double bestHeight = 0;
            for (Object tracker : (List<?>) TRACKERS.get(interaction)) {
                double height = TRACKER_HEIGHT.getDouble(tracker);
                Fluid fluid = ((Holder<?>) TRACKER_FLUID.get(tracker)).value() instanceof Fluid f ? f : null;
                if (fluid != null && height > bestHeight && (filter == null || filter.test(fluid))) {
                    best = fluid;
                    bestHeight = height;
                }
            }
            heightOut[0] = bestHeight;
            return best;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("Could not read the entity fluid interaction; modded fluid physics disabled", e);
            failed = true;
            return null;
        }
    }

    private static Field field(Class<?> clazz, String name) throws NoSuchFieldException {
        Field field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    /** {@return the entity's swim speed multiplier; 1 for entities that lack the NeoForge attribute} */
    public static double swimSpeed(LivingEntity entity) {
        AttributeInstance attribute = entity.getAttribute(io.github.joelyeen.mekanismfabric.compat.common.NeoForgeMod.SWIM_SPEED);
        return attribute == null ? 1 : attribute.getValue();
    }
}
