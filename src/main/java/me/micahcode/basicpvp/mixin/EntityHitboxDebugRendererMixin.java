package me.micahcode.basicpvp.mixin;

import me.micahcode.basicpvp.combat.Hitboxes;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityHitboxDebugRenderer.class)
abstract class EntityHitboxDebugRendererMixin {
    @Inject(method = "showHitboxes", at = @At("HEAD"), cancellable = true)
    private void basicpvp$hitbox(Entity entity, float partialTick, boolean onServer, CallbackInfo ci) {
        if (onServer || !Hitboxes.replacesVanilla()) return;
        Hitboxes.draw(entity, partialTick);
        ci.cancel();
    }
}
