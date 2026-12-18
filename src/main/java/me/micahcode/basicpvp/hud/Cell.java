package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.Colors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public record Cell(ItemStack item, boolean isCount, boolean durabilityBar, String text, int color) {
    public static Cell count(ItemStack item, int count) {
        return new Cell(item, true, false, String.valueOf(count), count == 0 ? Colors.RED : Colors.WHITE);
    }

    public static Cell label(ItemStack item, String text, int color) {
        return new Cell(item, false, text.isEmpty(), text, color);
    }

    void drawPlain(GuiGraphics graphics, int x, int y) {
        drawWarning(graphics, x, y);
        graphics.renderFakeItem(item, x, y);
        if (durabilityBar) graphics.renderItemDecorations(HudElement.font(), item, x, y, "");
    }

    void drawInSlot(GuiGraphics graphics, int x, int y) {
        String count = !isCount ? "" : color == Colors.RED ? ChatFormatting.RED + text : text;
        drawWarning(graphics, x, y);
        graphics.renderFakeItem(item, x, y);
        graphics.renderItemDecorations(HudElement.font(), item, x, y, count);
    }

    private void drawWarning(GuiGraphics graphics, int x, int y) {
        if (durabilityBar && color == Colors.RED) graphics.fill(x, y, x + 16, y + 16, 0xB0FF2020);
    }

    String slotLabel() {
        return isCount ? "" : text;
    }
}
