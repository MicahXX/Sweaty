package me.micahcode.sweaty.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
//? if <26.3 {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?} elif <26.4 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?}
import me.micahcode.sweaty.combat.Crosshair;
import me.micahcode.sweaty.hud.EffectTimers;
import me.micahcode.sweaty.hud.FoodHud;
import me.micahcode.sweaty.hud.HudElements;
import me.micahcode.sweaty.hud.ShieldCountdown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
//? if >=26.4
/*import net.minecraft.client.gui.GuiPipeline;*/
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiMixin {
    //? if <26.1 {
    private static final String RENDER = "render";
    private static final String BOSS_OVERLAY = "Lnet/minecraft/client/gui/Gui;renderBossOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V";
    private static final String SPRITE = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIII)V";
    private static final String TINTED_SPRITE = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V";
    //?} else {
    /*private static final String RENDER = "extractRenderState";
    //? if <26.2
    private static final String BOSS_OVERLAY = "Lnet/minecraft/client/gui/Gui;extractBossOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V";
    //? if >=26.2 <26.4
    private static final String BOSS_OVERLAY = "Lnet/minecraft/client/gui/Hud;extractBossOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V";
    //? if >=26.4
    private static final String BOSS_OVERLAY = "Lnet/minecraft/client/gui/Hud;extractBossOverlay(Lnet/minecraft/client/gui/GuiGraphics;)V";
    //? if <26.3
    private static final String PIPELINE = "Lcom/mojang/blaze3d/pipeline/RenderPipeline;";
    //? if >=26.3 <26.4
    private static final String PIPELINE = "Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;";
    //? if >=26.4
    private static final String PIPELINE = "Lnet/minecraft/client/gui/GuiPipeline;";
    private static final String SPRITE = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(" + PIPELINE + "Lnet/minecraft/resources/Identifier;IIII)V";
    private static final String TINTED_SPRITE = "Lnet/minecraft/client/gui/GuiGraphics;blitSprite(" + PIPELINE + "Lnet/minecraft/resources/Identifier;IIIII)V";
    *///?}

    @Inject(method = "renderEffects", at = @At("HEAD"))
    private void sweaty$shieldCountdown(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
        ShieldCountdown.draw(graphics, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
    }

    //? if fabric {
    @Inject(method = RENDER, at = @At(value = "INVOKE", target = BOSS_OVERLAY))
    private void sweaty$huds(CallbackInfo ci, @Local(argsOnly = true) GuiGraphics graphics) {
        HudElements.render(graphics);
    }
    //?}

    @WrapOperation(method = "renderCrosshair", at = @At(value = "INVOKE", ordinal = 0, target = SPRITE))
    private void sweaty$crosshair(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height,
                                    Operation<Void> original) {
        if (!Crosshair.draw(graphics, x, y)) original.call(graphics, pipeline, sprite, x, y, width, height);
    }

    @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = TINTED_SPRITE))
    private void sweaty$effectTimer(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height, int color,
                                      Operation<Void> original, @Local MobEffectInstance effect) {
        y += EffectTimers.rowShift(effect);
        original.call(graphics, pipeline, sprite, x, y, width, height, color);
        EffectTimers.draw(graphics, effect, x - 3, y - 3);
    }

    @WrapOperation(method = "renderEffects", at = @At(value = "INVOKE", target = SPRITE))
    private void sweaty$effectBox(GuiGraphics graphics, RenderPipeline pipeline, Identifier sprite, int x, int y, int width, int height,
                                    Operation<Void> original, @Local MobEffectInstance effect) {
        original.call(graphics, pipeline, sprite, x, y + EffectTimers.rowShift(effect), width, height);
    }

    @Inject(method = "renderFood", at = @At("RETURN"))
    private void sweaty$food(GuiGraphics graphics, Player player, int y, int right, CallbackInfo ci) {
        FoodHud.draw(graphics, player, y, right);
    }
}
