package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNodeTemplates
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier

object DungeonTreeSettings {
    val LAYOUT = dungeonTree {
        // main branches
        val (crystals1, crystals2) = chain("boss_crystals", DungeonTreeNodeTemplates.BossCrystals, start, 0, -30, 2)
        val (elites1, elites2) = chain("elites", DungeonTreeNodeTemplates.AdditionalElite, start, 30, 0, 2)
        val (equip1, equip2) = chain("equipment_drop_rate", DungeonTreeNodeTemplates.IncreasedEquipmentDropRate, start, -30, 0, 2)
        val (totems1, totems2) = chain("totems", DungeonTreeNodeTemplates.IncreasedTotemProbability, start, 0, 30, 2)

        // keystones at the end of each branch
        node("greater_opposition", DungeonTreeNodeTemplates.GreaterOpposition, 0, -90, crystals2)
        node("endless_evil", DungeonTreeNodeTemplates.EndlessEvil, 90, 0, elites2)
        node("fortunes_echo", DungeonTreeNodeTemplates.FortunesEcho, -90, 0, equip2)
        node("exalted_totems", DungeonTreeNodeTemplates.ExaltedTotem, 0, 90, totems2)

        // bandits / scarred one (top & right)
        val bandits1 = node("bandits_1", DungeonTreeNodeTemplates.AdditionalBandit, 30, -60, crystals2)
        val bandits2 = node("bandits_2", DungeonTreeNodeTemplates.AdditionalBandit, 30, -120, bandits1)
        val bandits3 = node("bandits_3", DungeonTreeNodeTemplates.AdditionalBandit, 60, -120, bandits2)
        node("ruthless_outlaws", DungeonTreeNodeTemplates.RuthlessOutlaws, 30, -150, bandits2)

        val scarred1 = node("scarred_one_1", DungeonTreeNodeTemplates.IncreasedScarredOneProbability, 60, -30, elites2)
        val scarred2 = node("scarred_one_2", DungeonTreeNodeTemplates.IncreasedScarredOneProbability, 120, -30, scarred1)
        val scarred3 = node("scarred_one_3", DungeonTreeNodeTemplates.IncreasedScarredOneProbability, 120, -60, scarred2)
        node("sweetened_deal", DungeonTreeNodeTemplates.SweetenedDeal, 150, -30, scarred2)
        node("captives_gratitude", DungeonTreeNodeTemplates.CaptivesGratitude, 120, -120, scarred3, bandits3)
        node("rampage", DungeonTreeNodeTemplates.Rampage, 60, -60, bandits1, scarred1)

        // elites (right)
        val elites3 = node("elites_3", DungeonTreeNodeTemplates.AdditionalElite, 60, 30, elites2)
        val elites4 = node("elites_4", DungeonTreeNodeTemplates.AdditionalElite, 120, 30, elites3)
        val elites5 = node("elites_5", DungeonTreeNodeTemplates.AdditionalElite, 120, 60, elites4)
        node("bigger_threats", DungeonTreeNodeTemplates.BiggerThreats, 150, 30, elites4)
        link(elites4, scarred2)

        // boss crystals (left top)
        val dup1 = node("duplicate_boss_crystals_1", DungeonTreeNodeTemplates.DuplicateBossCrystals, -30, -60, crystals2)
        val dup2 = node("duplicate_boss_crystals_2", DungeonTreeNodeTemplates.DuplicateBossCrystals, -30, -120, dup1)
        val dup3 = node("duplicate_boss_crystals_3", DungeonTreeNodeTemplates.DuplicateBossCrystals, -60, -120, dup2)
        node("worthy_challenger", DungeonTreeNodeTemplates.WorthyChallenger, -30, -150, dup2)
        link(dup2, bandits2)

        // equipment (left)
        val equip3 = node("equipment_drop_rate_3", DungeonTreeNodeTemplates.IncreasedEquipmentDropRate, -60, -30, equip2)
        val equip4 = node("equipment_drop_rate_4", DungeonTreeNodeTemplates.IncreasedEquipmentDropRate, -120, -30, equip3)
        val equip5 = node("equipment_drop_rate_5", DungeonTreeNodeTemplates.IncreasedEquipmentDropRate, -120, -60, equip4)
        node("fabled_gear", DungeonTreeNodeTemplates.FabledGear, -150, -30, equip4)
        node("unleashed_power", DungeonTreeNodeTemplates.UnleashedPower, -60, -60, equip3, dup1)
        node("remnants_of_power", DungeonTreeNodeTemplates.RemnantsOfPower, -120, -120, equip5, dup3)

        // loot goblins (left bottom)
        val goblins1 = node("loot_goblins_1", DungeonTreeNodeTemplates.AdditionalLootGoblin, -60, 30, equip2)
        val goblins2 = node("loot_goblins_2", DungeonTreeNodeTemplates.AdditionalLootGoblin, -120, 30, goblins1)
        val goblins3 = node("loot_goblins_3", DungeonTreeNodeTemplates.AdditionalLootGoblin, -120, 60, goblins2)
        node("legacy_of_greed", DungeonTreeNodeTemplates.LegacyOfGreed, -150, 30, goblins2)
        link(goblins2, equip4)

        // totem encounters (bottom)
        val totemEnemy1 = node("additional_totem_enemy_1", DungeonTreeNodeTemplates.AdditionalTotemEnemy, 30, 60, totems2)
        val totemEnemy2 = node("additional_totem_enemy_2", DungeonTreeNodeTemplates.AdditionalTotemEnemy, 30, 120, totemEnemy1)
        val totemEnemy3 = node("additional_totem_enemy_3", DungeonTreeNodeTemplates.AdditionalTotemEnemy, 60, 120, totemEnemy2)
        node("profane_might", DungeonTreeNodeTemplates.ProfaneMight, 30, 150, totemEnemy2)
        node("growing_horde", DungeonTreeNodeTemplates.GrowingHorde, 120, 120, totemEnemy3, elites5)
        node("totem_guard", DungeonTreeNodeTemplates.TotemGuard, 60, 60, totemEnemy1, elites3)

        val totemEquip1 = node("equipment_drop_rate_totem_enemies_1", DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate, -30, 60, totems2)
        val totemEquip2 = node("equipment_drop_rate_totem_enemies_2", DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate, -30, 120, totemEquip1)
        val totemEquip3 = node("equipment_drop_rate_totem_enemies_3", DungeonTreeNodeTemplates.TotemIncreasedEquipmentDropRate, -60, 120, totemEquip2)
        node("profane_resolve", DungeonTreeNodeTemplates.ProfaneResolve, -30, 150, totemEquip2)
        node("totem_thief", DungeonTreeNodeTemplates.TotemThief, -60, 60, goblins1, totemEquip1)
        link(totemEnemy2, totemEquip2)

        node("blessed_armaments", DungeonTreeNodeTemplates.BlessedArmaments, -120, 120, goblins3, totemEquip3)
    }

    const val PINNACLE_BOSS_SKILL_POINTS = 3
    const val DUNGEON_CLEAR_SKILL_POINTS = 1

    val CLEAR_DUNGEON_SKILL_POINT_RANGE = (2..10)

    val BEASTWEAVER_ADVANCEMENT_ID = IdentifierUtil.default("beastweaver")
    val DEMONKIN_ADVANCEMENT_ID = IdentifierUtil.default("demonkin")
    val CLEAR_DUNGEON_LEVEL_ADVANCEMENT_ID: (Int) -> Identifier = { IdentifierUtil.default("clear_dungeon_level_$it") }

    val ADVANCEMENT_SKILL_POINTS = mapOf(
        BEASTWEAVER_ADVANCEMENT_ID to PINNACLE_BOSS_SKILL_POINTS,
        DEMONKIN_ADVANCEMENT_ID to PINNACLE_BOSS_SKILL_POINTS,
    ) + CLEAR_DUNGEON_SKILL_POINT_RANGE.map { CLEAR_DUNGEON_LEVEL_ADVANCEMENT_ID(it) to DUNGEON_CLEAR_SKILL_POINTS }

    val UNLOCKED_SKILL_POINT_TEXT = Component.translatable("text.mcendgame.dungeon_tree.unlocked_skill_point.base").withStyle(ChatFormatting.GREEN)
        .append(
            Component.translatable("text.mcendgame.dungeon_tree.unlocked_skill_point.dungeon_tree")
                .withStyle(
                    Style.EMPTY
                        .withColor(ChatFormatting.GOLD)
                        .withClickEvent(ClickEvent.RunCommand(DungeonTreeCommand.NAME))
                        .withHoverEvent(HoverEvent.ShowText(Component.translatable("text.mcendgame.dungeon_tree.unlocked_skill_point.hover")))
                )
        )
}