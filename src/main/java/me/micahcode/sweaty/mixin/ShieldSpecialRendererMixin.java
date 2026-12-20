package me.micahcode.sweaty.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.sweaty.shield.ShieldTexture;
import me.micahcode.sweaty.shield.ShieldTint;
//? if <26.1 {
import net.minecraft.client.model.geom.ModelPart;
//?} else {
/*import net.minecraft.client.model.Model;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
*///?}
import net.minecraft.client.renderer.SubmitNodeCollector;
//? if <26.3
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
//? if <26.1 || >=26.3
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
//? if >=26.3
/*import net.minecraft.client.renderer.texture.UvMapping;*/
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShieldSpecialRenderer.class)
abstract class ShieldSpecialRendererMixin {
    //? if <26.1 {
    private static final String SUBMIT = "submit(Lnet/minecraft/core/component/DataComponentMap;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";
    //?} else {
    /*private static final String SUBMIT = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V";
    *///?}

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void sweaty$begin(CallbackInfo ci) {
        ShieldTint.begin();
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void sweaty$end(CallbackInfo ci) {
        ShieldTint.end();
    }

    //? if <26.1 {
    @WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModelPart(Lnet/minecraft/client/model/geom/ModelPart;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ZZILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V"))
    private void sweaty$tint(SubmitNodeCollector collector, ModelPart part, PoseStack pose, RenderType type, int light, int overlay,
                               TextureAtlasSprite sprite, boolean sheeted, boolean foil, int color,
                               ModelFeatureRenderer.CrumblingOverlay crumbling, int outline, Operation<Void> original) {
        if (ShieldTint.gray() > 0 && sprite != null) {
            type = RenderTypes.entitySolid(sweaty$gray(sprite));
            sprite = null;
        }
        original.call(collector, part, pose, type, light, overlay, sprite, sheeted, foil, ShieldTint.apply(color), crumbling, outline);
    }
    //?} elif <26.3 {
    /*@WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;Lnet/minecraft/client/resources/model/sprite/SpriteGetter;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V"))
    private void sweaty$tint(SubmitNodeCollector collector, Model<Object> model, Object state, PoseStack pose, int light, int overlay, int color,
                               SpriteId sprite, SpriteGetter sprites, int outline, ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original) {
        color = ShieldTint.apply(color);
        if (ShieldTint.gray() > 0) {
            collector.submitModel(model, state, pose, RenderTypes.entitySolid(sweaty$gray(sprites.get(sprite))), light, overlay, color, null, outline, crumbling);
        } else original.call(collector, model, state, pose, light, overlay, color, sprite, sprites, outline, crumbling);
    }
    *///?} else {
    /*@WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;IIILnet/minecraft/client/resources/model/sprite/SpriteId;Lnet/minecraft/client/resources/model/sprite/SpriteGetter;I)V"))
    private void sweaty$tint(SubmitNodeCollector collector, Model<Object> model, Object state, PoseStack pose, int light, int overlay, int color,
                               SpriteId sprite, SpriteGetter sprites, int outline, Operation<Void> original) {
        color = ShieldTint.apply(color);
        if (ShieldTint.gray() > 0) {
            collector.submitModel(model, state, pose, RenderTypes.entitySolid(sweaty$gray(sprites.get(sprite))), light, overlay, color, null, outline);
        } else original.call(collector, model, state, pose, light, overlay, color, sprite, sprites, outline);
    }

    @WrapOperation(method = SUBMIT, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private void sweaty$tintEnchanted(SubmitNodeCollector collector, Model<Object> model, Object state, PoseStack pose, RenderType type, int light, int overlay,
                                        int color, UvMapping uv, int outline, Operation<Void> original) {
        if (ShieldTint.gray() > 0 && uv instanceof TextureAtlasSprite sprite) {
            type = RenderTypes.entitySolidGlint(sweaty$gray(sprite));
            uv = null;
        }
        original.call(collector, model, state, pose, type, light, overlay, ShieldTint.apply(color), uv, outline);
    }
    *///?}

    @Unique
    private static Identifier sweaty$gray(TextureAtlasSprite sprite) {
        return ShieldTexture.get(sprite.contents().name(), ShieldTint.gray());
    }
}
