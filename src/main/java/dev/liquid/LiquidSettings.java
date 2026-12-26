package dev.liquid;

import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.Properties;

public final class LiquidSettings {
    private final Path file = FabricLoader.getInstance().getConfigDir().resolve("liquid.properties");
    public int particleBudget = 120;
    public boolean weatherParticles = true;

    public void load() {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file)) {
            p.load(in);
            particleBudget = Math.max(0, Math.min(1000, Integer.parseInt(p.getProperty("particleBudget", "120"))));
            weatherParticles = Boolean.parseBoolean(p.getProperty("weatherParticles", "true"));
        } catch (IOException | NumberFormatException ignored) {
            particleBudget = 120;
            weatherParticles = true;
        }
    }

    public void save() {
        Properties p = new Properties();
        p.setProperty("particleBudget", Integer.toString(particleBudget));
        p.setProperty("weatherParticles", Boolean.toString(weatherParticles));
        try {
            Files.createDirectories(file.getParent());
            try (var out = Files.newOutputStream(file)) { p.store(out, "Liquid client settings"); }
        } catch (IOException e) {
            System.getLogger("Liquid").log(System.Logger.Level.WARNING, "Could not save settings", e);
        }
    }

    public void preset(int budget, boolean weather) {
        particleBudget = budget;
        weatherParticles = weather;
        save();
    }
}

