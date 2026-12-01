package de.fuballer.mcendgame.client.component.datagen

import de.fuballer.mcendgame.main.component.advancement.AdvancementEvent
import de.fuballer.mcendgame.main.component.advancement.McEndgameCriteria
import de.fuballer.mcendgame.main.component.block.CustomBlocks
import de.fuballer.mcendgame.main.component.item.custom.aspect.AspectItems
import de.fuballer.mcendgame.main.component.item.custom.crystal.CrystalItems
import de.fuballer.mcendgame.main.component.item.custom.tool.CustomToolItems
import de.fuballer.mcendgame.main.component.item.custom.totem.TotemItems
import de.fuballer.mcendgame.main.component.tags.CustomTags
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricAdvancementProvider
import net.minecraft.advancements.Advancement
import net.minecraft.advancements.AdvancementHolder
import net.minecraft.advancements.AdvancementType
import net.minecraft.advancements.predicates.ItemPredicate
import net.minecraft.advancements.triggers.Criterion
import net.minecraft.advancements.triggers.InventoryChangeTrigger
import net.minecraft.core.HolderGetter
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.network.chat.Component
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

class AdvancementProvider(
    output: FabricPackOutput,
    registryLookup: CompletableFuture<HolderLookup.Provider>,
) : FabricAdvancementProvider(output, registryLookup) {
    companion object {
        /** Bosses that can appear in the regular Stronghold, Nether and Desert dungeons. */
        private val REGULAR_BOSS_IDS = listOf(
            "arachne",
            "bonecrusher",
            "elf_duelist",
            "beakburn",
        ).map { IdentifierUtil.default(it).toString() }

        private fun title(id: String) = Component.translatable("advancements.mcendgame.$id.title")

        private fun description(id: String) = Component.translatable("advancements.mcendgame.$id.description")

        private fun custom(event: AdvancementEvent, detail: String = "", value: Int = 0) =
            McEndgameCriteria.criterion(event, detail, value)

        private fun inventoryHasTag(
            tag: TagKey<Item>,
            itemLookup: HolderGetter<Item>,
        ): Criterion<InventoryChangeTrigger.TriggerInstance> =
            InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(itemLookup, tag))

        private fun inventoryHas(item: Item): Criterion<InventoryChangeTrigger.TriggerInstance> =
            InventoryChangeTrigger.TriggerInstance.hasItems(item)
    }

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
                    true,
                    true,
                    false,
                )
                .addCriterion("craft_dungeon_device", inventoryHas(CustomBlocks.DUNGEON_DEVICE.asItem()))
        )

        val enterDungeon = save(
            consumer,
            "enter_dungeon",
            child(root, "enter_dungeon", Items.ENDER_EYE, AdvancementType.TASK)
                .addCriterion("join_dungeon", custom(AdvancementEvent.JOIN_DUNGEON))
        )

        val firstBoss = save(
            consumer,
            "first_boss",
            child(enterDungeon, "first_boss", Items.NETHERITE_SWORD, AdvancementType.GOAL)
                .addCriterion("kill_boss", custom(AdvancementEvent.BOSS_KILLED))
        )

        val allBossesBuilder = child(firstBoss, "all_bosses", Items.WITHER_SKELETON_SKULL, AdvancementType.CHALLENGE)
        REGULAR_BOSS_IDS.forEach { bossId ->
            allBossesBuilder.addCriterion(
                "kill_${bossId.substringAfter(':')}",
                custom(AdvancementEvent.BOSS_KILLED, detail = bossId),
            )
        }
        val allBosses = save(consumer, "all_bosses", allBossesBuilder)

        save(
            consumer,
            "beastweaver",
            child(allBosses, "beastweaver", Items.VINE, AdvancementType.CHALLENGE)
                .addCriterion(
                    "kill_beastweaver",
                    custom(AdvancementEvent.BOSS_KILLED, detail = IdentifierUtil.default("beastweaver").toString()),
                )
        )

        save(
            consumer,
            "demonkin",
            child(allBosses, "demonkin", Items.BLAZE_POWDER, AdvancementType.CHALLENGE)
                .addCriterion(
                    "kill_thar_zul",
                    custom(AdvancementEvent.BOSS_KILLED, detail = IdentifierUtil.default("thar_zul").toString()),
                )
                .addCriterion(
                    "kill_thal_veyra",
                    custom(AdvancementEvent.BOSS_KILLED, detail = IdentifierUtil.default("thal_veyra").toString()),
                )
        )

        val completeDungeon = save(
            consumer,
            "complete_dungeon",
            child(enterDungeon, "complete_dungeon", Items.FILLED_MAP, AdvancementType.GOAL)
                .addCriterion("complete_dungeon", custom(AdvancementEvent.COMPLETE_DUNGEON))
        )

        val level5 = save(
            consumer,
            "level_5",
            child(completeDungeon, "level_5", Items.LADDER, AdvancementType.TASK)
                .addCriterion("reach_level_5", custom(AdvancementEvent.DUNGEON_LEVEL_REACHED, value = 5))
        )

        val level10 = save(
            consumer,
            "level_10",
            child(level5, "level_10", Items.DEEPSLATE_BRICKS, AdvancementType.TASK)
                .addCriterion("reach_level_10", custom(AdvancementEvent.DUNGEON_LEVEL_REACHED, value = 10))
        )

        save(
            consumer,
            "level_15",
            child(level10, "level_15", Items.SCULK, AdvancementType.CHALLENGE)
                .addCriterion("reach_level_15", custom(AdvancementEvent.DUNGEON_LEVEL_REACHED, value = 15))
        )

        val getCrystal = save(
            consumer,
            "get_crystal",
            child(root, "get_crystal", CrystalItems.REFORGE_CRYSTAL, AdvancementType.TASK)
                .addCriterion("get_crystal", inventoryHasTag(CustomTags.CRYSTAL, itemLookup))
        )

        val useCrystalForge = save(
            consumer,
            "use_crystal_forge",
            child(getCrystal, "use_crystal_forge", CustomBlocks.CRYSTAL_FORGE.asItem(), AdvancementType.TASK)
                .addCriterion("use_crystal_forge", custom(AdvancementEvent.CRYSTAL_FORGED))
        )

        val demonicCrucible = save(
            consumer,
            "demonic_crucible",
            child(useCrystalForge, "demonic_crucible", CustomBlocks.DEMONIC_CRUCIBLE.asItem(), AdvancementType.GOAL)
                .addCriterion("use_demonic_crucible", custom(AdvancementEvent.DEMONIC_CRUCIBLE_USED))
        )

        save(
            consumer,
            "enter_demonic_crucible",
            child(demonicCrucible, "enter_demonic_crucible", AspectItems.DEMONIC_KEY, AdvancementType.CHALLENGE)
                .addCriterion("enter_demonic_crucible", custom(AdvancementEvent.DEMONIC_CRUCIBLE_JOINED))
        )

        val getAspect = save(
            consumer,
            "get_aspect",
            child(root, "get_aspect", AspectItems.ASPECT_OF_GREED, AdvancementType.TASK)
                .addCriterion("get_aspect", inventoryHasTag(CustomTags.ASPECT, itemLookup))
        )

        save(
            consumer,
            "use_aspect",
            child(getAspect, "use_aspect", AspectItems.ASPECT_OF_ASCENSION, AdvancementType.TASK)
                .addCriterion("use_aspect", custom(AdvancementEvent.ASPECT_USED))
        )

        save(
            consumer,
            "scarred_one",
            child(enterDungeon, "scarred_one", Items.TOTEM_OF_UNDYING, AdvancementType.GOAL)
                .addCriterion("accept_deal", custom(AdvancementEvent.SCARRED_ONE_DEAL_ACCEPTED))
        )

        val startTotem = save(
            consumer,
            "totem_start",
            child(enterDungeon, "totem_start", TotemItems.TOTEM_OF_VANGUARD, AdvancementType.TASK)
                .addCriterion("start_totem_encounter", custom(AdvancementEvent.TOTEM_ENCOUNTER_STARTED))
        )

        val finishTotem = save(
            consumer,
            "totem_finish",
            child(startTotem, "totem_finish", TotemItems.TOTEM_OF_GIGANTISM, AdvancementType.GOAL)
                .addCriterion("finish_totem_encounter", custom(AdvancementEvent.TOTEM_ENCOUNTER_COMPLETED))
        )

        save(
            consumer,
            "totem_slot",
            child(finishTotem, "totem_slot", TotemItems.TOTEM_OF_RESTORATION, AdvancementType.TASK)
                .addCriterion("slot_totem", custom(AdvancementEvent.TOTEM_SLOTTED))
        )

        save(
            consumer,
            "get_unique",
            child(root, "get_unique", CustomToolItems.TWINFIRE, AdvancementType.GOAL)
                .addCriterion("get_unique", inventoryHasTag(CustomTags.UNIQUE, itemLookup))
        )

        save(
            consumer,
            "kill_elite",
            child(enterDungeon, "kill_elite", Items.NETHERITE_CHESTPLATE, AdvancementType.TASK)
                .addCriterion("kill_elite", custom(AdvancementEvent.ELITE_KILLED))
        )

        save(
            consumer,
            "kill_loot_goblin",
            child(enterDungeon, "kill_loot_goblin", Items.GOLD_INGOT, AdvancementType.TASK)
                .addCriterion("kill_loot_goblin", custom(AdvancementEvent.LOOT_GOBLIN_KILLED))
        )

        save(
            consumer,
            "kill_bandit",
            child(enterDungeon, "kill_bandit", Items.IRON_SWORD, AdvancementType.TASK)
                .addCriterion("kill_bandit", custom(AdvancementEvent.BANDIT_KILLED))
        )
    }

    private fun child(
        parent: AdvancementHolder,
        id: String,
        icon: Item,
        type: AdvancementType,
    ): Advancement.Builder = Advancement.Builder()
        .parent(parent)
        .display(icon, title(id), description(id), type, true, true, false)

    private fun save(
        consumer: Consumer<AdvancementHolder>,
        id: String,
        builder: Advancement.Builder,
    ): AdvancementHolder = builder.build(IdentifierUtil.default(id)).also { consumer.accept(it) }
}
