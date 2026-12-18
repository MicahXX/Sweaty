package me.micahcode.basicpvp.combat;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.CrosshairShape;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.OtherMods;
import me.micahcode.basicpvp.server.ServerRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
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
        if (!onTarget && BasicPvPConfig.CROSSHAIR_HIDE.pending() && !ServerRules.REACH.isBlocked() && !isNeeded()) return true;
        return draw(graphics, x, y, onTarget, CombatTarget.isHitCharged());
    }

    public static boolean draw(GuiGraphics graphics, int x, int y, boolean onTarget, boolean charged) {
        boolean colored = onTarget && BasicPvPConfig.CROSSHAIR_TARGET.pending();
        CrosshairShape shape = (colored ? BasicPvPConfig.CROSSHAIR_TARGET_SHAPE : BasicPvPConfig.CROSSHAIR_SHAPE).pending();
        if (shape == CrosshairShape.CUSTOM && !hasDrawing()) shape = CrosshairShape.VANILLA;
        if (!colored) {
            int color = Colors.solid(BasicPvPConfig.CROSSHAIR_COLOR.pending());
            if (shape == CrosshairShape.VANILLA && color == Colors.WHITE && BasicPvPConfig.CROSSHAIR_SIZE.pending() == 1) return false;
            drawSized(graphics, color == Colors.WHITE ? RenderPipelines.CROSSHAIR : RenderPipelines.GUI_TEXTURED, shape, x, y, color);
            return true;
        }
        boolean waiting = BasicPvPConfig.CROSSHAIR_CHARGE.pending() && !charged;
        int color = (waiting ? BasicPvPConfig.CROSSHAIR_WAIT_COLOR : BasicPvPConfig.CROSSHAIR_TARGET_COLOR).pending();
        drawSized(graphics, RenderPipelines.GUI_TEXTURED, shape, x, y, Colors.solid(color));
        return true;
    }

    private static void drawSized(GuiGraphics graphics, RenderPipeline pipeline, CrosshairShape shape, int x, int y, int color) {
        float size = BasicPvPConfig.CROSSHAIR_SIZE.pending().floatValue();
        float middle = CrosshairDrawing.SIZE / 2f;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + middle, y + middle);
        graphics.pose().scale(size, size);
        graphics.pose().translate(-middle, -middle);
        draw(graphics, pipeline, shape, 0, 0, color);
        graphics.pose().popMatrix();
    }

    public static void draw(GuiGraphics graphics, RenderPipeline pipeline, CrosshairShape shape, int x, int y, int color) {
        if (shape == CrosshairShape.CUSTOM) CrosshairDrawing.draw(graphics, pipeline, BasicPvPConfig.CROSSHAIR_DRAWING.pending(), x, y, color);
        else graphics.blitSprite(pipeline, sprite(shape), x, y, CrosshairDrawing.SIZE, CrosshairDrawing.SIZE, color);
    }

    public static boolean hasDrawing() {
        return !BasicPvPConfig.CROSSHAIR_DRAWING.pending().equals(CrosshairDrawing.EMPTY);
    }

    static Identifier sprite(CrosshairShape shape) {
        return shape == CrosshairShape.VANILLA ? Identifier.withDefaultNamespace("hud/crosshair")
                : Identifier.fromNamespaceAndPath("basicpvp", "crosshair/" + shape.name().toLowerCase(Locale.ROOT));
    }

    private static boolean isNeeded() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.hitResult != null && minecraft.hitResult.getType() != HitResult.Type.MISS) return true;
        return minecraft.player == null || isAimed(minecraft.player.getMainHandItem()) || isAimed(minecraft.player.getOffhandItem());
    }

    private static boolean isAimed(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem || stack.getItem() instanceof ProjectileItem;
    }
}
