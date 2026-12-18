package me.micahcode.basicpvp;

import me.micahcode.basicpvp.hud.NoRisk;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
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
            return super.goesFirst() || BasicPvPConfig.OTHER_MODS_FIRST.pending() && NoRisk.showsEffectTimes();
        }
    },
    FOOD_INFO("appleskin"),
    ARMOR_HUD("ukus-armor-hud", "armor_hud", "armor"),
    CROSSHAIR("dynamiccrosshair"),
    HITBOXES("combat-hitboxes", "customhitboxes", "polyhitbox", "hitboxplus");

    private final @Nullable String installed;

    OtherMods(String... ids) {
        installed = Stream.of(ids).map(FabricLoader.getInstance()::getModContainer).flatMap(Optional::stream)
                .map(ModContainer::getMetadata).map(mod -> mod.getName()).findFirst().orElse(null);
    }

    public boolean isInstalled() {
        return installed != null;
    }

    public boolean goesFirst() {
        return installed != null && BasicPvPConfig.OTHER_MODS_FIRST.pending();
    }

    public Component reason() {
        return Component.translatable("basicpvp.otherMod", installed == null ? "NoRisk Client" : installed);
    }
}
