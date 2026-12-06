package de.fuballer.mcendgame.main.component.dungeon.tree

enum class DungeonTreeNode(
    val id: String,
    val xPos: Int = 0,
    val yPos: Int = 0,
    val template: DungeonTreeNodeSettings.NodeTemplate,
) {
    START("start", template = DungeonTreeNodeSettings.START_TEMPLATE),
    BOSS_CRYSTALS_1(
        "boss_crystals_1",
        0, -30,
        DungeonTreeNodeSettings.BOSS_CRYSTALS_TEMPLATE,
    ),
    BOSS_CRYSTALS_2(
        "boss_crystals_2",
        0, -60,
        DungeonTreeNodeSettings.BOSS_CRYSTALS_TEMPLATE,
    ),
    GREATER_OPPOSITION(
        "greater_opposition",
        0, -90,
        DungeonTreeNodeSettings.GREATER_OPPOSITION_TEMPLATE,
    ),
    ELITES_1(
        "elites_1",
        30, 0,
        DungeonTreeNodeSettings.ADDITIONAL_ELITE_TEMPLATE,
    ),
    ELITES_2(
        "elites_2",
        60, 0,
        DungeonTreeNodeSettings.ADDITIONAL_ELITE_TEMPLATE,
    ),
    ENDLESS_EVIL(
        "endless_evil",
        90, 0,
        DungeonTreeNodeSettings.ENDLESS_EVIL_TEMPLATE,
    ),
    ELITES_3(
        "elites_3",
        60, 30,
        DungeonTreeNodeSettings.ADDITIONAL_ELITE_TEMPLATE,
    ),
    ELITES_4(
        "elites_4",
        120, 30,
        DungeonTreeNodeSettings.ADDITIONAL_ELITE_TEMPLATE,
    ),
    ELITES_5(
        "elites_5",
        120, 60,
        DungeonTreeNodeSettings.ADDITIONAL_ELITE_TEMPLATE,
    ),
    BIGGER_THREATS(
        "bigger_threats",
        150, 30,
        DungeonTreeNodeSettings.BIGGER_THREATS_TEMPLATE,
    ),
    TOTEMS_1(
        "totems_1",
        0, 30,
        DungeonTreeNodeSettings.INCREASED_TOTEM_PROBABILITY_TEMPLATE,
    ),
    TOTEMS_2(
        "totems_2",
        0, 60,
        DungeonTreeNodeSettings.INCREASED_TOTEM_PROBABILITY_TEMPLATE,
    ),
    EXALTED_TOTEMS(
        "exalted_totems",
        0, 90,
        DungeonTreeNodeSettings.EXALTED_TOTEM_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_1(
        "equipment_drop_rate_1",
        -30, 0,
        DungeonTreeNodeSettings.INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_2(
        "equipment_drop_rate_2",
        -60, 0,
        DungeonTreeNodeSettings.INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_3(
        "equipment_drop_rate_3",
        -60, -30,
        DungeonTreeNodeSettings.INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_4(
        "equipment_drop_rate_4",
        -120, -30,
        DungeonTreeNodeSettings.INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_5(
        "equipment_drop_rate_5",
        -120, -60,
        DungeonTreeNodeSettings.INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    FORTUNES_ECHO(
        "fortunes_echo",
        -90, 0,
        DungeonTreeNodeSettings.FORTUNES_ECHO_TEMPLATE,
    ),
    BANDITS_1(
        "bandits_1",
        30, -60,
        DungeonTreeNodeSettings.ADDITIONAL_BANDIT_TEMPLATE,
    ),
    BANDITS_2(
        "bandits_2",
        30, -120,
        DungeonTreeNodeSettings.ADDITIONAL_BANDIT_TEMPLATE,
    ),
    BANDITS_3(
        "bandits_3",
        60, -120,
        DungeonTreeNodeSettings.ADDITIONAL_BANDIT_TEMPLATE,
    ),
    CAPTIVES_GRATITUDE(
        "captives_gratitude",
        120, -120,
        DungeonTreeNodeSettings.CAPTIVES_GRATITUDE_TEMPLATE,
    ),
    RUTHLESS_OUTLAWS(
        "ruthless_outlaws",
        30, -150,
        DungeonTreeNodeSettings.RUTHLESS_OUTLAWS_TEMPLATE,
    ),
    DUPLICATE_BOSS_CRYSTALS_1(
        "duplicate_boss_crystals_1",
        -30, -60,
        DungeonTreeNodeSettings.DUPLICATE_BOSS_CRYSTALS_TEMPLATE,
    ),
    DUPLICATE_BOSS_CRYSTALS_2(
        "duplicate_boss_crystals_2",
        -30, -120,
        DungeonTreeNodeSettings.DUPLICATE_BOSS_CRYSTALS_TEMPLATE,
    ),
    DUPLICATE_BOSS_CRYSTALS_3(
        "duplicate_boss_crystals_3",
        -60, -120,
        DungeonTreeNodeSettings.DUPLICATE_BOSS_CRYSTALS_TEMPLATE,
    ),
    WORTHY_CHALLENGER(
        "worthy_challenger",
        -30, -150,
        DungeonTreeNodeSettings.WORTHY_CHALLENGER_TEMPLATE,
    ),
    SCARRED_ONE_1(
        "scarred_one_1",
        60, -30,
        DungeonTreeNodeSettings.INCREASED_SCARRED_ONE_PROBABILITY_TEMPLATE,
    ),
    SCARRED_ONE_2(
        "scarred_one_2",
        120, -30,
        DungeonTreeNodeSettings.INCREASED_SCARRED_ONE_PROBABILITY_TEMPLATE,
    ),
    SCARRED_ONE_3(
        "scarred_one_3",
        120, -60,
        DungeonTreeNodeSettings.INCREASED_SCARRED_ONE_PROBABILITY_TEMPLATE,
    ),
    SWEETENED_DEAL(
        "sweetened_deal",
        150, -30,
        DungeonTreeNodeSettings.SWEETENED_DEAL_TEMPLATE,
    ),
    ADDITIONAL_TOTEM_ENEMY_1(
        "additional_totem_enemy_1",
        30, 60,
        DungeonTreeNodeSettings.ADDITIONAL_TOTEM_ENEMY_TEMPLATE,
    ),
    ADDITIONAL_TOTEM_ENEMY_2(
        "additional_totem_enemy_2",
        30, 120,
        DungeonTreeNodeSettings.ADDITIONAL_TOTEM_ENEMY_TEMPLATE,
    ),
    ADDITIONAL_TOTEM_ENEMY_3(
        "additional_totem_enemy_3",
        60, 120,
        DungeonTreeNodeSettings.ADDITIONAL_TOTEM_ENEMY_TEMPLATE,
    ),
    PROFANE_MIGHT(
        "profane_might",
        30, 150,
        DungeonTreeNodeSettings.PROFANE_MIGHT_TEMPLATE,
    ),
    GROWING_HORDE(
        "growing_horde",
        120, 120,
        DungeonTreeNodeSettings.GROWING_HORDE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_TOTEM_ENEMIES_1(
        "equipment_drop_rate_totem_enemies_1",
        -30, 60,
        DungeonTreeNodeSettings.TOTEM_INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_TOTEM_ENEMIES_2(
        "equipment_drop_rate_totem_enemies_2",
        -30, 120,
        DungeonTreeNodeSettings.TOTEM_INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    EQUIPMENT_DROP_RATE_TOTEM_ENEMIES_3(
        "equipment_drop_rate_totem_enemies_3",
        -60, 120,
        DungeonTreeNodeSettings.TOTEM_INCREASED_EQUIPMENT_DROP_RATE_TEMPLATE,
    ),
    PROFANE_RESOLVE(
        "profane_resolve",
        -30, 150,
        DungeonTreeNodeSettings.PROFANE_RESOLVE_TEMPLATE,
    ),
    LOOT_GOBLINS_1(
        "loot_goblins_1",
        -60, 30,
        DungeonTreeNodeSettings.ADDITIONAL_LOOT_GOBLIN_TEMPLATE,
    ),
    LOOT_GOBLINS_2(
        "loot_goblins_2",
        -120, 30,
        DungeonTreeNodeSettings.ADDITIONAL_LOOT_GOBLIN_TEMPLATE,
    ),
    LOOT_GOBLINS_3(
        "loot_goblins_3",
        -120, 60,
        DungeonTreeNodeSettings.ADDITIONAL_LOOT_GOBLIN_TEMPLATE,
    ),
    LEGACY_OF_GREED(
        "legacy_of_greed",
        -150, 30,
        DungeonTreeNodeSettings.LEGACY_OF_GREED_TEMPLATE,
    ),
    BLESSED_ARMAMENTS(
        "blessed_armaments",
        -120, 120,
        DungeonTreeNodeSettings.BLESSED_ARMAMENTS_TEMPLATE,
    ),
    FABLED_GEAR(
        "fabled_gear",
        -150, -30,
        DungeonTreeNodeSettings.FABLED_GEAR_TEMPLATE,
    ),
    REMNANTS_OF_POWER(
        "remnants_of_power",
        -120, -120,
        DungeonTreeNodeSettings.REMNANTS_OF_POWER_TEMPLATE,
    ),
    RAMPAGE(
        "rampage",
        60, -60,
        DungeonTreeNodeSettings.RAMPAGE_TEMPLATE,
    ),
    UNLEASHED_POWER(
        "unleashed_power",
        -60, -60,
        DungeonTreeNodeSettings.UNLEASHED_POWER_TEMPLATE,
    ),
    TOTEM_THIEF(
        "totem_thief",
        -60, 60,
        DungeonTreeNodeSettings.TOTEM_THIEF_TEMPLATE,
    ),
    TOTEM_GUARD(
        "totem_guard",
        60, 60,
        DungeonTreeNodeSettings.TOTEM_GUARD_TEMPLATE,
    ),
    ;

    companion object {
        fun fromId(id: String) = entries.firstOrNull { it.id == id }
    }
}