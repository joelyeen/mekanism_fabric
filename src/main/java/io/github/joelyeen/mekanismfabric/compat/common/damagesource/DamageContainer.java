package io.github.joelyeen.mekanismfabric.compat.common.damagesource;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Tracks a single damage calculation. Mirrors NeoForge's {@code DamageContainer}.
 * <p>
 * {@link #getNewDamage()} is the damage before the reduction that is currently being applied is subtracted, so that
 * {@link IReductionFunction}s can inspect it while deciding how large the reduction should be.
 */
public class DamageContainer {

    private final DamageSource source;
    private final float originalDamage;
    private final Map<Reduction, List<IReductionFunction>> reductionFunctions = new EnumMap<>(Reduction.class);
    private final Map<Reduction, Float> reductions = new EnumMap<>(Reduction.class);
    private float newDamage;
    private float blockedDamage;
    private int shieldDamage;
    private boolean shouldCauseSideEffects = true;

    public DamageContainer(DamageSource source, float damage) {
        this.source = source;
        this.originalDamage = damage;
        this.newDamage = damage;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public float getNewDamage() {
        return newDamage;
    }

    public void setNewDamage(float newDamage) {
        this.newDamage = newDamage;
    }

    public float getBlockedDamage() {
        return blockedDamage;
    }

    public void setBlockedDamage(float blockedDamage) {
        this.blockedDamage = blockedDamage;
    }

    public int getShieldDamage() {
        return shieldDamage;
    }

    public void setShieldDamage(int shieldDamage) {
        this.shieldDamage = shieldDamage;
    }

    /** Whether things like knockback, hurt sounds and the hurt animation should still happen. */
    public boolean shouldCauseSideEffects() {
        return shouldCauseSideEffects;
    }

    public void setShouldCauseSideEffects(boolean shouldCauseSideEffects) {
        this.shouldCauseSideEffects = shouldCauseSideEffects;
    }

    public void addModifier(Reduction reduction, IReductionFunction function) {
        reductionFunctions.computeIfAbsent(reduction, r -> new ArrayList<>()).add(function);
    }

    /** @return the reduction that was applied for the given type, or zero if it was never applied. */
    public float getReduction(Reduction reduction) {
        return reductions.getOrDefault(reduction, 0F);
    }

    /**
     * Runs the registered modifiers for the given type over the vanilla reduction, records the result and subtracts it from the damage.
     *
     * @return the final reduction.
     */
    public float applyReduction(Reduction type, float reduction) {
        List<IReductionFunction> functions = reductionFunctions.get(type);
        if (functions != null) {
            for (IReductionFunction function : functions) {
                reduction = function.modify(this, reduction);
            }
        }
        reductions.put(type, reduction);
        newDamage = Math.max(0, newDamage - reduction);
        return reduction;
    }

    public enum Reduction {
        ARMOR,
        ENCHANTMENTS,
        MOB_EFFECTS,
        ABSORPTION
    }

    @FunctionalInterface
    public interface IReductionFunction {

        float modify(DamageContainer container, float reduction);
    }
}
