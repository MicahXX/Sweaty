package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.shield.ShieldTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.Locale;

public final class ShieldCountdown {
    private ShieldCountdown() {
    }

    public static void draw(GuiGraphics graphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!BasicPvPConfig.SHIELD_COUNTDOWN.pending() || minecraft.player == null) return;
        float seconds = ShieldTracker.ownSecondsLeft(minecraft.player, partialTick);
        if (seconds <= 0) return;
        String text = String.format(Locale.ROOT, "%.1f", seconds);
        int x = (graphics.guiWidth() - minecraft.font.width(text)) / 2;
        graphics.drawString(minecraft.font, text, x, graphics.guiHeight() / 2 + 14, Colors.solid(BasicPvPConfig.SHIELD_DISABLED.pending()));
    }
}
