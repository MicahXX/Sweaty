package me.micahcode.basicpvp.server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record RawPayload(Identifier id, byte[] bytes) implements CustomPacketPayload {
    @Override
    public Type<RawPayload> type() {
        return new Type<>(id);
    }

    public void write(FriendlyByteBuf buffer) {
        buffer.writeIdentifier(id);
        buffer.writeBytes(bytes);
    }
}
