package me.micahcode.basicpvp.shield;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.OtherMods;
import me.micahcode.basicpvp.server.ServerRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** The shield renderer doesn't know who holds the shield, so the hand renderers leave it here. */
public final class ShieldTint {
    private static @Nullable Player holder;
    private static @Nullable AvatarRenderState preview;
    private static float previewCooldown;
    private static boolean previewing;
    private static int color = Colors.WHITE;
    private static float gray;

    private ShieldTint() {
    }

    public static void setHolder(@Nullable Player player) {
        holder = player;
        previewing = false;
    }

    public static void setHolder(AvatarRenderState state) {
        var level = Minecraft.getInstance().level;
        setHolder(level != null && level.getEntity(state.id) instanceof Player player ? player : null);
        previewing = state == preview;
    }

    public static void clearHolder() {
        setHolder((Player) null);
    }

    /** The player in the settings isn't a real one, so it brings its cooldown along. */
    public static void setPreview(AvatarRenderState state, float cooldown) {
        preview = state;
        previewCooldown = cooldown;
    }

    public static void begin() {
        if (previewing) look(false, previewCooldown);
        else if (holder != null && isShown(holder)) {
            look(holder instanceof LocalPlayer, ShieldTracker.cooldown(holder, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true)));
        }
    }

    private static void look(boolean own, float cooldown) {
        color = colorFor(own, cooldown);
        gray = grayFor(own, cooldown);
    }

    public static void end() {
        color = Colors.WHITE;
        gray = 0;
    }

    public static float gray() {
        return gray;
    }

    public static int apply(int original) {
        if (color == Colors.WHITE) return original;
        int result = original & 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            result |= (original >>> shift & 0xFF) * (color >>> shift & 0xFF) / 255 << shift;
        }
        return result;
    }

    private static boolean isShown(Player player) {
        return !OtherMods.SHIELD_STATUS.goesFirst() && (player instanceof LocalPlayer || !ServerRules.OTHER_SHIELDS.isBlocked());
    }

    public static int colorFor(boolean own, float cooldown) {
        if (!(own ? BasicPvPConfig.OWN_SHIELD : BasicPvPConfig.OTHER_SHIELDS).pending()) return Colors.WHITE;
        int ready = BasicPvPConfig.SHIELD_COLOR_READY.pending() ? Colors.solid(BasicPvPConfig.SHIELD_READY.pending()) : Colors.WHITE;
        int disabled = Colors.solid(BasicPvPConfig.SHIELD_DISABLED.pending());
        int tint = cooldown <= 0 ? ready : BasicPvPConfig.SHIELD_FADE.pending() ? Colors.blend(ready, disabled, cooldown) : disabled;
        return Colors.mix(Colors.WHITE, tint, BasicPvPConfig.SHIELD_STRENGTH.pending().floatValue());
    }

    /** How much of the shield's own color goes away so the tint stays bright. */
    public static float grayFor(boolean own, float cooldown) {
        if (!(own ? BasicPvPConfig.OWN_SHIELD : BasicPvPConfig.OTHER_SHIELDS).pending()) return 0;
        float strength = BasicPvPConfig.SHIELD_STRENGTH.pending().floatValue();
        if (BasicPvPConfig.SHIELD_COLOR_READY.pending()) return strength;
        return cooldown <= 0 ? 0 : BasicPvPConfig.SHIELD_FADE.pending() ? strength * cooldown * cooldown : strength;
    }
}
