package me.micahcode.sweaty.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.sweaty.hand.HandItems;
import me.micahcode.sweaty.shield.ShieldTint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
    //? if <26.3 {
    private static final String DRAW_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";
    //?} else {
    /*private static final String DRAW_ITEM = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V";
    *///?}

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = DRAW_ITEM))
    private void sweaty$beforeItem(CallbackInfo ci, @Local(argsOnly = true) InteractionHand hand, @Local(argsOnly = true) ItemStack stack,
                                     @Local(argsOnly = true) PoseStack pose) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        ShieldTint.setHolder(player);
        HandItems.transform(player, hand, stack, pose);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void sweaty$afterItem(CallbackInfo ci) {
        ShieldTint.clearHolder();
    }
}
