package de.fuballer.mcendgame.main.component.advancement

enum class AdvancementEvent(val id: String) {
    JOIN_DUNGEON("join_dungeon"),
    BOSS_KILLED("boss_killed"),
    DUNGEON_COMPLETED("dungeon_completed"),
    CRYSTAL_FORGED("crystal_forged"),
    DEMONIC_CRUCIBLE_USED("demonic_crucible_used"),
    DEMONIC_CRUCIBLE_JOINED("demonic_crucible_joined"),
    ASPECT_USED("aspect_used"),
    SCARRED_ONE_DEAL_ACCEPTED("scarred_one_deal_accepted"),
    TOTEM_ENCOUNTER_STARTED("totem_encounter_started"),
    ELITE_KILLED("elite_killed"),
    LOOT_GOBLIN_KILLED("loot_goblin_killed"),
    BANDIT_KILLED("bandit_killed"),
    ITEM_CORRUPTED("item_corrupted"),
}