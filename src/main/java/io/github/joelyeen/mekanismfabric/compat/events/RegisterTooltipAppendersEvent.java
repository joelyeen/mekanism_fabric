package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import io.github.joelyeen.mekanismfabric.compat.common.tooltip.TooltipAppender;
import io.github.joelyeen.mekanismfabric.compat.common.tooltip.TooltipAppenders;
import io.github.joelyeen.mekanismfabric.compat.common.tooltip.TooltipAppenders.Position;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;

/** Mod bus event fired at startup. Appenders are stored in {@link TooltipAppenders} and applied by {@code ItemStackTooltipMixin}. */
public class RegisterTooltipAppendersEvent extends Event implements IModBusEvent {

    public void registerComponentAppenderBefore(Supplier<? extends DataComponentType<?>> type, DataComponentType<?> before, TooltipAppender appender) {
        TooltipAppenders.register(new TooltipAppenders.Entry(type.get(), before, Position.BEFORE, appender));
    }

    public void registerComponentAppenderAfter(Supplier<? extends DataComponentType<?>> type, DataComponentType<?> after, TooltipAppender appender) {
        TooltipAppenders.register(new TooltipAppenders.Entry(type.get(), after, Position.AFTER, appender));
    }

    public void registerComponentAppenderBeforeAll(Supplier<? extends DataComponentType<?>> type, TooltipAppender appender) {
        TooltipAppenders.register(new TooltipAppenders.Entry(type.get(), null, Position.BEFORE_ALL, appender));
    }

    public void registerComponentAppenderAfterAll(Supplier<? extends DataComponentType<?>> type, TooltipAppender appender) {
        TooltipAppenders.register(new TooltipAppenders.Entry(type.get(), null, Position.AFTER_ALL, appender));
    }
}
