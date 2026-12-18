package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.SaturationStyle;
import me.micahcode.basicpvp.OtherMods;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.food.FoodProperties;
import org.jetbrains.annotations.Nullable;

public final class FoodHud {
    private static final Identifier SATURATION = Identifier.fromNamespaceAndPath("basicpvp", "hud/saturation");
    private static final Identifier FOOD_HALF = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier FOOD_FULL = Identifier.withDefaultNamespace("hud/food_full");
    private static final Identifier FOOD_HALF_HUNGER = Identifier.withDefaultNamespace("hud/food_half_hunger");
    private static final Identifier FOOD_FULL_HUNGER = Identifier.withDefaultNamespace("hud/food_full_hunger");
    private static final int MAX = 20;

    private FoodHud() {
    }

    public static void draw(GuiGraphics graphics, Player player, int y, int right) {
        if (OtherMods.FOOD_INFO.goesFirst()) return;
        FoodData data = player.getFoodData();
        draw(graphics, data.getFoodLevel(), data.getSaturationLevel(), heldFood(player), player.hasEffect(MobEffects.HUNGER), y, right);
    }

    public static void draw(GuiGraphics graphics, int food, float saturation, @Nullable FoodProperties inHand, boolean hunger, int y, int right) {
        FoodProperties held = BasicPvPConfig.FOOD_PREVIEW.pending() ? inHand : null;
        float pulse = 0.35f + 0.3f * (float) Math.sin(Util.getMillis() / 200.0);
        int foodAfter = held == null ? food : Math.min(MAX, food + held.nutrition());

        if (held != null) previewFood(graphics, hunger, y, right, food, foodAfter, pulse);
        if (!BasicPvPConfig.SATURATION.pending()) return;
        if (held != null) {
            float after = Math.min(foodAfter, saturation + held.saturation());
            saturation(graphics, y, right, after, Math.round(pulse * 255));
        }
        saturation(graphics, y, right, saturation, 255);
    }

    private static @Nullable FoodProperties heldFood(Player player) {
        FoodProperties food = player.getMainHandItem().get(DataComponents.FOOD);
        if (food == null) food = player.getOffhandItem().get(DataComponents.FOOD);
        return food != null && player.canEat(food.canAlwaysEat()) ? food : null;
    }

    private static void previewFood(GuiGraphics graphics, boolean hunger, int y, int right, int from, int to, float alpha) {
        for (int icon = from / 2; icon * 2 < to; icon++) {
            boolean half = icon * 2 + 1 == to;
            Identifier sprite = hunger ? half ? FOOD_HALF_HUNGER : FOOD_FULL_HUNGER : half ? FOOD_HALF : FOOD_FULL;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, right - icon * 8 - 9, y, 9, 9, alpha);
        }
    }

    private static void saturation(GuiGraphics graphics, int y, int right, float amount, int alpha) {
        int color = alpha << 24 | BasicPvPConfig.SATURATION_COLOR.pending();
        if (BasicPvPConfig.SATURATION_STYLE.pending() == SaturationStyle.BAR) {
            int width = Math.round(Math.min(amount, MAX) / MAX * 81);
            if (width > 0) graphics.fill(right - width, y + 9, right, y + 10, color);
            return;
        }
        for (int icon = 0; icon * 2 < amount && icon < MAX / 2; icon++) {
            int width = Math.min(9, (int) Math.ceil((amount - icon * 2) / 2 * 9));
            int offset = 9 - width;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SATURATION, 9, 9, offset, 0, right - icon * 8 - 9 + offset, y, width, 9, color);
        }
    }
}
