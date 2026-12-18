package me.micahcode.basicpvp.config;

import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

public final class Labels {
    private Labels() {
    }

    public static Component item(String item, String key) {
        return label(AtlasIds.ITEMS, Identifier.withDefaultNamespace("item/" + item), key);
    }

    public static Component sprite(Identifier sprite, String key) {
        return label(AtlasIds.GUI, sprite, key);
    }

    private static Component label(Identifier atlas, Identifier sprite, String key) {
        return Component.empty().append(Component.object(new AtlasSprite(atlas, sprite))).append(" ")
                .append(Component.translatable("basicpvp.config." + key));
    }

    public static Component item(String item, String key, int color) {
        return Component.empty().append(Component.object(new AtlasSprite(AtlasIds.ITEMS, Identifier.withDefaultNamespace("item/" + item)))).append(" ")
                .append(Component.translatable("basicpvp.config." + key).withColor(color));
    }
}
