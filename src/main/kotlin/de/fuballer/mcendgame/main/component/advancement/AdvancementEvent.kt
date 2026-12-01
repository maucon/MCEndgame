package de.fuballer.mcendgame.main.component.advancement

/**
 * Events that can complete a [McEndgameTrigger] criterion.
 *
 * [id] is what ends up in the advancement JSON. It intentionally does not follow the enum names,
 * so renaming a constant never silently breaks existing criteria.
 */
enum class AdvancementEvent(val id: String) {
    JOIN_DUNGEON("join_dungeon"),
    COMPLETE_DUNGEON("complete_dungeon"),
    BOSS_KILLED("boss_killed"),
    DUNGEON_LEVEL_REACHED("dungeon_level_reached"),
    CRYSTAL_FORGED("crystal_forged"),
    DEMONIC_CRUCIBLE_USED("demonic_crucible_used"),
    DEMONIC_CRUCIBLE_JOINED("demonic_crucible_joined"),
    ASPECT_USED("aspect_used"),
    SCARRED_ONE_DEAL_ACCEPTED("scarred_one_deal_accepted"),
    TOTEM_ENCOUNTER_STARTED("totem_encounter_started"),
    TOTEM_ENCOUNTER_COMPLETED("totem_encounter_completed"),
    TOTEM_SLOTTED("totem_slotted"),
    ELITE_KILLED("elite_killed"),
    LOOT_GOBLIN_KILLED("loot_goblin_killed"),
    BANDIT_KILLED("bandit_killed"),
}
