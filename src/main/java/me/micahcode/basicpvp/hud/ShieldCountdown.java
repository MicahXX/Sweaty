package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.shield.ShieldTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;

import java.util.Locale;

public final class ShieldCountdown {
    public static final int READY_MS = 900;
    private static final int WIDTH = 26;

    private static boolean wasDisabled;
    private static long readyAt = -READY_MS;

    private ShieldCountdown() {
    }

    public static void draw(GuiGraphics graphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!BasicPvPConfig.SHIELD_COUNTDOWN.pending() || minecraft.player == null) return;
        float seconds = ShieldTracker.ownSecondsLeft(minecraft.player, partialTick);
        if (wasDisabled && seconds <= 0 && minecraft.player.isAlive() && ShieldTracker.holdsShield(minecraft.player)) readyAt = Util.getMillis();
        wasDisabled = seconds > 0;
        draw(graphics, graphics.guiWidth() / 2, graphics.guiHeight() / 2 + 14, seconds,
                ShieldTracker.cooldown(minecraft.player, partialTick), Util.getMillis() - readyAt);
    }

    public static void draw(GuiGraphics graphics, int centerX, int y, float seconds, float cooldown, long sinceReady) {
        Font font = Minecraft.getInstance().font;
        int left = centerX - WIDTH / 2;
        if (seconds > 0) {
            int disabled = Colors.solid(BasicPvPConfig.SHIELD_DISABLED.pending());
            int color = BasicPvPConfig.SHIELD_FADE.pending() ? Colors.blend(Colors.solid(BasicPvPConfig.SHIELD_READY.pending()), disabled, cooldown) : disabled;
            String text = String.format(Locale.ROOT, "%.1f", seconds);
            graphics.drawString(font, text, centerX - font.width(text) / 2, y, color);
            graphics.fill(left - 1, y + 10, left + WIDTH + 1, y + 13, 0xA0000000);
            graphics.fill(left, y + 11, left + Math.round(WIDTH * (1 - cooldown)), y + 12, color);
        } else if (sinceReady < READY_MS) {
            int alpha = Math.round(255 * Math.min(1, 2 * (1 - sinceReady / (float) READY_MS)));
            int color = alpha << 24 | BasicPvPConfig.SHIELD_READY.pending() & 0xFFFFFF;
            graphics.fill(left - 1, y + 10, left + WIDTH + 1, y + 13, alpha * 160 / 255 << 24);
            graphics.fill(left, y + 11, left + WIDTH, y + 12, color);
        }
    }
}
