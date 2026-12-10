package de.fuballer.mcendgame.main.component.block.blocks.dungeon_device

import de.fuballer.mcendgame.main.component.block.CustomBlockEntityTypes
import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.networking.DungeonDevicePayload
import de.fuballer.mcendgame.main.component.particle.DungeonDevicePortalParticleEffect
import de.fuballer.mcendgame.main.component.portal.PortalEntity
import de.fuballer.mcendgame.main.functional.inventory.ImplementedInventory
import de.fuballer.mcendgame.main.util.extension.mixin.PlayerEntityMixinExtension.getDungeonLevel
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderLookup
import net.minecraft.core.NonNullList
import net.minecraft.core.UUIDUtil
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.Packet
import net.minecraft.network.protocol.game.ClientGamePacketListener
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.ContainerHelper
import net.minecraft.world.entity.EntityReference
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.storage.ValueInput
import net.minecraft.world.level.storage.ValueOutput
import kotlin.random.Random

private val TITLE = Component.translatable("container.mcendgame.dungeon_device.title")
private const val PORTALS_KEY = "portals"

class DungeonDeviceBlockEntity(
    blockPos: BlockPos,
    blockState: BlockState,
) : BlockEntity(CustomBlockEntityTypes.DUNGEON_DEVICE, blockPos, blockState), ExtendedMenuProvider<DungeonDevicePayload>, ImplementedInventory {
    private val inventory = NonNullList.withSize(DungeonDeviceSettings.INVENTORY_SIZE, ItemStack.EMPTY)

    private var portals: MutableSet<EntityReference<PortalEntity>> = mutableSetOf()
    var animationTime = 0.0F
    var animationSpeed = 1.0F

    fun setPortals(portals: MutableSet<EntityReference<PortalEntity>>) {
        this.portals = portals
        setChanged()
        getLevel()?.sendBlockUpdated(blockPos, blockState, blockState, 3)
    }

    override fun getItems(): NonNullList<ItemStack> = inventory

    override fun createMenu(syncId: Int, playerInventory: Inventory, player: Player) = DungeonDeviceScreenHandler(syncId, playerInventory, this)

    override fun getDisplayName(): Component = TITLE

    override fun getScreenOpeningData(player: ServerPlayer): DungeonDevicePayload {
        val playerDungeonLevel = player.getDungeonLevel()
        return DungeonDevicePayload(worldPosition, level!!.dimension(), player.uuid, playerDungeonLevel)
    }

    override fun setChanged() = super.markDirty(level, worldPosition)

    override fun getUpdatePacket(): Packet<ClientGamePacketListener> = ClientboundBlockEntityDataPacket.create(this)

    override fun getUpdateTag(registries: HolderLookup.Provider): CompoundTag = saveWithoutMetadata(registries)

    override fun loadAdditional(view: ValueInput) {
        super.loadAdditional(view)
        ContainerHelper.loadAllItems(view, this.inventory)

        portals = view.read(PORTALS_KEY, UUIDUtil.CODEC.listOf())
            .map { list -> list.map { EntityReference.of<PortalEntity>(it) }.toMutableSet() }
            .orElseGet { mutableSetOf() }
    }

    override fun saveAdditional(view: ValueOutput) {
        super.saveAdditional(view)
        ContainerHelper.saveAllItems(view, this.inventory)

        view.store(PORTALS_KEY, UUIDUtil.CODEC.listOf(), portals.map { it.uuid })
    }

    fun tickClient() {
        val level = level ?: return
        if (level.gameTime % 10 == 5L) {
            animationSpeed = 1F + 0.2F * portals.count { it.getEntity(level, PortalEntity::class.java) != null }
        }
        animationTime += animationSpeed

        val activePortals = portals.mapNotNull { it.getEntity(level, PortalEntity::class.java) }
        activePortals.forEach { portal ->
            if (level.gameTime % 5 != 0L) return@forEach

            level.addParticle(
                DungeonDevicePortalParticleEffect(portal.uuid, 50),
                worldPosition.x + 0.5,
                worldPosition.y + 0.5,
                worldPosition.z + 0.5,
                0.0,
                0.0,
                0.0,
            )
        }
    }

    fun tickServer() {
        val level = level ?: return
        if (level.gameTime % 10 != 5L) return

        val currentState = blockState
        val activePortalCount = portals.count { it.getEntity(level, PortalEntity::class.java) != null }
        if (currentState.getValue(DungeonDeviceBlock.ACTIVE_PORTALS) == activePortalCount) return

        level.setBlock(worldPosition, currentState.setValue(DungeonDeviceBlock.ACTIVE_PORTALS, activePortalCount), 3)
    }
}