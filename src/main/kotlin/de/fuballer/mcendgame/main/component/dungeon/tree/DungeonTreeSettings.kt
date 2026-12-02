package de.fuballer.mcendgame.main.component.dungeon.tree

import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.custom_attribute.data.ValueFormats
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

object DungeonTreeSettings {
    private const val NAME_KEY = "mcendgame.dungeon_tree.name."
    private const val DESC_KEY = "mcendgame.dungeon_tree.desc."

    private const val ADDITIONAL_ELITE_PROBABILITY = 0.25
    private const val ADDITIONAL_LOOT_GOBLIN_PROBABILITY = 0.2
    private const val INCREASED_TOTEM_PROBABILITY = 0.25
    private const val INCREASED_BOSS_CRYSTALS = 0.2
    private const val INCREASED_EQUIPMENT_DROP_RATE = 0.15

    private val ADDITIONAL_ELITE__STACK = Items.WITHER_SKELETON_SKULL.defaultInstance
    private val ADDITIONAL_LOOT_GOBLIN_STACK = Items.GOLDEN_CHESTPLATE.defaultInstance
    private val INCREASED_TOTEM_PROBABILITY_STACK = CustomBlocks.TOTEM_STATUE.asItem().defaultInstance
    private val INCREASED_BOSS_CRYSTALS_STACK = CrystalItems.REFORGE_CRYSTAL.defaultInstance
    private val INCREASED_EQUIPMENT_DROP_RATE_STACK = Items.CHAINMAIL_CHESTPLATE.defaultInstance

    val START_NODE = DungeonTreeNode(
        "start",
        0, 0,
        listOf(),
        false,
        ItemStack.EMPTY,
        Component.literal(""),
        listOf(),
    )

    val NODES = listOf(
        START_NODE,
        DungeonTreeNode(
            "elites_1",
            0, -30,
            listOf("start", "elites_2"),
            false,
            ADDITIONAL_ELITE__STACK,
            Component.translatable(NAME_KEY + "elites"),
            listOf(
                Component.translatable(DESC_KEY + "additional_elite_probability", ValueFormats.formatDouble(ADDITIONAL_ELITE_PROBABILITY * 100))
            ),
        ),
        DungeonTreeNode(
            "elites_2",
            0, -60,
            listOf("elites_1"),
            false,
            ADDITIONAL_ELITE__STACK,
            Component.translatable(NAME_KEY + "elites"),
            listOf(
                Component.translatable(DESC_KEY + "additional_elite_probability", ValueFormats.formatDouble(ADDITIONAL_ELITE_PROBABILITY * 100))
            ),
        ),
        DungeonTreeNode(
            "totems_1",
            0, 30,
            listOf("start", "totems_2"),
            false,
            INCREASED_TOTEM_PROBABILITY_STACK,
            Component.translatable(NAME_KEY + "totems"),
            listOf(
                Component.translatable(DESC_KEY + "increased_totem_probability", ValueFormats.formatDoubleSigned(INCREASED_TOTEM_PROBABILITY * 100))
            ),
        ),
        DungeonTreeNode(
            "totems_2",
            0, 60,
            listOf("totems_1"),
            false,
            INCREASED_TOTEM_PROBABILITY_STACK,
            Component.translatable(NAME_KEY + "totems"),
            listOf(
                Component.translatable(DESC_KEY + "increased_totem_probability", ValueFormats.formatDoubleSigned(INCREASED_TOTEM_PROBABILITY * 100))
            ),
        ),
        DungeonTreeNode(
            "boss_crystals_1",
            30, 0,
            listOf("start", "boss_crystals_2"),
            false,
            INCREASED_BOSS_CRYSTALS_STACK,
            Component.translatable(NAME_KEY + "boss_crystals"),
            listOf(
                Component.translatable(DESC_KEY + "increased_boss_crystals", ValueFormats.formatDoubleSigned(INCREASED_BOSS_CRYSTALS * 100))
            ),
        ),
        DungeonTreeNode(
            "boss_crystals_2",
            60, 0,
            listOf("boss_crystals_1", "additional_boss"),
            false,
            INCREASED_BOSS_CRYSTALS_STACK,
            Component.translatable(NAME_KEY + "boss_crystals"),
            listOf(
                Component.translatable(DESC_KEY + "increased_boss_crystals", ValueFormats.formatDoubleSigned(INCREASED_BOSS_CRYSTALS * 100))
            ),
        ),
        DungeonTreeNode(
            "greater_opposition",
            90, 0,
            listOf("boss_crystals_2"),
            true,
            Items.DRAGON_HEAD.defaultInstance,
            Component.translatable(NAME_KEY + "greater_opposition"),
            listOf(
                Component.translatable(DESC_KEY + "additional_boss")
            ),
        ),
        DungeonTreeNode(
            "equipment_drop_rate_1",
            -30, 0,
            listOf("start", "equipment_drop_rate_2"),
            false,
            INCREASED_EQUIPMENT_DROP_RATE_STACK,
            Component.translatable(NAME_KEY + "equipment_drop_rate"),
            listOf(
                Component.translatable(DESC_KEY + "increased_equipment_drop_rate", ValueFormats.formatDoubleSigned(INCREASED_EQUIPMENT_DROP_RATE * 100))
            ),
        ),
        DungeonTreeNode(
            "equipment_drop_rate_2",
            -60, 0,
            listOf("equipment_drop_rate_1"),
            false,
            INCREASED_EQUIPMENT_DROP_RATE_STACK,
            Component.translatable(NAME_KEY + "equipment_drop_rate"),
            listOf(
                Component.translatable(DESC_KEY + "increased_equipment_drop_rate", ValueFormats.formatDoubleSigned(INCREASED_EQUIPMENT_DROP_RATE * 100))
            ),
        ),
        DungeonTreeNode(
            "loot_goblins_1",
            -60, 30,
            listOf("equipment_drop_rate_2", "loot_goblins_2"),
            false,
            ADDITIONAL_LOOT_GOBLIN_STACK,
            Component.translatable(NAME_KEY + "loot_goblins"),
            listOf(
                Component.translatable(DESC_KEY + "additional_loot_goblin_probability", ValueFormats.formatDouble(ADDITIONAL_LOOT_GOBLIN_PROBABILITY * 100))
            ),
        ),
        DungeonTreeNode(
            "loot_goblins_2",
            -90, 30,
            listOf("loot_goblins_1"),
            false,
            ADDITIONAL_LOOT_GOBLIN_STACK,
            Component.translatable(NAME_KEY + "loot_goblins"),
            listOf(
                Component.translatable(DESC_KEY + "additional_loot_goblin_probability", ValueFormats.formatDouble(ADDITIONAL_LOOT_GOBLIN_PROBABILITY * 100))
            ),
        ),
    )

    fun getNodeFromId(id: String) = NODES.firstOrNull { node -> node.id == id }
}