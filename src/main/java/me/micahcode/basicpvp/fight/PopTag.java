package me.micahcode.basicpvp.fight;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.PopSeparator;
import me.micahcode.basicpvp.BasicPvPConfig.PopSide;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.server.ServerRules;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public final class PopTag {
    private static final int FLASH = 0xFFFFE14A;
    private static final long FLASH_MS = 1200;
    private static final int SEPARATOR = 0xE0E0E0;

    private PopTag() {
    }

    public static @Nullable Component add(@Nullable Component name, Entity entity) {
        if (name == null || !(entity instanceof Player) || !BasicPvPConfig.POP_TAG.get()) return name;
        if (entity != Minecraft.getInstance().player && ServerRules.ENEMY_POPS.isBlocked()) return name;
        int pops = FightTracker.pops(entity.getUUID());
        return pops == 0 ? name : add(name, pops, color(entity.getUUID(), Colors.RED));
    }

    public static Component add(Component name, int pops, int color) {
        Component number = Component.literal("-" + pops).withColor(color & 0xFFFFFF);
        PopSeparator separator = BasicPvPConfig.POP_SEPARATOR.pending();
        boolean right = BasicPvPConfig.POP_SIDE.pending() == PopSide.RIGHT;
        MutableComponent tag = Component.empty().append(right ? name : number).append(" ");
        if (separator != PopSeparator.NONE) tag.append(Component.literal(separator.text + " ").withColor(SEPARATOR));
        return tag.append(right ? number : name);
    }

    /** Blinks right after a pop. */
    public static int color(UUID player, int color) {
        long since = FightTracker.sincePop(player);
        return since < FLASH_MS && since / 120 % 2 == 0 ? FLASH : color;
    }
}
