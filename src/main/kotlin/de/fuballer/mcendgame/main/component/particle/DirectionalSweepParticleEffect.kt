package de.fuballer.mcendgame.main.component.particle

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.particle.DelayedParticleData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.particle.ParticleData
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleType
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.world.entity.Entity.calculateViewVector
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.phys.Vec3
import java.util.function.Function

class DirectionalSweepParticleEffect(
    val size: Double,
    val xDir: Double,
    val yDir: Double,
    val zDir: Double,
) : ParticleOptions {
    companion object {
        val CODEC: MapCodec<DirectionalSweepParticleEffect> = RecordCodecBuilder.mapCodec(
            Function { instance ->
                instance.group(
                    Codec.DOUBLE.fieldOf("size").forGetter(Function { particleEffect -> particleEffect.size }),
                    Codec.DOUBLE.fieldOf("xDir").forGetter(Function { particleEffect -> particleEffect.xDir }),
                    Codec.DOUBLE.fieldOf("yDir").forGetter(Function { particleEffect -> particleEffect.yDir }),
                    Codec.DOUBLE.fieldOf("zDir").forGetter(Function { particleEffect -> particleEffect.zDir }),
                ).apply(instance, ::DirectionalSweepParticleEffect)
            }
        )

        val PACKET_CODEC: StreamCodec<RegistryFriendlyByteBuf, DirectionalSweepParticleEffect> =
            StreamCodec.composite(
                ByteBufCodecs.DOUBLE, { it.size },
                ByteBufCodecs.DOUBLE, { it.xDir },
                ByteBufCodecs.DOUBLE, { it.yDir },
                ByteBufCodecs.DOUBLE, { it.zDir },
                ::DirectionalSweepParticleEffect
            )

         fun getParticleData(
            forwards: Double,
            sideways: Double, // positive -> right
            height: Double,
            size: Double,
        ) = DelayedParticleData(
            ParticleData(
                particle = { _, entity ->
                    if (entity !is LivingEntity) return@ParticleData ParticleTypes.ASH

                    val forwardsVector = calculateViewVector(entity.xRot, entity.yBodyRot).horizontal().normalize()
                    val sidewaysVector = forwardsVector.cross(Vec3(0.0, 1.0, 0.0))

                    val scale = entity.scale.toDouble()

                    val dir = forwardsVector.scale(forwards)
                        .add(sidewaysVector.scale(sideways))
                        .add(0.0, height * scale - entity.eyeHeight, 0.0)

                    DirectionalSweepParticleEffect(size * scale, dir.x, dir.y, dir.z)
                },
                offset = { entity ->
                    if (entity !is LivingEntity) return@ParticleData Vec3.ZERO

                    val forwardsVector = calculateViewVector(entity.xRot, entity.yBodyRot).horizontal().normalize()
                    val sidewaysVector = forwardsVector.cross(Vec3(0.0, 1.0, 0.0))
                    forwardsVector.scale(forwards)
                        .add(sidewaysVector.scale(sideways))
                        .add(0.0, height, 0.0)
                },
                count = 1,
                dist = { Vec3.ZERO },
                speed = 1.0,
            ),
            delay = 10,
        )
    }

    override fun getType(): ParticleType<*> = CustomParticleTypes.DIRECTIONAL_SWEEP_ATTACK
}