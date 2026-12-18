package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.Colors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record Cell(ItemStack item, @Nullable PlayerSkin face, boolean isCount, boolean durabilityBar, String text, int color) {
    public static Cell count(ItemStack item, int count) {
        return new Cell(item, null, true, false, String.valueOf(count), count == 0 ? Colors.RED : Colors.WHITE);
    }

    public static Cell label(ItemStack item, String text, int color) {
        return new Cell(item, null, false, text.isEmpty(), text, color);
    }

    public static Cell face(PlayerSkin face, String text, int color) {
        return new Cell(ItemStack.EMPTY, face, false, false, text, color);
    }

    void drawPlain(GuiGraphics graphics, int x, int y) {
        if (face != null) {
            PlayerFaceRenderer.draw(graphics, face, x + 2, y + 2, 12);
            return;
        }
        graphics.renderFakeItem(item, x, y);
        if (durabilityBar) graphics.renderItemDecorations(HudElement.font(), item, x, y, "");
    }

    void drawInSlot(GuiGraphics graphics, int x, int y) {
        String count = !isCount ? "" : color == Colors.RED ? ChatFormatting.RED + text : text;
        graphics.renderFakeItem(item, x, y);
        graphics.renderItemDecorations(HudElement.font(), item, x, y, count);
    }

    String slotLabel() {
        return isCount ? "" : text;
    }
}
