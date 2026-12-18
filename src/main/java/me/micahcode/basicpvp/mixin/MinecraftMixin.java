package me.micahcode.basicpvp.mixin;

import me.micahcode.basicpvp.fight.FightTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void basicpvp$tick(CallbackInfo ci) {
        FightTracker.tick();
    }
}
