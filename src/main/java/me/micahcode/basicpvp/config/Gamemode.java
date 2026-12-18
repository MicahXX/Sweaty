package me.micahcode.basicpvp.config;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.soloconfiglib.api.gui.ControlContext;
import me.micahcode.soloconfiglib.api.gui.Rect;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

public enum Gamemode {
    SWORD("diamond_sword", "modeSword", false, false, false),
    AXE("diamond_axe", "modeAxe", true, false, false),
    CRYSTAL("end_crystal", "modeCrystal", false, false, true, Items.END_CRYSTAL, Items.OBSIDIAN, Items.ENDER_PEARL, Items.GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE),
    MACE("mace", "modeMace", false, true, true, Items.WIND_CHARGE, Items.ENDER_PEARL, Items.GOLDEN_APPLE),
    CART("tnt_minecart", "modeCart", true, false, true, Items.TNT_MINECART, Items.RAIL, Items.GOLDEN_APPLE, Items.ENDER_PEARL),
    POT("splash_potion", "modePot", false, true, false, Items.ENDER_PEARL, Items.COOKED_BEEF),
    NETHPOT("netherite_sword", "modeNethpot", false, true, true, Items.GOLDEN_APPLE, Items.EXPERIENCE_BOTTLE),
    UHC("golden_apple", "modeUhc", true, false, false, Items.GOLDEN_APPLE, Items.COBWEB, Items.WATER_BUCKET, Items.LAVA_BUCKET),
    SMP("netherite_chestplate", "modeSmp", false, true, true, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.EXPERIENCE_BOTTLE),
    DIAMOND_SMP("diamond_chestplate", "modeDiamondSmp", true, true, true, Items.GOLDEN_APPLE, Items.ENDER_PEARL, Items.COBWEB, Items.EXPERIENCE_BOTTLE);

    private final Component name;
    private final boolean arrows;
    private final boolean potions;
    private final boolean totems;
    private final List<Item> items;

    Gamemode(String icon, String id, boolean arrows, boolean potions, boolean totems, Item... items) {
        this.name = Labels.item(icon, id);
        this.arrows = arrows;
        this.potions = potions;
        this.totems = totems;
        this.items = List.of(items);
    }

    public static Component label() {
        Gamemode selected = selected();
        return selected == null ? Component.translatable("basicpvp.choose") : selected.name;
    }

    public static void choose(ControlContext context, Rect button) {
        Gamemode selected = selected();
        context.dropdown(button, Stream.of(values()).map(mode -> mode.name).toList(), null, selected == null ? -1 : selected.ordinal(),
                index -> values()[index].apply(context));
    }

    private void apply(ControlContext context) {
        context.batch(() -> {
            BasicPvPConfig.ARMOR.enabled().setPending(true);
            BasicPvPConfig.ARROWS.enabled().setPending(arrows);
            BasicPvPConfig.POTIONS.enabled().setPending(potions);
            BasicPvPConfig.TOTEMS.enabled().setPending(totems);
            BasicPvPConfig.TOTEM_WARNING.enabled().setPending(totems);
            BasicPvPConfig.ITEMS.enabled().setPending(!items.isEmpty());
            if (!items.isEmpty()) BasicPvPConfig.ITEM_LIST.setPending(items);
        });
    }

    private static @Nullable Gamemode selected() {
        return Stream.of(values()).filter(Gamemode::isSelected).findFirst().orElse(null);
    }

    private boolean isSelected() {
        return BasicPvPConfig.ARMOR.enabled().pending()
                && BasicPvPConfig.ARROWS.enabled().pending() == arrows
                && BasicPvPConfig.POTIONS.enabled().pending() == potions
                && BasicPvPConfig.TOTEMS.enabled().pending() == totems
                && BasicPvPConfig.TOTEM_WARNING.enabled().pending() == totems
                && BasicPvPConfig.ITEMS.enabled().pending() == !items.isEmpty()
                && (items.isEmpty() || BasicPvPConfig.ITEM_LIST.pending().equals(items));
    }
}
