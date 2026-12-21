package me.micahcode.sweaty.config;

import me.micahcode.sweaty.SweatyConfig;
import me.micahcode.soloconfiglib.api.gui.ControlContext;
import me.micahcode.soloconfiglib.api.gui.Rect;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public enum Gamemode {
    SWORD("diamond_sword", "modeSword", false, false),
    AXE("diamond_axe", "modeAxe", true, false),
    CRYSTAL("end_crystal", "modeCrystal", false, false, Items.END_CRYSTAL, Items.OBSIDIAN, Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE),
    MACE("mace", "modeMace", false, true, Items.WIND_CHARGE, Items.ENDER_PEARL, Items.GOLDEN_APPLE),
    CART("tnt_minecart", "modeCart", true, false, Items.TNT_MINECART, Items.RAIL, Items.GOLDEN_APPLE, Items.ENDER_PEARL),
    POT("splash_potion", "modePot", false, true, Items.ENDER_PEARL, Items.COOKED_BEEF),
    NETHPOT("netherite_sword", "modeNethpot", false, true, Items.GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE),
    UHC("golden_apple", "modeUhc", true, false, Items.GOLDEN_APPLE, Items.COBWEB, Items.WATER_BUCKET, Items.LAVA_BUCKET),
    SMP("netherite_chestplate", "modeSmp", false, true, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.EXPERIENCE_BOTTLE),
    DIAMOND_SMP("diamond_chestplate", "modeDiamondSmp", true, true, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.COBWEB, Items.EXPERIENCE_BOTTLE);

    private final Component name;
    private final boolean arrows;
    private final boolean potions;
    private final List<Item> items;

    Gamemode(String icon, String id, boolean arrows, boolean potions, Item... items) {
        this.name = Labels.item(icon, id);
        this.arrows = arrows;
        this.potions = potions;
        this.items = List.of(items);
    }

    public static Component label() {
        Gamemode selected = selected();
        return selected == null ? Component.translatable("sweaty.choose") : selected.name;
    }

    public static void choose(ControlContext context, Rect button) {
        Gamemode selected = selected();
        context.dropdown(button, Stream.of(values()).map(mode -> mode.name).toList(), null, selected == null ? -1 : selected.ordinal(),
                index -> values()[index].apply(context));
    }

    private void apply(ControlContext context) {
        context.batch(() -> {
            SweatyConfig.GAMEMODE.setPending(name());
            SweatyConfig.ARMOR.enabled().setPending(true);
            SweatyConfig.ARROWS.enabled().setPending(arrows);
            SweatyConfig.POTIONS.enabled().setPending(potions);
            SweatyConfig.ITEMS.enabled().setPending(!items.isEmpty());
            if (!items.isEmpty()) SweatyConfig.ITEM_LIST.setPending(items);
        });
    }

    private static @Nullable Gamemode selected() {
        return Stream.of(values()).filter(Gamemode::isSelected).findFirst().orElse(null);
    }

    private boolean isSelected() {
        return SweatyConfig.GAMEMODE.pending().equals(name())
                && SweatyConfig.ARMOR.enabled().pending()
                && SweatyConfig.ARROWS.enabled().pending() == arrows
                && SweatyConfig.POTIONS.enabled().pending() == potions
                && SweatyConfig.ITEMS.enabled().pending() == !items.isEmpty()
                && (items.isEmpty() || SweatyConfig.ITEM_LIST.pending().equals(items));
    }
}
