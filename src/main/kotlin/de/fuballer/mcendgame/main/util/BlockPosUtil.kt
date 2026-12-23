package de.fuballer.mcendgame.main.util

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

object BlockPosUtil {
    fun findEmptyAboveSolid(
        level: Level,
        startPos: BlockPos,
        steps: Int,
    ): List<BlockPos> {
        val squaredRadius = steps * steps

        val possiblePositions = mutableListOf<BlockPos>()

        var heads = listOf(startPos)
        val checkedPositions = mutableSetOf(startPos)
        while (heads.isNotEmpty()) {
            val newHeads = mutableListOf<BlockPos>()

            for (head in heads) {
                if (head.distSqr(startPos) > squaredRadius) continue

                val below = head.below()
                val belowState = level.getBlockState(below)
                if (belowState.isRedstoneConductor(level, below)) {
                    possiblePositions.add(head)
                }

                val neighbors = listOf(
                    head.north(),
                    head.south(),
                    head.east(),
                    head.west(),
                    head.above(),
                    head.below()
                )

                for (neighbor in neighbors) {
                    if (neighbor in checkedPositions) continue
                    checkedPositions.add(neighbor)

                    val state = level.getBlockState(neighbor)
                    val isEmpty = state.getCollisionShape(level, neighbor).isEmpty
                    if (isEmpty) newHeads.add(neighbor)
                }
            }

            heads = newHeads
        }

        return possiblePositions
    }

    // connected by solid blocks, non-air non-solid blocks are contained in list but are treated as empty for connections
    fun findConnected(
        level: Level,
        startPos: BlockPos,
        maxDistance: Double,
    ): List<BlockPos> {
        val squaredRadius = maxDistance * maxDistance

        val possiblePositions = mutableListOf<BlockPos>()

        var heads = listOf(startPos)
        val checkedPositions = mutableSetOf(startPos)
        while (heads.isNotEmpty()) {
            val newHeads = mutableListOf<BlockPos>()

            for (head in heads) {
                if (head.distSqr(startPos) > squaredRadius) continue

                val state = level.getBlockState(head)
                if (state.isAir) continue
                possiblePositions.add(head)
                if (state.getCollisionShape(level, head).isEmpty) continue

                val neighbors = listOf(
                    head.north(),
                    head.south(),
                    head.east(),
                    head.west(),
                    head.above(),
                    head.below()
                )

                for (neighbor in neighbors) {
                    if (neighbor in checkedPositions) continue
                    checkedPositions.add(neighbor)
                    newHeads.add(neighbor)
                }
            }

            heads = newHeads
        }

        return possiblePositions
    }

    /**
     * returns the absolute max y of the shape at the BlockPos
     * or null if the shape is empty
     */
    fun getHighestY(
        level: ServerLevel,
        pos: BlockPos,
    ): Double? {
        val state = level.getBlockState(pos)

        val shape = state.getCollisionShape(level, pos)
        if (shape.isEmpty) return null

        val worldShape = shape.move(pos.x.toDouble(), pos.y.toDouble(), pos.z.toDouble())

        return worldShape.max(Direction.Axis.Y)
    }

    /**
     * returns the y-coordinate of the first surface below the position
     * or null if no such surface exist
     *
     * using max y of block shapes (slab -> x.5, stair -> x.0)
     */
    fun getGroundY(
        level: ServerLevel,
        position: Vec3,
    ): Double? {
        var blockPos = BlockPos.containing(position)
        while (blockPos.y >= level.minY) {
            val groundY = getHighestY(level, blockPos)
            if (groundY != null && groundY <= position.y) return groundY

            blockPos = blockPos.below()
        }

        return null
    }
}