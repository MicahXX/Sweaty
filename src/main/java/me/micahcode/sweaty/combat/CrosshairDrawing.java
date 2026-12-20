package me.micahcode.sweaty.combat;

//? if <26.3 {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?} elif <26.4 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?}
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import me.micahcode.sweaty.SweatyConfig.CrosshairShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
//? if >=26.4
/*import net.minecraft.client.gui.GuiPipeline;*/
import net.minecraft.resources.Identifier;

import java.io.IOException;

/** A crosshair as one text, row by row, # for a pixel and . for none. */
public final class CrosshairDrawing {
    public static final int SIZE = 15;
    public static final String EMPTY = ".".repeat(SIZE * SIZE);
    public static final Codec<String> CODEC = Codec.STRING.xmap(text -> text.length() == EMPTY.length() ? text : EMPTY, text -> text);
    private static final Identifier FULL = Identifier.fromNamespaceAndPath("sweaty", "crosshair/full");

    private CrosshairDrawing() {
    }

    public static boolean isSet(String drawing, int x, int y) {
        return drawing.charAt(y * SIZE + x) == '#';
    }

    public static String with(String drawing, int x, int y, boolean set) {
        int index = y * SIZE + x;
        return drawing.substring(0, index) + (set ? '#' : '.') + drawing.substring(index + 1);
    }

    public static String of(CrosshairShape shape) {
        Identifier texture = Crosshair.sprite(shape).withPath(path -> "textures/gui/sprites/" + path + ".png");
        StringBuilder drawing = new StringBuilder();
        try (var stream = Minecraft.getInstance().getResourceManager().open(texture); NativeImage image = NativeImage.read(stream)) {
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int pixel = image.getPixel((2 * x + 1) * image.getWidth() / (2 * SIZE), (2 * y + 1) * image.getHeight() / (2 * SIZE));
                    drawing.append(pixel >>> 24 > 127 ? '#' : '.');
                }
            }
            return drawing.toString();
        } catch (IOException e) {
            LogUtils.getLogger().warn("Couldn't read {}", texture, e);
            return EMPTY;
        }
    }

    public static void draw(GuiGraphics graphics, RenderPipeline pipeline, String drawing, int left, int top, int color) {
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int start = x;
                while (x < SIZE && isSet(drawing, x, y)) x++;
                if (x > start) graphics.blitSprite(pipeline, FULL, SIZE, SIZE, 0, 0, left + start, top + y, x - start, 1, color);
            }
        }
    }
}
