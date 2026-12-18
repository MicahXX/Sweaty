package me.micahcode.basicpvp.fight;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.UUID;

public final class Fight {
    public enum Result { WIN, LOSS, OPEN }

    private final UUID uuid;
    private final String name;
    private final PlayerSkin skin;
    private final long startedAt = Util.getMillis();
    long lastHitAt = startedAt;
    int hits;
    int hitsTaken;
    float dealt;
    float taken;
    int pops;
    int enemyPops;
    float healthLeft;
    Result result = Result.OPEN;

    Fight(UUID uuid, String name, PlayerSkin skin) {
        this.uuid = uuid;
        this.name = name;
        this.skin = skin;
    }

    static Fight with(AbstractClientPlayer enemy) {
        return new Fight(enemy.getUUID(), enemy.getScoreboardName(), enemy.getSkin());
    }

    public static Fight sample() {
        UUID uuid = new UUID(0, 5);
        Fight fight = new Fight(uuid, "Enemy", DefaultPlayerSkin.get(uuid));
        fight.lastHitAt = fight.startedAt + 42_000;
        fight.hits = 18;
        fight.hitsTaken = 13;
        fight.dealt = 61;
        fight.taken = 43;
        fight.pops = 1;
        fight.enemyPops = 2;
        fight.healthLeft = 9;
        fight.result = Result.WIN;
        return fight;
    }

    boolean isWorthShowing() {
        return result != Result.OPEN || hits + hitsTaken >= 4;
    }

    public UUID uuid() {
        return uuid;
    }

    public String name() {
        return name;
    }

    public PlayerSkin skin() {
        return skin;
    }

    public int seconds() {
        return (int) ((lastHitAt - startedAt) / 1000);
    }

    public int hits() {
        return hits;
    }

    public int hitsTaken() {
        return hitsTaken;
    }

    public float dealt() {
        return dealt;
    }

    public float taken() {
        return taken;
    }

    public int pops() {
        return pops;
    }

    public int enemyPops() {
        return enemyPops;
    }

    /** Health the winner had left. */
    public float healthLeft() {
        return healthLeft;
    }

    public Result result() {
        return result;
    }
}
