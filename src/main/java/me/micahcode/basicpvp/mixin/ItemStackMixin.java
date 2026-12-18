package me.micahcode.basicpvp.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.micahcode.basicpvp.hud.FoodTooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(ItemStack.class)
abstract class ItemStackMixin {
    @ModifyReturnValue(method = "getTooltipLines", at = @At(value = "RETURN", ordinal = 1))
    private List<Component> basicpvp$foodTooltip(List<Component> lines) {
        return FoodTooltip.addTo((ItemStack) (Object) this, lines);
    }
}
