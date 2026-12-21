package me.micahcode.sweaty;

import me.micahcode.sweaty.combat.CrosshairDrawing;
import me.micahcode.sweaty.config.CrosshairPicker;
import me.micahcode.sweaty.config.Gamemode;
import me.micahcode.sweaty.config.Labels;
import me.micahcode.sweaty.config.PresetRow;
import me.micahcode.sweaty.config.Presets;
import me.micahcode.sweaty.config.Previews;
import me.micahcode.sweaty.hud.LowArmorSound;
import me.micahcode.sweaty.hud.HudEditScreen;
import me.micahcode.sweaty.hud.HudElements;
import me.micahcode.sweaty.hud.Place;
import me.micahcode.sweaty.server.ServerRules;
import me.micahcode.soloconfiglib.api.Category;
import me.micahcode.soloconfiglib.api.Entry;
import me.micahcode.soloconfiglib.api.Group;
import me.micahcode.soloconfiglib.api.SoloConfig;
import me.micahcode.soloconfiglib.api.Theme;
import me.micahcode.soloconfiglib.api.gui.Widget;
import me.micahcode.soloconfiglib.api.option.BooleanOption;
import me.micahcode.soloconfiglib.api.option.ButtonEntry;
import me.micahcode.soloconfiglib.api.option.ChoiceOption;
import me.micahcode.soloconfiglib.api.option.ColorOption;
import me.micahcode.soloconfiglib.api.option.CustomOption;
import me.micahcode.soloconfiglib.api.option.ListOption;
import me.micahcode.soloconfiglib.api.option.NumberOption;
import me.micahcode.soloconfiglib.api.option.TextOption;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class SweatyConfig {
    public enum TimeFormat { CLOCK, SHORT }

    public enum TimerPosition { BELOW, ICON_TOP, ICON_BOTTOM }

    public enum SaturationStyle { OUTLINE, BAR }

    public enum HideParticles { SHOW, HIDE_OWN, HIDE_ALL }

    public enum ArmorText { AMOUNT, PERCENT, BAR }

    public enum DamageUnit { HEARTS, POINTS }

    public enum HudStyle { HOTBAR, PLAIN }

    public enum HotbarSide { LEFT, RIGHT }

    public enum CrosshairShape {
        VANILLA, SMALL_PLUS, PLUS, OPEN, SMALL_OPEN, OPEN_DOT, THICK, DOT, SMALL_DOT, X, TARGET, CIRCLE, CIRCLE_DOT, DIAMOND, CORNERS, ARROW, CUSTOM
    }

    public enum PopSide { RIGHT, LEFT }

    public enum PopSeparator {
        NONE(""), LINE("|"), DOT("\u2022"), SLASH("/"), ARROW("\u00BB");

        public final String text;

        PopSeparator(String text) {
            this.text = text;
        }
    }

    public enum HitboxShow { F3_B, ALWAYS }

    public enum HitboxEntities { FIGHTABLE, PLAYERS, ALL }

    public static final SoloConfig CONFIG = SoloConfig.of("sweaty").theme(Theme.DEEPSLATE);

    private static final Category PRESETS = CONFIG.category("presets").name(Labels.item("nether_star", "category.presets"));
    private static final Group STYLE_PRESETS = PRESETS.group("stylePresets");
    private static final Group MODE_PRESETS = PRESETS.group("modePresets");
    /** Some modes need the same HUDs, this tells them apart. */
    public static final TextOption GAMEMODE = MODE_PRESETS.text("gamemodeChosen", "").visibleWhen(() -> false);
    private static final Group OWN_PRESETS = PRESETS.group("ownPresets");
    /** Stays on while the player picked custom, even before anything is changed. */
    public static final BooleanOption CUSTOM_PRESET = OWN_PRESETS.toggle("customPreset", false).visibleWhen(() -> false);
    public static final BooleanOption OTHER_MODS_FIRST = PRESETS.group("otherMods").toggle("otherModsFirst", true);

    private static final Category SHIELD = CONFIG.category("shield")
            .name(Labels.sprite(Identifier.fromNamespaceAndPath("sweaty", "icon/shield"), "category.shield"));
    private static final Group SHIELD_STATUS = SHIELD.group("shieldStatus");
    public static final BooleanOption OWN_SHIELD = SHIELD_STATUS.toggle("ownShield", true);
    public static final BooleanOption OTHER_SHIELDS = SHIELD_STATUS.toggle("otherShields", true);
    public static final ColorOption SHIELD_DISABLED = SHIELD_STATUS.color("shieldDisabledColor", 0xFF3030);
    public static final BooleanOption SHIELD_COLOR_READY = SHIELD_STATUS.toggle("shieldColorReady", true);
    public static final ColorOption SHIELD_READY = SHIELD_STATUS.color("shieldReadyColor", 0x40FF40)
            .enabledWhen(SHIELD_COLOR_READY);
    public static final BooleanOption SHIELD_FADE = SHIELD_STATUS.toggle("shieldFade", true);
    public static final NumberOption<Double> SHIELD_STRENGTH = SHIELD_STATUS.slider("shieldStrength", 1.0, 0.1, 1.0).step(0.05).percent();
    public static final BooleanOption SHIELD_COUNTDOWN = SHIELD_STATUS.toggle("shieldCountdown", false);

    private static final Group SHIELD_VIEW = SHIELD.group("shieldView");
    public static final NumberOption<Double> SHIELD_SIZE = SHIELD_VIEW.slider("shieldSize", 0.75, 0.2, 1.0).step(0.05).percent();
    public static final NumberOption<Integer> SHIELD_HEIGHT = SHIELD_VIEW.slider("shieldHeight", 0, -50, 50);
    public static final NumberOption<Integer> SHIELD_BLOCK_HEIGHT = SHIELD_VIEW.slider("shieldBlockHeight", 0, -50, 50);
    public static final NumberOption<Integer> SHIELD_SIDE = SHIELD_VIEW.slider("shieldSide", 0, 0, 90).step(5).unit("°");

    private static final Category TOTEM = CONFIG.category("totem").name(Labels.item("totem_of_undying", "category.totem"));
    public static final NumberOption<Double> TOTEM_SIZE = TOTEM.slider("totemSize", 0.45, 0.2, 1.0).step(0.05).percent();
    public static final NumberOption<Integer> TOTEM_HEIGHT = TOTEM.slider("totemHeight", 0, -50, 50);
    public static final NumberOption<Double> TOTEM_POP_SIZE = TOTEM.slider("totemPopSize", 0.3, 0.0, 1.0).step(0.05).percent();

    private static final Category EFFECTS = CONFIG.category("effects")
            .name(Labels.sprite(Identifier.withDefaultNamespace("mob_effect/strength"), "category.effects"));
    public static final BooleanOption EFFECT_TIMERS = EFFECTS.toggle("effectTimers", true);
    public static final BooleanOption EFFECT_LEVELS = EFFECTS.toggle("effectLevels", true);
    private static final Group TIMER_LOOK = EFFECTS.group("timerLook");
    public static final ChoiceOption<TimeFormat> TIMER_FORMAT = TIMER_LOOK.choice("timerFormat", TimeFormat.CLOCK);
    public static final ChoiceOption<TimerPosition> TIMER_POSITION = TIMER_LOOK.choice("timerPlace", TimerPosition.ICON_BOTTOM);
    public static final NumberOption<Double> TIMER_SCALE = TIMER_LOOK.slider("timerScale", 1.0, 0.5, 2.0).step(0.25).percent();
    public static final ColorOption TIMER_COLOR = TIMER_LOOK.color("timerColor", 0xFFFFFF);
    private static final Group TIMER_WARNING = EFFECTS.group("timerWarning");
    public static final NumberOption<Integer> TIMER_WARN_SECONDS = TIMER_WARNING.slider("timerWarnSeconds", 10, 0, 60).unit("s");
    public static final ColorOption TIMER_WARN_COLOR = TIMER_WARNING.color("timerWarnColor", 0xFF5555);
    public static final BooleanOption TIMER_BLINK = TIMER_WARNING.toggle("timerBlink", true);

    private static final Category FOOD = CONFIG.category("food").name(Labels.item("golden_carrot", "category.food"));
    public static final BooleanOption SATURATION = FOOD.toggle("saturation", true);
    public static final ChoiceOption<SaturationStyle> SATURATION_STYLE = FOOD.choice("saturationStyle", SaturationStyle.OUTLINE)
            .enabledWhen(SATURATION);
    public static final ColorOption SATURATION_COLOR = FOOD.color("saturationColor", 0xFFCC00).enabledWhen(SATURATION);
    public static final BooleanOption FOOD_PREVIEW = FOOD.toggle("foodPreview", true);
    public static final BooleanOption FOOD_TOOLTIP = FOOD.toggle("foodTooltip", true);

    private static final Category HUD = CONFIG.category("hud").name(Labels.item("diamond_chestplate", "category.hud"));
    public static final ButtonEntry EDIT_HUD = HUD.button("editHud", SweatyConfig::editHud).label(Component.translatable("sweaty.open"));
    public static final ChoiceOption<HudStyle> HUD_STYLE = HUD.choice("hudStyle", HudStyle.HOTBAR);
    private static final Group ARMOR_HUD = HUD.group("armorHud");
    public static final BooleanOption ARMOR_ENABLED = ARMOR_HUD.toggle("armorHud", true);
    public static final ChoiceOption<ArmorText> ARMOR_TEXT = ARMOR_HUD.choice("armorText", ArmorText.AMOUNT);
    public static final BooleanOption ARMOR_STACKED = ARMOR_HUD.toggle("armorStacked", false);
    public static final NumberOption<Integer> ARMOR_WARN = ARMOR_HUD.slider("armorWarn", 15, 0, 50).unit("%");
    public static final BooleanOption ARMOR_SOUND = ARMOR_HUD.toggle("armorSound", true);
    public static final ChoiceOption<LowArmorSound.Sound> ARMOR_SOUND_TYPE = ARMOR_HUD.choice("armorSoundType", LowArmorSound.Sound.ARMOR)
            .visibleWhen(ARMOR_SOUND::pending);
    public static final ChoiceOption<HotbarSide> ARMOR_SIDE = ARMOR_HUD.choice("armorSide", HotbarSide.LEFT);
    public static final Place ARMOR = place(ARMOR_HUD, "armor", ARMOR_ENABLED, 0.2, 1.0, () -> ARMOR_SIDE.pending() == HotbarSide.LEFT);
    private static final Group ARROWS_HUD = HUD.group("arrowsHud");
    public static final BooleanOption ARROWS_ENABLED = ARROWS_HUD.toggle("arrowsHud", true);
    public static final BooleanOption ARROWS_WITH_BOW = ARROWS_HUD.toggle("arrowsWithBow", true);
    public static final Place ARROWS = place(ARROWS_HUD, "arrows", ARROWS_ENABLED, 0.8, 1.0, () -> ARMOR_SIDE.pending() == HotbarSide.RIGHT);
    private static final Group POTIONS_HUD = HUD.group("potionsHud");
    public static final Place POTIONS = place(POTIONS_HUD, "potions", POTIONS_HUD.toggle("potionsHud", false), 1.0, 0.64, null);
    private static final Group ITEMS_HUD = HUD.group("itemsHud");
    public static final BooleanOption ITEMS_ENABLED = ITEMS_HUD.toggle("itemsHud", false);
    public static final ListOption<Item> ITEM_LIST = ITEMS_HUD.list("itemList", List.of(Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.END_CRYSTAL),
            BuiltInRegistries.ITEM.byNameCodec(), SweatyConfig::parseItem).printer(item -> BuiltInRegistries.ITEM.getKey(item).getPath()).maxSize(9);
    public static final BooleanOption ITEMS_HIDE_EMPTY = ITEMS_HUD.toggle("itemsHideEmpty", true);
    public static final Place ITEMS = place(ITEMS_HUD, "items", ITEMS_ENABLED, 1.0, 0.75, null);

    private static final Category AIM = CONFIG.category("aim").name(Labels.item("spyglass", "category.aim"));
    private static final Group CROSSHAIR = AIM.group("crosshair");
    public static final CustomOption<CrosshairShape> CROSSHAIR_SHAPE = CROSSHAIR.add(CrosshairPicker.option("crosshairShape"));
    public static final CustomOption<String> CROSSHAIR_DRAWING = CROSSHAIR.add(
            new CustomOption<>("crosshairDrawing", CrosshairDrawing.EMPTY, CrosshairDrawing.CODEC, CrosshairPicker.DrawButton::new));
    public static final BooleanOption CROSSHAIR_INVERT = CROSSHAIR.toggle("crosshairInvert", false);
    public static final ColorOption CROSSHAIR_COLOR = CROSSHAIR.color("crosshairColor", 0xFFFFFF).visibleWhen(() -> !CROSSHAIR_INVERT.pending());
    public static final NumberOption<Double> CROSSHAIR_SIZE = CROSSHAIR.slider("crosshairSize", 1.0, 0.5, 2.0).step(0.25).percent();
    public static final BooleanOption CROSSHAIR_HIDE = CROSSHAIR.toggle("crosshairHide", false);
    public static final BooleanOption CROSSHAIR_TARGET = CROSSHAIR.toggle("crosshairTarget", true);
    public static final CustomOption<CrosshairShape> CROSSHAIR_TARGET_SHAPE = CROSSHAIR.add(CrosshairPicker.option("crosshairTargetShape"))
            .visibleWhen(CROSSHAIR_TARGET);
    public static final ColorOption CROSSHAIR_TARGET_COLOR = CROSSHAIR.color("crosshairTargetColor", 0xFF3030).visibleWhen(CROSSHAIR_TARGET);
    public static final BooleanOption CROSSHAIR_CHARGE = CROSSHAIR.toggle("crosshairCharge", false).visibleWhen(CROSSHAIR_TARGET);
    public static final ColorOption CROSSHAIR_WAIT_COLOR = CROSSHAIR.color("crosshairWaitColor", 0xFFAA00)
            .visibleWhen(() -> CROSSHAIR_TARGET.pending() && CROSSHAIR_CHARGE.pending());
    private static final Group HITBOX = AIM.group("hitbox");
    public static final BooleanOption HITBOXES = HITBOX.toggle("hitboxes", true);
    public static final ChoiceOption<HitboxShow> HITBOX_SHOW = HITBOX.choice("hitboxShow", HitboxShow.F3_B);
    public static final ChoiceOption<HitboxEntities> HITBOX_ENTITIES = HITBOX.choice("hitboxEntities", HitboxEntities.FIGHTABLE);
    public static final ColorOption HITBOX_COLOR = HITBOX.color("hitboxColor", 0xFFFFFF);
    public static final BooleanOption HITBOX_TARGET = HITBOX.toggle("hitboxTarget", true);
    public static final ColorOption HITBOX_TARGET_COLOR = HITBOX.color("hitboxTargetColor", 0xFF3030).visibleWhen(HITBOX_TARGET);
    public static final BooleanOption HITBOX_HURT = HITBOX.toggle("hitboxOnHit", false);
    public static final ColorOption HITBOX_HURT_COLOR = HITBOX.color("hitboxHurtColor", 0x8B0000).visibleWhen(HITBOX_HURT);
    public static final NumberOption<Double> HITBOX_WIDTH = HITBOX.slider("hitboxWidth", 2.5, 1.0, 6.0).step(0.5);
    public static final NumberOption<Double> HITBOX_FILL = HITBOX.slider("hitboxFill", 0.0, 0.0, 0.5).step(0.05).percent();
    public static final BooleanOption HITBOX_EYES = HITBOX.toggle("hitboxEyes", false);
    public static final BooleanOption HITBOX_LOOK = HITBOX.toggle("hitboxLook", false);

    private static final Category FIGHTS = CONFIG.category("fights").name(Labels.item("netherite_sword", "category.fights"));
    private static final Group DAMAGE_HUD = FIGHTS.group("damageHud");
    public static final BooleanOption DAMAGE_ENABLED = DAMAGE_HUD.toggle("damageHud", false);
    public static final BooleanOption DAMAGE_TAKEN = DAMAGE_HUD.toggle("damageTaken", true);
    public static final ChoiceOption<DamageUnit> DAMAGE_UNIT = DAMAGE_HUD.choice("damageUnit", DamageUnit.HEARTS);
    public static final ColorOption DAMAGE_DEALT_COLOR = DAMAGE_HUD.color("damageDealtColor", 0xFFD24A);
    public static final ColorOption DAMAGE_TAKEN_COLOR = DAMAGE_HUD.color("damageTakenColor", 0xFF5555);
    public static final Place DAMAGE = place(DAMAGE_HUD, "damage", DAMAGE_ENABLED, 0.58, 0.45, null);
    private static final Group POPS = FIGHTS.group("pops");
    public static final BooleanOption POP_TAG = POPS.toggle("popTag", true);
    public static final ChoiceOption<PopSide> POP_SIDE = POPS.choice("popSide", PopSide.RIGHT).visibleWhen(POP_TAG);
    public static final ChoiceOption<PopSeparator> POP_SEPARATOR = POPS.choice("popSeparator", PopSeparator.NONE).visibleWhen(POP_TAG);
    private static final Group TOTEM_WARNING_HUD = FIGHTS.group("totemWarningHud");
    public static final Place TOTEM_WARNING = place(TOTEM_WARNING_HUD, "totemWarning", TOTEM_WARNING_HUD.toggle("totemWarningHud", false), 0.5, 0.64, null);
    private static final Group RECAP_HUD = FIGHTS.group("recapHud");
    public static final BooleanOption RECAP_ENABLED = RECAP_HUD.toggle("recapHud", false);
    public static final NumberOption<Integer> RECAP_SECONDS = RECAP_HUD.slider("recapSeconds", 8, 3, 30).unit("s");
    public static final Place RECAP = place(RECAP_HUD, "recap", RECAP_ENABLED, 0.99, 0.3, null);

    private static final Category CLUTTER = CONFIG.category("clutter").name(Labels.item("blaze_powder", "category.clutter"));
    private static final Group FIRE = CLUTTER.group("fire");
    public static final NumberOption<Double> FIRE_HEIGHT = FIRE.slider("fireHeight", 0.1, 0.0, 1.0).step(0.05).percent();
    public static final NumberOption<Double> FIRE_OPACITY = FIRE.slider("fireOpacity", 1.0, 0.1, 1.0).step(0.05).percent();
    private static final Group PARTICLES = CLUTTER.group("particles");
    public static final ChoiceOption<HideParticles> POTION_PARTICLES = PARTICLES.choice("potionParticles", HideParticles.HIDE_OWN);
    public static final ChoiceOption<HideParticles> TOTEM_PARTICLES = PARTICLES.choice("totemParticles", HideParticles.SHOW);
    public static final BooleanOption HIDE_EXPLOSIONS = PARTICLES.toggle("hideExplosions", true);

    static {
        Component selected = Component.translatable("sweaty.selected");
        Component use = Component.translatable("sweaty.use");
        Component create = Component.translatable("sweaty.create");
        BooleanSupplier isCustom = () -> Presets.selected() == null;
        STYLE_PRESETS.add(new PresetRow("presetCustom", "writable_book", isCustom,
                () -> isCustom.getAsBoolean() ? selected : Presets.customExists() ? use : create, (context, button) -> Presets.useCustom(context)));
        for (Presets preset : Presets.values()) {
            BooleanSupplier isSelected = () -> Presets.selected() == preset;
            STYLE_PRESETS.add(new PresetRow(preset.id, preset.icon, isSelected, () -> isSelected.getAsBoolean() ? selected : use,
                    (context, button) -> preset.apply(context)));
        }
        MODE_PRESETS.add(new PresetRow("gamemode", "compass_00", () -> false, Gamemode::label, Gamemode::choose));
        ARMOR_HUD.button("armorSoundTry", context -> LowArmorSound.play()).label(Component.translatable("sweaty.play")).visibleWhen(ARMOR_SOUND::pending);
        OWN_PRESETS.button("savePreset", Presets::saveOwn).label(Component.translatable("sweaty.save"));
        OWN_PRESETS.button("loadPreset", Presets::loadOwn).label(Component.translatable("sweaty.use"));
        OWN_PRESETS.button("deletePreset", Presets::deleteOwn).label(Component.translatable("sweaty.preset.delete"));

        preview(ARMOR_HUD, Previews.hud(() -> HudElements.ARMOR, 0.62));
        HUD_STYLE.preview(Previews.hud(() -> HudElements.ARMOR, 0.62));
        preview(CROSSHAIR, Previews.CROSSHAIR);
        preview(HITBOX, Previews.HITBOX);
        CROSSHAIR.entries().forEach(entry -> yieldTo(OtherMods.CROSSHAIR, entry));
        HITBOX.entries().forEach(entry -> yieldTo(OtherMods.HITBOXES, entry));
        preview(ARROWS_HUD, Previews.hud(() -> HudElements.ARROWS, 0.3));
        preview(POTIONS_HUD, Previews.hud(() -> HudElements.POTIONS, 0.3));
        preview(ITEMS_HUD, Previews.hud(() -> HudElements.ITEMS, 0.3));
        preview(DAMAGE_HUD, Previews.hud(() -> HudElements.DAMAGE, 0.4));
        preview(POPS, Previews.POPS);
        preview(TOTEM_WARNING_HUD, Previews.hud(() -> HudElements.TOTEM_WARNING, 0.3));
        preview(RECAP_HUD, Previews.hud(() -> HudElements.RECAP, 0.62));
        ARMOR_HUD.entries().forEach(entry -> yieldTo(OtherMods.ARMOR_HUD, entry));

        preview(SHIELD, Previews.SHIELDS);
        preview(TOTEM, Previews.TOTEM);
        preview(EFFECTS, Previews.EFFECTS);
        preview(FOOD, Previews.FOOD);
        preview(FIRE, Previews.FIRE);
        POTION_PARTICLES.preview(Previews.POTION_PARTICLES);
        TOTEM_PARTICLES.preview(Previews.TOTEM_PARTICLES);
        HIDE_EXPLOSIONS.preview(Previews.EXPLOSION);

        for (Entry<?> entry : SHIELD_STATUS.entries()) {
            if (entry != SHIELD_COUNTDOWN) yieldTo(OtherMods.SHIELD_STATUS, entry);
        }
        EFFECTS.entries().forEach(entry -> yieldTo(OtherMods.EFFECT_TIMERS, entry));
        FOOD.entries().forEach(entry -> yieldTo(OtherMods.FOOD_INFO, entry));

        blockable(OTHER_SHIELDS, ServerRules.OTHER_SHIELDS, OtherMods.SHIELD_STATUS);
        blockable(CROSSHAIR_TARGET, ServerRules.REACH, OtherMods.CROSSHAIR);
        blockable(HITBOX_TARGET, ServerRules.REACH, OtherMods.HITBOXES);
        blockable(HITBOXES, ServerRules.HITBOXES, OtherMods.HITBOXES);
        blockable(POP_TAG, ServerRules.ENEMY_POPS, null);
        blockable(DAMAGE_ENABLED, ServerRules.DAMAGE, null);
        blockable(RECAP_ENABLED, ServerRules.RECAP, null);
    }

    private SweatyConfig() {
    }

    private static Place place(Group group, String id, BooleanOption enabled, double x, double y, BooleanSupplier leftOfHotbar) {
        NumberOption<Double> scale = group.slider(id + "Scale", 1.0, 0.5, 3.0).step(0.25).percent();
        return new Place(enabled, scale, hidden(group, id + "PlaceX", x), hidden(group, id + "PlaceY", y), leftOfHotbar);
    }

    private static NumberOption<Double> hidden(Group group, String id, double defaultValue) {
        return group.number(id, defaultValue).range(0.0, 1.0).visibleWhen(() -> false);
    }

    private static Item parseItem(String text) {
        Identifier id = Identifier.tryParse(text.trim().toLowerCase(Locale.ROOT).replace(' ', '_'));
        return id == null ? null : BuiltInRegistries.ITEM.getOptional(id).filter(item -> item != Items.AIR).orElse(null);
    }

    private static void editHud() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.setScreen(new HudEditScreen(minecraft.screen));
    }

    private static void preview(Category category, Widget preview) {
        category.entries().forEach(entry -> entry.preview(preview));
    }

    private static void preview(Group group, Widget preview) {
        group.entries().forEach(entry -> entry.preview(preview));
    }

    private static void yieldTo(OtherMods feature, Entry<?> entry) {
        if (feature.isInstalled()) entry.enabledWhen(() -> !feature.goesFirst(), feature.reason());
    }

    private static void blockable(Entry<?> entry, ServerRules rule, @Nullable OtherMods feature) {
        boolean installed = feature != null && feature.isInstalled();
        entry.enabledWhen(() -> !rule.isBlocked() && !(installed && feature.goesFirst()),
                installed ? feature.reason() : Component.translatable("sweaty.server.reason"));
    }
}
