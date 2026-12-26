package com.julimari.fletchingplus;

import com.julimari.fletchingplus.FletchingMenu.ArrowEnchantment;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

public final class ArrowDisenchanting {

    private ArrowDisenchanting() {}

    private static boolean isArrowEnchantment(Holder<Enchantment> enchantment) {
        for (ArrowEnchantment choice : ArrowEnchantment.values()) {
            if (enchantment.is(choice.key())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isFletchingArrow(ItemStack stack) {
        if (stack.isEmpty() || (!stack.is(Items.ARROW) && !stack.is(Items.TIPPED_ARROW))) {
            return false;
        }
        var enchantments = stack.get(DataComponents.ENCHANTMENTS);
        return enchantments != null && enchantments.keySet().stream()
                .anyMatch(ArrowDisenchanting::isArrowEnchantment);
    }

    // The grindstone consumes both input slots when its result is taken.
    // Allow precisely one stack per transaction, with no other item present.
    public static ItemStack result(ItemStack first, ItemStack second) {
        if (!first.isEmpty() && !second.isEmpty()) {
            return ItemStack.EMPTY;
        }

        ItemStack input = first.isEmpty() ? second : first;
        if (!isFletchingArrow(input) || input.getCount() > 64
                || input.getCount() > input.getMaxStackSize()) {
            return ItemStack.EMPTY;
        }

        ItemStack output = input.copy();
        var enchantments = input.get(DataComponents.ENCHANTMENTS);
        boolean infused = enchantments != null && enchantments.keySet().stream()
                .anyMatch(holder -> holder.is(ArrowEnchantment.INFUSED.key()));

        // Only an additional infusion stores a primary potion. Restore the
        // original payload exactly, including its type, duration and potency.
        // Naturally brewed multi-effect potions do not have this component.
        var primary = input.get(Fletching.PRIMARY_POTION);
        if (infused && input.is(Items.TIPPED_ARROW) && primary != null) {
            output.set(DataComponents.POTION_CONTENTS, primary);
        }
        output.remove(Fletching.PRIMARY_POTION);

        // Preserve unrelated enchantments if another mod put them on an arrow.
        // Using the component API also preserves other stack properties.
        EnchantmentHelper.updateEnchantments(output,
                mutable -> mutable.removeIf(ArrowDisenchanting::isArrowEnchantment));
        return output;
    }
}
