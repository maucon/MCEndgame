package de.fuballer.mcendgame.main.component.block.blocks.dungeon_device
import de.fuballer.mcendgame.main.messaging.dungeon.DungeonDeviceBrokenEvent

import de.fuballer.mcendgame.main.component.block.CustomBlockEntityTypes
import de.maucon.mauconframework.event.EventGateway
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.RandomSource
import net.minecraft.world.Containers
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.BlockHitResult
import kotlin.random.Random

class DungeonDeviceBlock(
    settings: Properties
) : BaseEntityBlock(settings) {
    companion object {
        const val ID = "dungeon_device"

        val ACTIVE_PORTALS = IntegerProperty.create("active_portals", 0, 6)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(ACTIVE_PORTALS)
    }

    override fun useWithoutItem(state: BlockState, world: Level, pos: BlockPos, player: Player, hit: BlockHitResult): InteractionResult {
        if (!world.isClientSide) {
            val screenHandlerFactory = state.getMenuProvider(world, pos)
            player.openMenu(screenHandlerFactory)
        }

        return InteractionResult.SUCCESS
    }

    override fun affectNeighborsAfterRemoval(
        state: BlockState,
        world: ServerLevel,
        pos: BlockPos,
        moved: Boolean
    ) {
        if (!state.hasBlockEntity()) return

        val blockEntity = world.getBlockEntity(pos) ?: return
        val dungeonDeviceBlockEntity = blockEntity as? DungeonDeviceBlockEntity ?: return

        Containers.dropContents(world, pos, dungeonDeviceBlockEntity)
        world.updateNeighbourForOutputSignal(pos, this)
        super.affectNeighborsAfterRemoval(state, world, pos, moved)
    }

    override fun playerWillDestroy(world: Level, pos: BlockPos, state: BlockState, player: Player): BlockState {
        if (!world.isClientSide) {
            val blockEntity = world.getBlockEntity(pos)

            blockEntity?.also {
                val event = DungeonDeviceBrokenEvent(blockEntity)
                EventGateway.publish(event)
            }
        }
        return super.playerWillDestroy(world, pos, state, player)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity = DungeonDeviceBlockEntity(pos, state)

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        super.animateTick(state, level, pos, random)

        val activePortals = state.getValue(ACTIVE_PORTALS)
        val probabilityFactor = 1 + 0.15 * activePortals
        val volumeFactor = 1F + 0.05F * activePortals
        if (Random.nextDouble() < 0.1 * probabilityFactor) level.playLocalSound(pos, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0f * volumeFactor, 1.0f, false)
        if (Random.nextDouble() < 0.1 * probabilityFactor) level.playLocalSound(pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.25f * volumeFactor, 1.0f, false)
    }

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        type: BlockEntityType<T>,
    ): BlockEntityTicker<T>? {
        if (level.isClientSide) {
            return createTickerHelper(type, CustomBlockEntityTypes.DUNGEON_DEVICE) { _, _, _, device ->
                device.tickClient()
            }
        }

        return createTickerHelper(type, CustomBlockEntityTypes.DUNGEON_DEVICE) { _, _, _, device ->
            device.tickServer()
        }
    }
}