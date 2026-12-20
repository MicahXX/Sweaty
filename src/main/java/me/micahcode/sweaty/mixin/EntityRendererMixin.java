package me.micahcode.sweaty.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import me.micahcode.sweaty.fight.PopTag;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {
    //? if <26.2 {
    private static final String NAME_TAG = "extractRenderState";
    //?} else {
    /*private static final String NAME_TAG = "extractNameTags(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;FDD)V";
    *///?}

    @ModifyExpressionValue(method = NAME_TAG, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;"))
    private @Nullable Component sweaty$pops(@Nullable Component name, @Local(argsOnly = true) Entity entity) {
        return PopTag.add(name, entity);
    }
}
