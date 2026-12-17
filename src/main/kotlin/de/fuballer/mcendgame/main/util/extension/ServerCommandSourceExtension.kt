package de.fuballer.mcendgame.main.util.extension

import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.server.permissions.PermissionCheck
import net.minecraft.server.permissions.PermissionProviderCheck
import net.minecraft.server.permissions.Permissions

object ServerCommandSourceExtension {
    fun moderatorPermissionCheck(): PermissionProviderCheck<CommandSourceStack> =
        Commands.hasPermission(PermissionCheck.Require(Permissions.COMMANDS_MODERATOR))
}
