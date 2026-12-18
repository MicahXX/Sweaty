package me.micahcode.basicpvp.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.micahcode.basicpvp.shield.ShieldTint;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerItemInHandLayer.class)
abstract class PlayerItemInHandLayerMixin {
    private static final String SUBMIT = "submitArmWithItem(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lnet/minecraft/client/renderer/item/ItemStackRenderState;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/HumanoidArm;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";

    @Inject(method = SUBMIT, at = @At("HEAD"))
    private void basicpvp$beforeItem(AvatarRenderState state, ItemStackRenderState item, ItemStack stack, HumanoidArm arm, PoseStack pose,
                                     SubmitNodeCollector collector, int light, CallbackInfo ci) {
        ShieldTint.setHolder(state);
    }

    @Inject(method = SUBMIT, at = @At("RETURN"))
    private void basicpvp$afterItem(CallbackInfo ci) {
        ShieldTint.clearHolder();
    }
}
