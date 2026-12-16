package de.fuballer.mcendgame.main.component.item.custom.aspect.item.special.sigil.verdant

import de.fuballer.mcendgame.main.component.dungeon.type.DungeonType
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.particle.ParticleData
import de.fuballer.mcendgame.main.component.entity.custom.attack.data.sound.RangeDefinedSoundData
import de.fuballer.mcendgame.main.component.item.custom.aspect.item.special.sigil.SigilItem
import de.fuballer.mcendgame.main.component.item.custom.aspect.item.special.sigil.SigilSettings
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItem
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import de.fuballer.mcendgame.main.util.random.RandomUtil
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.phys.Vec3

class VerdantSigil(
    settings: Properties,
) : SigilItem(settings) {
    companion object {
        private const val BASE_DROP_PROBABILITY = 0.05
        private const val DROP_PROBABILITY_PER_LEVEL = 0.0025
    }

    override val minBossLevel = 10
    override val minDropLevel = SigilSettings.VERDANT_SIGIL_DROP_MIN_LEVEL
    override fun getDropProbability(level: Int) = if (level < minDropLevel) 0.0 else BASE_DROP_PROBABILITY + DROP_PROBABILITY_PER_LEVEL * (level - minDropLevel)

    override val dungeonType = DungeonType.BEASTWEAVERS_GROVE

    override fun getCrystalItems(
        level: Int,
        lootMultiplier: Double,
        finalBoss: Boolean,
    ): List<CrystalItem> {
        val probability = level / 10.0 * lootMultiplier
        val count = RandomUtil.rollCount(probability)
        return List(count) { CrystalItems.IMITATION_CRYSTAL }
    }

    override val bossDeathParticles = listOf(
        ParticleData(
            particle = { _, _ -> ParticleTypes.LARGE_SMOKE },
            offset = { _ -> Vec3(0.0, 1.0, 0.0) },
            count = 30,
            dist = { Vec3.ZERO },
            speed = 0.5,
        ),
        ParticleData(
            particle = { _, _ -> ParticleTypes.WHITE_SMOKE },
            offset = { _ -> Vec3(0.0, 1.0, 0.0) },
            count = 100,
            dist = { Vec3.ZERO },
            speed = 0.5,
        ),
        ParticleData(
            particle = { _, _ -> ParticleTypes.SPORE_BLOSSOM_AIR },
            offset = { _ -> Vec3(0.0, 1.0, 0.0) },
            count = 100,
            dist = { Vec3(0.5, 0.5, 0.5) },
            speed = 1.0,
        ),
    )

    override val bossDeathSounds = listOf(
        RangeDefinedSoundData(
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE.value(),
            { 1f },
            { 1F },
            SoundSource.PLAYERS,
            range = 64.0,
        )
    )
}