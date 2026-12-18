package me.micahcode.basicpvp.config;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.HideParticles;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.combat.Crosshair;
import me.micahcode.basicpvp.combat.Hitboxes;
import me.micahcode.basicpvp.fight.PopTag;
import me.micahcode.basicpvp.hud.EffectTimers;
import me.micahcode.basicpvp.hud.FoodHud;
import me.micahcode.basicpvp.hud.FoodTooltip;
import me.micahcode.basicpvp.hud.HudElement;
import me.micahcode.basicpvp.hud.ShieldCountdown;
import me.micahcode.basicpvp.shield.ShieldTexture;
import me.micahcode.basicpvp.shield.ShieldTint;
import me.micahcode.soloconfiglib.api.gui.Draw;
import me.micahcode.soloconfiglib.api.gui.Rect;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.function.Supplier;

public final class Previews {
    private static final Identifier SHIELD = Identifier.withDefaultNamespace("entity/shield_base_nopattern");
    private static final Identifier EFFECT_BOX = Identifier.withDefaultNamespace("hud/effect_background");
    private static final Identifier FOOD_EMPTY = Identifier.withDefaultNamespace("hud/food_empty");
    private static final Identifier FOOD_HALF = Identifier.withDefaultNamespace("hud/food_half");
    private static final Identifier FOOD_FULL = Identifier.withDefaultNamespace("hud/food_full");
    private static final FoodProperties GOLDEN_CARROT = new FoodProperties(6, 14.4f, false);
    private static final int POTION_COLOR = 0xFF932423;

    public static final Scene SHIELDS = new Scene(0.62, Previews::shields);
    public static final Scene TOTEM = new Scene(0.62, Previews::totem);
    public static final Scene EFFECTS = new Scene(0.78, Previews::effects);
    public static final Scene FOOD = new Scene(0.58, Previews::food);
    public static final Scene FIRE = new Scene(0.62, Previews::fire);
    public static final Scene POTION_PARTICLES = new Scene(0.68, (d, area, millis) ->
            people(d, area, millis, BasicPvPConfig.POTION_PARTICLES.pending(), false));
    public static final Scene TOTEM_PARTICLES = new Scene(0.68, (d, area, millis) ->
            people(d, area, millis, BasicPvPConfig.TOTEM_PARTICLES.pending(), true));
    public static final Scene EXPLOSION = new Scene(0.5, Previews::explosion);

    public static final Scene POPS = new Scene(0.68, Previews::pops);
    public static final Scene CROSSHAIR = new Scene(0.62, Previews::crosshair);
    public static final Scene HITBOX = new Scene(0.7, Previews::hitbox);

    private Previews() {
    }

    private static void crosshair(Draw d, Rect area, long millis) {
        double step = millis / 1600.0 * Math.PI;
        int away = (int) (Math.cos(step) * area.width() / 3);
        int height = area.height() * 3 / 4;
        new PreviewPlayer(true, area.centerX() + away, area.bottom() - area.height() / 10, height)
                .turned(Math.sin(step) > 0 ? -60 : 60).walking(millis).draw(d);
        boolean onTarget = Math.abs(away) < height / 6;
        int x = area.centerX() - 7;
        int y = area.centerY() - 7;
        if (!onTarget && BasicPvPConfig.CROSSHAIR_HIDE.pending()) return;
        if (!Crosshair.draw(d.graphics(), x, y, onTarget, millis / 1600 % 2 == 0)) Scene.crosshair(d, area);
    }

    private static void hitbox(Draw d, Rect area, long millis) {
        boolean better = BasicPvPConfig.HITBOXES.pending();
        long step = millis / 1200 % 3;
        int color = better ? Hitboxes.color(step > 0, step == 2) : Colors.WHITE;
        float width = better ? BasicPvPConfig.HITBOX_WIDTH.pending().floatValue() / 3 : 0.8f;
        int fill = better ? Math.round(BasicPvPConfig.HITBOX_FILL.pending().floatValue() * 255) << 24 | color & 0xFFFFFF : 0;

        PreviewPlayer enemy = new PreviewPlayer(true, area.centerX(), area.bottom() - area.height() / 8, area.height() * 3 / 4).hurt(step == 2);
        enemy.hitbox(d, false, color, width, 0);
        enemy.draw(d);
        enemy.hitbox(d, true, color, width, fill >>> 24 == 0 ? 0 : fill);
        if (!better || BasicPvPConfig.HITBOX_EYES.pending()) enemy.eyeLine(d, width, 0xFFFF0000);
        if (!better || BasicPvPConfig.HITBOX_LOOK.pending()) enemy.lookArrow(d, width, 0xFF0000FF);
    }

    public static Scene hud(Supplier<HudElement> element, double heightPerWidth) {
        return new Scene(heightPerWidth, (d, area, millis) -> element.get().preview(d, area));
    }

    private static void shields(Draw d, Rect area, long millis) {
        long time = millis % 8000;
        boolean blocking = time < 2000;
        float cooldown = time < 2000 || time >= 7000 ? 0 : (7000 - time) / 5000f;

        new PreviewPlayer(true, area.x() + area.width() * 74 / 100, area.bottom() - area.height() / 8, area.height() * 2 / 3)
                .turned(-20).blocking(cooldown).draw(d);

        Scene.crosshair(d, area);
        float size = BasicPvPConfig.SHIELD_SIZE.pending().floatValue();
        int height = blocking ? BasicPvPConfig.SHIELD_BLOCK_HEIGHT.pending() : BasicPvPConfig.SHIELD_HEIGHT.pending();
        float turned = (float) Math.cos(Math.toRadians(BasicPvPConfig.SHIELD_SIDE.pending() * 0.9));
        float x = area.x() + area.width() * (blocking ? 0.34f : 0.2f);
        float y = area.y() + area.height() * ((blocking ? 0.4f : 0.6f) - height / 100f);
        plate(d, Math.round(x), Math.round(y), area.height() * 0.95f * size, turned, true, cooldown);

        if (BasicPvPConfig.SHIELD_COUNTDOWN.pending()) {
            ShieldCountdown.draw(d.graphics(), area.centerX(), area.centerY() + 10, cooldown * 5, cooldown, time < 7000 ? ShieldCountdown.READY_MS : time - 7000);
        }
    }

    static void plate(Draw d, int centerX, int top, float height, float turned, boolean own, float cooldown) {
        int width = Math.max(2, Math.round(height * 12 / 22 * turned));
        d.graphics().blit(RenderPipelines.GUI_TEXTURED, ShieldTexture.get(SHIELD, ShieldTint.grayFor(own, cooldown)), centerX - width / 2, top, 1, 1,
                width, Math.round(height), 12, 22, 64, 64, ShieldTint.colorFor(own, cooldown));
    }

    private static void totem(Draw d, Rect area, long millis) {
        float size = area.height() * 0.6f * BasicPvPConfig.TOTEM_SIZE.pending().floatValue();
        int y = Math.round(area.bottom() - size * 0.85f - area.height() * BasicPvPConfig.TOTEM_HEIGHT.pending() / 100f);
        ItemStack totem = new ItemStack(Items.TOTEM_OF_UNDYING);
        d.item(totem, area.x() + 4, y, size / 16);
        Scene.crosshair(d, area);

        float progress = millis % 3000 / 2000f;
        if (progress >= 1) return;
        float pop = (float) Math.sin(progress * Math.PI) * area.height() * 0.85f * BasicPvPConfig.TOTEM_POP_SIZE.pending().floatValue();
        if (pop >= 1) d.item(totem, Math.round(area.centerX() - pop / 2), Math.round(area.centerY() - pop / 2), pop / 16);
    }

    private static void effects(Draw d, Rect area, long millis) {
        int scale = area.width() >= 170 ? 2 : 1;
        int left = (12000 - (int) (millis % 12000)) / 50;
        d.graphics().pose().pushMatrix();
        d.graphics().pose().translate(area.right(), area.y());
        d.graphics().pose().scale(scale, scale);
        effect(d, new MobEffectInstance(MobEffects.STRENGTH, 1200 + left, 1), -25, 1);
        effect(d, new MobEffectInstance(MobEffects.SPEED, left, 1), -50, 1);
        effect(d, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 9000, 0), -75, 1);
        MobEffectInstance poison = new MobEffectInstance(MobEffects.POISON, 440 + left, 0);
        effect(d, poison, -25, 27 + EffectTimers.rowShift(poison));
        d.graphics().pose().popMatrix();
    }

    private static void effect(Draw d, MobEffectInstance effect, int x, int y) {
        d.sprite(EFFECT_BOX, x, y, 24, 24);
        d.sprite(Gui.getMobEffectSprite(effect.getEffect()), x + 3, y + 3, 18, 18);
        EffectTimers.draw(d.graphics(), effect, x, y);
    }

    private static void food(Draw d, Rect area, long millis) {
        int food = 9;
        int right = area.centerX() + 41;
        int y = area.bottom() - 16;
        d.item(new ItemStack(Items.GOLDEN_CARROT), area.centerX() - 8, y - 20, 1);
        for (int icon = 0; icon < 10; icon++) {
            int x = right - icon * 8 - 9;
            d.sprite(FOOD_EMPTY, x, y, 9, 9);
            if (icon * 2 + 1 < food) d.sprite(FOOD_FULL, x, y, 9, 9);
            else if (icon * 2 + 1 == food) d.sprite(FOOD_HALF, x, y, 9, 9);
        }
        FoodHud.draw(d.graphics(), food, 5, GOLDEN_CARROT, false, y, right);
        if (!BasicPvPConfig.FOOD_TOOLTIP.pending()) return;
        Component line = FoodTooltip.line(GOLDEN_CARROT);
        int width = d.font().width(line);
        Rect box = new Rect(area.centerX() - width / 2 - 4, area.y() + 3, width + 8, 13);
        d.fill(box, 0xF0100010);
        d.outline(box, 0xFF2D0A63);
        d.text(line, box.x() + 4, box.y() + 3, Colors.WHITE, true);
    }

    private static void fire(Draw d, Rect area, long millis) {
        Scene.crosshair(d, area);
        TextureAtlasSprite fire = d.graphics().getSprite(new Material(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/fire_1")));
        int color = Math.round(BasicPvPConfig.FIRE_OPACITY.pending().floatValue() * 230) << 24 | 0xFFFFFF;
        int width = area.width() * 60 / 100;
        int y = Math.round(area.bottom() - area.height() * (0.15f + 0.75f * BasicPvPConfig.FIRE_HEIGHT.pending().floatValue()));
        d.graphics().blitSprite(RenderPipelines.GUI_TEXTURED, fire, area.x(), y, width, area.height(), color);
        d.graphics().blitSprite(RenderPipelines.GUI_TEXTURED, fire, area.right() - width, y, width, area.height(), color);
    }

    private static void people(Draw d, Rect area, long millis, HideParticles hidden, boolean totem) {
        int size = area.height() * 2 / 5;
        int y = area.y() + area.height() * 9 / 20;
        int youX = area.x() + area.width() / 4;
        int enemyX = area.x() + area.width() * 3 / 4;
        person(d, area, false, Component.translatable("basicpvp.preview.you"), youX);
        person(d, area, true, Component.translatable("basicpvp.preview.enemy"), enemyX);
        if (hidden == HideParticles.SHOW) particles(d, youX, y + size / 2, size, millis, totem);
        if (hidden != HideParticles.HIDE_ALL) particles(d, enemyX, y + size / 2, size, millis + 700, totem);
    }

    private static void pops(Draw d, Rect area, long millis) {
        Component name = Component.translatable("basicpvp.preview.enemy");
        person(d, area, true, BasicPvPConfig.POP_TAG.pending() ? PopTag.add(name, 3, Colors.RED) : name, area.x() + area.width() / 2);
    }

    private static void person(Draw d, Rect area, boolean enemy, Component text, int centerX) {
        int height = area.height() * 7 / 10;
        int feet = area.bottom() - area.height() / 16;
        new PreviewPlayer(enemy, centerX, feet, height).turned(enemy ? -15 : 15).draw(d);
        int left = centerX - d.font().width(text) / 2;
        int top = feet - height - 12;
        d.fill(left - 2, top - 1, left + d.font().width(text) + 1, top + 9, 0x60000000);
        d.text(text, left, top, Colors.WHITE, false);
    }

    private static void particles(Draw d, int centerX, int centerY, int size, long millis, boolean totem) {
        for (int i = 0; i < 8; i++) {
            float life = ((millis + i * 317L) % 1600) / 1600f;
            double angle = i * 2.4;
            int x = centerX + (int) Math.round(Math.cos(angle) * size * (totem ? 0.4 + life : 0.75)) - 4;
            int y = centerY + (int) Math.round(Math.sin(angle) * size * 0.6 - life * size * (totem ? 0.2 : 0.7)) - 4;
            int frame = Math.min(7, (int) ((1 - life) * 8));
            int color = totem ? i % 3 == 0 ? 0xFFE8E02A : 0xFF4FC82C : POTION_COLOR;
            particle(d, (totem ? "generic_" : "effect_") + frame, x, y, 8, 8, color);
        }
    }

    private static void explosion(Draw d, Rect area, long millis) {
        int item = area.height() / 2;
        long time = millis % 2400;
        int x = area.centerX();
        int y = area.centerY() + area.height() / 8;
        if (time < 1400) {
            d.item(new ItemStack(Items.END_CRYSTAL), x - item / 2, y - item / 2, item / 16f);
            return;
        }
        int frame = (int) ((time - 1400) / 60);
        if (frame > 15 || BasicPvPConfig.HIDE_EXPLOSIONS.pending()) return;
        int size = area.height() * 4 / 5;
        particle(d, "explosion_" + frame, x - size / 2, y - size / 2, size, 32, 0xFFE0E0E0);
        particle(d, "explosion_" + Math.max(0, frame - 2), x - size, y - size / 3, size * 2 / 3, 32, 0xFFC8C8C8);
        particle(d, "explosion_" + Math.max(0, frame - 1), x + size / 4, y - size / 2, size * 2 / 3, 32, 0xFFD0D0D0);
    }

    private static void particle(Draw d, String name, int x, int y, int size, int textureSize, int color) {
        Identifier texture = Identifier.withDefaultNamespace("textures/particle/" + name + ".png");
        d.graphics().blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, size, size, textureSize, textureSize, textureSize, textureSize, color);
    }
}
