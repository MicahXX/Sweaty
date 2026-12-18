package me.micahcode.basicpvp.config;

import me.micahcode.soloconfiglib.api.gui.Draw;
import me.micahcode.soloconfiglib.api.gui.Rect;
import me.micahcode.soloconfiglib.api.gui.Widget;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public record Scene(double heightPerWidth, Painter painter) implements Widget {
    private static final Identifier WORLD = Identifier.fromNamespaceAndPath("basicpvp", "textures/gui/preview.png");
    private static final Identifier CROSSHAIR = Identifier.withDefaultNamespace("hud/crosshair");
    private static final int WORLD_WIDTH = 640;
    private static final int WORLD_HEIGHT = 360;

    @FunctionalInterface
    public interface Painter {
        void paint(Draw d, Rect area, long millis);
    }

    @Override
    public int height(int width) {
        return (int) Math.round(width * heightPerWidth);
    }

    @Override
    public void render(Draw d, Rect area, int mouseX, int mouseY) {
        background(d, area);
        painter.paint(d, area, Util.getMillis());
    }

    static void background(Draw d, Rect area) {
        double scale = Math.min(WORLD_WIDTH / (double) area.width(), WORLD_HEIGHT / (double) area.height());
        int width = (int) (area.width() * scale);
        int height = (int) (area.height() * scale);
        d.graphics().blit(RenderPipelines.GUI_TEXTURED, WORLD, area.x(), area.y(), (WORLD_WIDTH - width) / 2f, (WORLD_HEIGHT - height) / 2f,
                area.width(), area.height(), width, height, WORLD_WIDTH, WORLD_HEIGHT);
    }

    public static void crosshair(Draw d, Rect area) {
        d.graphics().blitSprite(RenderPipelines.CROSSHAIR, CROSSHAIR, area.centerX() - 7, area.centerY() - 7, 15, 15);
    }
}
