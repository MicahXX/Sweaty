package me.micahcode.sweaty.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.micahcode.sweaty.SweatyConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import org.joml.Quaternionf;

public final class HandItems {
    private HandItems() {
    }

    public static void transform(Player player, InteractionHand hand, ItemStack stack, PoseStack pose) {
        HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        if (stack.getItem() instanceof ShieldItem) shield(player.isUsingItem() && player.getUsedItemHand() == hand, side, pose);
        else if (stack.is(Items.TOTEM_OF_UNDYING)) totem(side, pose);
    }

    /** Vanilla shows the totem from the side. That's hard to read when it's small, so a smaller one turns to the front. */
    private static void totem(int side, PoseStack pose) {
        float size = SweatyConfig.TOTEM_SIZE.pending().floatValue();
        float front = Math.min(1, (1 - size) / 0.35f);
        Quaternionf facing = new Quaternionf().rotateY((float) Math.toRadians(side * -22)).rotateZ((float) Math.toRadians(side * -25))
                .rotateY((float) Math.toRadians(side * 90));
        Quaternionf turn = new Quaternionf().slerp(facing, front);
        pose.translate(side * 0.02f * front, 0.05f * front + SweatyConfig.TOTEM_HEIGHT.pending() / 100f, 0);
        around(pose, side * 0.07f, 0.2f, 0.07f, () -> {
            //? if <26.3
            pose.mulPose(turn);
            //? if >=26.3
            /*pose.rotate(turn);*/
            pose.scale(size, size, size);
        });
    }

    private static void shield(boolean blocking, int side, PoseStack pose) {
        float size = SweatyConfig.SHIELD_SIZE.pending().floatValue();
        float turn = side * SweatyConfig.SHIELD_SIDE.pending();
        int height = blocking ? SweatyConfig.SHIELD_BLOCK_HEIGHT.pending() : SweatyConfig.SHIELD_HEIGHT.pending();
        pose.translate(0, height / 100f, 0);
        // above the middle of the shield model, so a small shield doesn't sink out of view
        around(pose, blocking ? side * -0.31f : 0, 0.1f, blocking ? -0.06f : 0, () -> {
            //? if <26.3
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            //? if >=26.3
            /*pose.rotateDegrees(Axis.YP, turn);*/
            pose.scale(size, size, size);
        });
    }

    private static void around(PoseStack pose, float x, float y, float z, Runnable change) {
        pose.translate(x, y, z);
        change.run();
        pose.translate(-x, -y, -z);
    }
}
