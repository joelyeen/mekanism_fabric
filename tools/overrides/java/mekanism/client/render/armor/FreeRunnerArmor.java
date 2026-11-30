package mekanism.client.render.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import mekanism.common.Mekanism;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Free runners. Upstream baked the left/right models as NeoForge standalone models; on Fabric they are resolved as ordinary item models
 * ({@code assets/mekanism/items/left_free_runner.json} and friends, selected through the item model component of a dummy stack).
 */
public class FreeRunnerArmor implements ICustomArmor {

    /// UNVERIFIED: item rendering centres models on the block centre, while the upstream transforms below were written for uncentred standalone quads.
    /// If the boots render shifted by half a block, set this to 0 (or flip it).
    private static final float CENTER_COMPENSATION = 0.5F;

    public static final FreeRunnerArmor FREE_RUNNERS = new FreeRunnerArmor("left_free_runner", "right_free_runner");
    public static final FreeRunnerArmor ARMORED_FREE_RUNNERS = new FreeRunnerArmor("left_free_runner_armored", "right_free_runner_armored");

    private final Identifier leftModel;
    private final Identifier rightModel;

    private FreeRunnerArmor(String left, String right) {
        this.leftModel = Mekanism.rl(left);
        this.rightModel = Mekanism.rl(right);
    }

    private static ItemStackRenderState resolve(Identifier model, boolean foil) {
        ItemStack stack = new ItemStack(Items.STICK);
        stack.set(DataComponents.ITEM_MODEL, model);
        if (foil) {
            stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        }
        ItemStackRenderState renderState = new ItemStackRenderState();
        net.minecraft.client.Minecraft minecraft = net.minecraft.client.Minecraft.getInstance();
        if (minecraft.player != null) {
            minecraft.getEntityRenderDispatcher().itemModelResolver.updateForLiving(renderState, stack, ItemDisplayContext.NONE, minecraft.player);
        }
        return renderState;
    }

    @Override
    public <STATE extends HumanoidRenderState> boolean isVisible(HumanoidModel<STATE> baseModel, STATE state) {
        return baseModel.leftLeg.visible || baseModel.rightLeg.visible;
    }

    @Override
    public <STATE extends HumanoidRenderState> void render(HumanoidModel<STATE> baseModel, PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords,
          STATE state, boolean isBaby, ItemStack stack) {
        boolean hasFoil = stack.hasFoil();
        if (baseModel.leftLeg.visible) {
            submit(poseStack, nodeCollector, lightCoords, state, baseModel.leftLeg, isBaby, -0.65, resolve(leftModel, hasFoil));
        }
        if (baseModel.rightLeg.visible) {
            submit(poseStack, nodeCollector, lightCoords, state, baseModel.rightLeg, isBaby, -0.375, resolve(rightModel, hasFoil));
        }
    }

    private void submit(PoseStack poseStack, SubmitNodeCollector nodeCollector, int lightCoords, HumanoidRenderState state, ModelPart leg, boolean isBaby, double xo,
          ItemStackRenderState model) {
        if (model.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        applyTransforms(poseStack, leg, isBaby, state, xo);
        poseStack.translate(CENTER_COMPENSATION, CENTER_COMPENSATION, CENTER_COMPENSATION);
        model.submit(poseStack, nodeCollector, lightCoords, OverlayTexture.NO_OVERLAY, state.outlineColor);
        poseStack.popPose();
    }

    private void applyTransforms(PoseStack poseStack, ModelPart leg, boolean isBaby, HumanoidRenderState state, double xo) {
        leg.translateAndRotate(poseStack);
        if (isBaby) {
            poseStack.scale(state.ageScale, state.ageScale, state.ageScale);
            poseStack.translate(0, -0.2, 0);
        }
        poseStack.translate(xo, 1, 0.525);
        poseStack.scale(1.02F, -1.02F, -1.02F);
    }
}
