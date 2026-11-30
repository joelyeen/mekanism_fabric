package mekanism.client.pip;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import mekanism.client.model.robit.RobitSkinManager.BakeResult;
import mekanism.client.render.entity.RobitModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/** Draws the robit skin preview with {@link RobitModel} (the robit has no baked block model on Fabric). */
public class RobitSkinPreviewPiP extends PictureInPictureRenderer<RobitSkinPreviewPiP.State> {

    @Override
    protected void renderToTexture(RobitSkinPreviewPiP.State state, PoseStack poseStack, SubmitNodeCollector nodeCollector) {
        Minecraft.getInstance().gameRenderer.lighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        //Same transform chain as the living entity renderer in the inventory screen: flip, spin (the setupRotations step), then the model space setup
        poseStack.rotate(Axis.ZP, Mth.PI);
        poseStack.rotateAround(state.rotation, 0.0F, 0.0F, 0.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        BakeResult model = state.model();
        RobitModel.submit(model.modelId(), model.texture(), poseStack, nodeCollector, LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return 0.8F * height;
    }

    @Override
    public Class<State> getRenderStateClass() {
        return RobitSkinPreviewPiP.State.class;
    }

    @Override
    protected String getTextureLabel() {
        return "Mekanism Robit";
    }

    public record State(int x0, int y0, int x1, int y1, @Nullable ScreenRectangle bounds, @Nullable ScreenRectangle scissorArea, Quaternionf rotation, BakeResult model,
                        float scale) implements PictureInPictureRenderState {

        public State(int x0, int y0, int size, @Nullable ScreenRectangle scissorArea, Quaternionf rotation, BakeResult model) {
            //PiP renderers draw with the origin at the horizontal centre of the bounds. Upstream's robit model spans 0..1 around (0.5, 0.5) so it widens the
            // bounds to 2*size to compensate; our RobitModel is centred on its origin, so the bounds are exactly the slot (centre = slot centre).
            int x1 = x0 + size;
            int y1 = y0 + size;
            this(x0, y0, x1, y1, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea), scissorArea, rotation, model, size);
        }
    }
}
