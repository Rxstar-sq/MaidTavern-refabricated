package com.winexp.maidtavern.event;

import com.winexp.maidtavern.command.MaidTavernCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class RegisterCommands {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                MaidTavernCommand.register(dispatcher));
    }
}
