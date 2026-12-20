package me.micahcode.sweaty.mixin;

//? if >=26.4
/*import com.llamalad7.mixinextras.injector.ModifyExpressionValue;*/
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.sweaty.Particles;
import me.micahcode.sweaty.fight.FightTracker;
import me.micahcode.sweaty.server.ServerChannel;
import me.micahcode.sweaty.shield.ShieldTracker;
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

//? if >=26.4
/*import java.util.Optional;*/

@Mixin(ClientPacketListener.class)
abstract class ClientPacketListenerMixin {
    @Shadow
    private ClientLevel level;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void sweaty$newConnection(CallbackInfo ci) {
        ServerChannel.reset();
    }

    //? if fabric {
    @Inject(method = "handleLogin", at = @At("TAIL"))
    private void sweaty$joined(ClientboundLoginPacket packet, CallbackInfo ci) {
        ServerChannel.register((ClientPacketListener) (Object) this);
    }
    //?}

    @Inject(method = "handleSoundEvent", at = @At("TAIL"))
    private void sweaty$shieldBreakSound(ClientboundSoundPacket packet, CallbackInfo ci) {
        if (packet.getSound().value().location().equals(SoundEvents.SHIELD_BREAK.value().location())) {
            ShieldTracker.onShieldBreakSound(packet.getX(), packet.getY(), packet.getZ());
        }
    }

    @Inject(method = "handleItemCooldown", at = @At("TAIL"))
    private void sweaty$cooldown(ClientboundCooldownPacket packet, CallbackInfo ci) {
        ShieldTracker.onCooldown(packet.cooldownGroup(), packet.duration());
    }

    @Inject(method = "handleDamageEvent", at = @At("TAIL"))
    private void sweaty$damage(ClientboundDamageEventPacket packet, CallbackInfo ci) {
        FightTracker.onDamage(level.getEntity(packet.entityId()), packet.getSource(level));
    }

    @Inject(method = "handleEntityEvent", at = @At("TAIL"))
    private void sweaty$popOrDeath(ClientboundEntityEventPacket packet, CallbackInfo ci) {
        if (packet.getEventId() == EntityEvent.PROTECTED_FROM_DEATH) FightTracker.onTotemPop(packet.getEntity(level));
        else if (packet.getEventId() == EntityEvent.DEATH) FightTracker.onDeath(packet.getEntity(level));
    }

    //? if <26.4 {
    @WrapWithCondition(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
    private boolean sweaty$explosion(ClientLevel level, ParticleOptions particle, double x, double y, double z, double dx, double dy, double dz) {
        return Particles.explosionShown(particle);
    }
    //?} else {
    /*@ModifyExpressionValue(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundExplodePacket;explosionParticle()Ljava/util/Optional;"))
    private Optional<ParticleOptions> sweaty$explosion(Optional<ParticleOptions> particle) {
        return particle.filter(Particles::explosionShown);
    }
    *///?}

    @WrapWithCondition(method = "handleExplosion", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;trackExplosionEffects(Lnet/minecraft/world/phys/Vec3;FILnet/minecraft/util/random/WeightedList;)V"))
    private boolean sweaty$explosionSmoke(ClientLevel level, Vec3 center, float radius, int blocks, WeightedList<ExplosionParticleInfo> particles,
                                            @Local(argsOnly = true) ClientboundExplodePacket packet) {
        //? if <26.4
        return Particles.explosionShown(packet.explosionParticle());
        //? if >=26.4
        /*return packet.explosionParticle().filter(Particles::explosionShown).isPresent();*/
    }

    @WrapWithCondition(method = "handleEntityEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;createTrackingEmitter(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/particles/ParticleOptions;I)V"))
    private boolean sweaty$totemParticles(ParticleEngine engine, Entity entity, ParticleOptions particle, int lifetime) {
        return Particles.shown(SweatyConfig.TOTEM_PARTICLES.get(), entity);
    }
}
