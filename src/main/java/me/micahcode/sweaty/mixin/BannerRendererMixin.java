package me.micahcode.sweaty.mixin;

//? if <26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.sweaty.shield.ShieldTexture;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
//?}
import me.micahcode.sweaty.shield.ShieldTint;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Shields with a banner draw their front through here. */
@Mixin(BannerRenderer.class)
abstract class BannerRendererMixin {
    //? if <26.2 {
    private static final String SUBMIT_MODEL = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V";
    //?} elif <26.3 {
    /*private static final String SUBMIT_MODEL = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V";
    *///?} else {
    /*private static final String SUBMIT_MODEL = "Lnet/minecraft/client/renderer/OrderedSubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V";
    *///?}

    //? if <26.1 {
    @WrapOperation(method = "submitPatterns(Lnet/minecraft/client/resources/model/MaterialSet;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IILnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/resources/model/Material;ZLnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/level/block/entity/BannerPatternLayers;ZLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V",
            at = @At(value = "INVOKE", target = SUBMIT_MODEL, ordinal = 0))
    private static void sweaty$tintBase(SubmitNodeCollector collector, Model<Object> model, Object state, PoseStack pose, RenderType type, int light, int overlay,
                                        int color, TextureAtlasSprite sprite, int outline, ModelFeatureRenderer.CrumblingOverlay crumbling, Operation<Void> original) {
        if (ShieldTint.gray() > 0 && sprite != null) {
            type = RenderTypes.entitySolid(ShieldTexture.get(sprite.contents().name(), ShieldTint.gray()));
            sprite = null;
        }
        original.call(collector, model, state, pose, type, light, overlay, ShieldTint.apply(color), sprite, outline, crumbling);
    }
    //?}

    @ModifyArg(method = "submitPatternLayer", index = 6, at = @At(value = "INVOKE", target = SUBMIT_MODEL))
    private static int sweaty$tintPattern(int color) {
        return ShieldTint.apply(color);
    }
}
