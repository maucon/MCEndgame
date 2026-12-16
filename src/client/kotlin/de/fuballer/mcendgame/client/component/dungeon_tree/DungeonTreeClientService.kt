package de.fuballer.mcendgame.client.component.dungeon_tree

import de.fuballer.mcendgame.client.messaging.events.AdvancementDoneEvent
import de.fuballer.mcendgame.main.component.dungeon.tree.DungeonTreeSettings
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.client.Minecraft

@Injectable
class DungeonTreeClientService {
    @EventSubscriber(sync = true)
    fun on(event: AdvancementDoneEvent) {
        if (!DungeonTreeSettings.ADVANCEMENT_SKILL_POINTS.contains(event.id)) return
        val player = Minecraft.getInstance().player ?: return
        player.sendSystemMessage(DungeonTreeSettings.UNLOCKED_SKILL_POINT_TEXT)
    }
}