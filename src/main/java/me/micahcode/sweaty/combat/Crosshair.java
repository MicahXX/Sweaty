package me.micahcode.sweaty.combat;

//? if <26.3 {
import com.mojang.blaze3d.pipeline.RenderPipeline;
//?} elif <26.4 {
/*import com.mojang.renderpearl.api.pipeline.RenderPipeline;
*///?}
import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.sweaty.SweatyConfig.CrosshairShape;
import me.micahcode.sweaty.Colors;
import me.micahcode.sweaty.OtherMods;
import me.micahcode.sweaty.server.ServerRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.phys.HitResult;

import java.util.Locale;

public final class Crosshair {
    private Crosshair() {
    }

    /** False leaves it to vanilla. */
    public static boolean draw(GuiGraphics graphics, int x, int y) {
        if (OtherMods.CROSSHAIR.goesFirst()) return false;
        boolean onTarget = CombatTarget.get() != null;
        if (!onTarget && SweatyConfig.CROSSHAIR_HIDE.pending() && !ServerRules.REACH.isBlocked() && !isNeeded()) return true;
        return draw(graphics, x, y, onTarget, CombatTarget.isHitCharged());
    }

    public static boolean draw(GuiGraphics graphics, int x, int y, boolean onTarget, boolean charged) {
        boolean colored = onTarget && SweatyConfig.CROSSHAIR_TARGET.pending();
        CrosshairShape shape = colored ? targetShape(SweatyConfig.CROSSHAIR_TARGET_SHAPE.pending()) : SweatyConfig.CROSSHAIR_SHAPE.pending();
        if (shape == CrosshairShape.CUSTOM && !hasDrawing()) shape = CrosshairShape.VANILLA;
        if (!colored) {
            boolean inverted = SweatyConfig.CROSSHAIR_INVERT.pending();
            if (inverted && shape == CrosshairShape.VANILLA && SweatyConfig.CROSSHAIR_SIZE.pending() == 1) return false;
            drawSized(graphics, pipeline(), shape, x, y, inverted ? Colors.WHITE : Colors.solid(SweatyConfig.CROSSHAIR_COLOR.pending()));
            return true;
        }
        boolean waiting = SweatyConfig.CROSSHAIR_CHARGE.pending() && !charged;
        int color = (waiting ? SweatyConfig.CROSSHAIR_WAIT_COLOR : SweatyConfig.CROSSHAIR_TARGET_COLOR).pending();
        drawSized(graphics, RenderPipelines.GUI_TEXTURED, shape, x, y, Colors.solid(color));
        return true;
    }

    /** The first shape of the in reach picker stands for the normal one. */
    public static CrosshairShape targetShape(CrosshairShape picked) {
        return picked == CrosshairShape.VANILLA ? SweatyConfig.CROSSHAIR_SHAPE.pending() : picked;
    }

    public static RenderPipeline pipeline() {
        return SweatyConfig.CROSSHAIR_INVERT.pending() ? RenderPipelines.CROSSHAIR : RenderPipelines.GUI_TEXTURED;
    }

    private static void drawSized(GuiGraphics graphics, RenderPipeline pipeline, CrosshairShape shape, int x, int y, int color) {
        float size = SweatyConfig.CROSSHAIR_SIZE.pending().floatValue();
        float middle = CrosshairDrawing.SIZE / 2f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + middle, y + middle);
        graphics.pose().scale(size, size);
        graphics.pose().translate(-middle, -middle);
        draw(graphics, pipeline, shape, 0, 0, color);
        graphics.pose().popMatrix();
    }

    public static void draw(GuiGraphics graphics, RenderPipeline pipeline, CrosshairShape shape, int x, int y, int color) {
        if (shape == CrosshairShape.CUSTOM) CrosshairDrawing.draw(graphics, pipeline, SweatyConfig.CROSSHAIR_DRAWING.pending(), x, y, color);
        else graphics.blitSprite(pipeline, sprite(shape), x, y, CrosshairDrawing.SIZE, CrosshairDrawing.SIZE, color);
    }

    public static boolean hasDrawing() {
        return !SweatyConfig.CROSSHAIR_DRAWING.pending().equals(CrosshairDrawing.EMPTY);
    }

    static Identifier sprite(CrosshairShape shape) {
        return shape == CrosshairShape.VANILLA ? Identifier.withDefaultNamespace("hud/crosshair")
                : Identifier.fromNamespaceAndPath("sweaty", "crosshair/" + shape.name().toLowerCase(Locale.ROOT));
    }

    private static boolean isNeeded() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.hitResult != null && minecraft.hitResult.getType() != HitResult.Type.MISS) return true;
        return minecraft.player == null || isAimed(minecraft.player.getMainHandItem()) || isAimed(minecraft.player.getOffhandItem());
    }

    private static boolean isAimed(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem || stack.getItem() instanceof ProjectileItem
                || stack.is(Items.ENDER_PEARL) || stack.is(Items.ENDER_EYE) || stack.is(Items.FISHING_ROD);
    }
}
