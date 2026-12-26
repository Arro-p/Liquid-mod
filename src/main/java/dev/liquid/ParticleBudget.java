package dev.liquid;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;

public final class ParticleBudget {
    private static int used;

    private ParticleBudget() {}

    public static void beginTick() { used = 0; }

    public static boolean shouldSkip(ParticleOptions particle) {
        var type = particle.getType();
        boolean weather = type == ParticleTypes.RAIN || type == ParticleTypes.SPLASH
                || type == ParticleTypes.SNOWFLAKE;
        boolean ambient = type == ParticleTypes.ASH || type == ParticleTypes.WHITE_ASH
                || type == ParticleTypes.CLOUD;
        if (!weather && !ambient) return false;
        if (weather && !LiquidClient.SETTINGS.weatherParticles) return true;
        if (used >= LiquidClient.SETTINGS.particleBudget) return true;
        used++;
        return false;
    }
}

