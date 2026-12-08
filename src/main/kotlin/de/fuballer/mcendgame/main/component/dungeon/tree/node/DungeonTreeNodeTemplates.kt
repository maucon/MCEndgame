package de.fuballer.mcendgame.main.component.dungeon.tree.node

import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.dungeon.enemy.boss.DungeonBossSettings
import de.fuballer.mcendgame.main.component.dungeon.enemy.boss.DungeonBossSettings.BOSS_KILLED_MESSAGE_PREFIX
import de.fuballer.mcendgame.main.component.item.custom.armor.CustomArmorItems
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItems
import de.fuballer.mcendgame.main.component.item.custom.aspect.item.special.sigil.SigilSettings
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Items

object DungeonTreeNodeTemplates {
    object Start : NodeTemplate("start", type = NodeType.START, descriptionProvider = { listOf() })

    object BossCrystals : NodeTemplate("boss_crystals", { CrystalItems.REFORGE_CRYSTAL.defaultInstance }, descriptionProvider = {
        listOf(desc("increased_boss_crystals", pctSigned(BossCrystals.INCREASED_BOSS_CRYSTALS)))
    }) {
        const val INCREASED_BOSS_CRYSTALS = 0.2
    }

    object GreaterOpposition : NodeTemplate("greater_opposition", { Items.DRAGON_HEAD.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("additional_boss"))
    })

    object AdditionalElite : NodeTemplate("elites", { Items.WITHER_SKELETON_SKULL.defaultInstance }, descriptionProvider = {
        listOf(desc("additional_elite_probability", pct(AdditionalElite.ADDITIONAL_ELITE_PROBABILITY)))
    }) {
        const val ADDITIONAL_ELITE_PROBABILITY = 0.25
    }

    object BiggerThreats : NodeTemplate("bigger_threats", { Items.DRAGON_HEAD.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("boss_elite_probability", pctSigned(BiggerThreats.BOSS_ELITE_PROBABILITY)))
    }) {
        const val BOSS_ELITE_PROBABILITY = 0.4
    }

    object EndlessEvil : NodeTemplate("endless_evil", { Items.WITHER_SKELETON_SKULL.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("elite_spawn_elite_on_death_probability", pctSigned(EndlessEvil.ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY)))
    }) {
        const val ELITE_SPAWN_ELITE_ON_DEATH_PROBABILITY = 0.3
    }

    object IncreasedTotemProbability : NodeTemplate("totems", { CustomBlocks.TOTEM_STATUE.asItem().defaultInstance }, descriptionProvider = {
        listOf(desc("increased_totem_probability", pctSigned(IncreasedTotemProbability.INCREASED_TOTEM_PROBABILITY)))
    }) {
        const val INCREASED_TOTEM_PROBABILITY = 0.35
    }

    object ExaltedTotem : NodeTemplate("exalted_totems", { CustomBlocks.TOTEM_STATUE.asItem().defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(
            desc("exalted_totem_probability", pctSigned(ExaltedTotem.EXALTED_TOTEM_PROBABILITY)),
            desc("exalted_totem_additional_enemies", ExaltedTotem.EXALTED_TOTEM_ENEMY_COUNT),
            desc("exalted_totem_lucky"),
        )
    }) {
        const val EXALTED_TOTEM_PROBABILITY = 0.4
        const val EXALTED_TOTEM_ENEMY_COUNT = 3
    }

    object IncreasedEquipmentDropRate : NodeTemplate("equipment_drop_rate", { Items.CHAINMAIL_CHESTPLATE.defaultInstance }, descriptionProvider = {
        listOf(desc("increased_equipment_drop_rate", pctSigned(IncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE)))
    }) {
        const val INCREASED_EQUIPMENT_DROP_RATE = 0.15
    }

    object BlessedArmaments : NodeTemplate("blessed_armaments", { Items.DIAMOND_CHESTPLATE.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("equipment_material_upgrade_probability", pctSigned(BlessedArmaments.EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY)))
    }) {
        const val EQUIPMENT_MATERIAL_UPGRADE_PROBABILITY = 0.35
    }

    object FortunesEcho : NodeTemplate("fortunes_echo", { Items.RABBIT_FOOT.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("duplicate_dropped_equipment_probability", pctSigned(FortunesEcho.DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY)))
    }) {
        const val DUPLICATE_DROPPED_EQUIPMENT_PROBABILITY = 0.4
    }

    object AdditionalBandit : NodeTemplate("bandits", { Items.NETHERITE_AXE.defaultInstance }, descriptionProvider = {
        listOf(desc("additional_bandit_probability", pct(AdditionalBandit.ADDITIONAL_BANDIT_PROBABILITY)))
    }) {
        const val ADDITIONAL_BANDIT_PROBABILITY = 0.3
    }

    object RuthlessOutlaws : NodeTemplate("ruthless_outlaws", { Items.NETHERITE_AXE.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(
            desc("bandits_more_damage", pct(RuthlessOutlaws.BANDIT_MORE_DAMAGE)),
            desc("bandits_less_damage_taken", pct(RuthlessOutlaws.BANDIT_LESS_DAMAGE_TAKEN)),
            desc("duplicate_bandit_crystals_probability", pctSigned(RuthlessOutlaws.DUPLICATE_BANDIT_CRYSTALS_PROBABILITY)),
        )
    }) {
        const val BANDIT_MORE_DAMAGE = 0.2
        const val BANDIT_LESS_DAMAGE_TAKEN = 0.2
        const val DUPLICATE_BANDIT_CRYSTALS_PROBABILITY = 0.4
    }

    object CaptivesGratitude : NodeTemplate("captives_gratitude", { Items.IRON_BARS.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("bandit_spawn_scarred_one_on_death_probability", pct(CaptivesGratitude.BANDIT_SPAWN_SCARRED_ONE_ON_DEATH_PROBABILITY)))
    }) {
        const val BANDIT_SPAWN_SCARRED_ONE_ON_DEATH_PROBABILITY = 0.2
    }

    object DuplicateBossCrystals : NodeTemplate("duplicate_boss_crystals", { CrystalItems.REFORGE_CRYSTAL.defaultInstance }, descriptionProvider = {
        listOf(desc("duplicate_boss_crystals_probability", pctSigned(DuplicateBossCrystals.DUPLICATE_BOSS_CRYSTALS_PROBABILITY)))
    }) {
        const val DUPLICATE_BOSS_CRYSTALS_PROBABILITY = 0.2
    }

    object WorthyChallenger : NodeTemplate(
        "worthy_challenger", { AspectItems.DEMONIC_KEY.defaultInstance }, NodeType.MAJOR,
        infoProvider = { listOf(desc("sigil_drop_restriction", SigilSettings.getMinDropLevel())) },
        descriptionProvider = { listOf(desc("increased_boss_sigil_probability", pctSigned(WorthyChallenger.INCREASED_BOSS_SIGIL_PROBABILITY))) },
    ) {
        const val INCREASED_BOSS_SIGIL_PROBABILITY = 0.75
    }

    object IncreasedScarredOneProbability : NodeTemplate("scarred_one", { AspectItems.ASPECT_OF_DUALITY.defaultInstance }, descriptionProvider = {
        listOf(desc("increased_scarred_one_probability", pctSigned(IncreasedScarredOneProbability.INCREASED_SCARRED_ONE_PROBABILITY)))
    }) {
        const val INCREASED_SCARRED_ONE_PROBABILITY = 0.5
    }

    object SweetenedDeal : NodeTemplate("sweetened_deal", { AspectItems.ASPECT_OF_DUALITY.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("scarred_one_additional_positive", SweetenedDeal.ADDITIONAL_POSITIVE_PACT_EFFECTS))
    }) {
        const val ADDITIONAL_POSITIVE_PACT_EFFECTS = 2
    }

    object AdditionalTotemEnemy : NodeTemplate("additional_totem_enemy", { Items.SKELETON_SPAWN_EGG.defaultInstance }, descriptionProvider = {
        listOf(desc("additional_totem_enemy"))
    })

    object GrowingHorde : NodeTemplate("growing_horde", { Items.SKELETON_SPAWN_EGG.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("increased_enemies", pctSigned(GrowingHorde.INCREASED_ENEMIES)))
    }) {
        const val INCREASED_ENEMIES = 0.25
    }

    object ProfaneMight : NodeTemplate("profane_might", { Items.NETHERITE_SWORD.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("allies_more_damage", pct(ProfaneMight.ALLIES_MORE_DAMAGE)))
    }) {
        const val ALLIES_MORE_DAMAGE = 0.25
    }

    object TotemIncreasedEquipmentDropRate : NodeTemplate("equipment_drop_rate_totem_enemies", { Items.CHAINMAIL_CHESTPLATE.defaultInstance }, descriptionProvider = {
        listOf(desc("increased_equipment_drop_rate_totem_enemies", pctSigned(TotemIncreasedEquipmentDropRate.INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES)))
    }) {
        const val INCREASED_EQUIPMENT_DROP_RATE_TOTEM_ENEMIES = 1.0
    }

    object ProfaneResolve : NodeTemplate("profane_resolve", { Items.SHIELD.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("allies_less_damage_taken", pct(ProfaneResolve.ALLIES_LESS_DAMAGE_TAKEN)))
    }) {
        const val ALLIES_LESS_DAMAGE_TAKEN = 0.15
    }

    object AdditionalLootGoblin : NodeTemplate("loot_goblins", { Items.GOLDEN_CHESTPLATE.defaultInstance }, descriptionProvider = {
        listOf(desc("additional_loot_goblin_probability", pct(AdditionalLootGoblin.ADDITIONAL_LOOT_GOBLIN_PROBABILITY)))
    }) {
        const val ADDITIONAL_LOOT_GOBLIN_PROBABILITY = 0.2
    }

    object LegacyOfGreed : NodeTemplate("legacy_of_greed", { Items.GOLDEN_CHESTPLATE.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("magic_find_on_loot_goblin_killed", "%+d".format(LegacyOfGreed.MAGIC_FIND_ON_LOOT_GOBLIN_KILLED)))
    }) {
        const val MAGIC_FIND_ON_LOOT_GOBLIN_KILLED = 15
    }

    object FabledGear : NodeTemplate("fabled_gear", { CustomArmorItems.VOIDWEAVER.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("increased_unique_equipment_probability", pctSigned(FabledGear.INCREASED_UNIQUE_EQUIPMENT_PROBABILITY)))
    }) {
        const val INCREASED_UNIQUE_EQUIPMENT_PROBABILITY = 1.0
    }

    object RemnantsOfPower : NodeTemplate("remnants_of_power", { CustomArmorItems.BROODMOTHER.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("increased_boss_unique_probability", pctSigned(RemnantsOfPower.INCREASED_BOSS_UNIQUE_PROBABILITY)))
    }) {
        const val INCREASED_BOSS_UNIQUE_PROBABILITY = 0.5
    }

    object Rampage : NodeTemplate("rampage", { Items.ENCHANTED_GOLDEN_APPLE.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(
            desc("gain_increased_damage_on_bandit_killed", pctSigned(Rampage.INC_DAMAGE_ON_BANDIT_KILLED)),
            desc("gain_increased_movement_speed_on_elite_killed", pctSigned(Rampage.INC_MOVEMENT_SPEED_ON_ELITE_KILLED)),
            desc("gain_less_damage_taken_on_boss_killed", pct(Rampage.LESS_DAMAGE_TAKEN_ON_BOSS_KILLED)),
        )
    }) {
        const val INC_DAMAGE_ON_BANDIT_KILLED = 0.1
        const val INC_MOVEMENT_SPEED_ON_ELITE_KILLED = 0.08
        const val LESS_DAMAGE_TAKEN_ON_BOSS_KILLED = 0.06
    }

    object UnleashedPower : NodeTemplate(
        "unleashed_power", { Items.NETHER_STAR.defaultInstance }, NodeType.MAJOR,
        descriptionProvider = { listOf(desc("killing_bosses_enhances_all_enemies")) },
        infoProvider = {
            listOf(
                desc("enhance"),
                desc("enhance_more_damage", pct(DungeonBossSettings.MORE_DAMAGE_PER_KILLED_BOSS)),
                desc("enhance_less_damage_taken", pct(DungeonBossSettings.LESS_DAMAGE_TAKEN_PER_KILLED_BOSS)),
                desc("enhance_increased_loot", pctSigned(DungeonBossSettings.INCREASED_LOOT_PER_KILLED_BOSS)),
            )
        },
    ) {
        val ENHANCES_ENEMIES_MESSAGE = BOSS_KILLED_MESSAGE_PREFIX.copy().append(
            Component.translatable("text.mcendgame.dungeon.remaining_enemies_enhanced")
                .withStyle { style -> style.withBold(false).withColor(ChatFormatting.AQUA) }
        )
    }

    object TotemThief : NodeTemplate("totem_thief", { Items.GOLDEN_CHESTPLATE.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("totem_additional_loot_goblin"))
    })

    object TotemGuard : NodeTemplate("totem_guard", { Items.WITHER_SKELETON_SKULL.defaultInstance }, NodeType.MAJOR, descriptionProvider = {
        listOf(desc("totem_additional_elite"))
    })
}