package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.OtherMods;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public final class FoodTooltip {
    private FoodTooltip() {
    }

    public static List<Component> addTo(ItemStack stack, List<Component> lines) {
        FoodProperties food = stack.get(DataComponents.FOOD);
        if (food == null || lines.isEmpty() || !BasicPvPConfig.FOOD_TOOLTIP.pending() || OtherMods.FOOD_INFO.goesFirst()) return lines;
        List<Component> result = new ArrayList<>(lines);
        result.add(1, line(food));
        return result;
    }

    public static Component line(FoodProperties food) {
        return Component.empty()
                .append(icon(Identifier.withDefaultNamespace("hud/food_full")))
                .append(Component.literal(" " + food.nutrition() + "   ").withStyle(ChatFormatting.GRAY))
                .append(icon(Identifier.fromNamespaceAndPath("basicpvp", "hud/saturation_icon")))
                .append(Component.literal(" " + plain(food.saturation())).withStyle(ChatFormatting.GRAY));
    }

    private static Component icon(Identifier sprite) {
        return Component.object(new AtlasSprite(AtlasIds.GUI, sprite));
    }

    private static String plain(float value) {
        return new BigDecimal(value).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }
}
