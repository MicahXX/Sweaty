package me.micahcode.basicpvp.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.micahcode.basicpvp.combat.Crosshair;
import me.micahcode.basicpvp.hud.EffectTimers;
import me.micahcode.basicpvp.hud.FoodHud;
import me.micahcode.basicpvp.hud.HudElements;
import me.micahcode.basicpvp.hud.ShieldCountdown;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
    @Inject(method = "renderEffects", at = @At("HEAD"))
    private void basicpvp$shieldCountdown(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        ShieldCountdown.draw(graphics, delta.getGameTimeDeltaPartialTick(true));
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderBossOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void basicpvp$huds(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        HudElements.render(graphics);
    }

    @WrapOperation(method = "renderCrosshair", at = @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void basicpvp$crosshair(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height,
                                    Operation<Void> original) {
        if (!Crosshair.draw(graphics, x, y)) original.call(graphics, pipeline, sprite, x, y, width, height);
    }

    @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private void basicpvp$effectTimer(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color,
                                      Operation<Void> original, @Local MobEffectInstance effect) {
        y += EffectTimers.rowShift(effect);
        original.call(graphics, pipeline, sprite, x, y, width, height, color);
        EffectTimers.draw(graphics, effect, x - 3, y - 3);
    }

    @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V"))
    private void basicpvp$effectBox(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height,
                                    Operation<Void> original, @Local MobEffectInstance effect) {
        original.call(graphics, pipeline, sprite, x, y + EffectTimers.rowShift(effect), width, height);
    }

    @Inject(method = "renderFood", at = @At("RETURN"))
    private void basicpvp$food(GuiGraphics graphics, Player player, int y, int right, CallbackInfo ci) {
        FoodHud.draw(graphics, player, y, right);
    }
}
