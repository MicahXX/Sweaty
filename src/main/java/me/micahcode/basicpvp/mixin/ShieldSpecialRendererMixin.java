package me.micahcode.basicpvp.mixin;

import me.micahcode.basicpvp.shield.ShieldTint;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShieldSpecialRenderer.class)
abstract class ShieldSpecialRendererMixin {
    private static final String SUBMIT = "submit(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void basicpvp$begin(CallbackInfo ci) {
        ShieldTint.begin();
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void basicpvp$end(CallbackInfo ci) {
        ShieldTint.end();
    }

    @ModifyArg(method = SUBMIT, index = 8, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ZZILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V"))
    private int basicpvp$tint(int color) {
        return ShieldTint.apply(color);
    }
}
