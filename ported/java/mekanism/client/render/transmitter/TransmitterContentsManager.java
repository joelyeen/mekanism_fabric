package mekanism.client.render.transmitter;

import java.util.Collections;
import java.util.List;
import mekanism.common.lib.transmitter.ConnectionType;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Stand-in for the transmitter contents (fluid/chemical level) model baker.
 * <p>
 * Upstream bakes the {@code transmitter_contents} model with per-connection part visibility through NeoForge's standalone
 * model API. That does not exist on Fabric, so for now no contents are rendered.
 * TODO: bake via Fabric's model loading API and implement part visibility.
 */
public class TransmitterContentsManager {

    private static final TransmitterContentsManager INSTANCE = new TransmitterContentsManager();

    public static TransmitterContentsManager get() {
        return INSTANCE;
    }

    private TransmitterContentsManager() {
    }

    public List<BlockStateModelPart> getBaked(@Nullable ConnectionType[] connectionTypes, Identifier texture) {
        return Collections.emptyList();
    }
}
