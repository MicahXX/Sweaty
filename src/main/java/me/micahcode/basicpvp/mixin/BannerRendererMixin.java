package me.micahcode.basicpvp.mixin;

import me.micahcode.basicpvp.shield.ShieldTint;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Shields with a banner draw their front through here. */
@Mixin(BannerRenderer.class)
abstract class BannerRendererMixin {
    private static final String SUBMIT_MODEL = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;ILnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;)V";

    @ModifyArg(method = "submitPatterns(Lnet/minecraft/client/resources/model/MaterialSet;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IILnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/resources/model/Material;ZLnet/minecraft/world/item/DyeColor;Lnet/minecraft/world/level/block/entity/BannerPatternLayers;ZLnet/minecraft/client/renderer/feature/ModelFeatureRenderer$CrumblingOverlay;I)V",
            index = 6, at = @At(value = "INVOKE", target = SUBMIT_MODEL, ordinal = 0))
    private static int basicpvp$tintBase(int color) {
        return ShieldTint.apply(color);
    }

    @ModifyArg(method = "submitPatternLayer", index = 6, at = @At(value = "INVOKE", target = SUBMIT_MODEL))
    private static int basicpvp$tintPattern(int color) {
        return ShieldTint.apply(color);
    }
}
