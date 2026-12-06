package de.fuballer.mcendgame.main.component.dungeon.tree.node

enum class DungeonTreeNode(
    val id: String,
    val xPos: Int = 0,
    val yPos: Int = 0,
    val template: NodeTemplate,
) {
    START("start", template = DungeonTreeNodeTemplates.Start),
    BOSS_CRYSTALS_1(
        "boss_crystals_1",
        0, -30,
        DungeonTreeNodeTemplates.BossCrystals,
    ),
    BOSS_CRYSTALS_2(
        "boss_crystals_2",
        0, -60,
        DungeonTreeNodeTemplates.BossCrystals,
    ),
    GREATER_OPPOSITION(
        "greater_opposition",
        0, -90,
        DungeonTreeNodeTemplates.GreaterOpposition,
    ),
    ELITES_1(
        "elites_1",
        30, 0,
        DungeonTreeNodeTemplates.AdditionalElite,
    ),
    ELITES_2(
        "elites_2",
        60, 0,
        DungeonTreeNodeTemplates.AdditionalElite,
    ),
    ENDLESS_EVIL(
        "endless_evil",
        90, 0,
        DungeonTreeNodeTemplates.EndlessEvil,
    ),
    ELITES_3(
        "elites_3",
        60, 30,
        DungeonTreeNodeTemplates.AdditionalElite,
    ),
    ELITES_4(
        "elites_4",
        120, 30,
        DungeonTreeNodeTemplates.AdditionalElite,
    ),
    ELITES_5(
        "elites_5",
        120, 60,
        DungeonTreeNodeTemplates.AdditionalElite,
    ),
    BIGGER_THREATS(
        "bigger_threats",
        150, 30,
        DungeonTreeNodeTemplates.BiggerThreats,
    ),
    TOTEMS_1(
        "totems_1",
        0, 30,
        DungeonTreeNodeTemplates.IncreasedTotemProbability,
    ),
    TOTEMS_2(
        "totems_2",
        0, 60,
        DungeonTreeNodeTemplates.IncreasedTotemProbability,
    ),
    EXALTED_TOTEMS(
        "exalted_totems",
        0, 90,
        DungeonTreeNodeTemplates.ExaltedTotem,
    ),
    EQUIPMENT_DROP_RATE_1(
        "equipment_drop_rate_1",
        -30, 0,
        DungeonTreeNodeTemplates.IncreasedEquipmentDropRate,
    ),
    EQUIPMENT_DROP_RATE_2(
        "equipment_drop_rate_2",
        -60, 0,
        DungeonTreeNodeTemplates.IncreasedEquipmentDropRate,
    ),
    EQUIPMENT_DROP_RATE_3(
        "equipment_drop_rate_3",
        -60, -30,
        DungeonTreeNodeTemplates.IncreasedEquipmentDropRate,
    ),
    EQUIPMENT_DROP_RATE_4(
        "equipment_drop_rate_4",
        -120, -30,
        DungeonTreeNodeTemplates.IncreasedEquipmentDropRate,
    ),
    EQUIPMENT_DROP_RATE_5(
        "equipment_drop_rate_5",
        -120, -60,
        DungeonTreeNodeTemplates.IncreasedEquipmentDropRate,
    ),
    FORTUNES_ECHO(
        "fortunes_echo",
        -90, 0,
        DungeonTreeNodeTemplates.FortunesEcho,
    ),
    BANDITS_1(
        "bandits_1",
        30, -60,
        DungeonTreeNodeTemplates.AdditionalBandit,
    ),
    BANDITS_2(
        "bandits_2",
        30, -120,
        DungeonTreeNodeTemplates.AdditionalBandit,
    ),
    BANDITS_3(
        "bandits_3",
        60, -120,
        DungeonTreeNodeTemplates.AdditionalBandit,
    ),
    CAPTIVES_GRATITUDE(
        "captives_gratitude",
        120, -120,
        DungeonTreeNodeTemplates.CaptivesGratitude,
    ),
    RUTHLESS_OUTLAWS(
        "ruthless_outlaws",
        30, -150,
        DungeonTreeNodeTemplates.RuthlessOutlaws,
    ),
    DUPLICATE_BOSS_CRYSTALS_1(
        "duplicate_boss_crystals_1",
        -30, -60,
        DungeonTreeNodeTemplates.DuplicateBossCrystals,
    ),
    DUPLICATE_BOSS_CRYSTALS_2(
        "duplicate_boss_crystals_2",
        -30, -120,
        DungeonTreeNodeTemplates.DuplicateBossCrystals,
    ),
    DUPLICATE_BOSS_CRYSTALS_3(
        "duplicate_boss_crystals_3",
        -60, -120,
        DungeonTreeNodeTemplates.DuplicateBossCrystals,
    ),
    WORTHY_CHALLENGER(
        "worthy_challenger",
        -30, -150,
        DungeonTreeNodeTemplates.WorthyChallenger,
    ),
    SCARRED_ONE_1(
        "scarred_one_1",
        60, -30,
        DungeonTreeNodeTemplates.IncreasedScarredOneProbability,
    ),
    SCARRED_ONE_2(
        "scarred_one_2",
        120, -30,
        DungeonTreeNodeTemplates.IncreasedScarredOneProbability,
    ),
    SCARRED_ONE_3(
        "scarred_one_3",
        120, -60,
        DungeonTreeNodeTemplates.IncreasedScarredOneProbability,
    ),
    SWEETENED_DEAL(
        "sweetened_deal",
        150, -30,
        DungeonTreeNodeTemplates.SweetenedDeal,
    ),
    ADDITIONAL_TOTEM_ENEMY_1(
        "additional_totem_enemy_1",
        30, 60,
        DungeonTreeNodeTemplates.AdditionalTotemEnemy,
    ),
    ADDITIONAL_TOTEM_ENEMY_2(
        "additional_totem_enemy_2",
        30, 120,
        DungeonTreeNodeTemplates.AdditionalTotemEnemy,
    ),
    ADDITIONAL_TOTEM_ENEMY_3(
        "additional_totem_enemy_3",
        60, 120,
        DungeonTreeNodeTemplates.AdditionalTotemEnemy,
    ),
    PROFANE_MIGHT(
        "profane_might",
        30, 150,
        DungeonTreeNodeTemplates.ProfaneMight,
    ),
    GROWING_HORDE(
        "growing_horde",
        120, 120,
        DungeonTreeNodeTemplates.GrowingHorde,
    ),
    EQUIPMENT_DROP_RATE_TOTEM_ENEMIES_1(
        "equipment_drop_rate_totem_enemies_1",
        -30, 60,
        DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate,
    ),
    EQUIPMENT_DROP_RATE_TOTEM_ENEMIES_2(
        "equipment_drop_rate_totem_enemies_2",
        -30, 120,
        DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate,
    ),
    EQUIPMENT_DROP_RATE_TOTEM_ENEMIES_3(
        "equipment_drop_rate_totem_enemies_3",
        -60, 120,
        DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate,
    ),
    PROFANE_RESOLVE(
        "profane_resolve",
        -30, 150,
        DungeonTreeNodeTemplates.ProfaneResolve,
    ),
    LOOT_GOBLINS_1(
        "loot_goblins_1",
        -60, 30,
        DungeonTreeNodeTemplates.AdditionalLootGoblin,
    ),
    LOOT_GOBLINS_2(
        "loot_goblins_2",
        -120, 30,
        DungeonTreeNodeTemplates.AdditionalLootGoblin,
    ),
    LOOT_GOBLINS_3(
        "loot_goblins_3",
        -120, 60,
        DungeonTreeNodeTemplates.AdditionalLootGoblin,
    ),
    LEGACY_OF_GREED(
        "legacy_of_greed",
        -150, 30,
        DungeonTreeNodeTemplates.LegacyOfGreed,
    ),
    BLESSED_ARMAMENTS(
        "blessed_armaments",
        -120, 120,
        DungeonTreeNodeTemplates.BlessedArmaments,
    ),
    FABLED_GEAR(
        "fabled_gear",
        -150, -30,
        DungeonTreeNodeTemplates.FabledGear,
    ),
    REMNANTS_OF_POWER(
        "remnants_of_power",
        -120, -120,
        DungeonTreeNodeTemplates.RemnantsOfPower,
    ),
    RAMPAGE(
        "rampage",
        60, -60,
        DungeonTreeNodeTemplates.Rampage,
    ),
    UNLEASHED_POWER(
        "unleashed_power",
        -60, -60,
        DungeonTreeNodeTemplates.UnleashedPower,
    ),
    TOTEM_THIEF(
        "totem_thief",
        -60, 60,
        DungeonTreeNodeTemplates.TotemThief,
    ),
    TOTEM_GUARD(
        "totem_guard",
        60, 60,
        DungeonTreeNodeTemplates.TotemGuard,
    ),
    ;

    companion object {
        fun fromId(id: String) = entries.firstOrNull { it.id == id }
    }
}