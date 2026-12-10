package de.fuballer.mcendgame.main.mixin.damage;

import de.fuballer.mcendgame.main.component.damage.DamageService;
import de.fuballer.mcendgame.main.component.damage.data.DamageSourceDraft;
import de.fuballer.mcendgame.main.messaging.misc.LivingEntityDamagedEvent;
import de.fuballer.mcendgame.main.mixin.access.EntityAccessMixin;
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension;
import de.maucon.mauconframework.event.EventGateway;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityDamageMixin {
    @Shadow
    protected float lastHurt;
    @Shadow
    protected int noActionTime;
    @Shadow
    private long lastDamageStamp;
    @Shadow
    private @Nullable DamageSource lastDamageSource;

    @Shadow
    protected abstract void resolveMobResponsibleForDamage(DamageSource source);

    @Shadow
    protected abstract Player resolvePlayerResponsibleForDamage(DamageSource source);

    @Shadow
    protected abstract boolean checkTotemDeathProtection(DamageSource killingDamage);

    @Shadow
    protected abstract SoundEvent getDeathSound();

    @Shadow
    protected abstract void playSecondaryHurtSound(DamageSource source);

    @Shadow
    protected abstract void playHurtSound(DamageSource source);

    @Shadow
    protected abstract void actuallyHurt(ServerLevel level, DamageSource source, float dmg);

    @Inject(at = @At("HEAD"), method = "hurtServer", cancellable = true)
    protected void hurtServer(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        var value = callHurtServer(level, source, damage);
        cir.setReturnValue(value);
    }

    @Unique
    private boolean callHurtServer(ServerLevel level, DamageSource source, float damage) {
        LivingEntity this_ = (LivingEntity) (Object) this;

        EntityMixinExtension.INSTANCE.clearPendingDamageEvent(this_);

        //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
        // Make source a DamageSourceDraft if not already
        var draftSource = source instanceof DamageSourceDraft d ? d : new DamageSourceDraft(source);
        //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑

        if (this_.isInvulnerableTo(level, source)) {
            return false;
        }
        if (this_.isDeadOrDying()) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_FIRE) && this_.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return false;
        }
        //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
        // Fabric fires ALLOW_DAMAGE right before the sleeping check.
        if (!ServerLivingEntityEvents.ALLOW_DAMAGE.invoker().allowDamage(this_, source, damage)) {
            return false;
        }
        //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑
        if (this_.isSleeping()) {
            this_.stopSleeping();
        }

        this.noActionTime = 0;
        if (damage < 0.0f) {
            damage = 0.0f;
        }

        float originalDamage = damage;
        ItemStack itemInUse = this_.getUseItem();
        Optional<Float> damageBlocked = this_.applyItemBlocking(level, source, damage);
        boolean blocked = damageBlocked.isPresent();
        if (blocked) {
            damage -= (Float) damageBlocked.get();
        }
        //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
        draftSource.getVanillaDamageContext().setBlocked(blocked);
        //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑
        if (source.is(DamageTypeTags.IS_FREEZING) && this_.is(EntityTypeTags.FREEZE_HURTS_EXTRA_TYPES)) {
            //damage *= 5.0f;
            //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
            draftSource.getVanillaDamageContext().addVictimMoreDamageTaken(4);
            //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑
        }
        if (source.is(DamageTypeTags.DAMAGES_HELMET) && !this_.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            this_.hurtHelmet(source, damage);
            //damage *= 0.75f;
            //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
            draftSource.getVanillaDamageContext().addVictimMoreDamageTaken(-0.25);
            //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑
        }
        if (Float.isNaN(damage) || Float.isInfinite(damage)) {
            damage = Float.MAX_VALUE;
        }

        //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
        var finalSource = DamageService.INSTANCE.createDamageSourceResult(this_, level, draftSource, damage);
        source = finalSource;

        if (!finalSource.isDamageApplying()) {
            return false;
        }

        damage = finalSource.getRawDamage();

        boolean withinIFrames = (float) this_.damageCooldownTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN);
        EntityMixinExtension.INSTANCE.setInInvulnerabilityFrames(this_, withinIFrames);

        var tookFullDamage = true;
        if (withinIFrames) {
            this.actuallyHurt(level, finalSource, damage - this.lastHurt);

            if (!EntityMixinExtension.INSTANCE.getLastHitWasApplied(this_)) {
                // hit was fully absorbed by the "bigger hit wins"
                return false;
            }

            tookFullDamage = false;
        } else {
            this_.damageCooldownTime = 20;
            this.actuallyHurt(level, finalSource, damage);
            this_.hurtDuration = 10;
            this_.hurtTime = this_.hurtDuration;
        }

        //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑

        //boolean tookFullDamage = true;
        //if ((float)this.damageCooldownTime > 10.0F && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) {
        //    if (damage <= this.lastHurt) {
        //        return false;
        //    }
        //
        //    this.actuallyHurt(level, source, damage - this.lastHurt);
        //    this.lastHurt = damage;
        //    tookFullDamage = false;
        //} else {
        //    this.lastHurt = damage;
        //    this.damageCooldownTime = 20;
        //    this.actuallyHurt(level, source, damage);
        //    this.hurtDuration = 10;
        //    this.hurtTime = this.hurtDuration;
        //}
        this.resolveMobResponsibleForDamage(source);
        this.resolvePlayerResponsibleForDamage(source);
        if (tookFullDamage) {
            BlocksAttacks blocksAttacks = (BlocksAttacks) itemInUse.get(DataComponents.BLOCKS_ATTACKS);
            if (blocked && blocksAttacks != null) {
                blocksAttacks.onBlocked(level, this_);
            } else {
                level.broadcastDamageEvent(this_, source);
            }

            if (!source.is(DamageTypeTags.NO_IMPACT) && (!blocked || damage > 0.0F)) {
                ((EntityAccessMixin) this_).invokeMarkHurt();
            }

            boolean fullyBlocked = blocked && damage <= 0.0F;
            if (!source.is(DamageTypeTags.NO_KNOCKBACK) && !fullyBlocked) {
                this_.dealDefaultKnockback(source, damage, blocked);
            }
        }

        if (this_.isDeadOrDying()
                //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
                && ServerLivingEntityEvents.ALLOW_DEATH.invoker().allowDeath(this_, source, damage)) {
            //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑
            if (!this.checkTotemDeathProtection(source)) {
                if (tookFullDamage) {
                    this_.makeSound(this.getDeathSound());
                    this.playSecondaryHurtSound(source);
                }

                this_.die(source);
            }
        } else if (tookFullDamage) {
            this.playHurtSound(source);
            this.playSecondaryHurtSound(source);
        }

        boolean success = !blocked || damage > 0.0F;
        if (success) {
            this_.setLastDamageSource(source);

            for (MobEffectInstance effect : this_.getActiveEffects()) {
                effect.onMobHurt(level, this_, source, damage);
            }
        }

        if (this_ instanceof ServerPlayer) {
            ServerPlayer serverPlayer = (ServerPlayer) this_;
            CriteriaTriggers.ENTITY_HURT_PLAYER.trigger(serverPlayer, source, originalDamage, damage, blocked);
            if (damageBlocked.isPresent() && (Float) damageBlocked.get() < 3.4028235E37F) {
                serverPlayer.awardStat(Stats.DAMAGE_BLOCKED_BY_SHIELD, Math.round((Float) damageBlocked.get() * 10.0F));
            }
        }

        Entity var16 = source.getEntity();
        if (var16 instanceof ServerPlayer) {
            ServerPlayer sourcePlayer = (ServerPlayer) var16;
            CriteriaTriggers.PLAYER_HURT_ENTITY.trigger(sourcePlayer, this_, source, originalDamage, damage, blocked);
        }

        //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
        if (EntityMixinExtension.INSTANCE.hasPendingDamageEvent(this_)) {
            float eventDamage = EntityMixinExtension.INSTANCE.getPendingDamageEventAmount(this_);
            EntityMixinExtension.INSTANCE.clearPendingDamageEvent(this_);
            EventGateway.INSTANCE.publish(new LivingEntityDamagedEvent(this_, source, eventDamage));
        }
        // Fabric fires AFTER_DAMAGE from the tail of hurtServer (only while the entity survived).
        if (!this_.isDeadOrDying()) {
            ServerLivingEntityEvents.AFTER_DAMAGE.invoker().afterDamage(this_, source, originalDamage, damage, blocked);
        }
        //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑

        return success;
    }

    @Inject(at = @At("HEAD"), method = "actuallyHurt", cancellable = true)
    protected void applyDamage(ServerLevel level, DamageSource source, float dmg, CallbackInfo ci) {
        callApplyDamage(level, source, dmg);
        ci.cancel();
    }

    @Unique
    private void callApplyDamage(ServerLevel level, DamageSource source, float dmg) {
        LivingEntity this_ = (LivingEntity) (Object) this;

        if (this_.isInvulnerableTo(level, source)) {
            return;
        }

        //↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓↓
        var damageOptional = DamageService.INSTANCE.applyDamage(this_, source);
        if (damageOptional.isEmpty()) {
            return;
        }

        dmg = damageOptional.get();
        //↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑↑

        //dmg = this.getDamageAfterArmorAbsorb(source, dmg);
        //dmg = this.getDamageAfterMagicAbsorb(source, dmg);
        float originalDamage = dmg;
        dmg = Math.max(dmg - this_.getAbsorptionAmount(), 0.0F);
        this_.setAbsorptionAmount(this_.getAbsorptionAmount() - (originalDamage - dmg));
        float absorbedDamage = originalDamage - dmg;
        if (absorbedDamage > 0.0F && absorbedDamage < 3.4028235E37F) {
            Entity var7 = source.getEntity();
            if (var7 instanceof ServerPlayer) {
                ServerPlayer serverPlayer = (ServerPlayer) var7;
                serverPlayer.awardStat(Stats.DAMAGE_DEALT_ABSORBED, Math.round(absorbedDamage * 10.0F));
            }
        }

        if (dmg != 0.0F) {
            this_.getCombatTracker().recordDamage(source, dmg);
            this_.setHealth(this_.getHealth() - dmg);
            this_.setAbsorptionAmount(this_.getAbsorptionAmount() - dmg);
            this_.gameEvent(GameEvent.ENTITY_DAMAGE);
        }
    }
}
