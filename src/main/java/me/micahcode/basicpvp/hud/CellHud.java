package me.micahcode.basicpvp.hud;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class CellHud extends HudElement {
    private static final Identifier HOTBAR = Identifier.withDefaultNamespace("hud/hotbar");
    private static final int HOTBAR_WIDTH = 182;
    private static final int HOTBAR_HEIGHT = 22;
    private static final int SLOT = 20;
    private static final int LABEL_ROW = 10;
    private static final int PICTURE = 16;
    private static final int TEXT_GAP = 2;
    private static final int CELL_GAP = 4;

    private final BooleanSupplier slots;
    private final BooleanSupplier vertical;
    private final Supplier<List<Cell>> content;
    private final Supplier<List<Cell>> sample;
    private List<Cell> cells = List.of();

    public CellHud(String id, Place place, BooleanSupplier slots, BooleanSupplier vertical, Supplier<List<Cell>> content, Supplier<List<Cell>> sample) {
        super(id, place);
        this.slots = slots;
        this.vertical = vertical;
        this.content = content;
        this.sample = sample;
    }

    @Override
    protected boolean prepare(boolean example) {
        cells = (example ? sample : content).get();
        return !cells.isEmpty();
    }

    @Override
    protected int width() {
        if (slots.getAsBoolean()) return vertical.getAsBoolean() ? HOTBAR_HEIGHT + labelColumn() : cells.size() * SLOT + 2;
        return vertical.getAsBoolean() ? cells.stream().mapToInt(CellHud::plainWidth).max().orElse(PICTURE)
                : cells.stream().mapToInt(cell -> plainWidth(cell) + CELL_GAP).sum() - CELL_GAP;
    }

    @Override
    protected int height() {
        if (slots.getAsBoolean()) return vertical.getAsBoolean() ? cells.size() * SLOT + 2 : HOTBAR_HEIGHT + labelRow();
        return vertical.getAsBoolean() ? cells.size() * (PICTURE + 1) - 1 : PICTURE;
    }

    private int labelRow() {
        return cells.stream().allMatch(cell -> cell.slotLabel().isEmpty()) ? 0 : LABEL_ROW;
    }

    private int labelColumn() {
        int widest = cells.stream().mapToInt(cell -> font().width(cell.slotLabel())).max().orElse(0);
        return widest == 0 ? 0 : widest + TEXT_GAP;
    }

    @Override
    protected void paint(GuiGraphics graphics) {
        if (!slots.getAsBoolean()) paintPlain(graphics);
        else if (vertical.getAsBoolean()) paintSlotColumn(graphics);
        else paintSlotRow(graphics);
    }

    private void paintSlotRow(GuiGraphics graphics) {
        int top = labelRow();
        slotRow(graphics, 0, top, cells.size(), 0, HOTBAR_HEIGHT);
        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);
            String label = cell.slotLabel();
            cell.drawInSlot(graphics, i * SLOT + 3, top + 3);
            graphics.drawString(font(), label, i * SLOT + (SLOT + 3 - font().width(label)) / 2, 0, cell.color());
        }
    }

    private void paintSlotColumn(GuiGraphics graphics) {
        boolean mirrored = place().isOnRightSide();
        int left = mirrored ? labelColumn() : 0;
        for (int i = 0; i < cells.size(); i++) {
            int skip = i == 0 ? 0 : 1;
            slotRow(graphics, left, i * SLOT + skip, 1, skip, SLOT + 1 - skip);
        }
        slotRow(graphics, left, cells.size() * SLOT + 1, 1, HOTBAR_HEIGHT - 1, 1);
        for (int i = 0; i < cells.size(); i++) {
            Cell cell = cells.get(i);
            String label = cell.slotLabel();
            cell.drawInSlot(graphics, left + 3, i * SLOT + 3);
            int labelX = mirrored ? left - TEXT_GAP - font().width(label) : HOTBAR_HEIGHT + TEXT_GAP;
            graphics.drawString(font(), label, labelX, i * SLOT + 7, cell.color());
        }
    }

    /** Cuts the number of slots out of the hotbar texture and closes it with its right edge. */
    private static void slotRow(GuiGraphics graphics, int x, int y, int count, int textureY, int height) {
        int edge = 3;
        int width = count * SLOT + 2 - edge;
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, HOTBAR_WIDTH, HOTBAR_HEIGHT, 0, textureY, x, y, width, height);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, HOTBAR, HOTBAR_WIDTH, HOTBAR_HEIGHT, HOTBAR_WIDTH - edge, textureY, x + width, y, edge, height);
    }

    private void paintPlain(GuiGraphics graphics) {
        boolean down = vertical.getAsBoolean();
        boolean mirrored = down && place().isOnRightSide();
        int total = width();
        int x = 0;
        int y = 0;
        for (Cell cell : cells) {
            int pictureX = mirrored ? total - PICTURE : x;
            int textX = mirrored ? pictureX - TEXT_GAP - font().width(cell.text()) : x + PICTURE + TEXT_GAP;
            cell.drawPlain(graphics, pictureX, y);
            graphics.drawString(font(), cell.text(), textX, y + 4, cell.color());
            if (down) y += PICTURE + 1;
            else x += plainWidth(cell) + CELL_GAP;
        }
    }

    private static int plainWidth(Cell cell) {
        return cell.text().isEmpty() ? PICTURE : PICTURE + TEXT_GAP + font().width(cell.text());
    }
}
