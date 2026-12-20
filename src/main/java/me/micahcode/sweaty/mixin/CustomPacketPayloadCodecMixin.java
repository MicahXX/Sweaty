package me.micahcode.sweaty.mixin;

//? if fabric {
import com.llamalad7.mixinextras.sugar.Local;
import me.micahcode.sweaty.server.RawPayload;
import me.micahcode.sweaty.server.ServerChannel;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.network.protocol.common.custom.CustomPacketPayload$1")
abstract class CustomPacketPayloadCodecMixin {
    @Inject(method = "encode(Lnet/minecraft/network/FriendlyByteBuf;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V", at = @At("HEAD"), cancellable = true)
    private void sweaty$write(FriendlyByteBuf buffer, CustomPacketPayload payload, CallbackInfo ci) {
        if (!(payload instanceof RawPayload raw)) return;
        raw.write(buffer);
        ci.cancel();
    }

    @Inject(method = "decode(Lnet/minecraft/network/FriendlyByteBuf;)Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/codec/StreamCodec;decode(Ljava/lang/Object;)Ljava/lang/Object;"))
    private void sweaty$read(FriendlyByteBuf buffer, CallbackInfoReturnable<CustomPacketPayload> cir, @Local Identifier id) {
        ServerChannel.onPayload(id, buffer);
    }
}
//?}
