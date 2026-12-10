package de.fuballer.mcendgame.main.component.dungeon.loot

import de.fuballer.mcendgame.main.component.custom_attribute.CustomAttributesExtensions.getCopyWithCustomAttributes
import de.fuballer.mcendgame.main.component.entity.custom.entities.bandit.BanditEntity
import de.fuballer.mcendgame.main.component.item.custom.UniqueAttributesItemInterface
import de.fuballer.mcendgame.main.component.tags.CustomTags
import de.fuballer.mcendgame.main.configuration.RuntimeConfig
import de.fuballer.mcendgame.main.messaging.dungeon.*
import de.fuballer.mcendgame.main.messaging.misc.LivingEntityDropCommand
import de.fuballer.mcendgame.main.messaging.misc.MagicFindCommand
import de.fuballer.mcendgame.main.util.extension.WorldExtension.isDungeonWorld
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isDungeonBoss
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isElite
import de.fuballer.mcendgame.main.util.extension.mixin.EntityMixinExtension.isLootGoblin
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonAspects
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonLevel
import de.fuballer.mcendgame.main.util.extension.mixin.WorldMixinExtension.getDungeonTree
import de.fuballer.mcendgame.main.util.random.RandomUtil
import de.maucon.mauconframework.command.CommandGateway
import de.maucon.mauconframework.command.CommandHandler
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.item.ItemStack
import kotlin.random.Random

@Injectable
class LootService {
    @CommandHandler
    fun on(cmd: LivingEntityDropCommand) {
        if (!cmd.world.isDungeonWorld()) return

        cmd.dropLoot = false
        cmd.dropEquipment = false
        cmd.dropInventory = false
        cmd.dropExperience = true
    }

    @EventSubscriber(sync = true)
    fun on(event: DungeonEnemyDeathEvent) {
        if (event.isClient) return
        val serverWorld = event.world as? ServerLevel ?: return
        val enemyEntity = event.enemyEntity

        if (enemyEntity.isElite()) dropEliteLoot(serverWorld, enemyEntity)
        if (enemyEntity.isDungeonBoss()) return

        if (enemyEntity is BanditEntity) {
            dropBanditLoot(serverWorld, enemyEntity)
            return
        }

        val cmd = CommandGateway.apply(DungeonEnemyDropEquipmentCommand(enemyEntity, serverWorld.getDungeonTree()))

        EquipmentSlot.VALUES
            .map { enemyEntity.getItemBySlot(it) }
            .filter {
                val baseDropProbability = getDropProbability(it, enemyEntity.isLootGoblin())
                var dropProbability = baseDropProbability * getMagicFindFactor(event.killer)
                dropProbability *= cmd.getTotalMultiplier()

                Random.nextDouble() <= dropProbability
            }
            .onEach { setRandomDurability(it) }
            .forEach {
                RuntimeConfig.SERVER.execute {
                    enemyEntity.spawnAtLocation(serverWorld, it)
                    if (it.item !is UniqueAttributesItemInterface && Random.nextDouble() <= cmd.duplicateNormalProbability)
                        enemyEntity.spawnAtLocation(serverWorld, it.getCopyWithCustomAttributes())
                }
            }
    }

    @EventSubscriber(sync = true)
    fun dropBossCrystals(event: DungeonBossDeathEvent) {
        val serverLevel = event.world as? ServerLevel ?: return
        val dungeonLevel = serverLevel.getDungeonLevel()

        val command = DungeonBossCrystalDropCommand(dungeonLevel, serverLevel.getDungeonAspects(), serverLevel.getDungeonTree(), event.bossEntity, event.final)
        val cmd = CommandGateway.apply(command)

        val crystalItems = cmd.additionalCrystalItems.toMutableList()

        if (cmd.shouldDropBaseCrystals) {
            val baseCrystalCount = LootSettings.getBossBaseCrystalCount(dungeonLevel)
            val empoweredCrystalCount = baseCrystalCount * cmd.getTotalMultiplier()
            val finalCrystalCount = RandomUtil.rollCount(empoweredCrystalCount)

            crystalItems.addAll(RandomUtil.pickLevelRestrictedWithRepeats(LootSettings.CRYSTALS, 1, dungeonLevel, finalCrystalCount))
        }

        val stackSize = if (Random.nextDouble() < cmd.duplicateProbability) 2 else 1
        val itemStacks = crystalItems.map { it.defaultInstance.copyWithCount(stackSize) }
        RuntimeConfig.SERVER.execute { itemStacks.forEach { event.bossEntity.spawnAtLocation(serverLevel, it) } }
    }

    @EventSubscriber(sync = true)
    fun dropBossUniques(event: DungeonBossDeathEvent) {
        val serverWorld = event.world as? ServerLevel ?: return
        val boss = event.bossEntity

        val type = event.bossEntity.type
        val uniqueDrops = LootSettings.BOSS_UNIQUES[type] ?: return

        val cmd = CommandGateway.apply(DungeonBossUniqueDropCommand(serverWorld.getDungeonTree()))
        val probability = uniqueDrops.probability * cmd.getTotalMultiplier()

        if (Random.nextDouble() > probability) return

        val uniqueItemDrop = RandomUtil.pickOne(uniqueDrops.items).option
        val item = uniqueItemDrop.first
        repeat(uniqueItemDrop.second) {
            val itemStack = if (item is UniqueAttributesItemInterface) item.getRolledStack(item) else item.defaultInstance
            boss.spawnAtLocation(serverWorld, itemStack)
        }
    }

    private fun getMagicFindFactor(entity: LivingEntity?): Double {
        if (entity == null) return 1.0

        val magicFindEntity = if (entity !is TamableAnimal) entity else entity.owner ?: entity

        val magicFindCommand = MagicFindCommand(magicFindEntity)
        val cmd = CommandGateway.apply(magicFindCommand)

        return LootSettings.calculateMagicFindDropProbabilityFactor(cmd.magicFind)
    }

    private fun getDropProbability(stack: ItemStack, isLootGoblin: Boolean): Double {
        if (stack.`is`(CustomTags.DUNGEON_DROP_DISABLED)) return 0.0
        if (isLootGoblin) return 1.0 // loot goblins should always drop all equipment
        if (stack.item is UniqueAttributesItemInterface) return 1.0 // uniques should always drop

        if (stack.`is`(CustomTags.DIAMOND_GEAR)) return LootSettings.ITEMS_DROP_PROBABILITY_DIAMOND
        if (stack.`is`(CustomTags.NETHERITE_GEAR)) return LootSettings.ITEMS_DROP_PROBABILITY_NETHERITE
        return LootSettings.ITEMS_DROP_PROBABILITY
    }

    private fun setRandomDurability(itemStack: ItemStack) {
        itemStack.damageValue = (itemStack.maxDamage * Random.nextDouble()).toInt()
    }

    private fun dropEliteLoot(
        serverLevel: ServerLevel,
        entity: LivingEntity,
    ) {
        val command = EliteAspectDropCommand(serverLevel.getDungeonAspects())
        val cmd = CommandGateway.apply(command)

        repeat(cmd.count) {
            val aspect = RandomUtil.pickOne(LootSettings.ASPECTS).option
            entity.spawnAtLocation(serverLevel, aspect.defaultInstance)
        }
    }

    private fun dropBanditLoot(
        serverWorld: ServerLevel,
        bandit: BanditEntity,
    ) {
        val type = bandit.getBanditType()
        val stack = type.rewardCrystal.defaultInstance

        val cmd = CommandGateway.apply(BanditCrystalDropCommand(serverWorld.getDungeonTree()))
        var count = LootSettings.getBanditCrystalCount(serverWorld.getDungeonLevel())
        if (Random.nextDouble() <= cmd.duplicateProbability) count *= 2
        stack.count = count

        bandit.spawnAtLocation(serverWorld, stack)
    }
}