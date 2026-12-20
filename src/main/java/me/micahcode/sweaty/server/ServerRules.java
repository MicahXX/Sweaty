package me.micahcode.sweaty.server;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

import java.util.EnumSet;
import java.util.Set;

/** What a server can turn off. Only things that tell you more about other players than vanilla does. */
public enum ServerRules {
    OTHER_SHIELDS("other-player-shields"),
    REACH("reach-indicator"),
    HITBOXES("hitboxes"),
    DAMAGE("damage-numbers"),
    RECAP("fight-recap"),
    ENEMY_POPS("enemy-totem-pops");

    private static final SystemToast.SystemToastId NOTICE = new SystemToast.SystemToastId();
    private static Set<ServerRules> blocked = EnumSet.noneOf(ServerRules.class);

    public final String id;

    ServerRules(String id) {
        this.id = id;
    }

    public boolean isBlocked() {
        return blocked.contains(this) && Minecraft.getInstance().getConnection() != null;
    }

    static void block(Set<ServerRules> rules) {
        boolean isNew = !blocked.containsAll(rules);
        blocked = rules;
        if (!isNew) return;
        Minecraft minecraft = Minecraft.getInstance();
        Component names = ComponentUtils.formatList(rules, Component.literal(", "), rule -> Component.translatable("sweaty.server." + rule.id));
        SystemToast.forceHide(minecraft.getToastManager(), NOTICE);
        Component title = Component.translatable("sweaty.server.title");
        //? if <26.2
        minecraft.getToastManager().addToast(SystemToast.multiline(minecraft, NOTICE, title, names));
        //? if >=26.2
        /*minecraft.gui.toastManager().addToast(new SystemToast(NOTICE, title, names));*/
    }
}
