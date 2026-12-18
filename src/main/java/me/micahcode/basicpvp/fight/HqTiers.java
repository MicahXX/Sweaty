package me.micahcode.basicpvp.fight;

import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.UUID;

public final class HqTiers {
    private static final String PACKAGE = "me.micahcode.hqtiers.client.";
    private static boolean available = FabricLoader.getInstance().isModLoaded("hqtiers");

    private HqTiers() {
    }

    /** null without HQTiers, without a tier or while it's still loading. */
    public static @Nullable Component tier(UUID player) {
        if (!available) return null;
        try {
            Object cache = Class.forName(PACKAGE + "leaderboard.HqTiersClientState").getMethod("cache").invoke(null);
            Optional<?> stats = (Optional<?>) cache.getClass().getMethod("get", UUID.class).invoke(cache, player);
            if (stats.isEmpty()) return null;
            Method compact = Class.forName(PACKAGE + "nametag.HqTiersFormatter").getMethod("compact", stats.get().getClass());
            Component tier = (Component) compact.invoke(null, stats.get());
            return tier == null || tier.getString().isBlank() ? null : tier;
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            available = false;
            LogUtils.getLogger().warn("BasicPvP can't read tiers from this HQTiers version", e);
            return null;
        }
    }
}
