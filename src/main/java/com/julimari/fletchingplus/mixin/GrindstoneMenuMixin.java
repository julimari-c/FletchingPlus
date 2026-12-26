package com.julimari.fletchingplus.mixin;

import com.julimari.fletchingplus.ArrowDisenchanting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {

    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void fletchingplus$computeArrowResult(ItemStack first, ItemStack second,
                                             CallbackInfoReturnable<ItemStack> cir) {
        if (ArrowDisenchanting.isFletchingArrow(first)
                || ArrowDisenchanting.isFletchingArrow(second)) {
            cir.setReturnValue(ArrowDisenchanting.result(first, second));
        }
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void fletchingplus$guardArrowQuickMove(Player player, int index,
                                              CallbackInfoReturnable<ItemStack> cir) {
        if (index != GrindstoneMenu.RESULT_SLOT) {
            return;
        }

        GrindstoneMenu menu = (GrindstoneMenu) (Object) this;
        ItemStack first = menu.getSlot(GrindstoneMenu.INPUT_SLOT).getItem();
        ItemStack second = menu.getSlot(GrindstoneMenu.ADDITIONAL_SLOT).getItem();

        if (!ArrowDisenchanting.isFletchingArrow(first)
                && !ArrowDisenchanting.isFletchingArrow(second)) {
            return;
        }

        ItemStack result = menu.getSlot(GrindstoneMenu.RESULT_SLOT).getItem();
        ItemStack expected = ArrowDisenchanting.result(first, second);
        // Never allow a partial transfer: vanilla clears both grindstone inputs
        // after taking a result, even if only part of its stack was moved.
        if (expected.isEmpty() || !ItemStack.matches(result, expected)
                || !fletchingplus$canFitWholeStack(menu, result)) {
            cir.setReturnValue(ItemStack.EMPTY);
        }
    }

    @Unique
    private static boolean fletchingplus$canFitWholeStack(GrindstoneMenu menu, ItemStack stack) {
        int remaining = stack.getCount();

        // Vanilla's quick-move first merges identical stacks in the player's
        // 27 inventory and 9 hotbar slots, then tries an empty slot.
        for (int i = 3; i < 39; i++) {
            Slot target = menu.getSlot(i);
            ItemStack existing = target.getItem();
            if (stack.isStackable() && !existing.isEmpty()
                    && ItemStack.isSameItemSameComponents(existing, stack)) {
                remaining -= Math.max(0, target.getMaxStackSize(existing) - existing.getCount());
                if (remaining <= 0) {
                    return true;
                }
            }
        }

        // The entire remainder must fit in the first eligible empty slot.
        // This mirrors the vanilla transfer's reverse order and single-slot insertion.
        for (int i = 38; i >= 3; i--) {
            Slot target = menu.getSlot(i);
            if (target.getItem().isEmpty() && target.mayPlace(stack)) {
                return remaining <= target.getMaxStackSize(stack);
            }
        }
        return false;
    }
}
