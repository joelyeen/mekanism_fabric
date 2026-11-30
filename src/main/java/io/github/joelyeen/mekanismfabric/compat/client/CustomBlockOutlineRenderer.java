package io.github.joelyeen.mekanismfabric.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;

/** Draws a custom block outline. Called by ClientEffects from Fabric LevelRenderEvents.BEFORE_BLOCK_OUTLINE with the camera-relative pose stack. */
public interface CustomBlockOutlineRenderer {

    /** @return true to cancel the vanilla outline. */
    boolean render(BlockOutlineRenderState state, SubmitNodeCollector nodeCollector, PoseStack poseStack, LevelRenderState levelRenderState);
}
