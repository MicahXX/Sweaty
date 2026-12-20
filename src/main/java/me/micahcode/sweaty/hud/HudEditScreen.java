package me.micahcode.sweaty.hud;

import com.mojang.blaze3d.platform.InputConstants;
import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.soloconfiglib.api.AbstractOption;
import me.micahcode.soloconfiglib.api.gui.Rect;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class HudEditScreen extends Screen {
    private static final int SNAP = 4;
    private static final int GUIDE = 0xA0FFD24A;

    private final @Nullable Screen parent;
    private final Map<HudElement, Rect> bounds = new LinkedHashMap<>();
    private final Map<AbstractOption<?, ?>, Object> unsaved = new HashMap<>();
    private @Nullable HudElement dragged;
    private @Nullable HudElement lastMoved;
    private double grabX;
    private double grabY;
    private boolean guideX;
    private boolean guideY;

    public HudEditScreen(@Nullable Screen parent) {
        super(Component.translatable("sweaty.hud.title"));
        this.parent = parent;
        HudElements.ALL.forEach(element -> element.place().keepEdits());
        for (AbstractOption<?, ?> option : SweatyConfig.CONFIG.options()) {
            if (option.isUnsaved()) unsaved.put(option, option.pending());
        }
    }

    /** The settings screen takes its unsaved edits back when it closes, but the HUDs should still show them here. */
    @Override
    public void added() {
        unsaved.forEach(HudEditScreen::show);
    }

    @Override
    public void removed() {
        unsaved.keySet().forEach(AbstractOption::revertPending);
        SweatyConfig.CONFIG.save();
    }

    @SuppressWarnings("unchecked")
    private static <T> void show(AbstractOption<T, ?> option, Object value) {
        option.setPending((T) value);
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.translatable("sweaty.hud.reset"),
                button -> HudElements.ALL.forEach(element -> element.place().reset())).bounds(width / 2 - 82, 42, 80, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).bounds(width / 2 + 2, 42, 80, 20).build());
    }

    @Override
    //? if <26.1 {
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) super.renderBackground(graphics, mouseX, mouseY, delta);
    //?} elif <26.4 {
    /*public void extractBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (minecraft.level == null) super.extractBackground(graphics, mouseX, mouseY, delta);
    *///?} else {
    /*public void extractBackground(GuiGraphics graphics) {
        if (minecraft.level == null) super.extractBackground(graphics);
    *///?}
        graphics.fill(0, 0, width, height, 0x70000000);
    }

    @Override
    //? if <26.1 {
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    //?} elif <26.4 {
    /*public void extractRenderState(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
    *///?} else {
    /*public void extractRenderState(GuiGraphics graphics) {
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
    *///?}
        bounds.clear();
        for (HudElement element : HudElements.ALL) {
            if (element.isActive()) bounds.put(element, element.renderSample(graphics));
        }
        HudElement pointed = dragged != null ? dragged : at(mouseX, mouseY);
        bounds.forEach((element, area) -> graphics.renderOutline(area.x() - 2, area.y() - 2, area.width() + 4, area.height() + 4,
                element == pointed ? 0xFFFFFFFF : 0x60FFFFFF));
        if (guideX) graphics.fill(width / 2, 0, width / 2 + 1, height, GUIDE);
        if (guideY) graphics.fill(0, height / 2, width, height / 2 + 1, GUIDE);
        if (pointed != null) name(graphics, pointed, bounds.get(pointed));

        graphics.nextStratum();
        graphics.drawCenteredString(font, title, width / 2, 6, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("sweaty.hud.help1"), width / 2, 18, 0xFFC8C8C8);
        graphics.drawCenteredString(font, Component.translatable("sweaty.hud.help2"), width / 2, 29, 0xFFC8C8C8);
        //? if <26.1
        super.render(graphics, mouseX, mouseY, delta);
        //? if >=26.1 <26.4
        /*super.extractRenderState(graphics, mouseX, mouseY, delta);*/
        //? if >=26.4
        /*super.extractRenderState(graphics);*/
    }

    private void name(GuiGraphics graphics, HudElement element, Rect area) {
        Component name = Component.translatable("sweaty.hud.name", Component.translatable("sweaty.config.group." + element.id() + "Hud"),
                Math.round(element.place().scale().pending() * 100));
        int x = Math.clamp(area.centerX() - font.width(name) / 2, 2, Math.max(2, width - font.width(name) - 2));
        int y = area.y() >= 14 ? area.y() - 12 : area.bottom() + 4;
        graphics.drawString(font, name, x, y, 0xFFFFD24A);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        HudElement element = at(event.x(), event.y());
        if (element == null) return false;
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            element.place().reset();
        } else if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            dragged = element;
            lastMoved = element;
            grabX = event.x() - bounds.get(element).x();
            grabY = event.y() - bounds.get(element).y();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        Rect area = bounds.get(dragged);
        int roomX = Math.max(1, width - area.width());
        int roomY = Math.max(1, height - area.height());
        double x = event.x() - grabX;
        double y = event.y() - grabY;
        boolean snap = !event.hasShiftDown();
        guideX = snap && Math.abs(x - roomX / 2.0) < SNAP;
        guideY = snap && Math.abs(y - roomY / 2.0) < SNAP;
        dragged.place().move(guideX ? 0.5 : x / roomX, guideY ? 0.5 : y / roomY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged == null) return super.mouseReleased(event);
        dragged = null;
        guideX = false;
        guideY = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        HudElement element = dragged != null ? dragged : at(x, y);
        if (element == null) return super.mouseScrolled(x, y, scrollX, scrollY);
        element.place().resize(Math.signum(scrollY) * 0.25);
        return true;
    }

    private @Nullable HudElement at(double x, double y) {
        if (lastMoved != null && bounds.containsKey(lastMoved) && bounds.get(lastMoved).grow(2).contains(x, y)) return lastMoved;
        HudElement found = null;
        for (Map.Entry<HudElement, Rect> entry : bounds.entrySet()) {
            if (entry.getValue().grow(2).contains(x, y)) found = entry.getKey();
        }
        return found;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
