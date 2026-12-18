package me.micahcode.basicpvp.shield;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Servers only send you your own shield cooldown, other players' come from the shield break sound. */
public final class ShieldTracker {
    private static final long AXE_DISABLE_MS = 5000;
    private static final long BLOCK_GRACE_MS = 500;
    private static final double SOUND_RANGE = 3;

    private static final Map<Player, Long> DISABLED_AT = new WeakHashMap<>();
    private static final Map<Identifier, Integer> OWN_DURATIONS = new HashMap<>();

    private ShieldTracker() {
    }

    public static void onCooldown(Identifier group, int ticks) {
        if (ticks > 0) OWN_DURATIONS.put(group, ticks);
        else OWN_DURATIONS.remove(group);
    }

    public static void onShieldBreakSound(double x, double y, double z) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        Player best = null;
        double bestScore = Double.MAX_VALUE;
        for (Player player : minecraft.level.players()) {
            if (shield(player).isEmpty()) continue;
            double distance = player.distanceToSqr(x, y, z);
            if (distance > SOUND_RANGE * SOUND_RANGE) continue;
            double score = isBlocking(player) ? distance : distance + 100;
            if (score < bestScore) {
                best = player;
                bestScore = score;
            }
        }
        if (best != null && best != minecraft.player) DISABLED_AT.put(best, Util.getMillis());
    }

    /** 1 right after the shield got disabled, 0 when it's ready. */
    public static float cooldown(Player player, float partialTick) {
        if (player instanceof LocalPlayer) {
            ItemStack shield = shield(player);
            return shield.isEmpty() ? 0 : player.getCooldowns().getCooldownPercent(shield, partialTick);
        }
        Long disabledAt = DISABLED_AT.get(player);
        if (disabledAt == null) return 0;
        long passed = Util.getMillis() - disabledAt;
        if (passed >= AXE_DISABLE_MS || passed > BLOCK_GRACE_MS && isBlocking(player)) {
            DISABLED_AT.remove(player);
            return 0;
        }
        return 1 - passed / (float) AXE_DISABLE_MS;
    }

    public static float ownSecondsLeft(LocalPlayer player, float partialTick) {
        ItemStack shield = shield(player);
        if (shield.isEmpty()) return 0;
        int duration = OWN_DURATIONS.getOrDefault(player.getCooldowns().getCooldownGroup(shield), 0);
        return player.getCooldowns().getCooldownPercent(shield, partialTick) * duration / 20f;
    }

    public static boolean holdsShield(Player player) {
        return !shield(player).isEmpty();
    }

    private static ItemStack shield(Player player) {
        if (player.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS)) return player.getOffhandItem();
        if (player.getMainHandItem().has(DataComponents.BLOCKS_ATTACKS)) return player.getMainHandItem();
        return ItemStack.EMPTY;
    }

    private static boolean isBlocking(Player player) {
        return player.isUsingItem() && player.getUseItem().has(DataComponents.BLOCKS_ATTACKS);
    }
}
