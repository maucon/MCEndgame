package de.fuballer.mcendgame.main.component.sound

import de.fuballer.mcendgame.main.util.minecraft.RegistryUtil
import de.maucon.mauconframework.di.annotation.Injectable
import net.minecraft.core.Holder
import net.minecraft.sounds.Music
import net.minecraft.sounds.SoundEvent

@Injectable
object CustomSoundEvents {
    val STRONGHOLD_DUNGEON_MUSIC = RegistryUtil.registerSoundEvent("stronghold_dungeon_music")
    val STRONGHOLD_DUNGEON_MUSIC_ENTRY: Holder<SoundEvent> = Holder.direct(STRONGHOLD_DUNGEON_MUSIC)
    val STRONGHOLD_DUNGEON_MUSIC_SOUND = Music(STRONGHOLD_DUNGEON_MUSIC_ENTRY, 0, 0, true)

    val DESERT_DUNGEON_MUSIC = RegistryUtil.registerSoundEvent("desert_dungeon_music")
    val DESERT_DUNGEON_MUSIC_ENTRY: Holder<SoundEvent> = Holder.direct(DESERT_DUNGEON_MUSIC)
    val DESERT_DUNGEON_MUSIC_SOUND = Music(DESERT_DUNGEON_MUSIC_ENTRY, 0, 0, true)

    val BEASTWEAVER_GROVE_MUSIC = RegistryUtil.registerSoundEvent("beastweaver_grove_music")
    val BEASTWEAVER_GROVE_MUSIC_ENTRY: Holder<SoundEvent> = Holder.direct(BEASTWEAVER_GROVE_MUSIC)
    val BEASTWEAVER_GROVE_MUSIC_SOUND = Music(BEASTWEAVER_GROVE_MUSIC_ENTRY, 0, 0, true)

    val BURNING_CATHEDRAL_MUSIC = RegistryUtil.registerSoundEvent("burning_cathedral_music")
    val BURNING_CATHEDRAL_MUSIC_ENTRY: Holder<SoundEvent> = Holder.direct(BURNING_CATHEDRAL_MUSIC)
    val BURNING_CATHEDRAL_MUSIC_SOUND = Music(BURNING_CATHEDRAL_MUSIC_ENTRY, 0, 0, true)

    val WOLF_HOWL = RegistryUtil.registerSoundEvent("entity.wolf_howl")
    val WOLF_HOWL_ENTRY: Holder<SoundEvent> = Holder.direct(WOLF_HOWL)
}