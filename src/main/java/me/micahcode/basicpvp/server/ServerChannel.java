package me.micahcode.basicpvp.server;

import com.mojang.logging.LogUtils;
import io.netty.buffer.Unpooled;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;

import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.Consumer;

/** Speaks the protocol of the WalksyLibControl plugin, so servers that block Shield Statuses with it block ours too. */
public final class ServerChannel {
    private static final Identifier REGISTER = Identifier.withDefaultNamespace("register");
    private static final Identifier CONTROL = Identifier.fromNamespaceAndPath("walksylib", "control");
    private static final Identifier HELLO = Identifier.fromNamespaceAndPath("walksylib", "hello");
    private static final int PROTOCOL = 4;
    private static final int MAX_COUNT = 512;
    private static final int MAX_ID = 128;
    private static final int MAX_REASON = 512;

    private static boolean helloSent;

    private ServerChannel() {
    }

    public static void reset() {
        helloSent = false;
        ServerRules.block(EnumSet.noneOf(ServerRules.class));
    }

    public static void register(ClientPacketListener listener) {
        if (!listener.getConnection().isMemoryConnection()) send(listener, REGISTER, CONTROL.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** Runs on the network thread and leaves the buffer as it is, another mod may read it as well. */
    public static void onPayload(Identifier id, FriendlyByteBuf buffer) {
        if (!id.equals(CONTROL)) return;
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.getBytes(buffer.readerIndex(), bytes);
        Minecraft.getInstance().execute(() -> onControl(bytes));
    }

    private static void onControl(byte[] bytes) {
        ClientPacketListener listener = Minecraft.getInstance().getConnection();
        // in your own world only a guest could have sent this
        if (listener == null || listener.getConnection().isMemoryConnection()) return;
        if (!helloSent) {
            helloSent = true;
            // the plugin only takes one hello per player, and WalksyLib sends its own
            if (!FabricLoader.getInstance().isModLoaded("walksylib")) send(listener, HELLO, hello());
        }
        try {
            ServerRules.block(read(new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes))));
        } catch (RuntimeException e) {
            LogUtils.getLogger().warn("BasicPvP can't read which features this server turned off", e);
        }
    }

    private static Set<ServerRules> read(FriendlyByteBuf buffer) {
        int protocol = buffer.readVarInt();
        if (protocol != PROTOCOL) throw new IllegalArgumentException("protocol " + protocol);
        Set<ServerRules> rules = EnumSet.noneOf(ServerRules.class);
        int mods = count(buffer);
        for (int i = 0; i < mods; i++) {
            FriendlyByteBuf mod = entry(buffer);
            String modId = mod.readUtf(MAX_ID);
            boolean wholeMod = mod.readBoolean();
            mod.readUtf(MAX_REASON);
            boolean ours = modId.equals("basicpvp");
            if (ours && wholeMod) rules.addAll(EnumSet.allOf(ServerRules.class));
            int features = count(mod);
            for (int j = 0; j < features; j++) {
                String feature = entry(mod).readUtf(MAX_ID);
                for (ServerRules rule : ServerRules.values()) {
                    boolean known = ours || rule == ServerRules.OTHER_SHIELDS && modId.equals("shieldstatus");
                    if (known && rule.id.equals(feature)) rules.add(rule);
                }
            }
        }
        return rules;
    }

    private static byte[] hello() {
        return bytes(buffer -> {
            buffer.writeVarInt(PROTOCOL);
            buffer.writeVarInt(1);
            writeEntry(buffer, mod -> {
                mod.writeUtf("basicpvp");
                mod.writeUtf("BasicPvP");
                mod.writeBoolean(true);
                mod.writeVarInt(ServerRules.values().length);
                for (ServerRules rule : ServerRules.values()) writeEntry(mod, feature -> feature.writeUtf(rule.id));
            });
        });
    }

    private static int count(FriendlyByteBuf buffer) {
        int count = buffer.readVarInt();
        if (count < 0 || count > MAX_COUNT) throw new IllegalArgumentException("count " + count);
        return count;
    }

    private static FriendlyByteBuf entry(FriendlyByteBuf buffer) {
        return new FriendlyByteBuf(buffer.readSlice(buffer.readVarInt()));
    }

    private static void writeEntry(FriendlyByteBuf buffer, Consumer<FriendlyByteBuf> content) {
        buffer.writeByteArray(bytes(content));
    }

    private static byte[] bytes(Consumer<FriendlyByteBuf> content) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        content.accept(buffer);
        byte[] bytes = new byte[buffer.readableBytes()];
        buffer.readBytes(bytes);
        return bytes;
    }

    private static void send(ClientPacketListener listener, Identifier channel, byte[] bytes) {
        listener.send(new ServerboundCustomPayloadPacket(new RawPayload(channel, bytes)));
    }
}
