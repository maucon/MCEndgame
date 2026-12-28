package de.fuballer.mcendgame.main.component.dungeon.enemy.equipment

import de.fuballer.mcendgame.main.component.dungeon.enemy.equipment.data.EquipmentTag
import de.fuballer.mcendgame.main.component.dungeon.enemy.equipment.data.TaggedEquipment
import de.fuballer.mcendgame.main.component.item.equipment.Equipment
import de.fuballer.mcendgame.main.component.item.equipment.armor.Boots
import de.fuballer.mcendgame.main.component.item.equipment.armor.Chestplate
import de.fuballer.mcendgame.main.component.item.equipment.armor.Helmet
import de.fuballer.mcendgame.main.component.item.equipment.armor.Leggings
import de.fuballer.mcendgame.main.component.item.equipment.tool.*
import de.fuballer.mcendgame.main.util.random.RandomOption
import de.fuballer.mcendgame.main.util.random.RandomUtil
import de.fuballer.mcendgame.main.util.random.SortableRandomOption
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.item.equipment.trim.TrimMaterial
import net.minecraft.world.item.equipment.trim.TrimMaterials
import net.minecraft.world.item.equipment.trim.TrimPattern
import net.minecraft.world.item.equipment.trim.TrimPatterns
import kotlin.random.Random

object EquipmentGenerationSettings {
    private const val EQUIPMENT_ROLL_TRIES_PER_TIER = 0.5
    fun calculateEquipmentRollTries(mapTier: Int) = 1 + (mapTier * EQUIPMENT_ROLL_TRIES_PER_TIER).toInt()

    fun getUniqueEquipmentBaseProbability(level: Int) = 0.0005 + (level * 0.0000125)

    val UNIQUE_EQUIPMENT = listOf(
        RandomOption(100, TaggedEquipment.forBothHands(Sword.TWINFIRE)),
        RandomOption(100, TaggedEquipment.forBothHands(Sword.BLOODHARVEST)),
        RandomOption(100, TaggedEquipment.forBothHands(Sword.SERPENTS_FANG)),
        RandomOption(100, TaggedEquipment.forBothHands(Sword.NIGHTREAVER)),
        RandomOption(100, TaggedEquipment.forBothHands(Sword.RADIANT_DAWN)),
        RandomOption(100, TaggedEquipment.forBothHands(Axe.FATESPLITTER)),
        //RandomOption(100, TaggedEquipment.forBothHands(Sword.SEETHING_MALICE)), drops from thal veyra boss
        //RandomOption(100, TaggedEquipment.forBothHands(Sword.SCORCHING_HUNGER)), drops from thar zul boss
        //RandomOption(100, TaggedEquipment.forBothHands(Mace.GRAVEBREAKER)), drops from bonecrusher boss
        //RandomOption(100, TaggedEquipment.forBothHands(Sword.CLAWS_OF_THE_BEAR)), drops from beastweaver boss

        RandomOption(100, TaggedEquipment(Helmet.ICEBORNE, EquipmentSlot.HEAD)),
        RandomOption(100, TaggedEquipment(Helmet.EMBERCHANT, EquipmentSlot.HEAD)),
        RandomOption(100, TaggedEquipment(Helmet.DRUIDS_HELMET, EquipmentSlot.HEAD)),
        RandomOption(100, TaggedEquipment(Helmet.WITHER_ROSE_HELMET, EquipmentSlot.HEAD)),
        RandomOption(100, TaggedEquipment(Helmet.SUEDE_HELMET, EquipmentSlot.HEAD)),
        RandomOption(100, TaggedEquipment(Helmet.ABYSSAL_MASK, EquipmentSlot.HEAD)),
        //RandomOption(100, TaggedEquipment(Helmet.CROWN_OF_THE_STAG, EquipmentSlot.HEAD)), drops from beastweaver boss

        RandomOption(100, TaggedEquipment(Chestplate.BOUND_ABYSS, EquipmentSlot.CHEST)),
        RandomOption(100, TaggedEquipment(Chestplate.DRUIDS_CHESTPLATE, EquipmentSlot.CHEST)),
        RandomOption(100, TaggedEquipment(Chestplate.WITHER_ROSE_CHESTPLATE, EquipmentSlot.CHEST)),
        RandomOption(100, TaggedEquipment(Chestplate.SUEDE_CHESTPLATE, EquipmentSlot.CHEST)),
        RandomOption(100, TaggedEquipment(Chestplate.VOIDWEAVER, EquipmentSlot.CHEST)),
        //RandomOption(100, TaggedEquipment(Chestplate.BROODMOTHER, EquipmentSlot.CHEST)), drops from arachne boss
        //RandomOption(100, TaggedEquipment(Chestplate.SKIN_OF_THE_RHINO, EquipmentSlot.CHEST)), drops from beastweaver boss

        RandomOption(100, TaggedEquipment(Leggings.LAMIAS_GIFT, EquipmentSlot.LEGS)),
        RandomOption(100, TaggedEquipment(Leggings.LAMIAS_GIFT, EquipmentSlot.LEGS)),
        RandomOption(100, TaggedEquipment(Leggings.DRUIDS_LEGGINGS, EquipmentSlot.LEGS)),
        RandomOption(100, TaggedEquipment(Leggings.WITHER_ROSE_LEGGINGS, EquipmentSlot.LEGS)),
        RandomOption(100, TaggedEquipment(Leggings.SUEDE_LEGGINGS, EquipmentSlot.LEGS)),
        RandomOption(100, TaggedEquipment(Leggings.STONEWARD, EquipmentSlot.LEGS)),
        RandomOption(100, TaggedEquipment(Leggings.GILDED_TEMPEST, EquipmentSlot.LEGS)),
        //RandomOption(100, TaggedEquipment(Leggings.LAMIAS_CURSE, EquipmentSlot.LEGS)), drops from rattling death boss
        //RandomOption(100, TaggedEquipment(Leggings.WINDSTRIDER, EquipmentSlot.LEGS)), drops from elf duelist boss

        RandomOption(100, TaggedEquipment(Boots.DRUIDS_BOOTS, EquipmentSlot.FEET)),
        RandomOption(100, TaggedEquipment(Boots.WITHER_ROSE_BOOTS, EquipmentSlot.FEET)),
        RandomOption(100, TaggedEquipment(Boots.SUEDE_BOOTS, EquipmentSlot.FEET)),
        RandomOption(100, TaggedEquipment(Boots.MOONSHADOW, EquipmentSlot.FEET)),
        //RandomOption(100, TaggedEquipment(Boots.EMBERREIGN, EquipmentSlot.FEET)), drops from beakburn boss
        //RandomOption(100, TaggedEquipment(Boots.GEISTERGALOSCHEN, EquipmentSlot.FEET)), drops from final boss with aspect of ghosts

        RandomOption(100, TaggedEquipment.forRangedWeapon(Bow.WINDSTRING)),
        RandomOption(100, TaggedEquipment.forRangedWeapon(Bow.HAILSTORM)),
        RandomOption(100, TaggedEquipment.forRangedWeapon(Bow.DUSK_PIERCER)),

        RandomOption(100, TaggedEquipment(Horn.VERDANT_ECHO, EquipmentSlot.OFFHAND)),
        RandomOption(100, TaggedEquipment(Horn.MOLTEN_ROAR, EquipmentSlot.OFFHAND)),
        RandomOption(100, TaggedEquipment(Horn.FRIGID_CRY, EquipmentSlot.OFFHAND)),
        //RandomOption(100, TaggedEquipment(Horn.HOWL_OF_THE_WOLF, EquipmentSlot.OFFHAND)), drops from beastweaver boss

        RandomOption(100, TaggedEquipment(Shield.GRUDGEBEARER, EquipmentSlot.OFFHAND)),
    )

    fun getRandomUniqueEquipment(
        slot: EquipmentSlot? = null,
        tag: EquipmentTag,
        tagExactMatch: Boolean = true,
        random: Random = Random,
    ) = getRandomUniqueEquipment(slot, setOf(tag), tagExactMatch, random)

    fun getRandomUniqueEquipment(
        slot: EquipmentSlot? = null,
        tags: Set<EquipmentTag> = setOf(),
        tagsExactMatch: Boolean = true,
        random: Random = Random,
    ): Equipment? {
        val options = UNIQUE_EQUIPMENT.toMutableList()
        if (slot != null) options.removeAll { !it.option.slots.contains(slot) }

        if (tagsExactMatch) options.removeAll { it.option.tags != tags }
        else options.removeAll { !it.option.tags.containsAll(tags) }

        if (options.isEmpty()) return null
        return RandomUtil.pickOne(options, random).option.equipment
    }

    val HELMETS = listOf(
        SortableRandomOption(500, 0, null),
        SortableRandomOption(500, 1, Helmet.LEATHER),
        SortableRandomOption(500, 2, Helmet.COPPER),
        SortableRandomOption(500, 3, Helmet.GOLDEN),
        SortableRandomOption(500, 4, Helmet.CHAINMAIL),
        SortableRandomOption(500, 5, Helmet.IRON),
        SortableRandomOption(100, 6, Helmet.TURTLE),
        SortableRandomOption(800, 7, Helmet.DIAMOND),
        SortableRandomOption(500, 8, Helmet.NETHERITE),
    )
    val CHESTPLATES = listOf(
        SortableRandomOption(500, 0, null),
        SortableRandomOption(500, 1, Chestplate.LEATHER),
        SortableRandomOption(500, 2, Chestplate.COPPER),
        SortableRandomOption(500, 3, Chestplate.GOLDEN),
        SortableRandomOption(500, 4, Chestplate.CHAINMAIL),
        SortableRandomOption(500, 5, Chestplate.IRON),
        SortableRandomOption(800, 7, Chestplate.DIAMOND),
        SortableRandomOption(500, 8, Chestplate.NETHERITE)
    )
    val LEGGINGS = listOf(
        SortableRandomOption(500, 0, null),
        SortableRandomOption(500, 1, Leggings.LEATHER),
        SortableRandomOption(500, 2, Leggings.COPPER),
        SortableRandomOption(500, 3, Leggings.GOLDEN),
        SortableRandomOption(500, 4, Leggings.CHAINMAIL),
        SortableRandomOption(500, 5, Leggings.IRON),
        SortableRandomOption(800, 7, Leggings.DIAMOND),
        SortableRandomOption(500, 8, Leggings.NETHERITE)
    )
    val BOOTS = listOf(
        SortableRandomOption(500, 0, null),
        SortableRandomOption(500, 1, Boots.LEATHER),
        SortableRandomOption(500, 2, Boots.COPPER),
        SortableRandomOption(500, 3, Boots.GOLDEN),
        SortableRandomOption(500, 4, Boots.CHAINMAIL),
        SortableRandomOption(500, 5, Boots.IRON),
        SortableRandomOption(800, 7, Boots.DIAMOND),
        SortableRandomOption(500, 8, Boots.NETHERITE)
    )

    val ARMORSLOT_EQUIPMENT_MAP = mapOf<EquipmentSlot, List<SortableRandomOption<out Equipment?>>>(
        EquipmentSlot.HEAD to HELMETS,
        EquipmentSlot.CHEST to CHESTPLATES,
        EquipmentSlot.LEGS to LEGGINGS,
        EquipmentSlot.FEET to BOOTS,
    )

    private val SWORDS = listOf(
        SortableRandomOption(500, 1, Sword.WOODEN),
        SortableRandomOption(500, 2, Sword.GOLDEN),
        SortableRandomOption(500, 3, Sword.STONE),
        SortableRandomOption(500, 4, Sword.COPPER),
        SortableRandomOption(500, 5, Sword.IRON),
        SortableRandomOption(800, 6, Sword.DIAMOND),
        SortableRandomOption(500, 7, Sword.NETHERITE),
    )
    private val SPEARS = listOf(
        SortableRandomOption(500, 1, Spear.WOODEN),
        SortableRandomOption(500, 2, Spear.GOLDEN),
        SortableRandomOption(500, 3, Spear.STONE),
        SortableRandomOption(500, 4, Spear.COPPER),
        SortableRandomOption(500, 5, Spear.IRON),
        SortableRandomOption(800, 6, Spear.DIAMOND),
        SortableRandomOption(500, 7, Spear.NETHERITE),
    )
    private val AXES = listOf(
        SortableRandomOption(500, 1, Axe.WOODEN),
        SortableRandomOption(500, 2, Axe.GOLDEN),
        SortableRandomOption(500, 3, Axe.STONE),
        SortableRandomOption(500, 4, Axe.COPPER),
        SortableRandomOption(500, 5, Axe.IRON),
        SortableRandomOption(800, 6, Axe.DIAMOND),
        SortableRandomOption(500, 7, Axe.NETHERITE)
    )
    private val PICKAXES = listOf(
        SortableRandomOption(500, 1, Pickaxe.WOODEN),
        SortableRandomOption(500, 2, Pickaxe.GOLDEN),
        SortableRandomOption(500, 3, Pickaxe.STONE),
        SortableRandomOption(500, 4, Pickaxe.COPPER),
        SortableRandomOption(500, 5, Pickaxe.IRON),
        SortableRandomOption(800, 6, Pickaxe.DIAMOND),
        SortableRandomOption(500, 7, Pickaxe.NETHERITE)
    )
    private val SHOVELS = listOf(
        SortableRandomOption(500, 1, Shovel.WOODEN),
        SortableRandomOption(500, 2, Shovel.GOLDEN),
        SortableRandomOption(500, 3, Shovel.STONE),
        SortableRandomOption(500, 4, Shovel.COPPER),
        SortableRandomOption(500, 5, Shovel.IRON),
        SortableRandomOption(800, 6, Shovel.DIAMOND),
        SortableRandomOption(500, 7, Shovel.NETHERITE),
    )
    private val HOES = listOf(
        SortableRandomOption(500, 1, Hoe.WOODEN),
        SortableRandomOption(500, 2, Hoe.GOLDEN),
        SortableRandomOption(500, 3, Hoe.STONE),
        SortableRandomOption(500, 4, Hoe.COPPER),
        SortableRandomOption(500, 5, Hoe.IRON),
        SortableRandomOption(800, 6, Hoe.DIAMOND),
        SortableRandomOption(500, 7, Hoe.NETHERITE),
    )
    private val BOWS = listOf(
        SortableRandomOption(100, 0, Bow.BOW)
    )
    private val SPECIAL_WEAPONS: List<SortableRandomOption<out Equipment>> = listOf(
        SortableRandomOption(100, 0, Miscellaneous.TRIDENT),
        SortableRandomOption(50, 0, Mace.MACE)
    )

    const val OFFHAND_ITEM_PROBABILITY = 0.35
    val MAINHAND_WEAPON_PROBABILITIES = listOf<RandomOption<List<SortableRandomOption<out Equipment>>?>>(
        RandomOption(12, SWORDS),
        RandomOption(3, SPEARS),
        RandomOption(10, AXES),
        RandomOption(6, PICKAXES),
        RandomOption(6, SHOVELS),
        RandomOption(6, HOES),
        RandomOption(1, SPECIAL_WEAPONS),
    )
    val OFFHAND_WEAPON_PROBABILITIES = listOf<RandomOption<List<SortableRandomOption<out Equipment>>?>>(
        RandomOption(12, null),
        RandomOption(12, SWORDS),
        RandomOption(10, AXES),
        RandomOption(6, PICKAXES),
        RandomOption(6, SHOVELS),
        RandomOption(6, HOES),
        RandomOption(1, SPECIAL_WEAPONS),
    )
    val RANGED_MAINHAND_PROBABILITIES = listOf<RandomOption<List<SortableRandomOption<out Equipment>>>>(
        RandomOption(100, BOWS),
    )
    val OFFHAND_ITEMS = listOf<RandomOption<out Equipment>>(
        RandomOption(1, Miscellaneous.FISHING_ROD),
        RandomOption(9, Shield.SHIELD),
    )

    val LOOT_GOBLIN_ARMOR_TRIM_MATERIALS = listOf<RandomOption<ResourceKey<TrimMaterial>>>(
        RandomOption(1, TrimMaterials.NETHERITE),
        RandomOption(3, TrimMaterials.DIAMOND),
        RandomOption(5, TrimMaterials.EMERALD),
        RandomOption(5, TrimMaterials.AMETHYST),
        RandomOption(5, TrimMaterials.QUARTZ),
        RandomOption(5, TrimMaterials.RESIN),
        RandomOption(8, TrimMaterials.GOLD),
        RandomOption(8, TrimMaterials.IRON),
        RandomOption(8, TrimMaterials.COPPER),
        RandomOption(8, TrimMaterials.REDSTONE),
        RandomOption(8, TrimMaterials.LAPIS),
    )

    val LOOT_GOBLIN_ARMOR_TRIM_PATTERNS = listOf<RandomOption<ResourceKey<TrimPattern>>>(
        RandomOption(1, TrimPatterns.SILENCE), //Ancient City chest 1.2%
        RandomOption(3, TrimPatterns.WARD),  //Ancient City chest 5%
        RandomOption(5, TrimPatterns.VEX), //Woodland Mansion chest 50%
        RandomOption(5, TrimPatterns.BOLT), //Vault 6.3%
        RandomOption(7, TrimPatterns.FLOW), //Ominous Vault 22.5%
        RandomOption(8, TrimPatterns.SNOUT), //Bastion Remnant chest 8.3%
        RandomOption(8, TrimPatterns.WILD), //Jungle Temple chest 33.3%
        RandomOption(10, TrimPatterns.EYE), //Stronghold altar chest 10%, library chest 100%
        RandomOption(15, TrimPatterns.SPIRE), //End city chest 6.7%
        RandomOption(15, TrimPatterns.TIDE), //Elder Guardian 20%
        RandomOption(15, TrimPatterns.RIB), //Nether Fortress chest 6.7%
        RandomOption(15, TrimPatterns.DUNE), //Desert Temple 14.3%
        RandomOption(15, TrimPatterns.WAYFINDER), //Suspicious gravel 8.3%
        RandomOption(15, TrimPatterns.SHAPER), //Suspicious gravel 8.3%
        RandomOption(15, TrimPatterns.RAISER), //Suspicious gravel 8.3%
        RandomOption(15, TrimPatterns.HOST), //Suspicious gravel 8.3%
        RandomOption(20, TrimPatterns.SENTRY), //Outpost chest 25%
        RandomOption(25, TrimPatterns.COAST), //Shipwreck chest 16.7%
    )
}