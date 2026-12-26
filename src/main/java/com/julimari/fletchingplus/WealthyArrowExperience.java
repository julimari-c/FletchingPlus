package com.julimari.fletchingplus;

import com.julimari.fletchingplus.FletchingMenu.ArrowEnchantment;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.Arrow;

public final class WealthyArrowExperience {

    private WealthyArrowExperience() {}

    public static boolean isWealthyKill(Entity killer, DamageSource source) {
        if (!(killer instanceof ServerPlayer) || !(source.getDirectEntity() instanceof Arrow arrow)) {
            return false;
        }

        var enchantments = arrow.getPickupItemStackOrigin().get(DataComponents.ENCHANTMENTS);
        return enchantments != null && enchantments.keySet().stream()
                .anyMatch(holder -> holder.is(ArrowEnchantment.WEALTHY.key()));
    }

    public static int multiply(int experience, RandomSource random) {
        if (experience <= 0) {
            return experience;
        }

        long reward = experience + experience / 2L;
        if ((experience & 1) != 0 && random.nextBoolean()) {
            reward++;
        }
        return (int) Math.min(reward, Integer.MAX_VALUE);
    }
}
