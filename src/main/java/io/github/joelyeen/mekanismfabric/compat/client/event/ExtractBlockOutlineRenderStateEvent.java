package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import io.github.joelyeen.mekanismfabric.compat.client.CustomBlockOutlineRenderer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Fired while the block outline is extracted. Not posted yet. */
public class ExtractBlockOutlineRenderStateEvent extends Event implements ICancellableEvent {

    private final LevelExtractor levelExtractor;
    private final ClientLevel level;
    private final BlockPos blockPos;
    private final BlockState blockState;
    private final BlockHitResult hitResult;
    private final CollisionContext collisionContext;
    private final boolean translucent;
    private final boolean highContrast;
    private final Camera camera;
    private final LevelRenderState levelRenderState;
    private final List<CustomBlockOutlineRenderer> customRenderers = new ArrayList<>();

    public ExtractBlockOutlineRenderStateEvent(LevelExtractor levelExtractor, ClientLevel level, BlockPos blockPos, BlockState blockState, BlockHitResult hitResult,
          CollisionContext collisionContext, boolean translucent, boolean highContrast, Camera camera, LevelRenderState levelRenderState) {
        this.levelExtractor = levelExtractor;
        this.level = level;
        this.blockPos = blockPos;
        this.blockState = blockState;
        this.hitResult = hitResult;
        this.collisionContext = collisionContext;
        this.translucent = translucent;
        this.highContrast = highContrast;
        this.camera = camera;
        this.levelRenderState = levelRenderState;
    }

    public LevelExtractor getLevelExtractor() {
        return levelExtractor;
    }

    public ClientLevel getLevel() {
        return level;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public BlockState getBlockState() {
        return blockState;
    }

    public BlockHitResult getHitResult() {
        return hitResult;
    }

    public CollisionContext getCollisionContext() {
        return collisionContext;
    }

    public boolean isTranslucent() {
        return translucent;
    }

    public boolean isHighContrast() {
        return highContrast;
    }

    public Camera getCamera() {
        return camera;
    }

    public LevelRenderState getLevelRenderState() {
        return levelRenderState;
    }

    public void addCustomRenderer(CustomBlockOutlineRenderer renderer) {
        customRenderers.add(renderer);
    }

    public List<CustomBlockOutlineRenderer> getCustomRenderers() {
        return customRenderers;
    }
}
