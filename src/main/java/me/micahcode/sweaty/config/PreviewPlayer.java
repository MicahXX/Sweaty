package me.micahcode.sweaty.config;

import me.micahcode.sweaty.Colors;
import me.micahcode.sweaty.shield.ShieldTint;
import me.micahcode.soloconfiglib.api.gui.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.UUID;

final class PreviewPlayer {
    private static final UUID ENEMY_SKIN = new UUID(0, 5);
    private static final float HEIGHT = 1.8f;
    private static final float HALF_WIDTH = 0.3f;
    private static final float EYES = 1.62f;
    private static final int HURT = 0xFFFF7070;

    private final boolean enemy;
    private final int centerX;
    private final int feet;
    private final float blockSize;
    private float turn;
    private float walked;
    private boolean hurt;
    private float shieldCooldown = -1;

    PreviewPlayer(boolean enemy, int centerX, int feet, int height) {
        this.enemy = enemy;
        this.centerX = centerX;
        this.feet = feet;
        this.blockSize = height / HEIGHT;
    }

    /** 0 looks at you, 90 to the right. */
    PreviewPlayer turned(float degrees) {
        turn = degrees;
        return this;
    }

    PreviewPlayer walking(long millis) {
        walked = millis / 70f;
        return this;
    }

    PreviewPlayer hurt(boolean isHurt) {
        hurt = isHurt;
        return this;
    }

    PreviewPlayer blocking(float cooldown) {
        shieldCooldown = cooldown;
        return this;
    }

    void draw(Draw d) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) {
            drawFlat(d);
            return;
        }
        if (!(minecraft.getEntityRenderDispatcher().extractEntity(minecraft.player, 1) instanceof AvatarRenderState state)) return;
        stand(state);
        if (enemy) dress(state);
        int reach = Math.round(blockSize * HEIGHT);
        int middle = Math.round(feet - blockSize * HEIGHT / 2);
        Vector3f center = new Vector3f(0, HEIGHT / 2, 0);
        d.graphics().submitEntityRenderState(state, blockSize, center, view(), null, centerX - reach, middle - reach, centerX + reach, middle + reach);
    }

    private void stand(AvatarRenderState state) {
        state.lightCoords = LightTexture.FULL_BRIGHT;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;
        state.scoreText = null;
        state.displayFireAnimation = false;
        state.isInvisible = false;
        state.isInvisibleToPlayer = false;
        state.isSpectator = false;
        state.isCrouching = false;
        state.isFallFlying = false;
        state.isVisuallySwimming = false;
        state.isAutoSpinAttack = false;
        state.isPassenger = false;
        state.isUsingItem = false;
        state.swimAmount = 0;
        //? if <26.3 {
        state.attackTime = 0;
        //?} else {
        /*state.currentSwing = null;
        state.swingAnimation = 0;
        *///?}
        state.deathTime = 0;
        state.arrowCount = 0;
        state.stingerCount = 0;
        state.bedOrientation = null;
        state.pose = Pose.STANDING;
        state.scale = 1;
        state.boundingBoxHeight = HEIGHT;
        state.bodyRot = 180 - turn;
        state.yRot = 0;
        state.xRot = 0;
        state.walkAnimationPos = walked;
        state.walkAnimationSpeed = walked == 0 ? 0 : 0.7f;
        state.hasRedOverlay = hurt;
    }

    private void dress(AvatarRenderState state) {
        state.skin = DefaultPlayerSkin.get(ENEMY_SKIN);
        state.showCape = false;
        state.wornHeadType = null;
        state.headItem.clear();
        state.headEquipment = ItemStack.EMPTY;
        state.chestEquipment = new ItemStack(Items.DIAMOND_CHESTPLATE);
        state.legsEquipment = new ItemStack(Items.DIAMOND_LEGGINGS);
        state.feetEquipment = new ItemStack(Items.DIAMOND_BOOTS);
        state.rightHandItemStack = hold(state.rightHandItemState, Items.DIAMOND_SWORD, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND);
        state.rightArmPose = HumanoidModel.ArmPose.ITEM;
        if (shieldCooldown < 0) {
            state.leftHandItemState.clear();
            state.leftHandItemStack = ItemStack.EMPTY;
            state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
            return;
        }
        state.leftHandItemStack = hold(state.leftHandItemState, Items.SHIELD, ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
        state.leftArmPose = shieldCooldown == 0 ? HumanoidModel.ArmPose.BLOCK : HumanoidModel.ArmPose.ITEM;
        ShieldTint.setPreview(state, shieldCooldown);
    }

    private static ItemStack hold(ItemStackRenderState hand, Item item, ItemDisplayContext context) {
        ItemStack stack = new ItemStack(item);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getItemModelResolver().updateForTopItem(hand, stack, context, minecraft.level, null, 0);
        return stack;
    }

    private void drawFlat(Draw d) {
        PlayerSkin skin = DefaultPlayerSkin.get(enemy ? ENEMY_SKIN : new UUID(0, 0));
        Identifier texture = skin.body().texturePath();
        int arm = skin.model() == PlayerModelType.SLIM ? 3 : 4;
        float pixel = blockSize * HEIGHT / 32;
        var pose = d.graphics().pose();
        pose.pushMatrix();
        pose.translate(centerX, feet - 32 * pixel);
        pose.scale(pixel, pixel);
        part(d, texture, -4, 8, 20, 20, 8, 12);
        part(d, texture, -4 - arm, 8, 44, 20, arm, 12);
        part(d, texture, 4, 8, 36, 52, arm, 12);
        part(d, texture, -4, 20, 4, 20, 4, 12);
        part(d, texture, 0, 20, 20, 52, 4, 12);
        part(d, texture, -4, 0, 8, 8, 8, 8);
        part(d, texture, -4, 0, 40, 8, 8, 8);
        pose.popMatrix();
        if (shieldCooldown < 0) return;
        int shield = Math.round(18 * pixel);
        Previews.plate(d, Math.round(centerX + 6 * pixel), Math.round(feet - 25 * pixel), shield, 1, false, shieldCooldown);
    }

    private void part(Draw d, Identifier texture, int x, int y, int u, int v, int width, int height) {
        d.graphics().blit(RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, 64, 64, hurt ? HURT : Colors.WHITE);
    }

    private static Quaternionf view() {
        return new Quaternionf().rotateZ((float) Math.PI).rotateX((float) Math.toRadians(-12)).rotateY((float) Math.toRadians(28));
    }

    /** The edges behind the player go first, so call this before and after draw. */
    void hitbox(Draw d, boolean front, int color, float lineWidth, int fill) {
        float[] x = {-HALF_WIDTH, HALF_WIDTH};
        float[] y = {0, HEIGHT};
        Vector3f[] corners = new Vector3f[8];
        int farthest = 0;
        for (int i = 0; i < 8; i++) {
            corners[i] = onScreen(x[i & 1], y[i >> 1 & 1], x[i >> 2 & 1]);
            if (corners[i].z > corners[farthest].z) farthest = i;
        }
        for (int axis = 1; axis <= 4; axis <<= 1) {
            if (front && fill != 0) {
                int nearest = farthest ^ 7;
                int other = axis == 4 ? 1 : axis << 1;
                parallelogram(d, corners[nearest], corners[nearest ^ axis], corners[nearest ^ other], fill);
            }
            for (int i = 0; i < 8; i++) {
                boolean behind = i == farthest || (i ^ axis) == farthest;
                if ((i & axis) == 0 && behind != front) line(d, corners[i], corners[i ^ axis], lineWidth, color);
            }
        }
    }

    void eyeLine(Draw d, float lineWidth, int color) {
        Vector3f[] corners = {onScreen(-HALF_WIDTH, EYES, -HALF_WIDTH), onScreen(HALF_WIDTH, EYES, -HALF_WIDTH),
                onScreen(HALF_WIDTH, EYES, HALF_WIDTH), onScreen(-HALF_WIDTH, EYES, HALF_WIDTH)};
        int farthest = 0;
        for (int i = 0; i < 4; i++) if (corners[i].z > corners[farthest].z) farthest = i;
        line(d, corners[(farthest + 1) % 4], corners[(farthest + 2) % 4], lineWidth, color);
        line(d, corners[(farthest + 2) % 4], corners[(farthest + 3) % 4], lineWidth, color);
    }

    void lookArrow(Draw d, float lineWidth, int color) {
        Vector3f tip = onScreen(0, EYES, -1.6f);
        line(d, onScreen(0, EYES, 0), tip, lineWidth, color);
        line(d, tip, onScreen(0, EYES + 0.15f, -1.35f), lineWidth, color);
        line(d, tip, onScreen(0, EYES - 0.15f, -1.35f), lineWidth, color);
    }

    private Vector3f onScreen(float x, float y, float z) {
        Vector3f point = view().transform(new Vector3f(x, y, z)).add(0, HEIGHT / 2, 0).mul(blockSize);
        return point.add(centerX, feet - blockSize * HEIGHT / 2, 0);
    }

    private static void line(Draw d, Vector3f from, Vector3f to, float width, int color) {
        float x = to.x - from.x;
        float y = to.y - from.y;
        float length = (float) Math.sqrt(x * x + y * y);
        if (length == 0) return;
        float sideX = -y / length * width;
        float sideY = x / length * width;
        fill(d, new Matrix3x2f(x, y, sideX, sideY, from.x - sideX / 2, from.y - sideY / 2), color);
    }

    private static void parallelogram(Draw d, Vector3f corner, Vector3f a, Vector3f b, int color) {
        fill(d, new Matrix3x2f(a.x - corner.x, a.y - corner.y, b.x - corner.x, b.y - corner.y, corner.x, corner.y), color);
    }

    private static void fill(Draw d, Matrix3x2f shape, int color) {
        d.graphics().pose().pushMatrix();
        d.graphics().pose().mul(shape);
        d.graphics().fill(0, 0, 1, 1, color);
        d.graphics().pose().popMatrix();
    }
}
