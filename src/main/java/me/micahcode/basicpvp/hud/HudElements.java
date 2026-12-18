package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.ArmorText;
import me.micahcode.basicpvp.BasicPvPConfig.HudStyle;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.OtherMods;
import me.micahcode.basicpvp.fight.Fight;
import me.micahcode.basicpvp.fight.FightTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

public final class HudElements {
    private static final int MAX_KINDS = 6;
    private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static final HudElement ARMOR = new CellHud("armor", BasicPvPConfig.ARMOR, HudElements::slots, BasicPvPConfig.ARMOR_STACKED::pending,
            () -> OtherMods.ARMOR_HUD.goesFirst() ? List.of() : armor(player()), HudElements::sampleArmor);
    public static final HudElement ARROWS = new CellHud("arrows", BasicPvPConfig.ARROWS, HudElements::slots, () -> false,
            () -> arrows(player()), () -> List.of(Cell.count(new ItemStack(Items.ARROW), 48)));
    public static final HudElement POTIONS = new CellHud("potions", BasicPvPConfig.POTIONS, HudElements::slots, () -> false,
            () -> kinds(player().getInventory(), HudElements::isPotion, Cell::count), () -> List.of(
            Cell.count(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.STRONG_HEALING), 12),
            Cell.count(PotionContents.createItemStack(Items.SPLASH_POTION, Potions.STRONG_SWIFTNESS), 2)));
    public static final HudElement ITEMS = new CellHud("items", BasicPvPConfig.ITEMS, HudElements::slots, () -> false,
            () -> items(player()), HudElements::sampleItems);
    public static final HudElement TOTEMS = new CellHud("totems", BasicPvPConfig.TOTEMS, () -> false, () -> false,
            () -> totems(player()), () -> List.of(Cell.count(new ItemStack(Items.TOTEM_OF_UNDYING), 5),
            Cell.face(DefaultPlayerSkin.get(new UUID(0, 0)), "-2", Colors.WHITE), Cell.face(DefaultPlayerSkin.get(new UUID(0, 5)), "-3", Colors.RED)));
    public static final HudElement TOTEM_WARNING = new TotemWarning(BasicPvPConfig.TOTEM_WARNING);
    public static final HudElement DAMAGE = new DamageHud(BasicPvPConfig.DAMAGE);
    public static final HudElement RECAP = new RecapHud(BasicPvPConfig.RECAP);
    public static final List<HudElement> ALL = List.of(ARMOR, ARROWS, POTIONS, ITEMS, TOTEMS, TOTEM_WARNING, DAMAGE, RECAP);

    private HudElements() {
    }

    private static boolean slots() {
        return BasicPvPConfig.HUD_STYLE.pending() == HudStyle.HOTBAR;
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.player.isSpectator() || minecraft.screen instanceof HudEditScreen) return;
        for (HudElement element : ALL) element.render(graphics);
    }

    public static int count(LocalPlayer player, Item item) {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) count += stack.getCount();
        }
        return count;
    }

    private static LocalPlayer player() {
        return Minecraft.getInstance().player;
    }

    private static List<Cell> armor(LocalPlayer player) {
        List<Cell> cells = new ArrayList<>();
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (!stack.isEmpty()) cells.add(armorCell(stack));
        }
        return cells;
    }

    private static Cell armorCell(ItemStack stack) {
        if (!stack.isDamageableItem()) return Cell.label(stack, "", Colors.WHITE);
        ArmorText style = BasicPvPConfig.ARMOR_TEXT.pending();
        if (style == ArmorText.BAR) return Cell.label(stack, "", Colors.WHITE);
        int left = stack.getMaxDamage() - stack.getDamageValue();
        int percent = Math.max(1, Math.round(left * 100f / stack.getMaxDamage()));
        boolean low = percent <= BasicPvPConfig.ARMOR_WARN.pending();
        int color = !low ? Colors.solid(stack.getBarColor()) : Util.getMillis() / 250 % 2 == 0 ? Colors.RED : Colors.WHITE;
        // "100%" is wider than a slot
        String text = style == ArmorText.NUMBER ? String.valueOf(left) : percent == 100 && slots() ? "100" : percent + "%";
        return Cell.label(stack, text, color);
    }

    private static List<Cell> sampleArmor() {
        return List.of(armorCell(damaged(Items.DIAMOND_HELMET, 0.1)), armorCell(damaged(Items.DIAMOND_CHESTPLATE, 0.35)),
                armorCell(damaged(Items.DIAMOND_LEGGINGS, 0.6)), armorCell(damaged(Items.DIAMOND_BOOTS, 0.92)));
    }

    private static ItemStack damaged(Item item, double damage) {
        ItemStack stack = new ItemStack(item);
        stack.setDamageValue((int) (stack.getMaxDamage() * damage));
        return stack;
    }

    private static List<Cell> arrows(LocalPlayer player) {
        boolean bow = player.getMainHandItem().getItem() instanceof ProjectileWeaponItem || player.getOffhandItem().getItem() instanceof ProjectileWeaponItem;
        if (BasicPvPConfig.ARROWS_WITH_BOW.pending() && !bow) return List.of();
        List<Cell> cells = kinds(player.getInventory(), stack -> stack.is(ItemTags.ARROWS), Cell::count);
        return cells.isEmpty() && bow ? List.of(Cell.count(new ItemStack(Items.ARROW), 0)) : cells;
    }

    private static boolean isPotion(ItemStack stack) {
        return stack.has(DataComponents.POTION_CONTENTS) && !stack.is(ItemTags.ARROWS);
    }

    private static List<Cell> items(LocalPlayer player) {
        List<Cell> cells = new ArrayList<>();
        for (Item item : BasicPvPConfig.ITEM_LIST.pending()) {
            int count = count(player, item);
            if (count > 0 || !BasicPvPConfig.ITEMS_HIDE_EMPTY.pending()) cells.add(Cell.count(new ItemStack(item), count));
        }
        return cells;
    }

    private static List<Cell> sampleItems() {
        List<Item> items = BasicPvPConfig.ITEM_LIST.pending();
        List<Cell> cells = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) cells.add(Cell.count(new ItemStack(items.get(i)), 16 - i * 3 % 16));
        return cells.isEmpty() ? List.of(Cell.count(new ItemStack(Items.GOLDEN_APPLE), 8)) : cells;
    }

    private static List<Cell> totems(LocalPlayer player) {
        int own = count(player, Items.TOTEM_OF_UNDYING);
        int ownPops = FightTracker.pops(player.getUUID());
        Fight fight = FightTracker.current();
        int enemyPops = fight == null ? 0 : FightTracker.pops(fight.uuid());
        if (own == 0 && ownPops == 0 && enemyPops == 0) return List.of();
        List<Cell> cells = new ArrayList<>();
        cells.add(Cell.count(new ItemStack(Items.TOTEM_OF_UNDYING), own));
        if (ownPops > 0) cells.add(Cell.face(player.getSkin(), "-" + ownPops, Colors.WHITE));
        if (enemyPops > 0) cells.add(Cell.face(fight.skin(), "-" + enemyPops, Colors.RED));
        return cells;
    }

    private static List<Cell> kinds(Inventory inventory, Predicate<ItemStack> filter, BiFunction<ItemStack, Integer, Cell> cell) {
        List<ItemStack> kinds = new ArrayList<>();
        List<Integer> counts = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty() || !filter.test(stack)) continue;
            int kind = 0;
            while (kind < kinds.size() && !ItemStack.isSameItemSameComponents(kinds.get(kind), stack)) kind++;
            if (kind < kinds.size()) counts.set(kind, counts.get(kind) + stack.getCount());
            else if (kinds.size() < MAX_KINDS) {
                kinds.add(stack);
                counts.add(stack.getCount());
            }
        }
        List<Cell> cells = new ArrayList<>();
        for (int i = 0; i < kinds.size(); i++) cells.add(cell.apply(kinds.get(i), counts.get(i)));
        return cells;
    }
}
