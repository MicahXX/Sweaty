package me.micahcode.sweaty;

import me.micahcode.sweaty.hud.NoRisk;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.stream.Stream;

public enum OtherMods {
    SHIELD_STATUS("shieldstatus"),
    EFFECT_TIMERS("statuseffecttimer", "guieffecttimer") {
        @Override
        public boolean isInstalled() {
            return super.isInstalled() || NoRisk.INSTALLED;
        }

        @Override
        public boolean goesFirst() {
            return super.goesFirst() || SweatyConfig.OTHER_MODS_FIRST.pending() && NoRisk.showsEffectTimes();
        }
    },
    FOOD_INFO("appleskin"),
    ARMOR_HUD("ukus-armor-hud", "armor_hud", "armor"),
    CROSSHAIR("dynamiccrosshair"),
    HITBOXES("combat-hitboxes", "customhitboxes", "polyhitbox", "hitboxplus");

    private final @Nullable String installed;

    OtherMods(String... ids) {
        installed = Stream.of(ids).map(Platform::modName).flatMap(Optional::stream).findFirst().orElse(null);
    }

    public boolean isInstalled() {
        return installed != null;
    }

    public boolean goesFirst() {
        return installed != null && SweatyConfig.OTHER_MODS_FIRST.pending();
    }

    public Component reason() {
        return Component.translatable("sweaty.otherMod", installed == null ? "NoRisk Client" : installed);
    }
}
