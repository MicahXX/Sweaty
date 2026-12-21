package me.micahcode.sweaty.hud;

import me.micahcode.sweaty.OtherMods;
import me.micahcode.sweaty.SweatyConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

/** Plays each time a worn piece in the warning range loses durability, not when one that is already low is put on. */
public final class LowArmorSound {
    public enum Sound {
        ARMOR(Holder.direct(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("sweaty", "low_armor"))), 1.0f),
        BELL(SoundEvents.NOTE_BLOCK_BELL, 1.0f), CHIME(SoundEvents.NOTE_BLOCK_CHIME, 1.0f), PLING(SoundEvents.NOTE_BLOCK_PLING, 1.2f),
        XYLOPHONE(SoundEvents.NOTE_BLOCK_XYLOPHONE, 1.0f), BASS(SoundEvents.NOTE_BLOCK_BASS, 0.8f), BREAK(SoundEvents.ITEM_BREAK, 0.8f);

        private final Holder<SoundEvent> sound;
        private final float pitch;

        Sound(Holder<SoundEvent> sound, float pitch) {
            this.sound = sound;
            this.pitch = pitch;
        }
    }

    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final Map<EquipmentSlot, ItemStack> LAST = new EnumMap<>(EquipmentSlot.class);

    private LowArmorSound() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            LAST.clear();
            return;
        }
        boolean play = false;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack now = player.getItemBySlot(slot);
            ItemStack before = LAST.put(slot, now.copy());
            if (before != null && ItemStack.isSameItem(before, now) && isLow(now)
                    && now.getDamageValue() > before.getDamageValue() && !isFlyingWith(player, now)) play = true;
        }
        if (play && SweatyConfig.ARMOR_SOUND.get() && !OtherMods.ARMOR_HUD.goesFirst()) play();
    }

    public static void play() {
        Sound sound = SweatyConfig.ARMOR_SOUND_TYPE.pending();
        //? if >=26.4 {
        /*Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound.sound, sound.pitch, 1.0f));
        *///?} else
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound.sound.value(), sound.pitch, 1.0f));
    }

    /** An elytra loses durability every second of flight, without a hit. */
    private static boolean isFlyingWith(LocalPlayer player, ItemStack stack) {
        return player.isFallFlying() && stack.has(DataComponents.GLIDER);
    }

    private static boolean isLow(ItemStack stack) {
        if (!stack.isDamageableItem()) return false;
        int left = stack.getMaxDamage() - stack.getDamageValue();
        return Math.max(1, Math.round(left * 100f / stack.getMaxDamage())) <= SweatyConfig.ARMOR_WARN.get();
    }
}
