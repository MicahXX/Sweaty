package me.micahcode.basicpvp.combat;

import me.micahcode.basicpvp.BasicPvPConfig;
import me.micahcode.basicpvp.BasicPvPConfig.HitboxShow;
import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.OtherMods;
import me.micahcode.basicpvp.server.ServerRules;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class Hitboxes {
    private static final int EYES = 0xFFFF0000;
    private static final int LOOK = 0xFF0000FF;

    private Hitboxes() {
    }

    public static boolean replacesVanilla() {
        return BasicPvPConfig.HITBOXES.get() && !OtherMods.HITBOXES.goesFirst() && !ServerRules.HITBOXES.isBlocked();
    }

    /** For the always on setting, with F3 + B vanilla goes through the entities itself. */
    public static void drawAll(Frustum frustum, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!replacesVanilla() || BasicPvPConfig.HITBOX_SHOW.get() != HitboxShow.ALWAYS || minecraft.level == null) return;
        // servers can turn debug hitboxes off with reduced debug info
        if (minecraft.showOnlyReducedInfo() || minecraft.debugEntries.isCurrentlyEnabled(DebugScreenEntries.ENTITY_HITBOXES)) return;
        for (Entity entity : minecraft.level.entitiesForRendering()) {
            boolean self = entity == minecraft.getCameraEntity() && minecraft.options.getCameraType() == CameraType.FIRST_PERSON;
            if (!self && !entity.isInvisible() && frustum.isVisible(entity.getBoundingBox())) draw(entity, partialTick);
        }
    }

    public static void draw(Entity entity, float partialTick) {
        boolean shown = switch (BasicPvPConfig.HITBOX_ENTITIES.get()) {
            case PLAYERS -> entity instanceof Player;
            case FIGHTABLE -> CombatTarget.isFightable(entity);
            case ALL -> true;
        };
        if (!shown) return;

        Vec3 position = entity.getPosition(partialTick);
        AABB box = entity.getBoundingBox().move(position.subtract(entity.position()));
        float width = BasicPvPConfig.HITBOX_WIDTH.get().floatValue();
        int color = color(entity == CombatTarget.get(), entity instanceof LivingEntity living && living.hurtTime > 0);
        int fill = Math.round(BasicPvPConfig.HITBOX_FILL.get().floatValue() * 255) << 24 | color & 0xFFFFFF;
        Gizmos.cuboid(box, GizmoStyle.strokeAndFill(color, width, fill >>> 24 == 0 ? 0 : fill));

        double eyes = box.minY + entity.getEyeHeight();
        if (BasicPvPConfig.HITBOX_EYES.get() && entity instanceof LivingEntity) {
            Gizmos.cuboid(new AABB(box.minX, eyes - 0.01, box.minZ, box.maxX, eyes + 0.01, box.maxZ), GizmoStyle.stroke(EYES, width));
        }
        if (BasicPvPConfig.HITBOX_LOOK.get()) {
            Vec3 from = new Vec3(position.x, eyes, position.z);
            Gizmos.arrow(from, from.add(entity.getViewVector(partialTick).scale(2)), LOOK, width);
        }
    }

    public static int color(boolean target, boolean hurt) {
        if (hurt && BasicPvPConfig.HITBOX_HURT.pending()) return Colors.solid(BasicPvPConfig.HITBOX_HURT_COLOR.pending());
        if (target && BasicPvPConfig.HITBOX_TARGET.pending()) return Colors.solid(BasicPvPConfig.HITBOX_TARGET_COLOR.pending());
        return Colors.solid(BasicPvPConfig.HITBOX_COLOR.pending());
    }
}
