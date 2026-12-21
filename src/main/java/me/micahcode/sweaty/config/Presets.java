package me.micahcode.sweaty.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.sweaty.SweatyConfig.CrosshairShape;
import me.micahcode.sweaty.SweatyConfig.HideParticles;
import me.micahcode.soloconfiglib.api.AbstractOption;
import me.micahcode.soloconfiglib.api.gui.ControlContext;
import me.micahcode.soloconfiglib.api.gui.Rect;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/** Every preset starts from the defaults and lists what it changes. Settings that match none of them are custom. */
public enum Presets {
    POPULAR("golden_sword", "presetPopular") {
        @Override
        void fill() {
        }
    },
    CREATOR("nether_star", "presetCreator") {
        @Override
        void fill() {
            hands(0.6, 0.4, 0.2);
            fire(0.05, 0.8);
            put(SweatyConfig.TOTEM_PARTICLES, HideParticles.HIDE_OWN);
            items(Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.END_CRYSTAL);
            put(SweatyConfig.CROSSHAIR_CHARGE, true);
        }
    },
    MINIMAL("feather", "presetMinimal") {
        @Override
        void fill() {
            hands(0.5, 0.35, 0);
            fire(0.05, 0.7);
            put(SweatyConfig.TOTEM_PARTICLES, HideParticles.HIDE_ALL);
            put(SweatyConfig.ARMOR.enabled(), false);
            put(SweatyConfig.ARROWS.enabled(), false);
            put(SweatyConfig.POP_TAG, false);
            put(SweatyConfig.CROSSHAIR_SHAPE, CrosshairShape.DOT);
        }
    },
    EVERYTHING("clock_00", "presetEverything") {
        @Override
        void fill() {
            put(SweatyConfig.SHIELD_COUNTDOWN, true);
            put(SweatyConfig.TOTEM_WARNING.enabled(), true);
            put(SweatyConfig.POTIONS.enabled(), true);
            items(Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.END_CRYSTAL, Items.EXPERIENCE_BOTTLE);
            put(SweatyConfig.DAMAGE.enabled(), true);
            put(SweatyConfig.RECAP.enabled(), true);
            put(SweatyConfig.CROSSHAIR_CHARGE, true);
        }
    };

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    /** Nobody can type an empty name, so it never clashes with a saved preset. */
    private static final String CUSTOM = "";
    private static @Nullable Boolean customExists;

    public final String icon;
    public final String id;
    private final Map<AbstractOption<?, ?>, Object> changes = new IdentityHashMap<>();

    Presets(String icon, String id) {
        this.icon = icon;
        this.id = id;
    }

    abstract void fill();

    <T> void put(AbstractOption<T, ?> option, T value) {
        changes.put(option, value);
    }

    void hands(double shield, double totem, double totemPop) {
        put(SweatyConfig.SHIELD_SIZE, shield);
        put(SweatyConfig.TOTEM_SIZE, totem);
        put(SweatyConfig.TOTEM_POP_SIZE, totemPop);
    }

    void fire(double height, double opacity) {
        put(SweatyConfig.FIRE_HEIGHT, height);
        put(SweatyConfig.FIRE_OPACITY, opacity);
    }

    void items(Item... items) {
        put(SweatyConfig.ITEMS.enabled(), true);
        put(SweatyConfig.ITEM_LIST, List.of(items));
    }

    @SuppressWarnings("unchecked")
    private <T> T value(AbstractOption<T, ?> option) {
        if (changes.isEmpty()) fill();
        return (T) changes.getOrDefault(option, option.defaultValue());
    }

    /** null while the settings are custom. */
    public static @Nullable Presets selected() {
        if (SweatyConfig.CUSTOM_PRESET.pending()) return null;
        for (Presets preset : values()) {
            if (options().stream().allMatch(option -> isSame(option.pending(), preset.value(option)))) return preset;
        }
        return null;
    }

    private static boolean isSame(Object a, Object b) {
        return a instanceof Double x && b instanceof Double y ? Math.abs(x - y) < 1e-6 : a.equals(b);
    }

    /** Whether other mods go first isn't a matter of taste, and a drawn crosshair would be lost, so presets leave those alone, and the mode too. */
    private static List<AbstractOption<?, ?>> options() {
        return SweatyConfig.CONFIG.options().stream()
                .<AbstractOption<?, ?>>filter(option -> option != SweatyConfig.OTHER_MODS_FIRST && option != SweatyConfig.CUSTOM_PRESET && option != SweatyConfig.GAMEMODE
                        && option != SweatyConfig.CROSSHAIR_DRAWING).toList();
    }

    public void apply(ControlContext context) {
        if (selected() == null) keepCustom();
        context.batch(() -> {
            SweatyConfig.CUSTOM_PRESET.setPending(false);
            for (AbstractOption<?, ?> option : options()) apply(option);
        });
    }

    private <T> void apply(AbstractOption<T, ?> option) {
        option.setPending(value(option));
    }

    /** Goes back to the last custom settings, or starts them from the current preset. */
    public static void useCustom(ControlContext context) {
        if (selected() == null) return;
        boolean existed = customExists();
        context.batch(() -> {
            if (existed) load(read().getAsJsonObject(CUSTOM));
            SweatyConfig.CUSTOM_PRESET.setPending(true);
        });
        if (!existed) context.toast(Component.translatable("sweaty.preset.customStarted"));
    }

    public static boolean customExists() {
        if (customExists == null) customExists = read().get(CUSTOM) instanceof JsonObject;
        return customExists;
    }

    private static void keepCustom() {
        JsonObject presets = read();
        presets.add(CUSTOM, current());
        if (write(presets)) customExists = true;
    }

    private static JsonObject current() {
        JsonObject values = new JsonObject();
        for (AbstractOption<?, ?> option : options()) values.add(option.id(), encode(option));
        values.add(SweatyConfig.CROSSHAIR_DRAWING.id(), encode(SweatyConfig.CROSSHAIR_DRAWING));
        return values;
    }

    private static void load(JsonObject values) {
        for (AbstractOption<?, ?> option : options()) {
            if (values.has(option.id())) decode(option, values.get(option.id()));
        }
        if (SweatyConfig.CROSSHAIR_SHAPE.pending() != CrosshairShape.CUSTOM && SweatyConfig.CROSSHAIR_TARGET_SHAPE.pending() != CrosshairShape.CUSTOM) return;
        JsonElement drawing = values.get(SweatyConfig.CROSSHAIR_DRAWING.id());
        if (drawing != null) decode(SweatyConfig.CROSSHAIR_DRAWING, drawing);
    }

    public static void saveOwn(ControlContext context) {
        JsonObject presets = read();
        context.prompt(Component.translatable("sweaty.preset.name"), "",
                name -> name.isBlank() ? Component.translatable("sweaty.preset.noName") : null, name -> {
                    presets.add(name, current());
                    boolean written = write(presets);
                    context.toast(written ? Component.translatable("sweaty.preset.saved", name) : Component.translatable("sweaty.preset.failed"));
                });
    }

    public static void loadOwn(ControlContext context) {
        pick(context, (presets, name) -> {
            context.batch(() -> {
                load(presets.getAsJsonObject(name));
                SweatyConfig.CUSTOM_PRESET.setPending(true);
            });
            context.toast(Component.translatable("sweaty.preset.applied"));
        });
    }

    public static void deleteOwn(ControlContext context) {
        pick(context, (presets, name) -> context.confirm(Component.translatable("sweaty.preset.delete"),
                Component.translatable("sweaty.preset.deleteSure", name), Component.translatable("sweaty.preset.delete"), () -> {
                    presets.remove(name);
                    write(presets);
                }));
    }

    private static void pick(ControlContext context, BiConsumer<JsonObject, String> action) {
        JsonObject presets = read();
        List<String> names = presets.keySet().stream().filter(name -> !name.equals(CUSTOM) && presets.get(name).isJsonObject()).toList();
        if (names.isEmpty()) {
            context.toast(Component.translatable("sweaty.preset.none"));
            return;
        }
        Rect anchor = new Rect(context.screenWidth() / 2 - 70, context.screenHeight() / 3, 140, 0);
        context.dropdown(anchor, names.stream().<Component>map(Component::literal).toList(), null, -1,
                index -> action.accept(presets, names.get(index)));
    }

    private static <T> JsonElement encode(AbstractOption<T, ?> option) {
        return option.encode(option.pending());
    }

    private static <T> void decode(AbstractOption<T, ?> option, JsonElement json) {
        option.decode(json).result().ifPresent(option::setPending);
    }

    private static Path file() {
        return SweatyConfig.CONFIG.file().resolveSibling("sweaty-presets.json");
    }

    private static JsonObject read() {
        if (!Files.exists(file())) return new JsonObject();
        try (Reader reader = Files.newBufferedReader(file())) {
            JsonObject presets = GSON.fromJson(reader, JsonObject.class);
            return presets == null ? new JsonObject() : presets;
        } catch (IOException | JsonParseException e) {
            LogUtils.getLogger().warn("Couldn't read {}", file(), e);
            keepBroken();
            return new JsonObject();
        }
    }

    private static void keepBroken() {
        try {
            Files.move(file(), file().resolveSibling("sweaty-presets.broken-" + System.currentTimeMillis() + ".json"));
        } catch (IOException e) {
            LogUtils.getLogger().warn("Couldn't back up {}", file(), e);
        }
    }

    private static boolean write(JsonObject presets) {
        try {
            Files.writeString(file(), GSON.toJson(presets));
            return true;
        } catch (IOException e) {
            LogUtils.getLogger().error("Couldn't write {}", file(), e);
            return false;
        }
    }
}
