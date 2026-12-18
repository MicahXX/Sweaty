package me.micahcode.basicpvp;

import me.micahcode.basicpvp.BasicPvPConfig.HideParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;

public final class Particles {
    private Particles() {
    }

    public static boolean shown(HideParticles setting, Entity entity) {
        return switch (setting) {
            case SHOW -> true;
            case HIDE_OWN -> entity != Minecraft.getInstance().player;
            case HIDE_ALL -> false;
        };
    }

    public static boolean explosionShown(ParticleOptions particle) {
        boolean explosion = particle.getType() == ParticleTypes.EXPLOSION || particle.getType() == ParticleTypes.EXPLOSION_EMITTER;
        return !explosion || !BasicPvPConfig.HIDE_EXPLOSIONS.get();
    }
}
