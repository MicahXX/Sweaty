package me.micahcode.basicpvp.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.basicpvp.BasicPvPConfig;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
abstract class ScreenEffectRendererMixin {
    @Shadow
    private @Nullable ItemStack itemActivationItem;

    @ModifyArg(method = "renderFire", index = 1, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(FFF)V"))
    private static float basicpvp$fireHeight(float y) {
        return y - (1 - BasicPvPConfig.FIRE_HEIGHT.get().floatValue()) * 0.5f;
    }

    @ModifyArg(method = "renderFire", index = 3, at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private static float basicpvp$fireOpacity(float alpha) {
        return alpha * BasicPvPConfig.FIRE_OPACITY.get().floatValue();
    }

    @Inject(method = "renderItemActivationAnimation", at = @At("HEAD"), cancellable = true)
    private void basicpvp$hidePop(CallbackInfo ci) {
        if (basicpvp$isTotem() && BasicPvPConfig.TOTEM_POP_SIZE.get() <= 0) ci.cancel();
    }

    @Inject(method = "renderItemActivationAnimation", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;scale(FFF)V", shift = At.Shift.AFTER))
    private void basicpvp$popSize(PoseStack pose, float partialTick, SubmitNodeCollector collector, CallbackInfo ci) {
        if (!basicpvp$isTotem()) return;
        float size = BasicPvPConfig.TOTEM_POP_SIZE.get().floatValue();
        pose.scale(size, size, size);
    }

    @Unique
    private boolean basicpvp$isTotem() {
        return itemActivationItem != null && itemActivationItem.has(DataComponents.DEATH_PROTECTION);
    }
}
