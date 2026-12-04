package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.custom_attribute.data.ValueFormats
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItems
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Items

object DungeonTreeNodeSettings {
    private const val NAME_KEY = "mcendgame.dungeon_tree.name."
    private const val DESC_KEY = "mcendgame.dungeon_tree.desc."

    val BOSS_CRYSTALS_STACK = CrystalItems.REFORGE_CRYSTAL.defaultInstance
    val INCREASED_BOSS_CRYSTALS_NAME = Component.translatable(NAME_KEY + "boss_crystals")
    const val INCREASED_BOSS_CRYSTALS = 0.2
    val INCREASED_BOSS_CRYSTALS_DESC = Component.translatable(DESC_KEY + "increased_boss_crystals", ValueFormats.formatDoubleSigned(INCREASED_BOSS_CRYSTALS * 100))

    val GREATER_OPPOSITION_STACK = Items.DRAGON_HEAD.defaultInstance
    val GREATER_OPPOSITION_NAME = Component.translatable(NAME_KEY + "greater_opposition")
    val GREATER_OPPOSITION_DESC = Component.translatable(DESC_KEY + "additional_boss")

    val ADDITIONAL_ELITE_STACK = Items.WITHER_SKELETON_SKULL.defaultInstance
    val ADDITIONAL_ELITE_NAME = Component.translatable(NAME_KEY + "elites")
    const val ADDITIONAL_ELITE_PROBABILITY = 0.25
    val ADDITIONAL_ELITE_DESC = Component.translatable(DESC_KEY + "additional_elite_probability", ValueFormats.formatDouble(ADDITIONAL_ELITE_PROBABILITY * 100))

    val ENDLESS_EVIL_STACK = Items.WITHER_SKELETON_SKULL.defaultInstance
    val ENDLESS_EVIL_NAME = Component.translatable(NAME_KEY + "endless_evil")
    const val ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY = 0.3
    val ENDLESS_EVIL_DESC = Component.translatable(DESC_KEY + "elite_spawn_elite_on_death_probability", ValueFormats.formatDouble(ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY * 100))

    val INCREASED_TOTEM_PROBABILITY_STACK = CustomBlocks.TOTEM_STATUE.asItem().defaultInstance
    val INCREASED_TOTEM_PROBABILITY_NAME = Component.translatable(NAME_KEY + "totems")
    const val INCREASED_TOTEM_PROBABILITY = 0.25
    val INCREASED_TOTEM_PROBABILITY_DESC = Component.translatable(DESC_KEY + "increased_totem_probability", ValueFormats.formatDoubleSigned(INCREASED_TOTEM_PROBABILITY * 100))

    val EXALTED_TOTEM_STACK = CustomBlocks.TOTEM_STATUE.asItem().defaultInstance
    val EXALTED_TOTEM_NAME = Component.translatable(NAME_KEY + "exalted_totems")
    const val EXALTED_TOTEM_PROBABILITY = 0.4
    const val EXALTED_TOTEM_ENEMY_COUNT = 3
    val EXALTED_TOTEM_DESC = listOf(
        Component.translatable(DESC_KEY + "exalted_totem_probability", ValueFormats.formatDouble(EXALTED_TOTEM_PROBABILITY * 100)),
        Component.translatable(DESC_KEY + "exalted_totem_additional_enemies", EXALTED_TOTEM_ENEMY_COUNT),
        Component.translatable(DESC_KEY + "exalted_totem_lucky"),
    )

    val INCREASED_EQUIPMENT_DROP_RATE_STACK = Items.CHAINMAIL_CHESTPLATE.defaultInstance
    val INCREASED_EQUIPMENT_DROP_RATE_NAME = Component.translatable(NAME_KEY + "equipment_drop_rate")
    const val INCREASED_EQUIPMENT_DROP_RATE = 0.15
    val INCREASED_EQUIPMENT_DROP_RATE_DESC = Component.translatable(DESC_KEY + "increased_equipment_drop_rate", ValueFormats.formatDoubleSigned(INCREASED_EQUIPMENT_DROP_RATE * 100))

    val FORTUNES_ECHO_STACK = Items.RABBIT_FOOT.defaultInstance
    val FORTUNES_ECHO_NAME = Component.translatable(NAME_KEY + "fortunes_echo")
    const val DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY = 0.4
    val FORTUNES_ECHO_DESC = Component.translatable(DESC_KEY + "duplicate_dropped_equipment_probability", ValueFormats.formatDouble(DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY * 100))

    val ADDITIONAL_BANDIT_STACK = Items.NETHERITE_AXE.defaultInstance
    val ADDITIONAL_BANDIT_NAME = Component.translatable(NAME_KEY + "bandits")
    const val ADDITIONAL_BANDIT_PROBABILITY = 0.3
    val ADDITIONAL_BANDIT_DESC = Component.translatable(DESC_KEY + "additional_bandit_probability", ValueFormats.formatDouble(ADDITIONAL_BANDIT_PROBABILITY * 100))

    val DUPLICATE_BOSS_CRYSTALS_STACK = CrystalItems.REFORGE_CRYSTAL.defaultInstance
    val DUPLICATE_BOSS_CRYSTALS_NAME = Component.translatable(NAME_KEY + "duplicate_boss_crystals")
    const val DUPLICATE_BOSS_CRYSTALS_PROBABILITY = 0.2
    val DUPLICATE_BOSS_CRYSTALS_DESC = Component.translatable(DESC_KEY + "duplicate_boss_crystals_probability", ValueFormats.formatDoubleSigned(DUPLICATE_BOSS_CRYSTALS_PROBABILITY * 100))

    val INCREASED_SCARRED_ONE_PROBABILITY_STACK = AspectItems.ASPECT_OF_DUALITY.defaultInstance
    val INCREASED_SCARRED_ONE_PROBABILITY_NAME = Component.translatable(NAME_KEY + "scarred_one")
    const val INCREASED_SCARRED_ONE_PROBABILITY = 0.5
    val INCREASED_SCARRED_ONE_PROBABILITY_DESC =
        Component.translatable(DESC_KEY + "increased_scarred_one_probability", ValueFormats.formatDoubleSigned(INCREASED_SCARRED_ONE_PROBABILITY * 100))

    val ADDITIONAL_TOTEM_ENEMY_STACK = Items.SKELETON_SPAWN_EGG.defaultInstance
    val ADDITIONAL_TOTEM_ENEMY_NAME = Component.translatable(NAME_KEY + "additional_totem_enemy")
    val ADDITIONAL_TOTEM_ENEMY_DESC = Component.translatable(DESC_KEY + "additional_totem_enemy")

    val TOTEM_INCREASED_EQUIPMENT_DROP_RATE_STACK = Items.CHAINMAIL_CHESTPLATE.defaultInstance
    val TOTEM_INCREASED_EQUIPMENT_DROP_RATE_NAME = Component.translatable(NAME_KEY + "equipment_drop_rate_totem_enemies")
    const val INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES = 1.0
    val TOTEM_INCREASED_EQUIPMENT_DROP_RATE_DESC =
        Component.translatable(DESC_KEY + "increased_equipment_drop_rate_totem_enemies", ValueFormats.formatDoubleSigned(INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES * 100))

    val ADDITIONAL_LOOT_GOBLIN_STACK = Items.GOLDEN_CHESTPLATE.defaultInstance
    val ADDITIONAL_LOOT_GOBLIN_NAME = Component.translatable(NAME_KEY + "loot_goblins")
    const val ADDITIONAL_LOOT_GOBLIN_PROBABILITY = 0.2
    val ADDITIONAL_LOOT_GOBLIN_DESC = Component.translatable(DESC_KEY + "additional_loot_goblin_probability", ValueFormats.formatDouble(ADDITIONAL_LOOT_GOBLIN_PROBABILITY * 100))

    val EQUIPMENT_MATERIAL_UPGRADE_STACK = Items.DIAMOND_CHESTPLATE.defaultInstance
    val EQUIPMENT_MATERIAL_UPGRADE_NAME = Component.translatable(NAME_KEY + "equipment_material_upgrade")
    const val EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY = 0.15
    val EQUIPMENT_MATERIAL_UPGRADE_DESC =
        Component.translatable(DESC_KEY + "equipment_material_upgrade_probability", ValueFormats.formatDoubleSigned(EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY * 100))

    val RAMPAGE_STACK = Items.ENCHANTED_GOLDEN_APPLE.defaultInstance
    val RAMPAGE_NAME = Component.translatable(NAME_KEY + "rampage")
    const val INC_DAMAGE_ON_BANDIT_KILLED = 0.1
    const val INC_MOVEMENT_SPEED_ON_ELITE_KILLED = 0.08
    const val LESS_DAMAGE_TAKEN_ON_BOSS_KILLED = 0.06
    val RAMPAGE_DESC = listOf(
        Component.translatable(DESC_KEY + "gain_increased_damage_on_bandit_killed", ValueFormats.formatDoubleSigned(INC_DAMAGE_ON_BANDIT_KILLED * 100)),
        Component.translatable(DESC_KEY + "gain_increased_movement_speed_on_elite_killed", ValueFormats.formatDoubleSigned(INC_MOVEMENT_SPEED_ON_ELITE_KILLED * 100)),
        Component.translatable(DESC_KEY + "gain_less_damage_taken_on_boss_killed", ValueFormats.formatDouble(LESS_DAMAGE_TAKEN_ON_BOSS_KILLED * 100)),
    )

    val UNLEASHED_POWER_STACK = Items.NETHER_STAR.defaultInstance
    val UNLEASHED_POWER_NAME = Component.translatable(NAME_KEY + "unleashed_power")
    val UNLEASHED_POWER_DESC = Component.translatable(DESC_KEY + "killing_bosses_empowers_all_enemies")

    val TOTEM_THIEF_STACK = Items.GOLDEN_CHESTPLATE.defaultInstance
    val TOTEM_THIEF_NAME = Component.translatable(NAME_KEY + "totem_thief")
    val TOTEM_THIEF_DESC = Component.translatable(DESC_KEY + "totem_additional_loot_goblin")

    val TOTEM_GUARD_STACK = Items.WITHER_SKELETON_SKULL.defaultInstance
    val TOTEM_GUARD_NAME = Component.translatable(NAME_KEY + "totem_guard")
    val TOTEM_GUARD_DESC = Component.translatable(DESC_KEY + "totem_additional_elite")

}