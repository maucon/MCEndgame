package de.fuballer.mcendgame.main.util.extension.mixin

import de.fuballer.mcendgame.main.accessor.PlayerEntityDungeonLevelAccessor
import de.fuballer.mcendgame.main.accessor.PlayerEntityDungeonSeedAccessor
import de.fuballer.mcendgame.main.accessor.PlayerEntityInsideDungeonAccessor
import de.fuballer.mcendgame.main.accessor.PlayerEntityAttackAccessor
import de.fuballer.mcendgame.main.component.dungeon.level.PlayerDungeonLevel
import de.fuballer.mcendgame.main.component.dungeon.seed.PlayerDungeonSeed
import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import net.minecraft.world.entity.player.Player

object PlayerEntityMixinExtension {
    fun Player.getDungeonLevel(): PlayerDungeonLevel {
        val accessor = this as PlayerEntityDungeonLevelAccessor
        return accessor.`mcendgame$getDungeonLevel`()
    }

    fun Player.setDungeonLevel(dungeonLevel: PlayerDungeonLevel) {
        val accessor = this as PlayerEntityDungeonLevelAccessor
        return accessor.`mcendgame$setDungeonLevel`(dungeonLevel)
    }

    fun Player.getDungeonSeed(): PlayerDungeonSeed? {
        val accessor = this as PlayerEntityDungeonSeedAccessor
        return accessor.`mcendgame$getDungeonSeed`()
    }

    fun Player.setDungeonSeed(dungeonSeed: PlayerDungeonSeed?) {
        val accessor = this as PlayerEntityDungeonSeedAccessor
        return accessor.`mcendgame$setDungeonSeed`(dungeonSeed)
    }

    fun Player.clearDungeonSeed() {
        val accessor = this as PlayerEntityDungeonSeedAccessor
        return accessor.`mcendgame$setDungeonSeed`(null)
    }

    fun Player.getAttackCooldownMultiplier(): Float {
        val accessor = this as PlayerEntityAttackAccessor
        return accessor.`mcendgame$getLastAttackCharge`()
    }

    fun Player.wasLastAttackCritical(): Boolean {
        val accessor = this as PlayerEntityAttackAccessor
        return accessor.`mcendgame$getLastAttackWasCritical`()
    }

    fun Player.wasLastAttackSweeping(): Boolean {
        val accessor = this as PlayerEntityAttackAccessor
        return accessor.`mcendgame$getLastAttackWasSweeping`()
    }

    fun Player.isInsideDungeon(): Boolean {
        val accessor = this as PlayerEntityInsideDungeonAccessor
        return accessor.`mcendgame$isInsideDungeon`()
    }

    fun Player.setInsideDungeon(insideDungeon: Boolean) {
        val accessor = this as PlayerEntityInsideDungeonAccessor
        return accessor.`mcendgame$setInsideDungeon`(insideDungeon)
    }

    fun Player.getDungeonTree(): PlayerDungeonTree {
        val accessor = this as PlayerEntityDungeonTreeAccessor
        return accessor.`mcendgame$getDungeonTree`()
    }

    fun Player.setDungeonTree(dungeonTree: PlayerDungeonTree) {
        val accessor = this as PlayerEntityDungeonTreeAccessor
        return accessor.`mcendgame$setDungeonTree`(dungeonTree)
    }
}