package io.github.joelyeen.mekanismfabric.compat.fluids;

import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Describes the physical properties of a fluid, shared by all fluids of the same kind (such as a source and its flowing
 * variant). Stand-in for NeoForge's {@code FluidType}.
 */
public class FluidType {

    /** The amount of a fluid in a bucket, in millibuckets. */
    public static final int BUCKET_VOLUME = 1000;

    private final String descriptionId;
    private final double motionScale;
    private final int lightLevel;
    private final int density;
    private final int temperature;
    private final int viscosity;
    private final Map<SoundAction, SoundEvent> sounds;

    public FluidType(Properties properties) {
        this.descriptionId = properties.descriptionId;
        this.motionScale = properties.motionScale;
        this.lightLevel = properties.lightLevel;
        this.density = properties.density;
        this.temperature = properties.temperature;
        this.viscosity = properties.viscosity;
        this.sounds = Map.copyOf(properties.sounds);
    }

    public String getDescriptionId() {
        return descriptionId;
    }

    public String getDescriptionId(FluidStack stack) {
        return getDescriptionId();
    }

    public Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    public Component getDescription(FluidStack stack) {
        return Component.translatable(getDescriptionId(stack));
    }

    public double motionScale() {
        return motionScale;
    }

    public int getLightLevel() {
        return lightLevel;
    }

    public int getDensity() {
        return density;
    }

    public int getTemperature() {
        return temperature;
    }

    public int getViscosity() {
        return viscosity;
    }

    /** {@return whether the fluid floats upward, which is the case for negative density} */
    public boolean isLighterThanAir() {
        return density < 0;
    }

    public SoundEvent getSound(@org.jspecify.annotations.Nullable Player player, net.minecraft.world.level.BlockGetter level, BlockPos pos, SoundAction action) {
        return getSound(action);
    }

    public SoundEvent getSound(SoundAction action) {
        return sounds.get(action);
    }

    /** {@return the bucket item that holds the given fluid} */
    public ItemStack getBucket(FluidStack stack) {
        return new ItemStack(stack.getFluid().getBucket());
    }

    /** Fabric has no fluid type physics, so these are never called. Kept so subclasses keep compiling. */
    public void setItemMovement(net.minecraft.world.entity.item.ItemEntity entity) {
    }

    public boolean move(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.phys.Vec3 input, double gravity) {
        return false;
    }

    public boolean canSwim(net.minecraft.world.entity.LivingEntity entity) {
        return true;
    }

    public boolean isVaporizedOnPlacement(Level level, BlockPos pos, FluidStack stack) {
        return false;
    }

    public void onVaporize(@org.jspecify.annotations.Nullable Player player, Level level, BlockPos pos, FluidStack stack) {
    }

    public int getTemperature(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        return getTemperature();
    }

    /** {@return whether the fluid can be placed in the world at the given position} */
    public boolean canBePlacedInLevel(Level level, BlockPos pos, FluidStack stack) {
        return level.getBlockState(pos).canBeReplaced(stack.getFluid());
    }

    public static final class Properties {

        private String descriptionId = "";
        private double motionScale = 0.014;
        private int lightLevel;
        private int density = 1000;
        private int temperature = 300;
        private int viscosity = 1000;
        private final Map<SoundAction, SoundEvent> sounds = new HashMap<>();

        private Properties() {
        }

        public static Properties create() {
            return new Properties();
        }

        public Properties descriptionId(String descriptionId) {
            this.descriptionId = descriptionId;
            return this;
        }

        public Properties motionScale(double motionScale) {
            this.motionScale = motionScale;
            return this;
        }

        public Properties lightLevel(int lightLevel) {
            this.lightLevel = lightLevel;
            return this;
        }

        public Properties density(int density) {
            this.density = density;
            return this;
        }

        public Properties temperature(int temperature) {
            this.temperature = temperature;
            return this;
        }

        public Properties viscosity(int viscosity) {
            this.viscosity = viscosity;
            return this;
        }

        public Properties sound(SoundAction action, SoundEvent sound) {
            this.sounds.put(action, sound);
            return this;
        }
    }
}
