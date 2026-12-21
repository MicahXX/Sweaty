package me.micahcode.sweaty.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.sweaty.SweatyConfig;
import net.minecraft.client.renderer.ScreenEffectRenderer;
//? if >=26.3
/*import net.minecraft.client.renderer.state.level.PlayerRenderState;*/
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
//? if >=26.2
/*import org.joml.Matrix4f;*/
import org.spongepowered.asm.mixin.Mixin;
//? if <26.3
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
    //? if <26.3 {
    @Shadow
    private @Nullable ItemStack itemActivationItem;
    //?}

    //? if <26.2 {
    @ModifyArg(method = "renderFire", index = 1, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private static float sweaty$fireHeight(float y) {
        return y - sweaty$fireDrop();
    }

    @ModifyArg(method = "renderFire", index = 3, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static float sweaty$fireOpacity(float alpha) {
        return alpha * SweatyConfig.FIRE_OPACITY.get().floatValue();
    }
    //?} else {
    /*@Inject(method = "buildFireQuad", at = @At("HEAD"))
    private static void sweaty$fireHeight(CallbackInfo ci, @Local(argsOnly = true) Matrix4f pose) {
        pose.translate(0, -sweaty$fireDrop(), 0);
    }

    @ModifyArg(method = "buildFireQuad", index = 8, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ScreenEffectRenderer;buildSpriteQuad(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;FFFFFI)V"))
    private static int sweaty$fireOpacity(int color) {
        return Math.round((color >>> 24) * SweatyConfig.FIRE_OPACITY.get().floatValue()) << 24 | color & 0xFFFFFF;
    }
    *///?}

    @Unique
    private static float sweaty$fireDrop() {
        // moved down further, the flames would be off screen well before 0%
        return (1 - SweatyConfig.FIRE_HEIGHT.get().floatValue()) * 0.37f;
    }

    //? if <26.3 {
    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void sweaty$hidePop(CallbackInfo ci) {
        if (sweaty$isTotem(itemActivationItem) && SweatyConfig.TOTEM_POP_SIZE.get() <= 0) ci.cancel();
    }

    @Inject(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", shift = At.Shift.AFTER))
    private void sweaty$popSize(CallbackInfo ci, @Local(argsOnly = true) PoseStack pose) {
        sweaty$resize(itemActivationItem, pose);
    }
    //?} else {
    /*@Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void sweaty$hidePop(CallbackInfo ci, @Local(argsOnly = true) PlayerRenderState player) {
        if (player.itemActivation != null && sweaty$isTotem(player.itemActivation.item) && SweatyConfig.TOTEM_POP_SIZE.get() <= 0) ci.cancel();
    }

    @Inject(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", shift = At.Shift.AFTER))
    private void sweaty$popSize(CallbackInfo ci, @Local(argsOnly = true) PlayerRenderState player, @Local(argsOnly = true) PoseStack pose) {
        sweaty$resize(player.itemActivation.item, pose);
    }
    *///?}

    @Unique
    private static void sweaty$resize(@Nullable ItemStack item, PoseStack pose) {
        if (!sweaty$isTotem(item)) return;
        float size = SweatyConfig.TOTEM_POP_SIZE.get().floatValue();
        pose.scale(size, size, size);
    }

    @Unique
    private static boolean sweaty$isTotem(@Nullable ItemStack item) {
        return item != null && item.has(DataComponents.DEATH_PROTECTION);
    }
}
