package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.DamageUnit;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.server.ServerRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Locale;

public final class DamageHud extends HudElement {
    private static final int MAX_LINES = 4;
    private static final long SHOWN_MS = 1800;
    private static final long FADE_MS = 500;
    private static final long POP_MS = 140;
    private static final int LINE = 11;
    private static final Deque<Hit> HITS = new ArrayDeque<>();

    private List<Hit> shown = List.of();

    private record Hit(float amount, boolean taken, long at) {
    }

    public DamageHud(Place place) {
        super("damage", place);
    }

    public static void add(float amount, boolean taken) {
        if (amount < 0.05f || (taken ? !BasicPvPConfig.DAMAGE_TAKEN.get() : ServerRules.DAMAGE.isBlocked())) return;
        HITS.addFirst(new Hit(amount, taken, Util.getMillis()));
        while (HITS.size() > MAX_LINES) HITS.removeLast();
    }

    public static String format(float amount) {
        return BasicPvPConfig.DAMAGE_UNIT.pending() == DamageUnit.HEARTS
                ? String.format(Locale.ROOT, "%.1f❤", amount / 2) : String.format(Locale.ROOT, "%.1f", amount);
    }

    @Override
    protected boolean prepare(boolean sample) {
        long now = Util.getMillis();
        HITS.removeIf(hit -> now - hit.at > SHOWN_MS);
        shown = sample ? sample(now) : List.copyOf(HITS);
        return !shown.isEmpty();
    }

    private static List<Hit> sample(long now) {
        Hit dealt = new Hit(7, false, now);
        return BasicPvPConfig.DAMAGE_TAKEN.pending() ? List.of(dealt, new Hit(4.5f, true, now)) : List.of(dealt);
    }

    @Override
    protected int width() {
        return 44;
    }

    @Override
    protected int height() {
        return MAX_LINES * LINE;
    }

    @Override
    protected void paint(GuiGraphics graphics) {
        long now = Util.getMillis();
        int y = height() - LINE + 1;
        for (Hit hit : shown) {
            long left = SHOWN_MS - (now - hit.at);
            int alpha = (int) Math.clamp(left * 255 / FADE_MS, 0, 255);
            int color = (hit.taken ? BasicPvPConfig.DAMAGE_TAKEN_COLOR : BasicPvPConfig.DAMAGE_DEALT_COLOR).pending() & 0xFFFFFF;
            if (alpha > 8) paintHit(graphics, "-" + format(hit.amount), y, color, alpha, now - hit.at);
            y -= LINE;
        }
    }

    private static void paintHit(GuiGraphics graphics, String text, int y, int color, int alpha, long age) {
        float pop = Math.max(0, 1 - age / (float) POP_MS);
        graphics.pose().pushMatrix();
        graphics.pose().translate(0, y + 4);
        graphics.pose().scale(1 + 0.7f * pop, 1 + 0.7f * pop);
        graphics.pose().translate(0, -4);
        int outline = alpha * 200 / 255 << 24;
        for (int i = -1; i <= 1; i += 2) {
            graphics.drawString(font(), text, i, 0, outline, false);
            graphics.drawString(font(), text, 0, i, outline, false);
        }
        graphics.drawString(font(), text, 0, 0, alpha << 24 | Colors.mix(color, 0xFFFFFF, pop) & 0xFFFFFF, false);
        graphics.pose().popMatrix();
    }
}
