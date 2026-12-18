package me.micahcode.basicpvp.hud;

import me.micahcode.soloconfiglib.api.gui.Rect;
import me.micahcode.soloconfiglib.api.option.BooleanOption;
import me.micahcode.soloconfiglib.api.option.NumberOption;
import net.minecraft.client.AttackIndicatorStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;

/**
 * x and y go from 0 to 1, so a HUD keeps its side of the screen in every window size. With leftOfHotbar it sits next to the
 * hotbar until the player moves it.
 */
public record Place(BooleanOption enabled, NumberOption<Double> scale, NumberOption<Double> x, NumberOption<Double> y,
                    @Nullable BooleanSupplier leftOfHotbar) {
    private static final int HOTBAR_HALF = 91;
    private static final int OFFHAND_SLOT = 29;
    private static final int ATTACK_INDICATOR = 22;
    private static final int GAP = 4;
    private static final int ABOVE_HEARTS = 52;

    Rect bounds(int screenWidth, int screenHeight, int width, int height) {
        if (isAtHotbar()) return besideHotbar(screenWidth, screenHeight, width, height);
        int left = (int) Math.round(x.pending() * (screenWidth - width));
        int top = (int) Math.round(y.pending() * (screenHeight - height));
        return new Rect(left, top, width, height);
    }

    private Rect besideHotbar(int screenWidth, int screenHeight, int width, int height) {
        boolean left = leftOfHotbar.getAsBoolean();
        int room = screenWidth / 2 - HOTBAR_HALF - gap(left);
        int top = screenHeight - height;
        if (width > room) return new Rect(left ? 0 : screenWidth - width, top - ABOVE_HEARTS, width, height);
        return new Rect(left ? room - width : screenWidth - room, top, width, height);
    }

    private static int gap(boolean left) {
        Minecraft minecraft = Minecraft.getInstance();
        HumanoidArm mainArm = minecraft.player == null ? HumanoidArm.RIGHT : minecraft.player.getMainArm();
        if (left == (mainArm == HumanoidArm.RIGHT)) return OFFHAND_SLOT + GAP;
        return minecraft.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR ? ATTACK_INDICATOR + GAP : GAP;
    }

    private boolean isAtHotbar() {
        return leftOfHotbar != null && x.pending().equals(x.defaultValue()) && y.pending().equals(y.defaultValue());
    }

    boolean isOnRightSide() {
        return isAtHotbar() ? !leftOfHotbar.getAsBoolean() : x.pending() > 0.5;
    }

    public void move(double newX, double newY) {
        x.set(Math.clamp(newX, 0, 1));
        y.set(Math.clamp(newY, 0, 1));
    }

    public void resize(double change) {
        scale.set(scale.get() + change);
    }

    public void reset() {
        x.set(x.defaultValue());
        y.set(y.defaultValue());
        scale.set(scale.defaultValue());
    }

    /** Saves edits from the settings screen, so they don't come back over the ones made while moving. */
    void keepEdits() {
        x.set(x.pending());
        y.set(y.pending());
        scale.set(scale.pending());
    }
}
