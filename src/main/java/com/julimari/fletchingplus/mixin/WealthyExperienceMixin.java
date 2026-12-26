package com.julimari.fletchingplus.mixin;

import com.julimari.fletchingplus.WealthyArrowExperience;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LivingEntity.class)
public abstract class WealthyExperienceMixin {

    @Unique
    private boolean fletchingplus$wealthyKillingBlow;

    // Keep the damage source available only while vanilla processes this XP drop.
    @WrapOperation(
            method = "dropAllDeathLoot",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;dropExperience(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V")
    )
    private void fletchingplus$trackWealthyKillingBlow(LivingEntity victim, ServerLevel level,
                                                       Entity killer, Operation<Void> original,
                                                       ServerLevel deathLevel, DamageSource source) {
        boolean previous = fletchingplus$wealthyKillingBlow;
        fletchingplus$wealthyKillingBlow = WealthyArrowExperience.isWealthyKill(killer, source);
        try {
            original.call(victim, level, killer);
        } finally {
            fletchingplus$wealthyKillingBlow = previous;
        }
    }

    // Modify the XP at the vanilla orb award, after eligibility checks.
    @ModifyArg(
            method = "dropExperience",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"),
            index = 2
    )
    private int fletchingplus$increaseWealthyExperience(int experience) {
        return fletchingplus$wealthyKillingBlow
                ? WealthyArrowExperience.multiply(experience, ((LivingEntity) (Object) this).getRandom())
                : experience;
    }
}
