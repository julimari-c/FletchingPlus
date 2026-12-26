package com.julimari.fletchingplus.mixin;

import com.julimari.fletchingplus.WealthyArrowExperience;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnderDragon.class)
public abstract class DragonWealthyExperienceMixin {

    @Unique
    private boolean fletchingplus$wealthyDragonKill;

    // A flying dragon briefly restores one health when it enters the dying phase.
    @Unique
    private static boolean fletchingplus$isDying(EnderDragon dragon) {
        return dragon.getHealth() <= 0.0F
                || dragon.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.DYING;
    }

    @WrapMethod(method = "reallyHurt")
    private void fletchingplus$recordWealthyDragonKill(ServerLevel level, DamageSource source,
                                                      float amount, Operation<Void> original) {
        EnderDragon dragon = (EnderDragon) (Object) this;
        boolean wasDying = fletchingplus$isDying(dragon);
        original.call(level, source, amount);
        if (!wasDying && fletchingplus$isDying(dragon)) {
            fletchingplus$wealthyDragonKill = WealthyArrowExperience.isWealthyKill(source.getEntity(), source);
        }
    }

    // The dragon awards XP in several batches during its death animation.
    @ModifyArg(
            method = "tickDeath",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"),
            index = 2,
            require = 2
    )
    private int fletchingplus$increaseDragonExperience(int experience) {
        return fletchingplus$wealthyDragonKill
                ? WealthyArrowExperience.multiply(experience, ((EnderDragon) (Object) this).getRandom())
                : experience;
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void fletchingplus$saveWealthyDragonKill(ValueOutput output, CallbackInfo ci) {
        if (fletchingplus$wealthyDragonKill) {
            output.putBoolean("fletching_wealthy_dragon_kill", true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void fletchingplus$loadWealthyDragonKill(ValueInput input, CallbackInfo ci) {
        fletchingplus$wealthyDragonKill = input.getBooleanOr("fletching_wealthy_dragon_kill", false);
    }
}
