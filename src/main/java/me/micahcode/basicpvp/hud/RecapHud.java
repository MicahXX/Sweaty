package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.fight.Fight;
import me.micahcode.basicpvp.fight.FightTracker;
import me.micahcode.basicpvp.fight.HqTiers;
import me.micahcode.basicpvp.server.ServerRules;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class RecapHud extends HudElement {
    private static final int WIDTH = 150;
    private static final int HEADER = 31;
    private static final int BAR_Y = 26;
    private static final int THEIRS = 0xFFF87171;
    private static final float SLIDE_MS = 220;
    private static final int ROW = 11;
    private static final int LABEL = 0xFFB4B4B4;
    private static final int BETTER = 0xFF6EE787;

    private Fight fight = Fight.sample();
    private @Nullable Component tier;
    private List<Row> rows = List.of();
    private float shown = 1;

    private record Row(String label, String you, String them, int better) {
    }

    public RecapHud(Place place) {
        super("recap", place);
    }

    @Override
    protected boolean prepare(boolean sample) {
        if (!sample && ServerRules.RECAP.isBlocked()) return false;
        shown = sample ? 1 : Math.clamp(Math.min(FightTracker.recapAge(), BasicPvPConfig.RECAP_SECONDS.pending() * 1000L - FightTracker.recapAge()) / SLIDE_MS, 0, 1);
        Fight latest = sample ? FightTracker.lastFight() : FightTracker.recap(BasicPvPConfig.RECAP_SECONDS.pending());
        if (latest == null && !sample) return false;
        fight = latest == null ? Fight.sample() : latest;
        tier = fight.uuid().version() == 4 ? HqTiers.tier(fight.uuid()) : null;
        rows = new ArrayList<>();
        rows.add(new Row("damage", DamageHud.format(fight.dealt()), DamageHud.format(fight.taken()), Float.compare(fight.dealt(), fight.taken())));
        rows.add(new Row("hits", String.valueOf(fight.hits()), String.valueOf(fight.hitsTaken()), Integer.compare(fight.hits(), fight.hitsTaken())));
        if (fight.pops() + fight.enemyPops() > 0 && (sample || !ServerRules.ENEMY_POPS.isBlocked())) {
            rows.add(new Row("pops", String.valueOf(fight.pops()), String.valueOf(fight.enemyPops()), Integer.compare(fight.enemyPops(), fight.pops())));
        }
        if (fight.result() != Fight.Result.OPEN && fight.healthLeft() > 0) {
            String left = DamageHud.format(fight.healthLeft());
            boolean won = fight.result() == Fight.Result.WIN;
            rows.add(new Row("healthLeft", won ? left : "-", won ? "-" : left, won ? 1 : -1));
        }
        return true;
    }

    @Override
    protected int width() {
        return WIDTH;
    }

    @Override
    protected int height() {
        return HEADER + (rows.size() + 1) * ROW + 3;
    }

    @Override
    protected void paint(GuiGraphics graphics) {
        int accent = switch (fight.result()) {
            case WIN -> 0xFF4ADE80;
            case LOSS -> 0xFFF87171;
            case OPEN -> 0xFFFFD24A;
        };
        float hidden = (1 - shown) * (1 - shown);
        graphics.pose().translate((place().isOnRightSide() ? 1 : -1) * hidden * (WIDTH + 10), 0);
        graphics.fill(0, 0, WIDTH, height(), 0xC0101014);
        graphics.fill(0, 0, WIDTH, 1, accent);

        PlayerFaceRenderer.draw(graphics, fight.skin(), 5, 6, 16);
        graphics.drawString(font(), Component.translatable("basicpvp.recap." + fight.result().name().toLowerCase(Locale.ROOT)), 26, 5, accent);
        String time = String.format(Locale.ROOT, "%d:%02d", fight.seconds() / 60, fight.seconds() % 60);
        graphics.drawString(font(), time, WIDTH - 5 - font().width(time), 5, LABEL);
        Component name = tier == null ? Component.literal(fight.name()) : Component.literal(fight.name() + " ").append(tier);
        graphics.drawString(font(), name, 26, 15, Colors.WHITE);

        float total = fight.dealt() + fight.taken();
        int yours = total <= 0 ? (WIDTH - 10) / 2 : Math.round((WIDTH - 10) * fight.dealt() / total);
        graphics.fill(5, BAR_Y, WIDTH - 5, BAR_Y + 3, THEIRS);
        graphics.fill(5, BAR_Y, 5 + yours, BAR_Y + 3, BETTER);

        int y = HEADER + 2;
        right(graphics, Component.translatable("basicpvp.preview.you").getString(), WIDTH - 45, y, LABEL);
        right(graphics, Component.translatable("basicpvp.recap.them").getString(), WIDTH - 5, y, LABEL);
        for (Row row : rows) {
            y += ROW;
            graphics.drawString(font(), Component.translatable("basicpvp.recap." + row.label), 5, y, LABEL);
            right(graphics, row.you, WIDTH - 45, y, row.better > 0 ? BETTER : Colors.WHITE);
            right(graphics, row.them, WIDTH - 5, y, row.better < 0 ? BETTER : Colors.WHITE);
        }
    }

    private static void right(GuiGraphics graphics, String text, int right, int y, int color) {
        graphics.drawString(font(), text, right - font().width(text), y, color);
    }
}
