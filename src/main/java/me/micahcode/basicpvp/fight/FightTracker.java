package me.micahcode.basicpvp.fight;

import me.micahcode.basicpvp.fight.Fight.Result;
import me.micahcode.basicpvp.hud.DamageHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Util;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Servers say who hit whom but not how hard, so the damage comes from how the health changes right after. */
public final class FightTracker {
    private static final long FIGHT_TIMEOUT_MS = 12_000;
    private static final int WATCH_TICKS = 6;
    private static final int POP_PAUSE_TICKS = 2;

    private static final Map<UUID, Fight> FIGHTS = new HashMap<>();
    private static final Map<UUID, Pops> POPS = new HashMap<>();
    private static final Map<LivingEntity, Watch> WATCHED = new HashMap<>();
    private static @Nullable ClientLevel level;
    private static @Nullable Fight recap;
    private static long recapAt;
    private static long ownPopAt;
    private static boolean dead;

    private record Pops(int count, long lastAt) {
    }

    private static final class Watch {
        private float health;
        private int ticksLeft = WATCH_TICKS;
        private int pause;
        private @Nullable Fight fight;
    }

    private FightTracker() {
    }

    public static void onDamage(@Nullable Entity entity, DamageSource source) {
        LocalPlayer self = Minecraft.getInstance().player;
        Entity attacker = source.getEntity();
        if (!(entity instanceof LivingEntity target) || self == null) return;
        boolean taken = target == self;
        if (!taken && attacker != self) return;

        Watch watch = WATCHED.computeIfAbsent(target, living -> {
            Watch started = new Watch();
            started.health = health(living);
            return started;
        });
        watch.ticksLeft = WATCH_TICKS;

        Entity other = taken ? attacker : target;
        if (other == self || !(other instanceof AbstractClientPlayer enemy)) return;
        Fight fight = FIGHTS.computeIfAbsent(enemy.getUUID(), uuid -> {
            HqTiers.tier(uuid);
            return Fight.with(enemy);
        });
        fight.lastHitAt = Util.getMillis();
        if (taken) fight.hitsTaken++;
        else fight.hits++;
        watch.fight = fight;
    }

    public static void onTotemPop(@Nullable Entity entity) {
        LocalPlayer self = Minecraft.getInstance().player;
        if (!(entity instanceof AbstractClientPlayer player) || self == null) return;
        POPS.put(player.getUUID(), new Pops(pops(player.getUUID()) + 1, Util.getMillis()));
        if (player == self) {
            ownPopAt = Util.getMillis();
            Fight current = current();
            if (current != null) current.pops++;
        } else if (FIGHTS.containsKey(player.getUUID())) {
            FIGHTS.get(player.getUUID()).enemyPops++;
        }
        Watch watch = WATCHED.get(player);
        if (watch == null) return;
        record(watch, watch.health, player == self);
        watch.pause = POP_PAUSE_TICKS;
    }

    public static void onDeath(@Nullable Entity entity) {
        LocalPlayer self = Minecraft.getInstance().player;
        if (self == null || !(entity instanceof AbstractClientPlayer player)) return;
        if (player == self) {
            lose();
            return;
        }
        POPS.remove(player.getUUID());
        Fight fight = FIGHTS.remove(player.getUUID());
        if (fight != null) end(fight, Result.WIN, health(self));
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer self = minecraft.player;
        if (minecraft.level != level) {
            level = minecraft.level;
            Fight current = current();
            if (current != null) end(current, Result.OPEN, 0);
            clear();
        }
        if (self == null) return;

        WATCHED.entrySet().removeIf(entry -> {
            watch(entry.getKey(), entry.getValue(), entry.getKey() == self);
            return --entry.getValue().ticksLeft <= 0;
        });

        if (self.isDeadOrDying()) {
            if (!dead) lose();
            dead = true;
            return;
        }
        dead = false;
        long now = Util.getMillis();
        for (Fight fight : new ArrayList<>(FIGHTS.values())) {
            if (now - fight.lastHitAt < FIGHT_TIMEOUT_MS) continue;
            FIGHTS.remove(fight.uuid());
            end(fight, Result.OPEN, 0);
        }
    }

    private static void watch(LivingEntity entity, Watch watch, boolean self) {
        float now = health(entity);
        if (watch.pause > 0) watch.pause--;
        else if (now < watch.health) record(watch, watch.health - now, self);
        watch.health = now;
    }

    private static void record(Watch watch, float amount, boolean taken) {
        DamageHud.add(amount, taken);
        if (watch.fight == null) return;
        if (taken) watch.fight.taken += amount;
        else watch.fight.dealt += amount;
    }

    private static void lose() {
        Fight current = current();
        if (current != null) {
            AbstractClientPlayer enemy = level == null ? null : level.players().stream()
                    .filter(player -> player.getUUID().equals(current.uuid())).findFirst().orElse(null);
            end(current, Result.LOSS, enemy == null ? 0 : health(enemy));
        }
        FIGHTS.clear();
        POPS.clear();
        ownPopAt = 0;
    }

    private static void clear() {
        FIGHTS.clear();
        POPS.clear();
        WATCHED.clear();
        ownPopAt = 0;
        dead = false;
    }

    private static void end(Fight fight, Result result, float healthLeft) {
        fight.result = result;
        fight.healthLeft = healthLeft;
        if (!fight.isWorthShowing()) return;
        recap = fight;
        recapAt = Util.getMillis();
    }

    private static float health(LivingEntity entity) {
        return Math.max(0, entity.getHealth()) + entity.getAbsorptionAmount();
    }

    public static @Nullable Fight current() {
        return FIGHTS.values().stream().max(Comparator.comparingLong(fight -> fight.lastHitAt)).orElse(null);
    }

    public static int pops(UUID player) {
        Pops pops = POPS.get(player);
        return pops == null ? 0 : pops.count;
    }

    public static long sincePop(UUID player) {
        Pops pops = POPS.get(player);
        return pops == null ? Long.MAX_VALUE : Util.getMillis() - pops.lastAt;
    }

    /** 0 if you haven't popped in this life. */
    public static long ownPopAt() {
        return ownPopAt;
    }

    public static @Nullable Fight lastFight() {
        return recap;
    }

    public static long recapAge() {
        return Util.getMillis() - recapAt;
    }

    public static @Nullable Fight recap(int seconds) {
        return Util.getMillis() - recapAt < seconds * 1000L ? recap : null;
    }
}
