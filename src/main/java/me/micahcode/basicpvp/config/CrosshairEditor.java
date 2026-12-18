package me.micahcode.basicpvp.config;

import com.mojang.blaze3d.platform.InputConstants;
import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.CrosshairShape;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.combat.Crosshair;
import me.micahcode.basicpvp.combat.CrosshairDrawing;
import me.micahcode.soloconfiglib.api.gui.ControlContext;
import me.micahcode.soloconfiglib.api.gui.Draw;
import me.micahcode.soloconfiglib.api.gui.Popup;
import me.micahcode.soloconfiglib.api.gui.Rect;
import me.micahcode.soloconfiglib.api.gui.Sounds;
import me.micahcode.soloconfiglib.api.option.CustomOption;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;

final class CrosshairEditor extends Popup {
    private enum Action { MIRROR, UNDO, CLEAR, CANCEL, DONE }

    private static final int SIZE = CrosshairDrawing.SIZE;
    private static final int PAD = 8;
    private static final int TITLE = 14;
    private static final int BUTTON = 18;
    private static final int GAP = 4;
    private static final int SIDE = 84;
    private static final int TEMPLATE = 21;
    private static final int TEMPLATE_COLUMNS = 4;
    private static final int PREVIEW = 48;
    private static final int OUT_OF_GRID = -1;

    private final CustomOption<CrosshairShape> shape;
    private final Deque<String> history = new ArrayDeque<>();
    private String drawing;
    private boolean mirrored = true;
    private boolean drawingPixels;
    private boolean erasing;
    private int lastX;
    private int lastY;

    private CrosshairEditor(CustomOption<CrosshairShape> shape) {
        this.shape = shape;
        String own = BasicPvPConfig.CROSSHAIR_DRAWING.pending();
        this.drawing = own.equals(CrosshairDrawing.EMPTY) && shape.pending() != CrosshairShape.CUSTOM ? CrosshairDrawing.of(shape.pending()) : own;
    }

    static void open(ControlContext context, CustomOption<CrosshairShape> shape) {
        context.openPopup(new CrosshairEditor(shape));
    }

    private int cell() {
        return Math.clamp((context.screenHeight() - TITLE - BUTTON - 4 * PAD) / SIZE, 6, 12);
    }

    @Override
    public Rect bounds() {
        int width = cell() * SIZE + SIDE + 3 * PAD;
        int height = TITLE + cell() * SIZE + BUTTON + 3 * PAD;
        return new Rect((context.screenWidth() - width) / 2, (context.screenHeight() - height) / 2, width, height);
    }

    private Rect grid() {
        Rect bounds = bounds();
        return new Rect(bounds.x() + PAD, bounds.y() + PAD + TITLE, cell() * SIZE, cell() * SIZE);
    }

    private Rect preview() {
        Rect grid = grid();
        int templates = (templateCount() + TEMPLATE_COLUMNS - 1) / TEMPLATE_COLUMNS * TEMPLATE;
        return new Rect(grid.right() + PAD, grid.y(), SIDE, Math.min(PREVIEW, grid.height() - templates - GAP));
    }

    private Rect template(int index) {
        Rect preview = preview();
        return new Rect(preview.x() + index % TEMPLATE_COLUMNS * TEMPLATE, preview.bottom() + GAP + index / TEMPLATE_COLUMNS * TEMPLATE, TEMPLATE - 1, TEMPLATE - 1);
    }

    private Rect button(Action action) {
        Rect bounds = bounds();
        int count = Action.values().length;
        int width = (bounds.width() - 2 * PAD - (count - 1) * GAP) / count;
        return new Rect(bounds.x() + PAD + action.ordinal() * (width + GAP), bounds.bottom() - PAD - BUTTON, width, BUTTON);
    }

    private static int templateCount() {
        return CrosshairShape.CUSTOM.ordinal();
    }

    @Override
    public void render(Draw d, int mouseX, int mouseY) {
        d.popupPanel(bounds());
        d.heading(Component.translatable("basicpvp.crosshair.draw"), bounds().x() + PAD, bounds().y() + PAD, bounds().width() - 2 * PAD);
        renderGrid(d, mouseX, mouseY);

        Rect preview = preview();
        Scene.background(d, preview);
        d.outline(preview, 0xFF000000);
        CrosshairDrawing.draw(d.graphics(), RenderPipelines.CROSSHAIR, drawing, preview.centerX() - SIZE / 2, preview.centerY() - SIZE / 2, Colors.WHITE);
        for (int i = 0; i < templateCount(); i++) {
            Rect template = template(i);
            CrosshairPicker.cell(d, template, false, template.contains(mouseX, mouseY));
            Crosshair.draw(d.graphics(), RenderPipelines.GUI_TEXTURED, CrosshairShape.values()[i], template.x() + 2, template.y() + 2, Colors.WHITE);
        }
        for (Action action : Action.values()) {
            Rect button = button(action);
            Component label = Component.translatable("basicpvp.crosshair." + action.name().toLowerCase(Locale.ROOT));
            boolean enabled = action != Action.UNDO || !history.isEmpty();
            PresetRow.button(d, button, label, action == Action.MIRROR && mirrored, button.contains(mouseX, mouseY), enabled);
        }
    }

    private void renderGrid(Draw d, int mouseX, int mouseY) {
        Rect grid = grid();
        int cell = cell();
        int hoverX = column(mouseX);
        int hoverY = row(mouseY);
        d.fill(grid.grow(1), 0xFF000000);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                boolean middle = x == SIZE / 2 || y == SIZE / 2;
                boolean hovered = hoverX != OUT_OF_GRID && hoverY != OUT_OF_GRID && isBrushed(x, y, hoverX, hoverY);
                int color = CrosshairDrawing.isSet(drawing, x, y) ? hovered ? 0xFFC8C8C8 : Colors.WHITE : hovered ? 0xFF707070 : middle ? 0xFF3C3C3C : 0xFF2B2B2B;
                int left = grid.x() + x * cell;
                int top = grid.y() + y * cell;
                d.fill(left, top, left + cell - 1, top + cell - 1, color);
            }
        }
    }

    private boolean isBrushed(int x, int y, int brushX, int brushY) {
        if (!mirrored) return x == brushX && y == brushY;
        return (x == brushX || x == SIZE - 1 - brushX) && (y == brushY || y == SIZE - 1 - brushY);
    }

    private int column(double mouseX) {
        Rect grid = grid();
        return mouseX < grid.x() || mouseX >= grid.right() ? OUT_OF_GRID : (int) (mouseX - grid.x()) / cell();
    }

    private int row(double mouseY) {
        Rect grid = grid();
        return mouseY < grid.y() || mouseY >= grid.bottom() ? OUT_OF_GRID : (int) (mouseY - grid.y()) / cell();
    }

    private void paint(int x, int y) {
        for (int i = 0; i < SIZE * SIZE; i++) {
            if (isBrushed(i % SIZE, i / SIZE, x, y)) drawing = CrosshairDrawing.with(drawing, i % SIZE, i / SIZE, !erasing);
        }
    }

    private void replace(String newDrawing) {
        if (newDrawing.equals(drawing)) return;
        history.push(drawing);
        drawing = newDrawing;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean left = event.button() == InputConstants.MOUSE_BUTTON_LEFT;
        if (!left && event.button() != InputConstants.MOUSE_BUTTON_RIGHT) return true;
        int x = column(event.x());
        int y = row(event.y());
        if (x != OUT_OF_GRID && y != OUT_OF_GRID) {
            history.push(drawing);
            erasing = !left || CrosshairDrawing.isSet(drawing, x, y);
            drawingPixels = true;
            lastX = x;
            lastY = y;
            paint(x, y);
            return true;
        }
        if (!left) return true;
        for (int i = 0; i < templateCount(); i++) {
            if (!template(i).contains(event.x(), event.y())) continue;
            Sounds.click();
            replace(CrosshairDrawing.of(CrosshairShape.values()[i]));
        }
        for (Action action : Action.values()) {
            if (button(action).contains(event.x(), event.y())) press(action);
        }
        return true;
    }

    private void press(Action action) {
        Sounds.click();
        switch (action) {
            case MIRROR -> mirrored = !mirrored;
            case UNDO -> {
                if (!history.isEmpty()) drawing = history.pop();
            }
            case CLEAR -> replace(CrosshairDrawing.EMPTY);
            case CANCEL -> close();
            case DONE -> {
                close();
                context.batch(() -> {
                    BasicPvPConfig.CROSSHAIR_DRAWING.setPending(drawing);
                    shape.setPending(drawing.equals(CrosshairDrawing.EMPTY) ? CrosshairShape.VANILLA : CrosshairShape.CUSTOM);
                });
            }
        }
    }

    /** Fast strokes skip cells, so this fills the way from the last one. */
    @Override
    public void mouseDragged(MouseButtonEvent event) {
        int x = column(event.x());
        int y = row(event.y());
        if (!drawingPixels || x == OUT_OF_GRID || y == OUT_OF_GRID) return;
        int steps = Math.max(1, Math.max(Math.abs(x - lastX), Math.abs(y - lastY)));
        for (int i = 1; i <= steps; i++) paint(Math.round(lastX + (x - lastX) * i / (float) steps), Math.round(lastY + (y - lastY) * i / (float) steps));
        lastX = x;
        lastY = y;
    }

    @Override
    public void mouseReleased(MouseButtonEvent event) {
        drawingPixels = false;
    }

    @Override
    public boolean modal() {
        return true;
    }
}
