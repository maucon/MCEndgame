package de.fuballer.mcendgame.client.component.datagen

import de.fuballer.mcendgame.main.component.advancement.AdvancementCriteria
import de.fuballer.mcendgame.main.component.advancement.AdvancementEvent
import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.dungeon.tree.DungeonTreeSettings
import de.fuballer.mcendgame.main.component.entity.custom.CustomEntityIds
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditType
import de.fuballer.mcendgame.main.component.item.custom.armor.CustomArmorItems
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItems
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import de.fuballer.mcendgame.main.component.tags.CustomTags
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider
import net.minecraft.ChatFormatting
import net.minecraft.advancements.Advancement
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.advancements.AdvancementType
import net.minecraft.advancements.predicates.ItemPredicate
import net.minecraft.advancements.triggers.*
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.Identifier
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

class CustomAdvancementProvider(
    output: FabricPackOutput,
    registryLookup: CompletableFuture<HolderLookup.Provider>,
) : FabricAdvancementProvider(output, registryLookup) {
    private val regularBossIds = listOf(
        CustomEntityIds.ARACHNE.identifier(),
        CustomEntityIds.BONECRUSHER.identifier(),
        CustomEntityIds.ELF_DUELIST.identifier(),
        CustomEntityIds.BEAKBURN.identifier(),
    )

    private val banditIds = BanditType.entries.map { it.name.lowercase() }

    override fun generateAdvancement(
        registryLookup: HolderLookup.Provider,
        consumer: Consumer<AdvancementHolder>,
    ) {
        val itemLookup = registryLookup.lookupOrThrow(Registries.ITEM)

        val root = save(
            consumer,
            "root",
            Advancement.Builder()
                .rootDisplay(
                    CustomBlocks.DUNGEON_DEVICE.asItem(),
                    title("root"),
                    description("root"),
                    IdentifierUtil.default("gui/advancements/backgrounds/dungeon"),
                    AdvancementType.TASK,
                    false,
                    false,
                    false,
                )
                .addCriterion("auto", PlayerTrigger.TriggerInstance.tick())
        )

        val obtainNetherStar = save(
            consumer,
            "obtain_nether_star",
            child(root, "obtain_nether_star", Items.NETHER_STAR, AdvancementType.TASK)
                .addCriterion("obtain_nether_star", inventoryHas(Items.NETHER_STAR))
        )

        val craftDungeonDevice = save(
            consumer,
            "craft_dungeon_device",
            child(obtainNetherStar, "craft_dungeon_device", CustomBlocks.DUNGEON_DEVICE.asItem(), AdvancementType.TASK)
                .addCriterion("craft_dungeon_device", inventoryHas(CustomBlocks.DUNGEON_DEVICE.asItem()))
        )

        val enterDungeon = save(
            consumer,
            "enter_dungeon",
            child(craftDungeonDevice, "enter_dungeon", Items.ENDER_EYE, AdvancementType.TASK)
                .addCriterion("join_dungeon", custom(AdvancementEvent.JOIN_DUNGEON))
        )

        val firstBoss = save(
            consumer,
            "first_boss",
            child(enterDungeon, "first_boss", Items.NETHERITE_SWORD, AdvancementType.GOAL)
                .addCriterion("kill_boss", custom(AdvancementEvent.BOSS_KILLED))
        )

        val kill100Builder = child(enterDungeon, "kill_100_enemies", Items.FILLED_MAP, AdvancementType.CHALLENGE)
        repeat(100) { i ->
            kill100Builder.addCriterion(
                "kill_${i + 1}",
                CriteriaTriggers.IMPOSSIBLE.createCriterion(ImpossibleTrigger.TriggerInstance()),
            )
        }
        save(consumer, "kill_100_enemies", kill100Builder)

        dungeonFeaturesBranch(firstBoss, consumer, itemLookup)
        itemModificationBranch(firstBoss, consumer, itemLookup)
        skillPointBranch(firstBoss, consumer)

        val allBossesBuilder = child(firstBoss, "all_bosses", Items.WITHER_SKELETON_SKULL, AdvancementType.CHALLENGE)
        regularBossIds.forEach { bossId ->
            allBossesBuilder.addCriterion(
                "kill_boss_${bossId.path}",
                custom(AdvancementEvent.BOSS_KILLED, detail = bossId.toString()),
            )
        }
        save(consumer, "all_bosses", allBossesBuilder)
    }

    fun dungeonFeaturesBranch(
        parent: AdvancementHolder,
        consumer: Consumer<AdvancementHolder>,
        itemLookup: HolderGetter<Item>,
    ) {
        // elite
        val killElite = save(
            consumer,
            "kill_elite",
            child(parent, "kill_elite", Items.NETHERITE_CHESTPLATE, AdvancementType.TASK, hidden = true)
                .addCriterion("kill_elite", custom(AdvancementEvent.ELITE_KILLED))
        )
        val getAspect = save(
            consumer,
            "get_aspect",
            child(killElite, "get_aspect", AspectItems.ASPECT_OF_GREED, AdvancementType.TASK)
                .addCriterion("get_aspect", inventoryHasTag(CustomTags.ASPECT, itemLookup))
        )
        save(
            consumer,
            "use_aspect",
            child(getAspect, "use_aspect", AspectItems.ASPECT_OF_ASCENSION, AdvancementType.GOAL)
                .addCriterion("use_aspect", custom(AdvancementEvent.ASPECT_USED))
        )

        // scarred one
        save(
            consumer,
            "scarred_one",
            child(parent, "scarred_one", Items.TOTEM_OF_UNDYING, AdvancementType.GOAL, hidden = true)
                .addCriterion("accept_deal", custom(AdvancementEvent.SCARRED_ONE_DEAL_ACCEPTED))
        )

        // totem
        save(
            consumer,
            "totem_start",
            child(parent, "totem_start", CustomBlocks.TOTEM_STATUE.asItem(), AdvancementType.TASK, hidden = true)
                .addCriterion("start_totem_encounter", custom(AdvancementEvent.TOTEM_ENCOUNTER_STARTED))
        )

        // unique
        save(
            consumer,
            "get_unique",
            child(parent, "get_unique", CustomArmorItems.ICEBORNE, AdvancementType.TASK, hidden = true)
                .addCriterion("get_unique", inventoryHasTag(CustomTags.UNIQUE, itemLookup))
        )

        // loot goblin
        save(
            consumer,
            "kill_loot_goblin",
            child(parent, "kill_loot_goblin", Items.GOLDEN_CHESTPLATE, AdvancementType.TASK, hidden = true)
                .addCriterion("kill_loot_goblin", custom(AdvancementEvent.LOOT_GOBLIN_KILLED))
        )

        // bandit
        val killBandit = save(
            consumer,
            "kill_bandit",
            child(parent, "kill_bandit", Items.IRON_SWORD, AdvancementType.GOAL, hidden = true)
                .addCriterion("kill_bandit", custom(AdvancementEvent.BANDIT_KILLED))
        )

        val allBanditsBuilder = child(killBandit, "kill_all_bandits", Items.DIAMOND_AXE, AdvancementType.CHALLENGE)
        banditIds.forEach { banditId ->
            allBanditsBuilder.addCriterion(
                "kill_bandit_$banditId",
                custom(AdvancementEvent.BANDIT_KILLED, detail = banditId),
            )
        }
        save(consumer, "kill_all_bandits", allBanditsBuilder)
    }

    fun itemModificationBranch(
        parent: AdvancementHolder,
        consumer: Consumer<AdvancementHolder>,
        itemLookup: HolderGetter<Item>
    ) {
        val getCrystal = save(
            consumer,
            "get_crystal",
            child(parent, "get_crystal", CrystalItems.REFORGE_CRYSTAL, AdvancementType.TASK, hidden = true)
                .addCriterion("get_crystal", inventoryHasTag(CustomTags.CRYSTAL, itemLookup))
        )

        val useCrystalForge = save(
            consumer,
            "use_crystal_forge",
            child(getCrystal, "use_crystal_forge", CustomBlocks.CRYSTAL_FORGE.asItem(), AdvancementType.TASK)
                .addCriterion("use_crystal_forge", custom(AdvancementEvent.CRYSTAL_FORGED))
        )

        val singleCorrupt = save(
            consumer,
            "use_corruption_crystal",
            child(useCrystalForge, "use_corruption_crystal", CrystalItems.CORRUPTION_CRYSTAL.asItem(), AdvancementType.GOAL)
                .addCriterion("use_corruption_crystal", custom(AdvancementEvent.ITEM_CORRUPTED))
        )

        save(
            consumer,
            "demonic_crucible",
            child(singleCorrupt, "demonic_crucible", CustomBlocks.DEMONIC_CRUCIBLE.asItem(), AdvancementType.CHALLENGE)
                .addCriterion("use_demonic_crucible", custom(AdvancementEvent.DEMONIC_CRUCIBLE_USED))
        )
    }

    fun skillPointBranch(
        parent: AdvancementHolder,
        consumer: Consumer<AdvancementHolder>,
    ) {
        val last = DungeonTreeSettings.CLEAR_DUNGEON_SKILL_POINT_RANGE.fold(parent) { previous, level ->
            val id = "clear_dungeon_level_$level"
            val builder = child(previous, id, CustomBlocks.DUNGEON_DEVICE.asItem(), AdvancementType.TASK, skillPoints = DungeonTreeSettings.DUNGEON_CLEAR_SKILL_POINTS)
                .addCriterion(
                    "clear_dungeon_level_$level",
                    custom(AdvancementEvent.DUNGEON_COMPLETED, value = level),
                )

            save(consumer, DungeonTreeSettings.CLEAR_DUNGEON_LEVEL_ADVANCEMENT_ID(level), builder)
        }

        pinnacleBossBranch(last, consumer)
    }

    fun pinnacleBossBranch(
        parent: AdvancementHolder,
        consumer: Consumer<AdvancementHolder>
    ) {
        save(
            consumer,
            DungeonTreeSettings.BEASTWEAVER_ADVANCEMENT_ID,
            child(parent, "beastweaver", AspectItems.VERDANT_SIGIL, AdvancementType.CHALLENGE, skillPoints = DungeonTreeSettings.PINNACLE_BOSS_SKILL_POINTS)
                .addCriterion(
                    "kill_beastweaver",
                    custom(AdvancementEvent.BOSS_KILLED, detail = IdentifierUtil.default("beastweaver").toString()),
                )
        )
        val killDemonkin = save(
            consumer,
            DungeonTreeSettings.DEMONKIN_ADVANCEMENT_ID,
            child(parent, "demonkin", AspectItems.SCORCHED_SIGIL, AdvancementType.CHALLENGE, skillPoints = DungeonTreeSettings.PINNACLE_BOSS_SKILL_POINTS)
                .addCriterion(
                    "kill_thar_zul",
                    custom(AdvancementEvent.BOSS_KILLED, detail = IdentifierUtil.default("thar_zul").toString()),
                )
                .addCriterion(
                    "kill_thal_veyra",
                    custom(AdvancementEvent.BOSS_KILLED, detail = IdentifierUtil.default("thal_veyra").toString()),
                )
        )

        save(
            consumer,
            "enter_demonic_crucible",
            child(killDemonkin, "enter_demonic_crucible", AspectItems.DEMONIC_KEY, AdvancementType.TASK, hidden = true)
                .addCriterion("enter_demonic_crucible", custom(AdvancementEvent.DEMONIC_CRUCIBLE_JOINED))
        )
    }

    private fun title(id: String) = Component.translatable("advancements.mcendgame.$id.title")

    private fun description(id: String, skillPoints: Int = 0): MutableComponent {
        val base = Component.translatable("advancements.mcendgame.$id.description")
        if (skillPoints <= 0) return base

        val key = if (skillPoints == 1) "grants_skill_point" else "grants_skill_points"
        return base
            .append(CommonComponents.NEW_LINE)
            .append(
                Component.translatable("advancements.mcendgame.$key", skillPoints)
                    .withStyle { style -> style.withBold(false).withColor(ChatFormatting.GOLD) }
            )
    }

    private fun custom(event: AdvancementEvent, detail: String = "", value: Int = 0) =
        AdvancementCriteria.criterion(event, detail, value)

    private fun inventoryHasTag(
        tag: TagKey<Item>,
        itemLookup: HolderGetter<Item>,
    ): Criterion<InventoryChangeTrigger.TriggerInstance> =
        InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(itemLookup, tag))

    private fun inventoryHas(item: Item): Criterion<InventoryChangeTrigger.TriggerInstance> =
        InventoryChangeTrigger.TriggerInstance.hasItems(item)

    private fun child(
        parent: AdvancementHolder,
        id: String,
        icon: Item,
        type: AdvancementType,
        showToast: Boolean = true,
        announceChat: Boolean = true,
        hidden: Boolean = false,
        skillPoints: Int = 0,
    ): Advancement.Builder = Advancement.Builder()
        .parent(parent)
        .display(icon, title(id), description(id, skillPoints), type, showToast, announceChat, hidden)

    private fun save(
        consumer: Consumer<AdvancementHolder>,
        id: String,
        builder: Advancement.Builder,
    ) = save(consumer, IdentifierUtil.default(id), builder)

    private fun save(
        consumer: Consumer<AdvancementHolder>,
        identifier: Identifier,
        builder: Advancement.Builder,
    ): AdvancementHolder {
        return builder.build(identifier).also { consumer.accept(it) }
    }
}