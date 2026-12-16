package de.fuballer.mcendgame.main.messaging.misc

import de.maucon.mauconframework.command.cancellable.CancellableCommand
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item

data class PlayerItemPickupCommand(
    val player: Player,
    val item: Item,
) : CancellableCommand()