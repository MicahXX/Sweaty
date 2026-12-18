package me.micahcode.basicpvp.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.basicpvp.shield.ShieldTexture;
import me.micahcode.basicpvp.shield.ShieldTint;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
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

    @WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ZZILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V"))
    private void basicpvp$tint(SubmitNodeCollector collector, ModelPart part, PoseStack pose, RenderType type, int light, int overlay,
                               TextureAtlasSprite sprite, boolean sheeted, boolean foil, int color,
                               ModelFeatureRenderer.CrumblingOverlay crumbling, int outline, Operation<Void> original) {
        if (ShieldTint.gray() > 0 && sprite != null) {
            type = RenderTypes.entitySolid(ShieldTexture.get(sprite.contents().name(), ShieldTint.gray()));
            sprite = null;
        }
        original.call(collector, part, pose, type, light, overlay, sprite, sheeted, foil, ShieldTint.apply(color), crumbling, outline);
    }
}
