package me.micahcode.sweaty.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.sweaty.Particles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @WrapWithCondition(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private boolean sweaty$potionParticles(Level level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz) {
        return Particles.shown(SweatyConfig.POTION_PARTICLES.get(), (Entity) (Object) this);
    }
}
