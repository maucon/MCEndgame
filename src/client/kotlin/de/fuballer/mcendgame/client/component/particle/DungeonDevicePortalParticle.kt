package de.fuballer.mcendgame.client.component.particle

import de.fuballer.mcendgame.main.component.particle.DungeonDevicePortalParticleEffect
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.particle.Particle
import net.minecraft.client.particle.ParticleProvider
import net.minecraft.client.particle.SpriteSet
import net.minecraft.util.RandomSource
import net.minecraft.world.phys.Vec3
import java.util.*
import kotlin.random.Random

class DungeonDevicePortalParticle(
    clientWorld: ClientLevel,
    x: Double,
    y: Double,
    z: Double,
    targetId: UUID,
    duration: Int,
    val sprites: SpriteSet,
) : MoveToTargetParticle(clientWorld, x, y, z, targetId, duration, sprites.first()) {
    var targetPos: Vec3 = Vec3(x, y, z)

    init {
        hasPhysics = false

        quadSize = 0.1F + 0.05F * Random.nextFloat()
        lifetime = (duration * Random.nextDouble(0.8, 1.2)).toInt()

        if (target != null) {
            targetPos = Vec3(x, y, z)
            val vector = target.boundingBox.center.subtract(x, y, z)
            val halfVector = vector.scale(0.75)
            val yOffset = Random.nextDouble(-0.75, 0.75)
            val xzOffset = Random.nextDouble(-0.35, 0.35)
            val horizontalPerpendicular = Vec3(-halfVector.z, 0.0, halfVector.x).normalize()
            targetPos = targetPos.add(halfVector).add(0.0, yOffset, 0.0).add(horizontalPerpendicular.scale(xzOffset))
        }

        setSpriteFromAge(sprites)
    }

    override fun updateVelocityTowardTarget() {
        @Suppress("SENSELESS_COMPARISON")
        if (targetPos == null) return

        val dx = targetPos.x - x
        val dy = targetPos.y - y
        val dz = targetPos.z - z

        val ticksLeft = (lifetime - age).coerceAtLeast(1)

        xd = dx / ticksLeft
        yd = dy / ticksLeft
        zd = dz / ticksLeft
    }

    override fun getQuadSize(tickProgress: Float): Float {
        val lifetimePercentage = (age + tickProgress) / lifetime.toFloat()
        return quadSize * (1.0f - ((lifetimePercentage - 0.5f) * 2f).coerceIn(0.0f, 1.0f))
    }

    override fun tick() {
        super.tick()
        setSpriteFromAge(sprites)
    }

    class Factory(
        private val spriteProvider: SpriteSet,
    ) : ParticleProvider<DungeonDevicePortalParticleEffect> {
        override fun createParticle(
            particleEffect: DungeonDevicePortalParticleEffect,
            clientWorld: ClientLevel,
            x: Double,
            y: Double,
            z: Double,
            velocityX: Double,
            velocityY: Double,
            velocityZ: Double,
            random: RandomSource,
        ): Particle {
            return DungeonDevicePortalParticle(
                clientWorld,
                x,
                y,
                z,
                particleEffect.targetEntityId,
                particleEffect.duration,
                spriteProvider,
            )
        }
    }
}