package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.entity.HumanoidArm;

/** Fired before a first person arm is drawn. Not posted yet. */
public class RenderArmEvent extends Event implements ICancellableEvent {

    private final PlayerRenderState playerRenderState;
    private final ModelPart armPart;
    private final PoseStack poseStack;
    private final SubmitNodeCollector submitNodeCollector;
    private final int lightCoords;
    private final HumanoidArm arm;

    public RenderArmEvent(PlayerRenderState playerRenderState, ModelPart armPart, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, HumanoidArm arm) {
        this.playerRenderState = playerRenderState;
        this.armPart = armPart;
        this.poseStack = poseStack;
        this.submitNodeCollector = submitNodeCollector;
        this.lightCoords = lightCoords;
        this.arm = arm;
    }

    public PlayerRenderState getPlayerRenderState() {
        return playerRenderState;
    }

    public ModelPart getArmPart() {
        return armPart;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public SubmitNodeCollector getSubmitNodeCollector() {
        return submitNodeCollector;
    }

    public int getLightCoords() {
        return lightCoords;
    }

    public HumanoidArm getArm() {
        return arm;
    }
}
