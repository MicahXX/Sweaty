package me.micahcode.sweaty.server;

import net.minecraft.network.FriendlyByteBuf;
//? if neoforge
/*import net.minecraft.network.codec.StreamCodec;*/
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RawPayload(Identifier id, byte[] bytes) implements CustomPacketPayload {
    @Override
    public Type<RawPayload> type() {
        return new Type<>(id);
    }

    //? if fabric {
    public void write(FriendlyByteBuf buffer) {
        buffer.writeIdentifier(id);
        buffer.writeBytes(bytes);
    }
    //?} else {
    /*public static StreamCodec<FriendlyByteBuf, RawPayload> codec(Identifier id) {
        return CustomPacketPayload.codec((payload, buffer) -> buffer.writeBytes(payload.bytes), buffer -> {
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return new RawPayload(id, bytes);
        });
    }
    *///?}
}
