package me.micahcode.basicpvp.hand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.micahcode.basicpvp.BasicPvPConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;

public final class HandItems {
    private HandItems() {
    }

    public static void transform(Player player, InteractionHand hand, ItemStack stack, PoseStack pose) {
        if (stack.getItem() instanceof ShieldItem) {
            HumanoidArm arm = hand == InteractionHand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
            shield(player.isUsingItem() && player.getUsedItemHand() == hand, arm == HumanoidArm.RIGHT ? 1 : -1, pose);
        } else if (stack.is(Items.TOTEM_OF_UNDYING)) {
            float size = BasicPvPConfig.TOTEM_SIZE.pending().floatValue();
            pose.translate(0, BasicPvPConfig.TOTEM_HEIGHT.pending() / 100f, 0);
            around(pose, 0.07f, 0.2f, 0.07f, () -> pose.scale(size, size, size));
        }
    }

    private static void shield(boolean blocking, int side, PoseStack pose) {
        float size = BasicPvPConfig.SHIELD_SIZE.pending().floatValue();
        float turn = side * BasicPvPConfig.SHIELD_SIDE.pending();
        int height = blocking ? BasicPvPConfig.SHIELD_BLOCK_HEIGHT.pending() : BasicPvPConfig.SHIELD_HEIGHT.pending();
        pose.translate(0, height / 100f, 0);
        // above the middle of the shield model, so a small shield doesn't sink out of view
        around(pose, blocking ? side * -0.31f : 0, 0.1f, blocking ? -0.06f : 0, () -> {
            pose.mulPose(Axis.YP.rotationDegrees(turn));
            pose.scale(size, size, size);
        });
    }

    private static void around(PoseStack pose, float x, float y, float z, Runnable change) {
        pose.translate(x, y, z);
        change.run();
        pose.translate(-x, -y, -z);
    }
}
