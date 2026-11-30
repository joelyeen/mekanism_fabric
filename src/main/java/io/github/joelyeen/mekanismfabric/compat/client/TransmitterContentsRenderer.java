package io.github.joelyeen.mekanismfabric.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.client.render.MekanismRenderer;
import mekanism.client.render.RenderResizableCuboid;
import mekanism.client.render.RenderResizableCuboid.SideRender;
import mekanism.client.render.transmitter.TransmitterRenderState;
import mekanism.common.lib.transmitter.ConnectionType;
import mekanism.common.util.EnumUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the transmitter contents (chemical, energy, heat, push/pull pipe arms) as resizable cuboids. Upstream bakes the
 * {@code transmitter_contents} OBJ model through NeoForge's standalone model API; that does not exist here, so the model's
 * geometry (centre cube of half width 0.16875 with faces only towards {@code NONE} sides, arms of the same width from the
 * cube to the block edge) is reproduced with {@link RenderResizableCuboid}. A {@code null} entry in
 * {@link TransmitterRenderState#contentsConnections} means "do not draw anything for that side" (the mechanical pipe draws
 * its normal arms and core itself).
 */
public final class TransmitterContentsRenderer {

    private static final float MIN = 0.5F - 0.16875F;
    private static final float MAX = 0.5F + 0.16875F;

    //{half width, distance from the block centre where the segment starts, where it ends}, from upstream's transmitter_contents.obj
    private static final float[][] NORMAL_STEPS = {{0.16875F, 0.16875F, 0.5F}};
    private static final float[][] PUSH_STEPS = {{0.16875F, 0.16875F, 0.29375F}, {0.1125F, 0.29375F, 0.41875F}, {0.05625F, 0.41875F, 0.5F}};
    private static final float[][] PULL_STEPS = {{0.16875F, 0.16875F, 0.23125F}, {0.1125F, 0.23125F, 0.39375F}, {0.225F, 0.39375F, 0.5F}};

    private TransmitterContentsRenderer() {
    }

    public static void submit(TransmitterRenderState state, PoseStack poseStack, SubmitNodeCollector nodeCollector, CameraRenderState camera) {
        if (state.contentsTexture == null || state.contentsConnections == null) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(state.contentsTexture);
        RenderResizableCuboid.TexturePicker picker = MekanismRenderer.getSinglePicker(sprite);
        int tint = state.modelTint.length > 0 ? state.modelTint[0] : -1;
        Vec3 lowerCorner = Vec3.atLowerCornerOf(state.blockPos);
        byte coreFaces = 0;
        for (Direction side : EnumUtils.DIRECTIONS) {
            ConnectionType type = state.contentsConnections[side.ordinal()];
            if (type == null) {
                continue;
            }
            if (type == ConnectionType.NONE) {
                coreFaces |= SideRender.of(side);
                continue;
            }
            float[][] steps = type == ConnectionType.PUSH ? PUSH_STEPS : type == ConnectionType.PULL ? PULL_STEPS : NORMAL_STEPS;
            for (int i = 0; i < steps.length; i++) {
                float[] step = steps[i];
                //Faces of the arm segment: all the side faces, plus the end faces that are exposed (where the next/previous segment is narrower)
                @SideRender.SideRenderFlags
                byte faces = (byte) (SideRender.ALL_FACES ^ SideRender.of(side) ^ SideRender.of(side.getOpposite()));
                if (i + 1 < steps.length && steps[i + 1][0] < step[0]) {
                    faces |= SideRender.of(side);//ring facing away from the core
                }
                if (i > 0 && steps[i - 1][0] < step[0]) {
                    faces |= SideRender.of(side.getOpposite());//ring facing the core (the flare of a pull arm)
                }
                float lo = 0.5F + (side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? step[1] : -step[2]);
                float hi = 0.5F + (side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? step[2] : -step[1]);
                float minX = 0.5F - step[0], minY = 0.5F - step[0], minZ = 0.5F - step[0];
                float maxX = 0.5F + step[0], maxY = 0.5F + step[0], maxZ = 0.5F + step[0];
                switch (side.getAxis()) {
                    case X -> {
                        minX = lo;
                        maxX = hi;
                    }
                    case Y -> {
                        minY = lo;
                        maxY = hi;
                    }
                    case Z -> {
                        minZ = lo;
                        maxZ = hi;
                    }
                }
                RenderResizableCuboid.renderCube(faces, minX, minY, minZ, maxX, maxY, maxZ, poseStack, Sheets.translucentBlockItemSheet(), nodeCollector, tint,
                      state.lightCoords, OverlayTexture.NO_OVERLAY, RenderResizableCuboid.FaceDisplay.FRONT, camera.pos, lowerCorner, picker);
            }
        }
        if (coreFaces != 0) {
            RenderResizableCuboid.renderCube(coreFaces, MIN, MIN, MIN, MAX, MAX, MAX, poseStack, Sheets.translucentBlockItemSheet(), nodeCollector, tint,
                  state.lightCoords, OverlayTexture.NO_OVERLAY, RenderResizableCuboid.FaceDisplay.FRONT, camera.pos, lowerCorner, picker);
        }
    }
}
