package dev.liquid;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CloudStatus;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class LiquidScreen extends Screen {
    private final Screen parent;
    private final LiquidSettings settings = LiquidClient.SETTINGS;
    private int left;
    private int top;
    private boolean advanced;

    public LiquidScreen(Screen parent) {
        super(Component.literal("Liquid Performance"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - 240) / 2;
        top = Math.max(2, (height - 230) / 2);
        if (advanced) {
            initAdvanced();
            return;
        }
        addButton("Quality preset", 20, b -> apply(300, true, 0));
        addButton("Balanced preset", 42, b -> apply(120, true, 1));
        addButton("Performance preset", 64, b -> apply(32, false, 2));
        addButton(budgetLabel(), 90, b -> {
            settings.particleBudget = switch (settings.particleBudget) {
                case 0 -> 32;
                case 32 -> 120;
                case 120 -> 300;
                case 300 -> 1000;
                default -> 0;
            };
            settings.save();
            b.setMessage(Component.literal(budgetLabel()));
        });
        addButton(weatherLabel(), 112, b -> {
            settings.weatherParticles = !settings.weatherParticles;
            settings.save();
            b.setMessage(Component.literal(weatherLabel()));
        });
        var o = Minecraft.getInstance().options;
        addButton("Clouds: " + o.cloudStatus().get(), 134, b -> {
            var current = o.cloudStatus().get();
            o.cloudStatus().set(current == CloudStatus.OFF ? CloudStatus.FAST :
                current == CloudStatus.FAST ? CloudStatus.FANCY : CloudStatus.OFF);
            o.save();
            b.setMessage(Component.literal("Clouds: " + o.cloudStatus().get()));
        });
        addButton("Smooth lighting: " + o.ambientOcclusion().get(), 156, b -> {
            o.ambientOcclusion().set(!o.ambientOcclusion().get());
            o.save();
            b.setMessage(Component.literal("Smooth lighting: " + o.ambientOcclusion().get()));
        });
        addButton("Entity distance: " + Math.round(o.entityDistanceScaling().get() * 100) + "%", 178, b -> {
            double current = o.entityDistanceScaling().get();
            o.entityDistanceScaling().set(current > 1.01 ? 0.5 : current > 0.76 ? 0.75 : 1.0);
            o.save();
            b.setMessage(Component.literal("Entity distance: " + Math.round(o.entityDistanceScaling().get() * 100) + "%"));
        });
        addButton("More settings", 198, b -> { advanced = true; clearWidgets(); init(); });
        addButton("Done", 220, b -> onClose());
    }

    private void initAdvanced() {
        var o = Minecraft.getInstance().options;
        addButton("Biome blend: " + o.biomeBlendRadius().get(), 32, b -> {
            int value = o.biomeBlendRadius().get();
            o.biomeBlendRadius().set(value >= 7 ? 0 : Math.min(7, value + 1));
            o.save();
            b.setMessage(Component.literal("Biome blend: " + o.biomeBlendRadius().get()));
        });
        addButton("Particles: " + o.particles().get(), 56, b -> {
            var current = o.particles().get();
            o.particles().set(current == ParticleStatus.ALL ? ParticleStatus.DECREASED :
                current == ParticleStatus.DECREASED ? ParticleStatus.MINIMAL : ParticleStatus.ALL);
            o.save();
            b.setMessage(Component.literal("Particles: " + o.particles().get()));
        });
        addButton("FPS limit: " + o.framerateLimit().get(), 80, b -> {
            int current = o.framerateLimit().get();
            o.framerateLimit().set(current <= 60 ? 120 : current <= 120 ? 165 : current <= 165 ? 240 : 60);
            o.save();
            b.setMessage(Component.literal("FPS limit: " + o.framerateLimit().get()));
        });
        addButton("VSync: " + o.enableVsync().get(), 104, b -> {
            o.enableVsync().set(!o.enableVsync().get());
            o.save();
            b.setMessage(Component.literal("VSync: " + o.enableVsync().get()));
        });
        addButton("Render distance: " + o.renderDistance().get(), 128, b -> {
            int current = o.renderDistance().get();
            o.renderDistance().set(current <= 6 ? 8 : current <= 8 ? 12 : current <= 12 ? 16 : 6);
            o.save();
            b.setMessage(Component.literal("Render distance: " + o.renderDistance().get()));
        });
        addButton("Simulation distance: " + o.simulationDistance().get(), 152, b -> {
            int current = o.simulationDistance().get();
            o.simulationDistance().set(current <= 5 ? 8 : current <= 8 ? 12 : 5);
            o.save();
            b.setMessage(Component.literal("Simulation distance: " + o.simulationDistance().get()));
        });
        addButton("Back", 184, b -> { advanced = false; clearWidgets(); init(); });
    }

    private String budgetLabel() { return "Cosmetic budget/tick: " + settings.particleBudget; }
    private String weatherLabel() { return "Weather particles: " + (settings.weatherParticles ? "ON" : "OFF"); }

    private void apply(int budget, boolean weather, int mode) {
        settings.preset(budget, weather);
        var o = Minecraft.getInstance().options;
        o.cloudStatus().set(mode == 0 ? CloudStatus.FANCY : mode == 1 ? CloudStatus.FAST : CloudStatus.OFF);
        o.ambientOcclusion().set(mode != 2);
        o.biomeBlendRadius().set(mode == 0 ? 5 : mode == 1 ? 2 : 0);
        o.entityDistanceScaling().set(mode == 0 ? 1.25 : mode == 1 ? 1.0 : 0.75);
        o.particles().set(mode == 0 ? ParticleStatus.ALL : mode == 1 ? ParticleStatus.DECREASED : ParticleStatus.MINIMAL);
        o.save();
        clearWidgets();
        init();
    }

    private void addButton(String text, int y, Button.OnPress action) {
        addRenderableWidget(Button.builder(Component.literal(text), action).bounds(left, top + y, 240, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(font, advanced ? "Liquid · More settings" : "Liquid Performance", width / 2, top + 5, 0xFFFFFFFF);
    }

    @Override
    public void onClose() {
        if (advanced) {
            advanced = false;
            clearWidgets();
            init();
            return;
        }
        minecraft.gui.setScreen(parent);
    }
}

