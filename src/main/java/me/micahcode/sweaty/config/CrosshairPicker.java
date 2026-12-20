package me.micahcode.sweaty.config;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.Codec;
import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.sweaty.SweatyConfig.CrosshairShape;
import me.micahcode.sweaty.Colors;
import me.micahcode.sweaty.combat.Crosshair;
import me.micahcode.soloconfiglib.api.gui.Control;
import me.micahcode.soloconfiglib.api.gui.ControlContext;
import me.micahcode.soloconfiglib.api.gui.Draw;
import me.micahcode.soloconfiglib.api.gui.Rect;
import me.micahcode.soloconfiglib.api.gui.Sounds;
import me.micahcode.soloconfiglib.api.option.CustomOption;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.Locale;

public final class CrosshairPicker extends Control {
    private static final CrosshairShape[] SHAPES = CrosshairShape.values();
    private static final Codec<CrosshairShape> CODEC = Codec.STRING.xmap(CrosshairPicker::parse, shape -> shape.name().toLowerCase(Locale.ROOT));
    private static final int MAX_COLUMNS = 9;
    private static final int CELL = 21;
    private static final Identifier PENCIL = Identifier.fromNamespaceAndPath("sweaty", "icon/pencil");

    private final CustomOption<CrosshairShape> option;

    private CrosshairPicker(ControlContext context, CustomOption<CrosshairShape> option) {
        super(context);
        this.option = option;
    }

    public static CustomOption<CrosshairShape> option(String id) {
        return new CustomOption<>(id, CrosshairShape.VANILLA, CODEC, CrosshairPicker::new)
                .format(shape -> Component.translatable("sweaty.crosshair." + shape.name().toLowerCase(Locale.ROOT)));
    }

    private static CrosshairShape parse(String name) {
        for (CrosshairShape shape : SHAPES) {
            if (shape.name().equalsIgnoreCase(name)) return shape;
        }
        return CrosshairShape.VANILLA;
    }

    @Override
    public Layout layout() {
        return Layout.BLOCK;
    }

    @Override
    public int height(int width) {
        return Math.ceilDiv(SHAPES.length, columns(width)) * CELL;
    }

    private static int columns(int width) {
        return Math.clamp(width / CELL, 1, MAX_COLUMNS);
    }

    private Rect cell(int index) {
        int columns = columns(area.width());
        return new Rect(area.x() + index % columns * CELL, area.y() + index / columns * CELL, CELL - 1, CELL - 1);
    }

    @Override
    protected void draw(Draw d, int mouseX, int mouseY, boolean enabled) {
        for (int i = 0; i < SHAPES.length; i++) {
            Rect cell = cell(i);
            int color = enabled ? Colors.WHITE : 0xFF808080;
            cell(d, cell, SHAPES[i] == option.pending(), enabled && cell.contains(mouseX, mouseY));
            if (SHAPES[i] == CrosshairShape.CUSTOM && !Crosshair.hasDrawing()) {
                d.graphics().blitSprite(RenderPipelines.GUI_TEXTURED, PENCIL, cell.x() + 2, cell.y() + 2, 15, 15, color);
            } else {
                CrosshairShape shape = option == SweatyConfig.CROSSHAIR_TARGET_SHAPE ? Crosshair.targetShape(SHAPES[i]) : SHAPES[i];
                Crosshair.draw(d.graphics(), RenderPipelines.GUI_TEXTURED, shape, cell.x() + 2, cell.y() + 2, color);
            }
        }
    }

    static void cell(Draw d, Rect cell, boolean selected, boolean hovered) {
        d.fill(cell, hovered ? 0xFF5A5A5A : 0xFF2B2B2B);
        d.outline(cell, selected ? Colors.SELECTED : 0xFF000000);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        for (int i = 0; i < SHAPES.length; i++) {
            if (!cell(i).contains(event.x(), event.y())) continue;
            Sounds.click();
            if (SHAPES[i] == CrosshairShape.CUSTOM && (!Crosshair.hasDrawing() || option.pending() == CrosshairShape.CUSTOM)) CrosshairEditor.open(context, option);
            else option.setPending(SHAPES[i]);
            return true;
        }
        return false;
    }

    @Override
    public boolean activate() {
        return adjust(1);
    }

    @Override
    public boolean adjust(int direction) {
        int count = Crosshair.hasDrawing() ? SHAPES.length : SHAPES.length - 1;
        option.setPending(SHAPES[Math.floorMod(option.pending().ordinal() + direction, count)]);
        Sounds.click();
        return true;
    }

    @Override
    public Component narration() {
        return option.format(option.pending());
    }

    public static final class DrawButton extends Control {
        public DrawButton(ControlContext context, CustomOption<String> drawing) {
            super(context);
        }

        @Override
        public int height(int width) {
            return 20;
        }

        @Override
        protected void draw(Draw d, int mouseX, int mouseY, boolean enabled) {
            d.button(area, narration(), enabled && area.contains(mouseX, mouseY) ? 1 : 0, enabled);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return event.button() == InputConstants.MOUSE_BUTTON_LEFT && activate();
        }

        @Override
        public boolean activate() {
            Sounds.click();
            CrosshairEditor.open(context, SweatyConfig.CROSSHAIR_SHAPE);
            return true;
        }

        @Override
        public Component narration() {
            return Component.translatable(Crosshair.hasDrawing() ? "sweaty.crosshair.edit" : "sweaty.crosshair.open");
        }
    }
}
