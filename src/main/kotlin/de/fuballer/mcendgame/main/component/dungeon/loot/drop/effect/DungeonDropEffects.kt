package de.fuballer.mcendgame.main.component.dungeon.loot.drop.effect

import de.fuballer.mcendgame.main.component.dungeon.loot.drop.ItemColor
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.particles.PowerParticleOption
import net.minecraft.sounds.SoundEvents

object DungeonDropEffects {
    val UNIQUE = uniqueDropEffect(ItemColor.UNIQUE, ParticleTypes.FLAME, 0.03)
    val UNIQUE_PLAYER_DROPPED = DungeonDropEffect(glowColor = ItemColor.UNIQUE)

    val ASPECT = uniqueDropEffect(ItemColor.ASPECT, ParticleTypes.SOUL_FIRE_FLAME, 0.03)
    val ASPECT_PLAYER_DROPPED = DungeonDropEffect(glowColor = ItemColor.ASPECT)

    val CRYSTAL = uniqueDropEffect(ItemColor.CRYSTAL, PowerParticleOption.create(ParticleTypes.DRAGON_BREATH, 1.0F), 0.03)
    val CRYSTAL_PLAYER_DROPPED = DungeonDropEffect(glowColor = ItemColor.CRYSTAL)

    val TOTEM_BASIC = uniqueDropEffect(ItemColor.TOTEM_BASIC, ParticleTypes.TOTEM_OF_UNDYING, 0.5)
    val TOTEM_BASIC_PLAYER_DROPPED = DungeonDropEffect(glowColor = ItemColor.TOTEM_BASIC)

    val TOTEM_EFFECT = uniqueDropEffect(ItemColor.TOTEM_EFFECT, ParticleTypes.TOTEM_OF_UNDYING, 0.5)
    val TOTEM_EFFECT_PLAYER_DROPPED = DungeonDropEffect(glowColor = ItemColor.TOTEM_EFFECT)

    val TOTEM_ULTIMATE = uniqueDropEffect(ItemColor.TOTEM_ULTIMATE, ParticleTypes.TOTEM_OF_UNDYING, 0.5)
    val TOTEM_ULTIMATE_PLAYER_DROPPED = DungeonDropEffect(glowColor = ItemColor.TOTEM_ULTIMATE)

    private fun uniqueDropEffect(glowColor: ItemColor, particleType: ParticleOptions, particleSpeed: Double) =
        DungeonDropEffect(SoundEvents.ENCHANTMENT_TABLE_USE, particleType, glowColor)
            .withVolume(2F)
            .withParticleCount(20)
            .withParticleSpeed(particleSpeed)
}
