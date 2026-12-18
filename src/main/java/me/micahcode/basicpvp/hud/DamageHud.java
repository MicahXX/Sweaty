package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.DamageUnit;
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
    private static final Deque<Hit> HITS = new ArrayDeque<>();

    private List<Hit> shown = List.of();

    private record Hit(float amount, boolean taken, long at) {
    }

    public DamageHud(Place place) {
        super("damage", place);
    }

    public static void add(float amount, boolean taken) {
        if (amount < 0.05f || taken && !BasicPvPConfig.DAMAGE_TAKEN.get()) return;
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
        return MAX_LINES * 10;
    }

    @Override
    protected void paint(GuiGraphics graphics) {
        long now = Util.getMillis();
        int y = height() - 9;
        for (Hit hit : shown) {
            long left = SHOWN_MS - (now - hit.at);
            int alpha = (int) Math.clamp(left * 255 / FADE_MS, 0, 255);
            int color = (hit.taken ? BasicPvPConfig.DAMAGE_TAKEN_COLOR : BasicPvPConfig.DAMAGE_DEALT_COLOR).pending() & 0xFFFFFF;
            if (alpha > 8) graphics.drawString(font(), "-" + format(hit.amount), 0, y, alpha << 24 | color);
            y -= 10;
        }
    }
}
