package me.micahcode.basicpvp.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.Particles;
import me.micahcode.basicpvp.fight.FightTracker;
import me.micahcode.basicpvp.server.ServerChannel;
import me.micahcode.basicpvp.shield.ShieldTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ExplosionParticleInfo;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.network.protocol.game.ClientboundLoginPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.random.WeightedList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void basicpvp$newConnection(CallbackInfo ci) {
        ServerChannel.reset();
    }

    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void basicpvp$joined(ClientboundLoginPacket packet, CallbackInfo ci) {
        ServerChannel.register((ClientPacketListener) (Object) this);
    }

    @Inject(method = "handleSoundEvent", at = @At("TAIL"))
    private void basicpvp$shieldBreakSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        if (packet.getSound().value().location().equals(SoundEvents.SHIELD_BREAK.value().location())) {
            ShieldTracker.onShieldBreakSound(packet.getX(), packet.getY(), packet.getZ());
        }
    }

    @Inject(method = "handleItemCooldown", at = @At("TAIL"))
    private void basicpvp$cooldown(ClientboundCooldownPacket packet, CallbackInfo ci) {
        ShieldTracker.onCooldown(packet.cooldownGroup(), packet.duration());
    }

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void basicpvp$damage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        FightTracker.onDamage(level.getEntity(packet.entityId()), packet.getSource(level));
    }

    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void basicpvp$popOrDeath(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (packet.getEventId() == EntityEvent.PROTECTED_FROM_DEATH) FightTracker.onTotemPop(packet.getEntity(level));
        else if (packet.getEventId() == EntityEvent.DEATH) FightTracker.onDeath(packet.getEntity(level));
    }

    @WrapWithCondition(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private boolean basicpvp$explosion(ClientLevel level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz) {
        return Particles.explosionShown(particle);
    }

    @WrapWithCondition(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;trackExplosionEffects(Lnet/minecraft/world/phys/Vec3;FILnet/minecraft/util/random/WeightedList;)V"))
    private boolean basicpvp$explosionSmoke(ClientLevel level, Vec3 center, float radius, int blocks, WeightedList<ExplosionParticleInfo> particles,
                                            @Local(argsOnly = true) ClientboundExplodePacket packet) {
        return Particles.explosionShown(packet.explosionParticle());
    }

    @WrapWithCondition(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V"))
    private boolean basicpvp$totemParticles(ParticleEngine engine, Entity entity, ParticleOptions particle, int lifetime) {
        return Particles.shown(BasicPvPConfig.TOTEM_PARTICLES.get(), entity);
    }
}
