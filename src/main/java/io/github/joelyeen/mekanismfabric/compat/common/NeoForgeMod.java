package io.github.joelyeen.mekanismfabric.compat.common;

import io.github.joelyeen.mekanismfabric.compat.fluids.BaseFlowingFluid;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidTypes;
import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import io.github.joelyeen.mekanismfabric.compat.registry.DeferredHolder;
import io.github.joelyeen.mekanismfabric.compat.registry.DeferredRegister;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/**
 * Things NeoForge itself adds to the game: a few attributes, the fluid types of water and lava, and milk as a fluid.
 * <p>
 * The attributes exist so that items can carry modifiers for them, but nothing reads their value yet (swim speed, creative flight and
 * gliding flight need gameplay mixins).
 */
public final class NeoForgeMod {

    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, "neoforge");
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, "neoforge");

    public static final DeferredHolder<Attribute, Attribute> SWIM_SPEED = ATTRIBUTES.register("swim_speed",
          () -> new RangedAttribute("neoforge.swim_speed", 1.0, 0.0, 1024.0).setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> CREATIVE_FLIGHT = ATTRIBUTES.register("creative_flight",
          () -> new RangedAttribute("neoforge.creative_flight", 0.0, 0.0, 1.0).setSyncable(true));
    public static final DeferredHolder<Attribute, Attribute> GLIDING_FLIGHT = ATTRIBUTES.register("gliding_flight",
          () -> new RangedAttribute("neoforge.gliding_flight", 0.0, 0.0, 1.0).setSyncable(true));

    public static final FluidTypeHolder WATER_TYPE;
    public static final FluidTypeHolder LAVA_TYPE;
    public static final FluidTypeHolder MILK_TYPE;

    public static final DeferredHolder<Fluid, Fluid> MILK;
    public static final DeferredHolder<Fluid, Fluid> FLOWING_MILK;

    static {
        FluidType water = new FluidType(FluidType.Properties.create().descriptionId("block.minecraft.water").viscosity(1000).density(1000).temperature(300));
        FluidTypes.register(Fluids.WATER, water);
        FluidTypes.register(Fluids.FLOWING_WATER, water);
        FluidType lava = new FluidType(FluidType.Properties.create().descriptionId("block.minecraft.lava").lightLevel(15).viscosity(6000).density(3000)
              .temperature(1300).motionScale(0.0023333333333333335));
        FluidTypes.register(Fluids.LAVA, lava);
        FluidTypes.register(Fluids.FLOWING_LAVA, lava);
        FluidType milk = new FluidType(FluidType.Properties.create().descriptionId("fluid_type.neoforge.milk"));
        WATER_TYPE = new FluidTypeHolder(water);
        LAVA_TYPE = new FluidTypeHolder(lava);
        MILK_TYPE = new FluidTypeHolder(milk);

        BaseFlowingFluid.Properties milkProperties = new BaseFlowingFluid.Properties(MILK_TYPE, () -> NeoForgeMod.MILK.get(), () -> NeoForgeMod.FLOWING_MILK.get())
              .bucket(() -> Items.MILK_BUCKET);
        MILK = FLUIDS.register("milk", () -> new BaseFlowingFluid.Source(milkProperties));
        FLOWING_MILK = FLUIDS.register("flowing_milk", () -> new BaseFlowingFluid.Flowing(milkProperties));
        ATTRIBUTES.register(CompatBootstrap.MOD_BUS);
        FLUIDS.register(CompatBootstrap.MOD_BUS);
    }

    private NeoForgeMod() {
    }

    /** Loads this class, which registers everything above. Called from {@link CompatBootstrap} before registries are populated. */
    public static void init() {
    }

    /** NeoForge makes milk a fluid only when asked to; here it is always registered. */
    public static void enableMilkFluid() {
    }

    /** A fluid type with the small subset of the {@code Holder} API Mekanism uses. */
    public static final class FluidTypeHolder implements Supplier<FluidType> {

        private final FluidType type;

        private FluidTypeHolder(FluidType type) {
            this.type = type;
        }

        public FluidType value() {
            return type;
        }

        @Override
        public FluidType get() {
            return type;
        }
    }
}
