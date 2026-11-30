package io.github.joelyeen.mekanismfabric.compat.events;

import com.mojang.brigadier.CommandDispatcher;
import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class RegisterCommandsEvent extends Event {

    private final CommandDispatcher<CommandSourceStack> dispatcher;
    private final Commands.CommandSelection selection;
    private final CommandBuildContext buildContext;

    public RegisterCommandsEvent(CommandDispatcher<CommandSourceStack> dispatcher, Commands.CommandSelection selection, CommandBuildContext buildContext) {
        this.dispatcher = dispatcher;
        this.selection = selection;
        this.buildContext = buildContext;
    }

    public CommandDispatcher<CommandSourceStack> getDispatcher() {
        return dispatcher;
    }

    public Commands.CommandSelection getCommandSelection() {
        return selection;
    }

    public CommandBuildContext getBuildContext() {
        return buildContext;
    }
}
