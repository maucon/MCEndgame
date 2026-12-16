package de.fuballer.mcendgame.main.component.item.custom.aspect.item.special.sigil

import kotlin.math.min

object SigilSettings {
    const val SCORCHED_SIGIL_DROP_MIN_LEVEL = 10
    const val VERDANT_SIGIL_DROP_MIN_LEVEL = 10

    fun getMinDropLevel() = min(SCORCHED_SIGIL_DROP_MIN_LEVEL, VERDANT_SIGIL_DROP_MIN_LEVEL)
}