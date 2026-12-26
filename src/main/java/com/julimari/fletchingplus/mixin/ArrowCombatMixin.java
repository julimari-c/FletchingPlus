package com.julimari.fletchingplus.mixin;

import com.julimari.fletchingplus.FletchingMenu.ArrowEnchantment;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractArrow.class)
public abstract class ArrowCombatMixin extends Projectile {

    @Unique
    private static final int FLETCHINGPLUS_AERODYNAMIC_LIMIT = 200;

    @Unique
    private static final EntityDataAccessor<Boolean> FLETCHINGPLUS_AERODYNAMIC_FLIGHT =
            SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private int fletchingplus$aerodynamicTicks;

    protected ArrowCombatMixin(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    // One attempt per projectile, including across chunk unloads and saves.
    @Unique
    private boolean fletchingplus$reclamationAttempted;

    // Read the actual ammunition, not the bow or crossbow used to fire it.
    // Only the server decides whether a Fletching+ combat effect applies.
    @Unique
    private boolean fletchingplus$hasArrowEnchantment(ArrowEnchantment enchantment) {
        AbstractArrow projectile = (AbstractArrow) (Object) this;
        if (!(projectile instanceof Arrow) || !(projectile.level() instanceof ServerLevel)) {
            return false;
        }

        var enchantments = projectile.getPickupItemStackOrigin()
                .get(DataComponents.ENCHANTMENTS);
        return enchantments != null && enchantments.keySet().stream()
                .anyMatch(holder -> holder.is(enchantment.key()));
    }

    // Expose the vanilla setter within the mixin; keep its synchronized
    // projectile state and collision logic instead of implementing our own.
    @Shadow
    private void setPierceLevel(byte level) {
        throw new AssertionError("Mixin shadow");
    }

    // Both bows and crossbows launch through AbstractArrow.shoot.
    // A level of two allows three total targets. Preserve any higher
    // existing piercing level from the weapon, rather than adding levels.
    @Inject(method = "shoot(DDDFF)V", at = @At("TAIL"))
    private void fletchingplus$applyPiercing(double xd, double yd, double zd,
                                             float power, float uncertainty,
                                             CallbackInfo ci) {
        if (!fletchingplus$hasArrowEnchantment(ArrowEnchantment.PIERCING)) {
            return;
        }

        AbstractArrow projectile = (AbstractArrow) (Object) this;
        if (projectile.getPierceLevel() < 2) {
            setPierceLevel((byte) 2);
        }
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void fletchingplus$defineAerodynamicData(SynchedEntityData.Builder builder,
                                                     CallbackInfo ci) {
        builder.define(FLETCHINGPLUS_AERODYNAMIC_FLIGHT, false);
    }

    @Unique
    private boolean fletchingplus$isAerodynamicFlight() {
        return getEntityData().get(FLETCHINGPLUS_AERODYNAMIC_FLIGHT);
    }

    // Preserve the weapon's launch speed and its deliberate shot direction.
    // The center shot follows aim; Multishot keeps its fixed side angles.
    @Override
    public Vec3 getMovementToShoot(double x, double y, double z, float power, float uncertainty) {
        if (fletchingplus$hasArrowEnchantment(ArrowEnchantment.AERODYNAMIC)) {
            return new Vec3(x, y, z).normalize().scale(power);
        }
        return super.getMovementToShoot(x, y, z, power, uncertainty);
    }

    // Bows normally add the shooter's movement after aiming the projectile.
    // Omit that addition so walking, sprinting and falling do not skew the shot.
    @Override
    public void shootFromRotation(Entity shooter, float pitch, float yaw, float pitchOffset,
                                  float power, float uncertainty) {
        if (fletchingplus$hasArrowEnchantment(ArrowEnchantment.AERODYNAMIC)) {
            Vec3 direction = Vec3.directionFromRotation(pitch + pitchOffset, yaw);
            shoot(direction.x, direction.y, direction.z, power, 0.0F);
            return;
        }
        super.shootFromRotation(shooter, pitch, yaw, pitchOffset, power, uncertainty);
    }

    @Inject(method = "shoot(DDDFF)V", at = @At("TAIL"))
    private void fletchingplus$beginAerodynamicFlight(CallbackInfo ci) {
        if (!fletchingplus$hasArrowEnchantment(ArrowEnchantment.AERODYNAMIC)) {
            return;
        }
        if (getOwner() instanceof Player player) {
            setPos(player.getEyePosition());
        }
        fletchingplus$aerodynamicTicks = 0;
        getEntityData().set(FLETCHINGPLUS_AERODYNAMIC_FLIGHT, true);
    }

    @ModifyReturnValue(method = {"getAirDrag", "getWaterInertia"},
            at = @At("RETURN"), require = 2)
    private float fletchingplus$aerodynamicInertia(float inertia) {
        return fletchingplus$isAerodynamicFlight() ? 1.0F : inertia;
    }

    @ModifyReturnValue(method = "getDefaultGravity", at = @At("RETURN"))
    private double fletchingplus$aerodynamicGravity(double gravity) {
        return fletchingplus$isAerodynamicFlight() ? 0.0 : gravity;
    }

    @ModifyReturnValue(method = "isPushedByFluid", at = @At("RETURN"))
    private boolean fletchingplus$aerodynamicFluidPush(boolean pushed) {
        return pushed && !fletchingplus$isAerodynamicFlight();
    }

    @Inject(method = {"onAboveBubbleColumn", "onInsideBubbleColumn"},
            at = @At("HEAD"), cancellable = true, require = 2)
    private void fletchingplus$skipAerodynamicBubblePush(CallbackInfo ci) {
        if (fletchingplus$isAerodynamicFlight()) {
            ci.cancel();
        }
    }

    @Unique
    private void fletchingplus$endAerodynamicFlight() {
        getEntityData().set(FLETCHINGPLUS_AERODYNAMIC_FLIGHT, false);
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void fletchingplus$endAerodynamicOnEntityHit(CallbackInfo ci) {
        fletchingplus$endAerodynamicFlight();
    }

    @Inject(method = "setInGround", at = @At("HEAD"))
    private void fletchingplus$endAerodynamicWhenEmbedded(boolean inGround, CallbackInfo ci) {
        if (inGround) {
            fletchingplus$endAerodynamicFlight();
        }
    }

    @Override
    protected void onDeflection(boolean deflectedByPlayer) {
        super.onDeflection(deflectedByPlayer);
        fletchingplus$endAerodynamicFlight();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void fletchingplus$tickAerodynamicFlight(CallbackInfo ci) {
        if (level() instanceof ServerLevel && isAlive() && fletchingplus$isAerodynamicFlight()
                && ++fletchingplus$aerodynamicTicks >= FLETCHINGPLUS_AERODYNAMIC_LIMIT) {
            discard();
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void fletchingplus$saveAerodynamicFlight(ValueOutput output, CallbackInfo ci) {
        if (fletchingplus$isAerodynamicFlight()) {
            output.putInt("fletching_aerodynamic_ticks", fletchingplus$aerodynamicTicks);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void fletchingplus$loadAerodynamicFlight(ValueInput input, CallbackInfo ci) {
        int ticks = input.getIntOr("fletching_aerodynamic_ticks", -1);
        boolean active = ticks >= 0 && !isInGround()
                && fletchingplus$hasArrowEnchantment(ArrowEnchantment.AERODYNAMIC);
        fletchingplus$aerodynamicTicks = active ? ticks : 0;
        getEntityData().set(FLETCHINGPLUS_AERODYNAMIC_FLIGHT, active);
    }

    @Shadow
    protected abstract boolean isInGround();

    // Roll only once, after a valid impact. Return the exact paid-for
    // ammunition with its components intact; never refund intangible ammo.
    @Unique
    private boolean fletchingplus$tryReclaimArrow() {
        if (fletchingplus$reclamationAttempted
                || !fletchingplus$hasArrowEnchantment(ArrowEnchantment.RECLAMATION)) {
            return false;
        }
        fletchingplus$reclamationAttempted = true;

        AbstractArrow projectile = (AbstractArrow) (Object) this;
        if (!projectile.isAlive()
                || projectile.pickup != AbstractArrow.Pickup.ALLOWED
                || !(projectile.getOwner() instanceof ServerPlayer owner)
                || !owner.isAlive()
                || owner.hasInfiniteMaterials()
                || owner.level() != projectile.level()) {
            return false;
        }

        ItemStack ammunition = projectile.getPickupItemStackOrigin();
        if (ammunition.isEmpty()
                || ammunition.get(DataComponents.INTANGIBLE_PROJECTILE) != null) {
            return false;
        }

        // Randomly select a recovery probability from 35% to 50%.
        int recoveryChance = 35 + projectile.getRandom().nextInt(16);

        if (projectile.getRandom().nextInt(100) >= recoveryChance) {
            return false;
        }

        ItemStack recovered = ammunition.copyWithCount(1);
        // add() consumes the passed stack only when inventory space is
        // available. No drop or discard on a failed insertion.
        if (!owner.getInventory().add(recovered) || !recovered.isEmpty()) {
            return false;
        }

        projectile.discard();
        return true;
    }

    // This sound call is on the successful-damage branch, after vanilla
    // potion effects, knockback and hit processing, but before discard.
    @Inject(
            method = "onHitEntity",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V",
                    shift = At.Shift.AFTER),
            cancellable = true
    )
    private void fletchingplus$reclaimOnEntityHit(EntityHitResult hit, CallbackInfo ci) {
        if (fletchingplus$tryReclaimArrow()) {
            // Recovery already discarded this projectile.
            ci.cancel();
        }
    }

    // Allow normal block interactions to complete before attempting recovery.
    @Inject(method = "onHitBlock", at = @At("TAIL"))
    private void fletchingplus$reclaimOnBlockHit(BlockHitResult hit, CallbackInfo ci) {
        fletchingplus$tryReclaimArrow();
    }

    // A failed roll must not be reset by a world reload or chunk unload.
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void fletchingplus$saveReclamation(ValueOutput output, CallbackInfo ci) {
        if (fletchingplus$reclamationAttempted) {
            output.putBoolean("fletching_reclamation_attempted", true);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void fletchingplus$loadReclamation(ValueInput input, CallbackInfo ci) {
        fletchingplus$reclamationAttempted =
                input.getBooleanOr("fletching_reclamation_attempted", false);
    }

    // Modify the final incoming projectile damage, after vanilla weapon
    // bonuses and critical damage, but before armor and other defenses.
    @ModifyArg(
            method = "onHitEntity",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;hurtOrSimulate(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
            index = 1
    )
    private float fletchingplus$reinforcedDamage(float damage) {
        return fletchingplus$hasArrowEnchantment(ArrowEnchantment.REINFORCED)
                ? damage * 1.25F : damage;
    }

    // Reuse the normal burning-arrow impact branch. Vanilla handles
    // the five-second ignition and its existing failed-hit behavior.
    // A Flame bow still makes only one ignition attempt.
    @ModifyExpressionValue(
            method = "onHitEntity",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/arrow/AbstractArrow;isOnFire()Z")
    )
    private boolean fletchingplus$incendiaryHit(boolean alreadyBurning) {
        return alreadyBurning
                || fletchingplus$hasArrowEnchantment(ArrowEnchantment.INCENDIARY);
    }

    // The first double local in doKnockback is the vanilla weapon
    // knockback strength. Add two levels (Punch II) before vanilla
    // applies its resistance and directional movement calculations.
    @ModifyVariable(
            method = "doKnockback",
            at = @At("STORE"),
            ordinal = 0,
            require = 1,
            allow = 1
    )
    private double fletchingplus$weightedKnockback(double knockback) {
        return fletchingplus$hasArrowEnchantment(ArrowEnchantment.WEIGHTED)
                ? knockback + 2.0 : knockback;
    }
}
