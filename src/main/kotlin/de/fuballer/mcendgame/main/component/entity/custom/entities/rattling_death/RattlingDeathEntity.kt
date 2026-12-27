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
import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.addCustomAttribute
import de.fuballer.mcendgame.main.component.custom_attribute.data.CustomAttribute
import de.fuballer.mcendgame.main.component.custom_attribute.data.DoubleBounds
import de.fuballer.mcendgame.main.component.custom_attribute.data.DoubleRoll
import de.fuballer.mcendgame.main.component.custom_attribute.effects.projectile.AdditionalProjectilesUtil
import de.fuballer.mcendgame.main.component.custom_attribute.types.CustomAttributeTypes
import de.fuballer.mcendgame.main.component.entity.custom.attack.Attack
import de.fuballer.mcendgame.main.component.entity.custom.attack.AttackPose
import de.fuballer.mcendgame.main.component.entity.custom.attack.damage.AreaAttackDamage
import de.fuballer.mcendgame.main.component.entity.custom.attack.damage.damage_area.BoxDamageArea
import de.fuballer.mcendgame.main.component.entity.custom.attack.damage.damage_area.SphereDamageArea
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.*
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.DelayedSoundData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.RangeDefinedSoundData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.SoundData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.summon.DelayedDurationSummonData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.summon.DurationSummonData
import de.fuballer.mcendgame.main.component.entity.custom.attack.trigger_condition.DistanceTriggerCondition
import de.fuballer.mcendgame.main.component.entity.custom.attack.trigger_condition.HealthTriggerCondition
import de.fuballer.mcendgame.main.component.entity.custom.attack.trigger_condition.TriggerConditionGroup
import de.fuballer.mcendgame.main.component.entity.custom.attack.util.SummonUtil
import de.fuballer.mcendgame.main.component.entity.custom.goals.*
import de.fuballer.mcendgame.main.component.entity.custom.interfaces.BlockAbleMovementMob
import de.fuballer.mcendgame.main.component.entity.custom.interfaces.CustomAttacksMob
import de.fuballer.mcendgame.main.component.entity.custom.interfaces.DisableAbleGoalsMob
import de.fuballer.mcendgame.main.component.entity.types.WitherSkeletonStats
import de.fuballer.mcendgame.main.component.particle.DirectionalSweepParticleEffect
import de.fuballer.mcendgame.main.util.BlockPosUtil
import de.fuballer.mcendgame.main.util.extension.EntityExtension.setAndSyncVelocity
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isDungeonEnemy
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setDungeonEnemy
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.setShouldNotBeSaved
import de.fuballer.mcendgame.main.util.minecraft.EntityUtil
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.fuballer.mcendgame.main.util.random.RandomOption
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.BlockParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.syncher.EntityDataAccessor
import net.minecraft.network.syncher.EntityDataSerializers
import net.minecraft.network.syncher.SynchedEntityData
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.FloatGoal
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.monster.Enemy
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton
import net.minecraft.world.entity.npc.villager.Villager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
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

        private const val SKELETON_SUMMON_DIG_EFFECT_DURATION = 40
        private val SKELETON_EXPLODE_AREA = SphereDamageArea(5.0)
        private val SKELETON_EXPLODE_ATTACK_DAMAGE = AreaAttackDamage(
            1.0F,
            1.0,
            SKELETON_EXPLODE_AREA,
            blockable = false,
            distanceDamageFactor = { distPerc, damage ->
                val t = ((distPerc - 0.3F) / 0.7F).coerceIn(0.0F, 1.0F)
                damage * (1F - t * 0.75F)
            }
        )
        private val SKELETON_SUMMON_MOVEMENT_SPEED_IDENTIFIER = IdentifierUtil.default("rattling_death_skeleton_summon_movement_speed")
        private val SKELETON_SUMMON_MAX_HEALTH_IDENTIFIER = IdentifierUtil.default("rattling_death_skeleton_summon_max_health")
        private val ULTIMATE_ANIM: RawAnimation = RawAnimation.begin().thenPlay("attack.ultimate")
        private const val ULTIMATE_ID = "Ultimate"
        private val ULTIMATE_ANIM_DATA = AttackAnimationData(AttackPose.DEFAULT, AttackPose.DEFAULT, ATTACK_ANIM_CONTROLLER_ID, ULTIMATE_ID)
        private val ULTIMATE_ATTACK =
            Attack<RattlingDeathEntity>(
                ULTIMATE_ID,
                ULTIMATE_ANIM_DATA,
                82,
                500,
                TriggerConditionGroup(
                    TriggerConditionGroup.TriggerConditionJoinType.AND,
                    listOf(
                        DistanceTriggerCondition(10.0, affectedByScale = true),
                        HealthTriggerCondition(0.0, 0.5),
                    )
                ),
                data = listOf(
                    DelayedSoundData(
                        RangeDefinedSoundData(
                            SoundEvents.EVOKER_PREPARE_SUMMON,
                            { Random.nextDouble(1.0, 1.1).toFloat() },
                            { Random.nextDouble(0.9, 1.0).toFloat() },
                            SoundSource.HOSTILE,
                            range = 48.0,
                        ),
                        5,
                    ),
                    DelayedDurationSummonData(
                        durationStart = 5,
                        durationEnd = 32,
                        DurationSummonData(
                            factory = { level, summoner ->
                                val skeleton = WitherSkeleton(EntityTypes.WITHER_SKELETON, level)
                                EntityUtil.setStats(skeleton, WitherSkeletonStats)

                                if (summoner.isDungeonEnemy()) skeleton.setDungeonEnemy()
                                skeleton.addCustomAttribute(CustomAttribute(CustomAttributeTypes.MORE_DAMAGE, roll = DoubleRoll(DoubleBounds(-0.4))))

                                val speedModifier = AttributeModifier(SKELETON_SUMMON_MOVEMENT_SPEED_IDENTIFIER, 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                                skeleton.attributes.getInstance(Attributes.MOVEMENT_SPEED)?.also { it.addPermanentModifier(speedModifier) }

                                val maxHealthModifier = AttributeModifier(SKELETON_SUMMON_MAX_HEALTH_IDENTIFIER, 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                                skeleton.attributes.getInstance(Attributes.MAX_HEALTH)?.also { it.addPermanentModifier(maxHealthModifier) }

                                (summoner as? RattlingDeathEntity)?.addSkeletonSummon(skeleton)
                                skeleton.setShouldNotBeSaved(true)
                                skeleton.isPermanentlyInvulnerable = true
                                skeleton.noPhysics = true
                                skeleton.isNoGravity = true
                                skeleton.setAndSyncVelocity(Vec3(0.0, Random.nextDouble(0.1, 0.125), 0.0))

                                skeleton
                            },
                            getTargets = SummonUtil::getSummonTargets,
                            getCount = { targetCount -> 2 + targetCount * 3 },
                            spawnPositionsSearchSteps = 8,
                            minDistanceBetweenSummons = 3.0,
                            validSpawnPosition = { level, blockPos ->
                                (1..2).none {
                                    val pos = blockPos.above(it)
                                    val state = level.getBlockState(pos)
                                    !state.getCollisionShape(level, pos).isEmpty
                                }
                            },
                            spawnPosOffset = Vec3(0.5, -2.0, 0.5),
                        ),
                    ),
                    DelayedDurationTransformData(5, 62) { level, entity, _, age, _ ->
                        (entity as? RattlingDeathEntity)?.tickSummonSkeletons(level, age)
                    },
                    object : DelayedAttackData(62) {
                        override fun apply(level: ServerLevel, entity: Mob, target: LivingEntity?) {
                            (entity as? RattlingDeathEntity)?.freeSkeletons()
                        }
                    },
                    object : DelayedAttackData(64) {
                        override fun apply(level: ServerLevel, entity: Mob, target: LivingEntity?) {
                            (entity as? RattlingDeathEntity)?.explodeSkeletons(level)
                        }
                    },
                    DelayedSoundData(
                        SoundData(
                            SoundEvents.PLAYER_ATTACK_SWEEP,
                            { Random.nextDouble(0.8, 1.0).toFloat() },
                            { Random.nextDouble(0.8, 0.9).toFloat() },
                            SoundSource.HOSTILE,
                        ),
                        62,
                    ),
                ),
                blockMovementDuration = 80,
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

    val summonSkeletons: MutableList<WitherSkeleton> = mutableListOf()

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

    fun addSkeletonSummon(summon: WitherSkeleton) {
        summonSkeletons.add(summon)
    }

    fun tickSummonSkeletons(
        level: ServerLevel,
        age: Int,
    ) {
        val animationLiftProgress = (age / 50.0).coerceIn(0.0, 1.0)
        val yOffset = 1.75 + 1.75 * animationLiftProgress
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + yOffset, z, 2, 0.2, 0.4, 0.2, 0.5 * animationLiftProgress)
        level.sendParticles(ParticleTypes.SMOKE, x, y + yOffset, z, 2, 0.2, 0.4, 0.2, 0.15 * animationLiftProgress)

        summonSkeletons.forEach { skeleton ->
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, skeleton.x, skeleton.y + 1.25, skeleton.z, 1, 0.2, 0.4, 0.2, 0.05)
            level.sendParticles(ParticleTypes.SMOKE, skeleton.x, skeleton.y + 1.25, skeleton.z, 1, 0.2, 0.4, 0.2, 0.1)

            if (age < SKELETON_SUMMON_DIG_EFFECT_DURATION) playBlockDigEffects(level, age % 4 == 0, skeleton)
            if (age == SKELETON_SUMMON_DIG_EFFECT_DURATION)
                level.playSound(null, skeleton, SoundEvents.CREEPER_PRIMED, SoundSource.HOSTILE, Random.nextDouble(0.9, 1.1).toFloat(), Random.nextDouble(0.8, 1.0).toFloat())

            if (Random.nextDouble() > 0.1) return@forEach
            level.playSound(null, skeleton, SoundEvents.SKELETON_AMBIENT, SoundSource.HOSTILE, Random.nextDouble(0.8, 1.1).toFloat(), Random.nextDouble(0.8, 1.0).toFloat())
        }
    }

    private fun playBlockDigEffects(
        level: ServerLevel,
        sound: Boolean,
        skeleton: WitherSkeleton,
    ) {
        val skeletonPos = skeleton.position()
        val groundY = BlockPosUtil.getGroundY(level, skeletonPos.add(0.0, 2.0, 0.0)) ?: skeletonPos.y
        val blockPos = BlockPos.containing(skeletonPos.x, groundY - 0.1, skeletonPos.z)
        val state = level.getBlockState(blockPos)

        level.sendParticles(BlockParticleOption(ParticleTypes.BLOCK, state), skeletonPos.x, groundY + 0.1, skeletonPos.z, 2, 0.0, 0.1, 0.0, 1.0)

        if (!sound) return
        state.getSounds(level).hitSound().ifPresent { sound ->
            level.playSound(null, skeletonPos.x, groundY, skeletonPos.z, sound.value(), SoundSource.BLOCKS, 0.85F, 0.9F + 0.2F * random.nextFloat())
        }
    }

    fun freeSkeletons() {
        summonSkeletons.forEach { skeleton ->
            skeleton.isPermanentlyInvulnerable = false
            skeleton.noPhysics = false
            skeleton.isNoGravity = false
        }
    }

    fun explodeSkeletons(level: ServerLevel) {
        summonSkeletons.forEach { skeleton ->
            level.playSound(null, skeleton, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, Random.nextDouble(0.9, 1.2).toFloat(), Random.nextDouble(0.8, 1.0).toFloat())
            level.sendParticles(ParticleTypes.EXPLOSION, skeleton.x, skeleton.y, skeleton.z, 10, 2.5, 2.5, 2.5, 1.0)

            SKELETON_EXPLODE_ATTACK_DAMAGE.applyAtEntity(level, this, skeleton)
        }

        summonSkeletons.clear()
    }

    override fun getHurtSound(source: DamageSource): SoundEvent = SoundEvents.SPIDER_HURT

    override fun getDeathSound(): SoundEvent = SoundEvents.SPIDER_DEATH

    override fun playStepSound(
        pos: BlockPos,
        state: BlockState
    ) {
        if (!state.fluidState.isEmpty) return

        val blockState = level().getBlockState(pos.above())
        val blockSoundSet = if (blockState.`is`(Blocks.SNOW)) blockState.getSounds(level()) else state.getSounds(level())

        playSound(SoundEvents.SKELETON_STEP, blockSoundSet.volume() * 0.15f, blockSoundSet.pitch())
    }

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