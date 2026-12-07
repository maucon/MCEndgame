package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.custom_attribute.data.ValueFormats
import de.fuballer.mcendgame.main.component.item.custom.armor.CustomArmorItems
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItems
import de.fuballer.mcendgame.main.component.item.custom.aspect.item.special.sigil.SigilSettings
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Items

object DungeonTreeNodeTemplates {
    private const val NAME_KEY = "mcendgame.dungeon_tree.name."
    private const val DESC_KEY = "mcendgame.dungeon_tree.desc."

    object Start : NodeTemplate(description = listOf(), type = NodeType.START)

    object BossCrystals : NodeTemplate(
        CrystalItems.REFORGE_CRYSTAL.defaultInstance,
        Component.translatable(NAME_KEY + "boss_crystals"),
        Component.translatable(DESC_KEY + "increased_boss_crystals", ValueFormats.formatDoubleSigned(BossCrystals.INCREASED_BOSS_CRYSTALS * 100)),
    ) {
        const val INCREASED_BOSS_CRYSTALS = 0.2
    }

    object GreaterOpposition : NodeTemplate(
        Items.DRAGON_HEAD.defaultInstance,
        Component.translatable(NAME_KEY + "greater_opposition"),
        Component.translatable(DESC_KEY + "additional_boss"),
        type = NodeType.BIG,
    )

    object AdditionalElite : NodeTemplate(
        Items.WITHER_SKELETON_SKULL.defaultInstance,
        Component.translatable(NAME_KEY + "elites"),
        Component.translatable(DESC_KEY + "additional_elite_probability", ValueFormats.formatDouble(AdditionalElite.ADDITIONAL_ELITE_PROBABILITY * 100)),
    ) {
        const val ADDITIONAL_ELITE_PROBABILITY = 0.25
    }

    object BiggerThreats : NodeTemplate(
        Items.DRAGON_HEAD.defaultInstance,
        Component.translatable(NAME_KEY + "bigger_threats"),
        Component.translatable(DESC_KEY + "boss_elite_probability", ValueFormats.formatDoubleSigned(BiggerThreats.BOSS_ELITE_PROBABILITY * 100)),
        type = NodeType.BIG,
    ) {
        const val BOSS_ELITE_PROBABILITY = 0.4
    }

    object EndlessEvil : NodeTemplate(
        Items.WITHER_SKELETON_SKULL.defaultInstance,
        Component.translatable(NAME_KEY + "endless_evil"),
        Component.translatable(DESC_KEY + "elite_spawn_elite_on_death_probability", ValueFormats.formatDouble(EndlessEvil.ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY * 100)),
        type = NodeType.BIG,
    ) {
        const val ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY = 0.3
    }

    object IncreasedTotemProbability : NodeTemplate(
        CustomBlocks.TOTEM_STATUE.asItem().defaultInstance,
        Component.translatable(NAME_KEY + "totems"),
        Component.translatable(DESC_KEY + "increased_totem_probability", ValueFormats.formatDoubleSigned(IncreasedTotemProbability.INCREASED_TOTEM_PROBABILITY * 100)),
    ) {
        const val INCREASED_TOTEM_PROBABILITY = 10.35
    }

    object ExaltedTotem : NodeTemplate(
        CustomBlocks.TOTEM_STATUE.asItem().defaultInstance,
        Component.translatable(NAME_KEY + "exalted_totems"),
        listOf(
            Component.translatable(DESC_KEY + "exalted_totem_probability", ValueFormats.formatDoubleSigned(ExaltedTotem.EXALTED_TOTEM_PROBABILITY * 100)),
            Component.translatable(DESC_KEY + "exalted_totem_additional_enemies", ExaltedTotem.EXALTED_TOTEM_ENEMY_COUNT),
            Component.translatable(DESC_KEY + "exalted_totem_lucky"),
        ),
        type = NodeType.BIG,
    ) {
        const val EXALTED_TOTEM_PROBABILITY = 0.4
        const val EXALTED_TOTEM_ENEMY_COUNT = 3
    }

    object IncreasedEquipmentDropRate : NodeTemplate(
        Items.CHAINMAIL_CHESTPLATE.defaultInstance,
        Component.translatable(NAME_KEY + "equipment_drop_rate"),
        Component.translatable(DESC_KEY + "increased_equipment_drop_rate", ValueFormats.formatDoubleSigned(IncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE * 100)),
    ) {
        const val INCREASED_EQUIPMENT_DROP_RATE = 0.15
    }

    object BlessedArmaments : NodeTemplate(
        Items.DIAMOND_CHESTPLATE.defaultInstance,
        Component.translatable(NAME_KEY + "blessed_armaments"),
        Component.translatable(DESC_KEY + "equipment_material_upgrade_probability", ValueFormats.formatDoubleSigned(BlessedArmaments.EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY * 100)),
        type = NodeType.BIG,
    ) {
        const val EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY = 0.35
    }

    object FortunesEcho : NodeTemplate(
        Items.RABBIT_FOOT.defaultInstance,
        Component.translatable(NAME_KEY + "fortunes_echo"),
        Component.translatable(DESC_KEY + "duplicate_dropped_equipment_probability", ValueFormats.formatDoubleSigned(FortunesEcho.DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY * 100)),
        type = NodeType.BIG,
    ) {
        const val DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY = 0.4
    }

    object AdditionalBandit : NodeTemplate(
        Items.NETHERITE_AXE.defaultInstance,
        Component.translatable(NAME_KEY + "bandits"),
        Component.translatable(DESC_KEY + "additional_bandit_probability", ValueFormats.formatDouble(AdditionalBandit.ADDITIONAL_BANDIT_PROBABILITY * 100)),
    ) {
        const val ADDITIONAL_BANDIT_PROBABILITY = 0.3
    }

    object RuthlessOutlaws : NodeTemplate(
        Items.NETHERITE_AXE.defaultInstance,
        Component.translatable(NAME_KEY + "ruthless_outlaws"),
        listOf(
            Component.translatable(DESC_KEY + "bandits_more_damage", ValueFormats.formatDouble(RuthlessOutlaws.BANDIT_MORE_DAMAGE * 100)),
            Component.translatable(DESC_KEY + "bandits_less_damage_taken", ValueFormats.formatDouble(RuthlessOutlaws.BANDIT_LESS_DAMAGE_TAKEN * 100)),
            Component.translatable(DESC_KEY + "duplicate_bandit_crystals_probability", ValueFormats.formatDoubleSigned(RuthlessOutlaws.DUPLICATE_BANDIT_CRYSTALS_PROBABILITY * 100)),
        ),
        type = NodeType.BIG,
    ) {
        const val BANDIT_MORE_DAMAGE = 0.2
        const val BANDIT_LESS_DAMAGE_TAKEN = 0.2
        const val DUPLICATE_BANDIT_CRYSTALS_PROBABILITY = 0.4
    }

    object CaptivesGratitude : NodeTemplate(
        Items.IRON_BARS.defaultInstance,
        Component.translatable(NAME_KEY + "captives_gratitude"),
        Component.translatable(
            DESC_KEY + "bandit_spawn_scarred_one_on_death_probability",
            ValueFormats.formatDouble(CaptivesGratitude.BANDIT_SPAWN_SCARRED_ONE_ON_DEATH_PROBABILITY * 100)
        ),
        type = NodeType.BIG,
    ) {
        const val BANDIT_SPAWN_SCARRED_ONE_ON_DEATH_PROBABILITY = 0.2
    }

    object DuplicateBossCrystals : NodeTemplate(
        CrystalItems.REFORGE_CRYSTAL.defaultInstance,
        Component.translatable(NAME_KEY + "duplicate_boss_crystals"),
        Component.translatable(DESC_KEY + "duplicate_boss_crystals_probability", ValueFormats.formatDoubleSigned(DuplicateBossCrystals.DUPLICATE_BOSS_CRYSTALS_PROBABILITY * 100)),
    ) {
        const val DUPLICATE_BOSS_CRYSTALS_PROBABILITY = 0.2
    }

    object WorthyChallenger : NodeTemplate(
        AspectItems.DEMONIC_KEY.defaultInstance,
        Component.translatable(NAME_KEY + "worthy_challenger"),
        Component.translatable(DESC_KEY + "increased_boss_sigil_probability", ValueFormats.formatDoubleSigned(WorthyChallenger.INCREASED_BOSS_SIGIL_PROBABILITY * 100)),
        listOf(Component.translatable(DESC_KEY + "sigil_drop_restriction", SigilSettings.getMinDropLevel())),
        type = NodeType.BIG,
    ) {
        const val INCREASED_BOSS_SIGIL_PROBABILITY = 0.75
    }

    object IncreasedScarredOneProbability : NodeTemplate(
        AspectItems.ASPECT_OF_DUALITY.defaultInstance,
        Component.translatable(NAME_KEY + "scarred_one"),
        Component.translatable(
            DESC_KEY + "increased_scarred_one_probability",
            ValueFormats.formatDoubleSigned(IncreasedScarredOneProbability.INCREASED_SCARRED_ONE_PROBABILITY * 100)
        ),
    ) {
        const val INCREASED_SCARRED_ONE_PROBABILITY = 0.5
    }

    object SweetenedDeal : NodeTemplate(
        AspectItems.ASPECT_OF_DUALITY.defaultInstance,
        Component.translatable(NAME_KEY + "sweetened_deal"),
        Component.translatable(DESC_KEY + "scarred_one_additional_positive", SweetenedDeal.ADDITIONAL_POSITIVE_PACT_EFFECTS),
        type = NodeType.BIG,
    ) {
        const val ADDITIONAL_POSITIVE_PACT_EFFECTS = 2
    }

    object AdditionalTotemEnemy : NodeTemplate(
        Items.SKELETON_SPAWN_EGG.defaultInstance,
        Component.translatable(NAME_KEY + "additional_totem_enemy"),
        Component.translatable(DESC_KEY + "additional_totem_enemy"),
    )

    object GrowingHorde : NodeTemplate(
        Items.SKELETON_SPAWN_EGG.defaultInstance,
        Component.translatable(NAME_KEY + "growing_horde"),
        Component.translatable(DESC_KEY + "increased_enemies", ValueFormats.formatDoubleSigned(GrowingHorde.INCREASED_ENEMIES * 100)),
        type = NodeType.BIG,
    ) {
        const val INCREASED_ENEMIES = 0.25
    }

    object ProfaneMight : NodeTemplate(
        Items.NETHERITE_SWORD.defaultInstance,
        Component.translatable(NAME_KEY + "profane_might"),
        Component.translatable(DESC_KEY + "allies_more_damage", ValueFormats.formatDouble(ProfaneMight.ALLIES_MORE_DAMAGE * 100)),
        type = NodeType.BIG,
    ) {
        const val ALLIES_MORE_DAMAGE = 0.25
    }

    object TotemIncreasedEquipmentDropRate : NodeTemplate(
        Items.CHAINMAIL_CHESTPLATE.defaultInstance,
        Component.translatable(NAME_KEY + "equipment_drop_rate_totem_enemies"),
        Component.translatable(
            DESC_KEY + "increased_equipment_drop_rate_totem_enemies",
            ValueFormats.formatDoubleSigned(TotemIncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES * 100)
        ),
    ) {
        const val INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES = 100.0
    }

    object ProfaneResolve : NodeTemplate(
        Items.SHIELD.defaultInstance,
        Component.translatable(NAME_KEY + "profane_resolve"),
        Component.translatable(DESC_KEY + "allies_less_damage_taken", ValueFormats.formatDouble(ProfaneResolve.ALLIES_LESS_DAMAGE_TAKEN * 100)),
        type = NodeType.BIG,
    ) {
        const val ALLIES_LESS_DAMAGE_TAKEN = 0.15
    }

    object AdditionalLootGoblin : NodeTemplate(
        Items.GOLDEN_CHESTPLATE.defaultInstance,
        Component.translatable(NAME_KEY + "loot_goblins"),
        Component.translatable(DESC_KEY + "additional_loot_goblin_probability", ValueFormats.formatDouble(AdditionalLootGoblin.ADDITIONAL_LOOT_GOBLIN_PROBABILITY * 100)),
    ) {
        const val ADDITIONAL_LOOT_GOBLIN_PROBABILITY = 0.2
    }

    object LegacyOfGreed : NodeTemplate(
        Items.GOLDEN_CHESTPLATE.defaultInstance,
        Component.translatable(NAME_KEY + "legacy_of_greed"),
        Component.translatable(DESC_KEY + "magic_find_on_loot_goblin_killed", "%+d".format(LegacyOfGreed.MAGIC_FIND_ON_LOOT_GOBLIN_KILLED)),
        type = NodeType.BIG,
    ) {
        const val MAGIC_FIND_ON_LOOT_GOBLIN_KILLED = 15
    }

    object FabledGear : NodeTemplate(
        CustomArmorItems.VOIDWEAVER.defaultInstance,
        Component.translatable(NAME_KEY + "fabled_gear"),
        Component.translatable(DESC_KEY + "increased_unique_equipment_probability", ValueFormats.formatDoubleSigned(FabledGear.INCREASED_UNIQUE_EQUIPMENT_PROBABILITY * 100)),
        type = NodeType.BIG,
    ) {
        const val INCREASED_UNIQUE_EQUIPMENT_PROBABILITY = 1.0
    }

    object RemnantsOfPower : NodeTemplate(
        CustomArmorItems.BROODMOTHER.defaultInstance,
        Component.translatable(NAME_KEY + "remnants_of_power"),
        Component.translatable(DESC_KEY + "increased_boss_unique_probability", ValueFormats.formatDoubleSigned(RemnantsOfPower.INCREASED_BOSS_UNIQUE_PROBABILITY * 100)),
        type = NodeType.BIG,
    ) {
        const val INCREASED_BOSS_UNIQUE_PROBABILITY = 0.5
    }

    object Rampage : NodeTemplate(
        Items.ENCHANTED_GOLDEN_APPLE.defaultInstance,
        Component.translatable(NAME_KEY + "rampage"),
        listOf(
            Component.translatable(DESC_KEY + "gain_increased_damage_on_bandit_killed", ValueFormats.formatDoubleSigned(Rampage.INC_DAMAGE_ON_BANDIT_KILLED * 100)),
            Component.translatable(DESC_KEY + "gain_increased_movement_speed_on_elite_killed", ValueFormats.formatDoubleSigned(Rampage.INC_MOVEMENT_SPEED_ON_ELITE_KILLED * 100)),
            Component.translatable(DESC_KEY + "gain_less_damage_taken_on_boss_killed", ValueFormats.formatDouble(Rampage.LESS_DAMAGE_TAKEN_ON_BOSS_KILLED * 100)),
        ),
        type = NodeType.BIG,
    ) {
        const val INC_DAMAGE_ON_BANDIT_KILLED = 0.1
        const val INC_MOVEMENT_SPEED_ON_ELITE_KILLED = 0.08
        const val LESS_DAMAGE_TAKEN_ON_BOSS_KILLED = 0.06
    }

    object UnleashedPower : NodeTemplate(
        Items.NETHER_STAR.defaultInstance,
        Component.translatable(NAME_KEY + "unleashed_power"),
        Component.translatable(DESC_KEY + "killing_bosses_empowers_all_enemies"),
        type = NodeType.BIG,
    )

    object TotemThief : NodeTemplate(
        Items.GOLDEN_CHESTPLATE.defaultInstance,
        Component.translatable(NAME_KEY + "totem_thief"),
        Component.translatable(DESC_KEY + "totem_additional_loot_goblin"),
        type = NodeType.BIG,
    )

    object TotemGuard : NodeTemplate(
        Items.WITHER_SKELETON_SKULL.defaultInstance,
        Component.translatable(NAME_KEY + "totem_guard"),
        Component.translatable(DESC_KEY + "totem_additional_elite"),
        type = NodeType.BIG,
    )
}