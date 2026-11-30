package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.oit.OitPipelineSet;

public class RegisterRenderPipelinesEvent extends Event implements IModBusEvent {

    private final List<RenderPipeline> pipelines = new ArrayList<>();
    private final List<OitPipelineSet> oitSets = new ArrayList<>();

    public void registerPipeline(RenderPipeline pipeline) {
        pipelines.add(pipeline);
    }

    public void registerOitPipelineSet(OitPipelineSet set) {
        oitSets.add(set);
    }

    public List<RenderPipeline> pipelines() {
        return pipelines;
    }

    public List<OitPipelineSet> oitSets() {
        return oitSets;
    }
}
