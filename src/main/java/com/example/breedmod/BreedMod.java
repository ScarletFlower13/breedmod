package com.example.breedmod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;

public final class BreedMod implements ModInitializer {

    public static final String MOD_ID = "breedmod";
    public static BreedConfig config;

    @Override
    public void onInitialize() {
        config = BreedConfig.load();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(CommandManager.literal("breed").executes(BreedCommand::run)));
    }
}
