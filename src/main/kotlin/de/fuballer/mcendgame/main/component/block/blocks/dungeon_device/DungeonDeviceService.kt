package de.fuballer.mcendgame.main.component.block.blocks.dungeon_device

import de.fuballer.mcendgame.main.messaging.dungeon.DungeonGeneratedEvent
import de.maucon.mauconframework.di.annotation.Injectable
import de.maucon.mauconframework.event.EventSubscriber
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource

@Injectable
class DungeonDeviceService {
    @EventSubscriber(sync = true)
    fun on(event: DungeonGeneratedEvent) {
        event.originWorld.playSound(null, event.dungeonDevicePos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.75f, 1.0f)
    }
}