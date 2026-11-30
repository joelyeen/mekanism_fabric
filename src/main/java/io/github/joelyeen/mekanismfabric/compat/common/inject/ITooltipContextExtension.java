package io.github.joelyeen.mekanismfabric.compat.common.inject;

import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Injected into {@code Item.TooltipContext}. Vanilla gives no level here, so this is null unless a mixin provides one. */
public interface ITooltipContextExtension {

    @Nullable
    default Level level() {
        return null;
    }
}
