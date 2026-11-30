package mekanism.client.model.robit;

import java.util.Collections;
import java.util.List;
import mekanism.api.robit.RobitSkin;
import mekanism.client.RobitSpriteUploader;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import mekanism.common.Mekanism;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

/**
 * Stand-in for the Robit skin model manager.
 * <p>
 * Upstream bakes every robit model itself using NeoForge's late material baker and model bakery internals.
 * Until that is rebuilt on Fabric's model loading API no robit model is produced (the robit is invisible).
 * TODO: real implementation.
 */
public class RobitSkinManager {

    public static final Identifier BASE_ROBIT_MODEL = Mekanism.rl("robit/robit");

    private static final RobitSkinManager INSTANCE = new RobitSkinManager();
    private final BakeResult missing = new BakeResult(Collections.emptyList(), RobitSpriteUploader.RENDER_TYPE, RobitSpriteUploader.GLINT_RENDER_TYPE,
          BASE_ROBIT_MODEL, bodyTexture(null));

    public static RobitSkinManager get() {
        return INSTANCE;
    }

    private RobitSkinManager() {
    }

    public BakeResult getMissing() {
        return missing;
    }

    public Vector3fc[] getExtents() {
        return new Vector3fc[]{new Vector3f(0, 0, 0), new Vector3f(1, 1, 1)};
    }

    public BakeResult getBaked(RobitSkin skin, @Nullable Identifier activeTexture) {
        //No baked block model; the preview/entity draw the robit with RobitModel from the model id and texture carried in the result
        Identifier custom = skin.customModel();
        return new BakeResult(Collections.emptyList(), RobitSpriteUploader.RENDER_TYPE, RobitSpriteUploader.GLINT_RENDER_TYPE,
              custom == null ? BASE_ROBIT_MODEL : custom, bodyTexture(activeTexture));
    }

    /** Full texture path for a skin texture id (same mapping the entity renderer uses). */
    public static Identifier bodyTexture(@Nullable Identifier tex) {
        return tex == null ? Identifier.fromNamespaceAndPath("mekanism", "textures/entity/robit/robit.png")
                           : Identifier.fromNamespaceAndPath(tex.getNamespace(), "textures/entity/robit/" + tex.getPath() + ".png");
    }

    /// @param model      Model parts for submitting
    /// @param renderType Render type to use - the one for missing will be different, this lets the renderer not care
    public record BakeResult(List<BlockStateModelPart> model, RenderType renderType, RenderType glintRenderType, Identifier modelId, Identifier texture) {
    }
}
