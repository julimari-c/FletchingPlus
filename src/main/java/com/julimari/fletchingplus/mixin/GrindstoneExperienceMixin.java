package com.julimari.fletchingplus.mixin;

import com.julimari.fletchingplus.ArrowDisenchanting;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// This is the vanilla grindstone's output-slot class in Minecraft 26.3.
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
public abstract class GrindstoneExperienceMixin {

    @Inject(method = "getExperienceFromItem", at = @At("HEAD"), cancellable = true)
    private void fletchingplus$noArrowExperience(ItemStack input,
                                            CallbackInfoReturnable<Integer> cir) {
        if (ArrowDisenchanting.isFletchingArrow(input)) {
            cir.setReturnValue(0);
        }
    }
}
