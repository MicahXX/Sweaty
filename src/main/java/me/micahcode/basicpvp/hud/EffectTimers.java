package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.TimeFormat;
import me.micahcode.basicpvp.BasicPvPConfig.TimerPosition;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.OtherMods;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Locale;

public final class EffectTimers {
    private static final int BOX = 24;
    private static final int EDGE = 3;
    private static final int OUTLINE = 0xFF101010;

    private EffectTimers() {
    }

    /** How far the second row of effects moves down to make room for the times of the first. */
    public static int rowShift(MobEffectInstance effect) {
        boolean below = BasicPvPConfig.EFFECT_TIMERS.pending() && BasicPvPConfig.TIMER_POSITION.pending() == TimerPosition.BELOW;
        if (!below || OtherMods.EFFECT_TIMERS.goesFirst() || effect.getEffect().value().isBeneficial()) return 0;
        return textHeight() + 1;
    }

    public static void draw(GuiGraphics graphics, MobEffectInstance effect, int x, int y) {
        if (OtherMods.EFFECT_TIMERS.goesFirst()) return;
        Font font = Minecraft.getInstance().font;
        float scale = scale();
        TimerPosition position = BasicPvPConfig.TIMER_POSITION.pending();
        boolean timer = BasicPvPConfig.EFFECT_TIMERS.pending();

        if (BasicPvPConfig.EFFECT_LEVELS.pending() && effect.getAmplifier() > 0) {
            String level = String.valueOf(effect.getAmplifier() + 1);
            boolean top = timer && position == TimerPosition.ICON_BOTTOM;
            int levelX = x + BOX - EDGE - Math.round((font.width(level) - 1) * scale);
            text(graphics, font, level, levelX, top ? y + EDGE : y + BOX - EDGE - textHeight() + 1, scale, Colors.WHITE);
        }

        if (!timer) return;
        boolean warn = !effect.isInfiniteDuration() && effect.getDuration() <= BasicPvPConfig.TIMER_WARN_SECONDS.pending() * 20;
        if (warn && BasicPvPConfig.TIMER_BLINK.pending() && Util.getMillis() / 250 % 2 == 1) return;
        String time = time(effect);
        int timeX = x + Math.round((BOX - (font.width(time) - 1) * scale) / 2);
        int timeY = switch (position) {
            case BELOW -> y + BOX + 1;
            case ICON_TOP -> y + EDGE;
            case ICON_BOTTOM -> y + BOX - EDGE - textHeight() + 1;
        };
        int color = Colors.solid(warn ? BasicPvPConfig.TIMER_WARN_COLOR.pending() : BasicPvPConfig.TIMER_COLOR.pending());
        text(graphics, font, time, timeX, timeY, scale, color);
    }

    private static float scale() {
        return BasicPvPConfig.TIMER_SCALE.pending().floatValue();
    }

    private static int textHeight() {
        return Math.round(8 * scale());
    }

    private static String time(MobEffectInstance effect) {
        if (effect.isInfiniteDuration()) return "∞";
        int seconds = (effect.getDuration() + 19) / 20;
        int minutes = seconds / 60;
        if (minutes >= 60) return minutes / 60 + "h";
        // "12:34" is wider than the icon
        if (minutes < 10 && BasicPvPConfig.TIMER_FORMAT.pending() == TimeFormat.CLOCK) return String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60);
        return minutes > 0 ? minutes + "m" : String.valueOf(seconds);
    }

    private static void text(GuiGraphics graphics, Font font, String text, int x, int y, float scale, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        for (int x1 = -1; x1 <= 1; x1++) {
            for (int y1 = -1; y1 <= 1; y1++) {
                if (x1 != 0 || y1 != 0) graphics.drawString(font, text, x1, y1, OUTLINE, false);
            }
        }
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popMatrix();
    }
}
