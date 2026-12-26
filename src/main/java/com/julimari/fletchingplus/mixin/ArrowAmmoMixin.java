package com.julimari.fletchingplus.mixin;

import com.julimari.fletchingplus.ArrowDisenchanting;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ProjectileWeaponItem.class)
public abstract class ArrowAmmoMixin {

    @WrapOperation(
            method = "useAmmo",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;processAmmoUse(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;I)I"
            )
    )
    private static int fletchingplus$consumeEnchantedArrows(
            ServerLevel level,
            ItemStack weapon,
            ItemStack ammunition,
            int amount,
            Operation<Integer> original
    ) {
        int consumption = original.call(
                level, weapon, ammunition, amount
        );

        if (consumption == 0
                && ArrowDisenchanting.isFletchingArrow(ammunition)) {

            var enchantments =
                    weapon.get(DataComponents.ENCHANTMENTS);

            if (enchantments != null
                    && enchantments.keySet().stream()
                    .anyMatch(holder -> holder.is(Enchantments.INFINITY))) {
                return amount;
            }
        }

        return consumption;
    }
}