package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class EntityTeleportEvent extends EntityEvent implements ICancellableEvent {

    protected final @Nullable ServerLevel targetLevel;
    private final Vec3 prev;
    private double targetX;
    private double targetY;
    private double targetZ;

    public EntityTeleportEvent(Entity entity, @Nullable ServerLevel targetLevel, double targetX, double targetY, double targetZ) {
        super(entity);
        this.targetLevel = targetLevel;
        this.prev = entity.position();
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
    }

    public ServerLevel getTargetLevel() {
        return targetLevel;
    }

    public Vec3 getTarget() {
        return new Vec3(targetX, targetY, targetZ);
    }

    public double getTargetX() {
        return targetX;
    }

    public void setTargetX(double targetX) {
        this.targetX = targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public void setTargetY(double targetY) {
        this.targetY = targetY;
    }

    public double getTargetZ() {
        return targetZ;
    }

    public void setTargetZ(double targetZ) {
        this.targetZ = targetZ;
    }

    public Vec3 getPrev() {
        return prev;
    }

    public double getPrevX() {
        return prev.x;
    }

    public double getPrevY() {
        return prev.y;
    }

    public double getPrevZ() {
        return prev.z;
    }
}
