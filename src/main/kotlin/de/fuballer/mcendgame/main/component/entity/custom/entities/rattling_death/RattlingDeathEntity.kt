package de.fuballer.mcendgame.main.component.entity.custom.entities.rattling_death

import com.geckolib.animatable.GeoAnimatable
import com.geckolib.animatable.GeoEntity
import com.geckolib.animatable.instance.AnimatableInstanceCache
import com.geckolib.animatable.manager.AnimatableManager
import com.geckolib.animation.AnimationController
import com.geckolib.animation.RawAnimation
import com.geckolib.animation.`object`.PlayState
import com.geckolib.constant.DefaultAnimations
import com.geckolib.util.GeckoLibUtil
import de.fuballer.mcendgame.main.component.custom_attribute.effects.projectile.AdditionalProjectilesUtil
import de.fuballer.mcendgame.main.component.entity.custom.attack.Attack
import de.fuballer.mcendgame.main.component.entity.custom.attack.AttackPose
import de.fuballer.mcendgame.main.component.entity.custom.attack.damage.AreaAttackDamage
import de.fuballer.mcendgame.main.component.entity.custom.attack.damage.damage_area.BoxDamageArea
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.AttackAnimationData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.DelayedAttackData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.DelayedAttackDataInstance
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.DelayedDamageData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.DelayedSoundData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.RangeDefinedSoundData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.SoundData
import de.fuballer.mcendgame.main.component.entity.custom.attack.trigger_condition.DistanceTriggerCondition
import de.fuballer.mcendgame.main.component.entity.custom.goals.*
import de.fuballer.mcendgame.main.component.entity.custom.interfaces.BlockAbleMovementMob
import de.fuballer.mcendgame.main.component.entity.custom.interfaces.CustomAttacksMob
import de.fuballer.mcendgame.main.component.entity.custom.interfaces.DisableAbleGoalsMob
import de.fuballer.mcendgame.main.component.particle.DirectionalSweepParticleEffect
import de.fuballer.mcendgame.main.util.random.RandomOption
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.npc.villager.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf
import org.joml.Vector3f
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sqrt
import kotlin.random.Random

class RattlingDeathEntity(
    type: EntityType<out RattlingDeathEntity>,
    world: Level,
) : PathfinderMob(type, world),
    GeoEntity,
    Enemy,
    CustomAttacksMob<RattlingDeathEntity>,
    DisableAbleGoalsMob,
    BlockAbleMovementMob<RattlingDeathEntity> {
    companion object {
        const val TAIL_SEGMENT_COUNT = 18

        private const val ATTACK_ANIM_CONTROLLER_ID = "Attack"

        private val HIT_RIGHT_AREA = BoxDamageArea(3.5, 2.0, 1.75, -0.1, 0.35, 0.5)
        private val HIT_RIGHT_ATTACK_DAMAGE = AreaAttackDamage(0.8F, 1.0, HIT_RIGHT_AREA)
        private val HIT_RIGHT_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.hit_right")
        private const val HIT_RIGHT_ID = "Hit Right"
        private val HIT_RIGHT_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, HIT_RIGHT_ID)
        private val HIT_RIGHT_ATTACK =
            Attack<RattlingDeathEntity>(
                HIT_RIGHT_ID,
                HIT_RIGHT_ANIM_DATA,
                20,
                0,
                DistanceTriggerCondition(3.0, affectedByScale = true),
                data = listOf(
                    DelayedDamageData(HIT_RIGHT_ATTACK_DAMAGE, 11),

                    DirectionalSweepParticleEffect.getParticleData(1.4, 0.65, 0.5, 1.5),
                    DirectionalSweepParticleEffect.getParticleData(1.35, 0.6, 0.65, 1.35),
                ),
            )

        private val HIT_LEFT_AREA = BoxDamageArea(3.5, 2.0, 1.75, -0.1, -0.35, 0.5)
        private val HIT_LEFT_ATTACK_DAMAGE = AreaAttackDamage(0.8F, 1.0, HIT_LEFT_AREA)
        private val HIT_LEFT_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.hit_left")
        private const val HIT_LEFT_ID = "Hit Left"
        private val HIT_LEFT_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, HIT_LEFT_ID)
        private val HIT_LEFT_ATTACK =
            Attack<RattlingDeathEntity>(
                HIT_LEFT_ID,
                HIT_LEFT_ANIM_DATA,
                20,
                0,
                DistanceTriggerCondition(3.0, affectedByScale = true),
                data = listOf(
                    DelayedDamageData(HIT_LEFT_ATTACK_DAMAGE, 11),

                    DirectionalSweepParticleEffect.getParticleData(1.4, -0.65, 0.5, 1.5),
                    DirectionalSweepParticleEffect.getParticleData(1.35, -0.6, 0.65, 1.35),
                ),
            )

        private val SPIT_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.spit")
        private const val SPIT_ID = "Spit"
        private val SPIT_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, SPIT_ID)
        private val SPIT_ATTACK =
            Attack<RattlingDeathEntity>(
                SPIT_ID,
                SPIT_ANIM_DATA,
                23,
                0,
                DistanceTriggerCondition(7.0, 35.0, affectedByScale = true),
                data = listOf(
                    object : DelayedAttackData(11) {
                        override fun apply(level: ServerLevel, entity: Mob, target: LivingEntity?) {
                            target?.also { (entity as? RattlingDeathEntity)?.spit(it) }
                        }
                    },
                    DelayedSoundData(
                        RangeDefinedSoundData(
                            SoundEvents.SPIDER_AMBIENT,
                            { 1.0F },
                            { Random.nextDouble(0.9, 1.0).toFloat() },
                            SoundSource.HOSTILE,
                            range = 24.0,
                        ),
                        11
                    ),
                ),
            )

        private val TAIL_SWEEP_SOUND_DATA = listOf(
            DelayedSoundData(
                SoundData(
                    SoundEvents.PLAYER_ATTACK_SWEEP,
                    { Random.nextDouble(0.9, 1.1).toFloat() },
                    { Random.nextDouble(0.6, 0.7).toFloat() },
                    SoundSource.HOSTILE,
                ),
                11,
            ),
            DelayedSoundData(
                SoundData(
                    SoundEvents.WITHER_SKELETON_HURT,
                    { Random.nextDouble(0.7, 0.8).toFloat() },
                    { Random.nextDouble(0.9, 1.1).toFloat() },
                    SoundSource.HOSTILE,
                ),
                12,
            ),
        )

        private val TAIL_SWEEP_LEFT_AREA = BoxDamageArea(5.0, 3.0, 0.5, 0.2, 0.0, 0.4)
        private val TAIL_SWEEP_LEFT_ATTACK_DAMAGE = AreaAttackDamage(1.0F, 2.5, TAIL_SWEEP_LEFT_AREA, disableBlockingShield = 5F)
        private val TAIL_SWEEP_LEFT_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.tail_sweep_left")
        private const val TAIL_SWEEP_LEFT_ID = "Tail Sweep Left"
        private val TAIL_SWEEP_LEFT_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, TAIL_SWEEP_LEFT_ID)
        private val TAIL_SWEEP_LEFT_ATTACK =
            Attack<RattlingDeathEntity>(
                TAIL_SWEEP_LEFT_ID,
                TAIL_SWEEP_LEFT_ANIM_DATA,
                20,
                40,
                DistanceTriggerCondition(3.0, affectedByScale = true),
                data = listOf(
                    DelayedDamageData(TAIL_SWEEP_LEFT_ATTACK_DAMAGE, 12),
                    *TAIL_SWEEP_SOUND_DATA.toTypedArray(),
                ),
            )

        private val TAIL_SWEEP_RIGHT_AREA = BoxDamageArea(5.0, 3.0, 0.5, 0.2, 0.0, 0.4)
        private val TAIL_SWEEP_RIGHT_ATTACK_DAMAGE = AreaAttackDamage(1.0F, 2.5, TAIL_SWEEP_RIGHT_AREA, disableBlockingShield = 5F)
        private val TAIL_SWEEP_RIGHT_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.tail_sweep_right")
        private const val TAIL_SWEEP_RIGHT_ID = "Tail Sweep Right"
        private val TAIL_SWEEP_RIGHT_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, TAIL_SWEEP_RIGHT_ID)
        private val TAIL_SWEEP_RIGHT_ATTACK =
            Attack<RattlingDeathEntity>(
                TAIL_SWEEP_RIGHT_ID,
                TAIL_SWEEP_RIGHT_ANIM_DATA,
                20,
                40,
                DistanceTriggerCondition(3.0, affectedByScale = true),
                data = listOf(
                    DelayedDamageData(TAIL_SWEEP_RIGHT_ATTACK_DAMAGE, 12),
                    *TAIL_SWEEP_SOUND_DATA.toTypedArray(),
                ),
            )

        private val ULTIMATE_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.ultimate")
        private const val ULTIMATE_ID = "Ultimate"
        private val ULTIMATE_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, ULTIMATE_ID)
        private val ULTIMATE_ATTACK =
            Attack<RattlingDeathEntity>(
                ULTIMATE_ID,
                ULTIMATE_ANIM_DATA,
                72,
                500,
                DistanceTriggerCondition(10.0, affectedByScale = true),
                data = listOf(
                ),
                blockMovementDuration = 70,
            )

        private val ATTACKS: List<RandomOption<out Attack<RattlingDeathEntity>>> = listOf(
            RandomOption(4, HIT_RIGHT_ATTACK),
            RandomOption(4, HIT_LEFT_ATTACK),
            RandomOption(1, SPIT_ATTACK),
            RandomOption(1, TAIL_SWEEP_LEFT_ATTACK),
            RandomOption(1, TAIL_SWEEP_RIGHT_ATTACK),
            RandomOption(1, ULTIMATE_ATTACK),
        )

        fun createAttributes(): AttributeSupplier.Builder {
            return createLivingAttributes()
                .add(Attributes.FOLLOW_RANGE, 96.0)
                .add(Attributes.MOVEMENT_SPEED, 0.35)
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.5)
                .add(Attributes.ARMOR, 0.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.MOVEMENT_EFFICIENCY, 0.85)
                .add(Attributes.SAFE_FALL_DISTANCE, 10.0)
                .add(Attributes.FALL_DAMAGE_MULTIPLIER, 0.1)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.65)
                .add(Attributes.STEP_HEIGHT, 1.0)
        }

        private val ATTACK_ANIMATION_SPEED: EntityDataAccessor<Float> = SynchedEntityData.defineId(RattlingDeathEntity::class.java, EntityDataSerializers.FLOAT)
    }

    override var blockAbleMovementEntity = this
    override var blockedMovementTicks = 0
    override var blockedMovementAirborne = false

    override var attackPose = AttackPose.DEFAULT
    override var attackDuration = 0
    override val attacks = ATTACKS
    override val attackCooldowns: MutableMap<Attack<RattlingDeathEntity>, Int> = mutableMapOf()
    override val attackDataInstances = mutableListOf<DelayedAttackDataInstance>()

    private val cache: AnimatableInstanceCache = GeckoLibUtil.createInstanceCache(this)
    override fun getAnimatableInstanceCache() = cache

    override fun defineSynchedData(builder: SynchedEntityData.Builder) {
        super.defineSynchedData(builder)
        builder.define(ATTACK_ANIMATION_SPEED, 1F)
    }

    override fun onSyncedDataUpdated(accessor: EntityDataAccessor<*>) {
        super.onSyncedDataUpdated(accessor)

        if (!level().isClientSide) return
        if (accessor == ATTACK_ANIMATION_SPEED) attackAnimationController.animationSpeed = entityData.get(ATTACK_ANIMATION_SPEED).toDouble()
    }

    private val attackAnimationController =
        AnimationController<GeoAnimatable>(ATTACK_ANIM_CONTROLLER_ID, 0) { _ -> PlayState.STOP }
            .triggerableAnim(HIT_RIGHT_ID, HIT_RIGHT_ANIM)
            .triggerableAnim(HIT_LEFT_ID, HIT_LEFT_ANIM)
            .triggerableAnim(SPIT_ID, SPIT_ANIM)
            .triggerableAnim(TAIL_SWEEP_LEFT_ID, TAIL_SWEEP_LEFT_ANIM)
            .triggerableAnim(TAIL_SWEEP_RIGHT_ID, TAIL_SWEEP_RIGHT_ANIM)
            .triggerableAnim(ULTIMATE_ID, ULTIMATE_ANIM)
            .additiveAnimations()

    override fun registerControllers(controllers: AnimatableManager.ControllerRegistrar) {
        controllers.add(
            AnimationController<RattlingDeathEntity>("Walk/Idle", 5)
            { test -> test.setAndContinue(DefaultAnimations.WALK) },

            attackAnimationController,
        )
    }

    private val attackGoal = CustomAttacksGoal(this)
    private val stayInMeleeRangeGoal = StayInRangeGoal(this, 1.0, 2.5)
    private val wanderGoal = DisableAbleWanderAroundFarGoal(this, 0.7)
    private val lookAtPlayerGoal = DisableAbleLookAtEntityGoal(this, Player::class.java, 8F)
    private val lookAroundGoal = DisableAbleLookAroundGoal(this)

    init {
        initDynamicGoals()
    }

    private fun initDynamicGoals() {
        goalSelector.addGoal(2, attackGoal)
        goalSelector.addGoal(3, stayInMeleeRangeGoal)
        goalSelector.addGoal(5, wanderGoal)
        goalSelector.addGoal(6, lookAtPlayerGoal)
        goalSelector.addGoal(7, lookAroundGoal)
    }

    override fun registerGoals() {
        goalSelector.addGoal(1, ChangeTargetGoal(this, probability = 0.4, tryIntervalTicks = 20, 100, { e -> e is Player || e is Villager }))
        goalSelector.addGoal(4, FloatGoal(this))

        targetSelector.addGoal(0, HurtByTargetGoal(this))
        targetSelector.addGoal(1, NearestAttackableTargetGoal(this, Player::class.java, false))
    }

    override fun updateGoals() {
        val movementBlocked = isMovementBlocked()
        attackGoal.isDisabled = movementBlocked
        stayInMeleeRangeGoal.isDisabled = movementBlocked
        wanderGoal.isDisabled = movementBlocked
        lookAtPlayerGoal.isDisabled = movementBlocked
        lookAroundGoal.isDisabled = movementBlocked
    }

    override fun tick() {
        super.tick()

        if (level().isClientSide) return

        val level = level() as ServerLevel
        if (isDeadOrDying) return
        tickBlockedMovement()
        tickAttacks(level, this)
    }

    override fun getHurtSound(source: DamageSource): SoundEvent = SoundEvents.SPIDER_HURT

    override fun getDeathSound(): SoundEvent = SoundEvents.SPIDER_DEATH

    override fun setAttackAnimationSpeed(attackSpeed: Float) {
        entityData.set(ATTACK_ANIMATION_SPEED, attackSpeed)
    }

    fun spit(
        target: LivingEntity,
    ) {
        val level = level() as? ServerLevel ?: return

        val xDistance = target.x - x
        val yDistance = target.getY(0.5) - eyeY
        val zDistance = target.z - z
        val addedYVelocity = sqrt(xDistance * xDistance + zDistance * zDistance) * 0.2f

        AdditionalProjectilesUtil.shootProjectile(
            this,
            null,
            Vec3(xDistance, yDistance + addedYVelocity, zDistance),
            { RattlingDeathSpitEntity(level, this) },
        ) { projectile, spreadVelocity, _ ->
            Projectile.spawnProjectileUsingShoot(
                projectile,
                level,
                ItemStack.EMPTY,
                spreadVelocity.x,
                spreadVelocity.y,
                spreadVelocity.z,
                1.6F,
                1.5F,
            )
        }
    }

    override fun addAdditionalSaveData(output: ValueOutput) {
        super.addAdditionalSaveData(output)
        addAttackCooldownsSaveData(output)
    }

    override fun readAdditionalSaveData(input: ValueInput) {
        super.readAdditionalSaveData(input)
        readAttackCooldownsSaveData(input)
    }

    private var cachedTailPartialTick = Float.NaN
    private var cachedTailLimbSwing = Float.NaN
    private var cachedTailLimbSwingAmount = Float.NaN

    private var cachedTailRotations: Array<SegmentRotation>? = null

    data class SegmentRotation(
        val x: Double,
        val y: Double,
        val z: Double
    )

    private fun getTailSegmentGlobalXRotation(index: Int): Double =
        when (index) {
            0 -> -5.0
            1 -> -17.5
            2 -> -37.5
            3 -> -67.5
            4 -> -90.0
            else -> -90.0
        }

    fun getCustomLimbSwing(
        partialTick: Float,
        renderTime: Float,
    ) = 0.25F * walkAnimation.position(partialTick) + 1.0F * (renderTime / 20F)

    fun getCustomLimbSwingAmount(
        partialTick: Float,
    ) = max(0.333F, walkAnimation.speed(partialTick))

    fun getTailWalkRotations(
        partialTick: Float,
        renderTime: Float,
    ): Array<SegmentRotation> {
        val limbSwing = getCustomLimbSwing(partialTick, renderTime)
        val limbSwingAmount = getCustomLimbSwingAmount(partialTick)

        if (
            cachedTailRotations != null &&
            cachedTailPartialTick == partialTick &&
            cachedTailLimbSwing == limbSwing &&
            cachedTailLimbSwingAmount == limbSwingAmount
        ) {
            return cachedTailRotations!!
        }

        val animatedGlobal = Quaternionf()
        val finalParentGlobal = Quaternionf()
        val result = Array(TAIL_SEGMENT_COUNT) { SegmentRotation(0.0, 0.0, 0.0) }

        var prevZDegrees = 0.0
        for (index in 0 until TAIL_SEGMENT_COUNT) {
            val zDegrees = 30.0 * cos(limbSwing - index * 0.5) * limbSwingAmount
            val waveRotation = Quaternionf().rotationZ(Math.toRadians(zDegrees - prevZDegrees).toFloat())
            prevZDegrees = zDegrees

            val currentAnimatedGlobal = Quaternionf(animatedGlobal).mul(waveRotation)
            val xDegrees = getTailSegmentGlobalXRotation(index)
            val groundRotation = Quaternionf().rotationX(Math.toRadians(xDegrees).toFloat())
            val currentDesiredGlobal = Quaternionf(groundRotation).mul(currentAnimatedGlobal)
            val localRotation = Quaternionf(finalParentGlobal).invert().mul(currentDesiredGlobal)

            val euler = localRotation.getEulerAnglesZYX(Vector3f())
            result[index] = SegmentRotation(
                x = Math.toDegrees(euler.x.toDouble()),
                y = Math.toDegrees(euler.y.toDouble()),
                z = Math.toDegrees(euler.z.toDouble()),
            )

            animatedGlobal.set(currentAnimatedGlobal)
            finalParentGlobal.set(currentDesiredGlobal)
        }

        cachedTailPartialTick = partialTick
        cachedTailLimbSwing = limbSwing
        cachedTailLimbSwingAmount = limbSwingAmount
        cachedTailRotations = result

        return result
    }
}