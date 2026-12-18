package me.micahcode.basicpvp.config;

import com.mojang.blaze3d.platform.InputConstants;
import me.micahcode.basicpvp.Colors;
import me.micahcode.soloconfiglib.api.Entry;
import me.micahcode.soloconfiglib.api.gui.Control;
import me.micahcode.soloconfiglib.api.gui.ControlContext;
import me.micahcode.soloconfiglib.api.gui.Draw;
import me.micahcode.soloconfiglib.api.gui.Rect;
import me.micahcode.soloconfiglib.api.gui.Sounds;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class PresetRow extends Entry<PresetRow> {
    private static final int SELECTED_TINT = 0x7018A030;

    private final Component selectedName;
    private final BooleanSupplier selected;
    private final Supplier<Component> label;
    private final BiConsumer<ControlContext, Rect> action;

    public PresetRow(String id, String icon, BooleanSupplier selected, Supplier<Component> label, BiConsumer<ControlContext, Rect> action) {
        super(id);
        this.selectedName = Labels.item(icon, id, Colors.SELECTED);
        this.selected = selected;
        this.label = label;
        this.action = action;
        name(Labels.item(icon, id));
    }

    @Override
    public Component name() {
        return selected.getAsBoolean() ? selectedName : super.name();
    }

    @Override
    public Control createControl(ControlContext context) {
        return new Button(context);
    }

    static void button(Draw d, Rect area, Component label, boolean selected, boolean hovered, boolean enabled) {
        d.button(area, label, enabled && hovered ? 1 : 0, enabled);
        if (!selected) return;
        d.fill(area.inset(1), SELECTED_TINT);
        d.outline(area, Colors.SELECTED);
        d.centeredText(label, area, Colors.WHITE, true);
    }

    private final class Button extends Control {
        private Button(ControlContext context) {
            super(context);
        }

        @Override
        public int height(int width) {
            return 20;
        }

        @Override
        protected void draw(Draw d, int mouseX, int mouseY, boolean enabled) {
            button(d, area, narration(), selected.getAsBoolean(), area.contains(mouseX, mouseY), enabled);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            return event.button() == InputConstants.MOUSE_BUTTON_LEFT && activate();
        }

        @Override
        public boolean activate() {
            Sounds.click();
            action.accept(context, area);
            return true;
        }

        @Override
        public Component narration() {
            return label.get();
        }
    }
}
