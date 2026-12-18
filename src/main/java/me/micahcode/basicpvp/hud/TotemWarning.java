package me.micahcode.basicpvp.hud;

import me.micahcode.basicpvp.Colors;
import me.micahcode.basicpvp.fight.FightTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.item.Items;

public final class TotemWarning extends HudElement {
    private static final Component EMPTY_HAND = Component.translatable("basicpvp.totem.emptyHand");
    private static final Component LAST = Component.translatable("basicpvp.totem.last");
    private static final Component NONE = Component.translatable("basicpvp.totem.none");
    private static final long EMPTY_HAND_MS = 15_000;
    private static final long INFO_MS = 3_000;

    private Component text = LAST;

    public TotemWarning(Place place) {
        super("totemWarning", place);
    }

    @Override
    protected boolean prepare(boolean sample) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (sample) {
            text = EMPTY_HAND;
            return true;
        }
        if (player == null || !player.isAlive()) return false;
        long sincePop = Util.getMillis() - FightTracker.ownPopAt();
        if (FightTracker.ownPopAt() == 0 || sincePop > EMPTY_HAND_MS) return false;
        boolean held = player.getMainHandItem().is(Items.TOTEM_OF_UNDYING) || player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
        int count = HudElements.count(player, Items.TOTEM_OF_UNDYING);
        text = count == 0 ? NONE : held ? LAST : EMPTY_HAND;
        return count > 0 && !held || count <= 1 && sincePop < INFO_MS;
    }

    @Override
    protected int width() {
        return font().width(text);
    }

    @Override
    protected int height() {
        return 9;
    }

    @Override
    protected void paint(GuiGraphics graphics) {
        boolean bright = Util.getMillis() / 200 % 2 == 0;
        graphics.drawString(font(), text, 0, 0, bright ? Colors.RED : Colors.WHITE);
    }
}
