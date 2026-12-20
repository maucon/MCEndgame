package de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death

import de.fuballer.mcendgame.main.component.entity.custom.CustomEntities
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.entity.projectile.ProjectileUtil
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockBehaviour
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult

class RattlingDeathSpitEntity(
    type: EntityType<out RattlingDeathSpitEntity>,
    level: Level,
) : Projectile((type as EntityType<out Projectile>), level) {
    constructor(
        level: Level,
        owner: RattlingDeathEntity,
    ) : this(CustomEntities.RATTLING_DEATH_SPIT, level) {
        setOwner(owner)
        setPos(
            owner.x - (owner.bbWidth + 1.0) * 0.5 * Mth.sin(Math.toRadians(owner.yBodyRot.toDouble())).toDouble(),
            owner.eyeY - 0.1,
            owner.z + (owner.bbWidth + 1.0) * 0.5 * Mth.cos(Math.toRadians(owner.yBodyRot.toDouble())).toDouble()
        )
    }

    override fun getDefaultGravity() = 0.06

    override fun tick() {
        super.tick()

        val hitResult = ProjectileUtil.getHitResultOnMoveVector(this) { entity: Entity -> this.canHitEntity(entity) }
        hitTargetOrDeflectSelf(hitResult)

        val touchesNoAir = level().findBlocksIn(boundingBox).filterState(BlockBehaviour.BlockStateBase::isAir).noneMatched()
        if (touchesNoAir || isInWater) {
            discard()
            return
        }

        deltaMovement = deltaMovement.scale(airDrag.toDouble())
        applyGravity()

        val x = x + deltaMovement.x
        val y = y + deltaMovement.y
        val z = z + deltaMovement.z
        updateRotation()
        setPos(x, y, z)
    }

    override fun getAirDrag() = 0.99f

    override fun onHitEntity(hitResult: EntityHitResult) {
        super.onHitEntity(hitResult)

        val owner = getOwner()
        if (owner !is LivingEntity) return

        val target = hitResult.entity
        val damageSource = this.damageSources().spit(this, owner)

        val level = level() as? ServerLevel ?: return
        if (!target.hurtServer(level, damageSource, 1.0f)) return
        EnchantmentHelper.doPostAttackEffects(level, target, damageSource)

        if (target !is LivingEntity) return
        target.addEffect(getWitherEffect())
    }

    private fun getWitherEffect() = MobEffectInstance(MobEffects.WITHER, 119, 1, false, true, true)

    override fun onHitBlock(hitResult: BlockHitResult) {
        super.onHitBlock(hitResult)
        if (level().isClientSide) return
        discard()
    }

    protected override fun defineSynchedData(entityData: SynchedEntityData.Builder) {
    }

    override fun recreateFromPacket(packet: ClientboundAddEntityPacket) {
        super.recreateFromPacket(packet)

        val movement = packet.movement
        for (i in 0..6) {
            val k = 0.4 + 0.1 * i.toDouble()
            level().addParticle(ParticleTypes.SPIT, x, y, z, movement.x * k, movement.y, movement.z * k)
        }
        deltaMovement = movement
    }
}