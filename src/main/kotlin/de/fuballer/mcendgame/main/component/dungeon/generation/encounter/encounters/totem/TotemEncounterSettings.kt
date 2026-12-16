package de.fuballer.mcendgame.main.component.dungeon.generation.encounter.encounters.totem

import de.fuballer.mcendgame.main.component.item.custom.totem.TotemItem
import de.fuballer.mcendgame.main.component.item.custom.totem.TotemItems
import de.fuballer.mcendgame.main.util.random.RandomOption
import de.fuballer.mcendgame.main.util.random.RandomUtil
import de.fuballer.mcendgame.main.util.random.SortableRandomOption
import net.minecraft.world.item.ItemStack
import kotlin.random.Random

object TotemEncounterSettings {
    const val BASE_PROBABILITY = 0.2 // per dungeon

    fun getEnemyCount(level: Int): Int {
        val random = Random.nextDouble(1 + level * 0.1)
        val additional = RandomUtil.rollCount(random)
        return 3 + additional
    }

    fun getTotemReward(dungeonLevel: Int, luckyTier: Boolean): ItemStack {
        val type = RandomUtil.pickOne(TOTEM_OPTIONS.filter { it.value <= dungeonLevel }.keys.toMutableList()).option
        val totem = type.totems.random()
        val tier = RandomUtil.pickBestOf(type.tiers.filter { it.value <= dungeonLevel }.keys.toMutableList(), if (luckyTier) 2 else 1).option
        return totem.getStack(tier) // max tier is handled in getStack
    }

    data class TotemType(
        val totems: List<TotemItem>,
        val tiers: Map<SortableRandomOption<Int>, Int>, // option<tier> to dungeon level requirement
    )

    val TOTEM_OPTIONS = mapOf(
        //basic
        RandomOption(
            1,
            TotemType(
                listOf(
                    TotemItems.TOTEM_OF_BASTION,
                    TotemItems.TOTEM_OF_FORCE,
                    TotemItems.TOTEM_OF_FORTRESS,
                    TotemItems.TOTEM_OF_FRENZY,
                    TotemItems.TOTEM_OF_GRACE,
                    TotemItems.TOTEM_OF_IMPACT,
                    TotemItems.TOTEM_OF_SWIFTNESS,
                    TotemItems.TOTEM_OF_THICKNESS,
                    TotemItems.TOTEM_OF_VANGUARD,
                    TotemItems.TOTEM_OF_RENEWAL,
                    TotemItems.TOTEM_OF_TEMPEST,
                    TotemItems.TOTEM_OF_DISPELLING,
                ),
                mapOf(
                    SortableRandomOption(15, 0, 0) to 0,
                    SortableRandomOption(5, 1, 1) to 5,
                    SortableRandomOption(1, 2, 2) to 10,
                )
            )
        ) to 0,

        //effect
        RandomOption(
            8,
            TotemType(
                listOf(
                    TotemItems.TOTEM_OF_DEFIANCE,
                    TotemItems.TOTEM_OF_RECOVERY,
                    TotemItems.TOTEM_OF_RIME,
                    TotemItems.TOTEM_OF_ONSLAUGHT,
                    TotemItems.TOTEM_OF_RESILIENCE,
                    TotemItems.TOTEM_OF_FURY,
                ),
                mapOf(
                    SortableRandomOption(15, 0, 0) to 6,
                    SortableRandomOption(5, 1, 1) to 10,
                    SortableRandomOption(1, 2, 2) to 14,
                )
            )
        ) to 6,

        // ultimate
        RandomOption(
            1,
            TotemType(
                listOf(
                    TotemItems.TOTEM_OF_VOLLEY,
                    TotemItems.TOTEM_OF_REACH,
                    TotemItems.TOTEM_OF_GIGANTISM,
                    TotemItems.TOTEM_OF_RESTORATION,
                ),
                mapOf(
                    SortableRandomOption(15, 0, 0) to 8,
                    SortableRandomOption(5, 1, 1) to 12,
                    SortableRandomOption(1, 2, 2) to 16,
                )
            )
        ) to 8,
    )
}