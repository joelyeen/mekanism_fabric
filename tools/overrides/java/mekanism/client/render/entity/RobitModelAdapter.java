package mekanism.client.render.entity;

import java.util.Collections;
import mekanism.client.render.entity.RenderRobit.RobitRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;

/** Empty model handed to MobRenderer (the body is drawn by {@link RobitModel}). */
public class RobitModelAdapter extends EntityModel<RobitRenderState> {

    public RobitModelAdapter() {
        super(new ModelPart(Collections.emptyList(), Collections.emptyMap()), _ -> {
            throw new UnsupportedOperationException("Should not be rendered");
        });
    }
}
