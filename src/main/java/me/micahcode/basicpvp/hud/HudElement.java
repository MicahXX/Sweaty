package me.micahcode.basicpvp.hud;

import me.micahcode.soloconfiglib.api.gui.Draw;
import me.micahcode.soloconfiglib.api.gui.Rect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

public abstract class HudElement {
    private final String id;
    private final Place place;

    protected HudElement(String id, Place place) {
        this.id = id;
        this.place = place;
    }

    public final String id() {
        return id;
    }

    public final Place place() {
        return place;
    }

    protected abstract boolean prepare(boolean sample);

    protected abstract int width();

    protected abstract int height();

    protected abstract void paint(GuiGraphics graphics);

    public boolean isActive() {
        return place.enabled().pending();
    }

    public final void render(GuiGraphics graphics) {
        if (isActive() && prepare(false)) paint(graphics, bounds(graphics.guiWidth(), graphics.guiHeight()), scale());
    }

    public final Rect renderSample(GuiGraphics graphics) {
        prepare(true);
        Rect bounds = bounds(graphics.guiWidth(), graphics.guiHeight());
        paint(graphics, bounds, scale());
        return bounds;
    }

    public final void preview(Draw d, Rect area) {
        prepare(true);
        float scale = Math.min(scale(), Math.min((area.width() - 8f) / width(), (area.height() - 8f) / height()));
        int x = area.centerX() - Math.round(width() * scale / 2);
        int y = area.centerY() - Math.round(height() * scale / 2);
        paint(d.graphics(), new Rect(x, y, 0, 0), scale);
    }

    private void paint(GuiGraphics graphics, Rect bounds, float scale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(bounds.x(), bounds.y());
        graphics.pose().scale(scale, scale);
        paint(graphics);
        graphics.pose().popMatrix();
    }

    private Rect bounds(int screenWidth, int screenHeight) {
        int width = Math.round(width() * scale());
        int height = Math.round(height() * scale());
        return place.bounds(screenWidth, screenHeight, width, height);
    }

    private float scale() {
        return place.scale().pending().floatValue();
    }

    protected static Font font() {
        return Minecraft.getInstance().font;
    }
}
