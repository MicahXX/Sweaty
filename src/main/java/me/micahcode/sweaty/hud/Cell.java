package me.micahcode.sweaty.hud;

import me.micahcode.sweaty.Colors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

public record Cell(ItemStack item, boolean isCount, boolean isLow, String text, int color) {
    private static final Identifier WARNING = Identifier.fromNamespaceAndPath("sweaty", "hud/warning");
    private static final int PULSE_MILLIS = 1000;

    public static Cell count(ItemStack item, int count) {
        return new Cell(item, true, false, String.valueOf(count), count == 0 ? Colors.RED : Colors.WHITE);
    }

    public static Cell label(ItemStack item, String text, int color) {
        return new Cell(item, false, false, text, color);
    }

    public static Cell low(ItemStack item, String text) {
        return new Cell(item, false, true, text, Colors.mix(0xFFFF9C9C, 0xFFFF2020, pulse()));
    }

    void drawPlain(GuiGraphics graphics, int x, int y) {
        graphics.renderFakeItem(item, x, y);
        if (text.isEmpty()) graphics.renderItemDecorations(HudElement.font(), item, x, y, "");
        drawWarning(graphics, x, y);
    }

    void drawInSlot(GuiGraphics graphics, int x, int y) {
        String count = !isCount ? "" : color == Colors.RED ? ChatFormatting.RED + text : text;
        if (isLow) graphics.fill(x, y, x + 16, y + 16, Math.round(40 + 110 * pulse()) << 24 | 0xFF2020);
        graphics.renderFakeItem(item, x, y);
        graphics.renderItemDecorations(HudElement.font(), item, x, y, count);
        drawWarning(graphics, x, y);
    }

    private void drawWarning(GuiGraphics graphics, int x, int y) {
        if (!isLow) return;
        int lift = text.isEmpty() ? 6 : 2;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 12, y - lift + (float) Math.sin(Util.getMillis() / 180.0 + x));
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, WARNING, 0, 0, 5, 10);
        graphics.pose().popMatrix();
    }

    private static float pulse() {
        return 0.5f - 0.5f * (float) Math.cos(Util.getMillis() % PULSE_MILLIS * 2 * Math.PI / PULSE_MILLIS);
    }

    String slotLabel() {
        return isCount ? "" : text;
    }
}
