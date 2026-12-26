package dev.liquid;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

public final class LiquidClient implements ClientModInitializer {
    public static final LiquidSettings SETTINGS = new LiquidSettings();
    private static boolean openRequested;

    @Override
    public void onInitializeClient() {
        SETTINGS.load();
        ClientTickEvents.START_CLIENT_TICK.register(client -> ParticleBudget.beginTick());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openRequested) {
                openRequested = false;
                client.gui.setScreen(new LiquidScreen(client.gui.screen()));
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(literal("liquid")
                .executes(context -> {
                    openRequested = true;
                    return 1;
                })
                .then(literal("help").executes(context -> {
                    context.getSource().sendFeedback(Component.literal("Liquid: /liquid opens settings."));
                    return 1;
                })));
        });
    }
}

