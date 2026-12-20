package me.micahcode.sweaty.combat;

import me.micahcode.sweaty.server.ServerRules;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.jetbrains.annotations.Nullable;

public final class CombatTarget {
    private static final float CHARGED = 0.9f;

    private CombatTarget() {
    }

    /** What a hit would land on right now. Never an invisible one, that would give them away. */
    public static @Nullable Entity get() {
        if (ServerRules.REACH.isBlocked()) return null;
        Minecraft minecraft = Minecraft.getInstance();
        Entity target = minecraft.crosshairPickEntity;
        if (minecraft.player == null || target == null || !isFightable(target) || !target.isAlive()) return null;
        //? if <26.1
        boolean inReach = minecraft.player.isWithinAttackRange(target.getBoundingBox(), 0);
        //? if >=26.1
        /*boolean inReach = minecraft.player.isWithinAttackRange(minecraft.player.getMainHandItem(), target.getBoundingBox(), 0);*/
        return inReach && !target.isInvisible() ? target : null;
    }

    public static boolean isFightable(Entity entity) {
        return entity instanceof LivingEntity || entity instanceof EndCrystal;
    }

    public static boolean isHitCharged() {
        var player = Minecraft.getInstance().player;
        return player != null && player.getAttackStrengthScale(0) > CHARGED;
    }
}
