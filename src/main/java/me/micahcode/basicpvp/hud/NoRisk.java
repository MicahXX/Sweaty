package me.micahcode.basicpvp.hud;

import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;

public final class NoRisk {
    public static final boolean INSTALLED = FabricLoader.getInstance().isModLoaded("nrcclient");
    private static boolean available = INSTALLED;

    private NoRisk() {
    }

    public static boolean showsEffectTimes() {
        if (!available) return false;
        try {
            Class<?> type = Class.forName("gg.norisk.client.v2.modules.potion.PotionStatus");
            Object module = type.getField("INSTANCE").get(null);
            return (boolean) type.getMethod("isEnabled").invoke(module) && (boolean) type.getMethod("getShowTime").invoke(module);
        } catch (ReflectiveOperationException | LinkageError | ClassCastException e) {
            available = false;
            LogUtils.getLogger().warn("BasicPvP can't tell whether this NoRisk Client version shows effect times", e);
            return false;
        }
    }
}
