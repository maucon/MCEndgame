package de.fuballer.mcendgame.client.component.screen.dungeon_enhancement_tree

import de.fuballer.mcendgame.main.component.dungeon.tree.DungeonTreeSettings
import de.fuballer.mcendgame.main.component.dungeon.tree.PlayerDungeonTree
import de.fuballer.mcendgame.main.component.dungeon.tree.networking.DungeonTreeClickedPayload
import de.fuballer.mcendgame.main.component.dungeon.tree.node.DungeonTreeNode
import de.fuballer.mcendgame.main.component.dungeon.tree.node.NodeType
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.resources.sounds.SimpleSoundInstance
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvents
import net.minecraft.util.Mth
import java.util.*

class DungeonTreeScreen(
    var playerDungeonTree: PlayerDungeonTree,
    var levelDungeonTree: PlayerDungeonTree,
) : Screen(Component.empty()) {
    companion object {
        private val TITLE = Component.translatable("container.mcendgame.dungeon_tree.title")

        private val FRAME = IdentifierUtil.default("textures/gui/dungeon_tree/window.png")
        private val BACKGROUND: Identifier = IdentifierUtil.default("textures/gui/advancements/backgrounds/dungeon.png")

        private val NODE_START: Identifier = IdentifierUtil.default("dungeon_tree/start")
        private val NODE_SMALL_INACTIVE: Identifier = IdentifierUtil.default("dungeon_tree/small_inactive")
        private val NODE_SMALL_ACTIVE: Identifier = IdentifierUtil.default("dungeon_tree/small_active")
        private val NODE_BIG_INACTIVE: Identifier = IdentifierUtil.default("dungeon_tree/big_inactive")
        private val NODE_BIG_ACTIVE: Identifier = IdentifierUtil.default("dungeon_tree/big_active")
        private const val NODE_SIZE = 26
        private const val NODE_ICON_OFFSET = 5

        private val BIG_NODE_NAME_COLOR = ChatFormatting.DARK_PURPLE
        private val SMALL_NODE_NAME_COLOR = ChatFormatting.BLUE
        private val NODE_DESCRIPTION_COLOR = ChatFormatting.GRAY
        private val NODE_INFO_TEXT_COLOR = ChatFormatting.DARK_GRAY

        private const val POINTS_TEXT_COLOR = -1

        private const val WINDOW_WIDTH = 378
        private const val WINDOW_HEIGHT = 210

        private const val INSIDE_X = 9
        private const val INSIDE_Y = 18
        private const val INSIDE_WIDTH = 360
        private const val INSIDE_HEIGHT = 183
        private const val HALF_INSIDE_WIDTH = INSIDE_WIDTH / 2
        private const val HALF_INSIDE_HEIGHT = INSIDE_HEIGHT / 2

        private const val WINDOW_TITLE_X = 8
        private const val WINDOW_TITLE_Y = 6

        private const val POINTS_TEXT_PADDING = 5

        private const val BACKGROUND_TEXTURE_WIDTH = 512
        private const val BACKGROUND_TEXTURE_HEIGHT = 256

        private const val SCROLL_PADDING = 50.0

        private val LAYOUT = DungeonTreeSettings.LAYOUT
        private val MIN_SCROLL_X = -LAYOUT.maxX - SCROLL_PADDING
        private val MAX_SCROLL_X = -LAYOUT.minX + SCROLL_PADDING
        private val MIN_SCROLL_Y = -LAYOUT.maxY - SCROLL_PADDING
        private val MAX_SCROLL_Y = -LAYOUT.minY + SCROLL_PADDING
    }

    private var isScrolling = false

    private var scrollX = 0.0
    private var scrollY = 0.0

    private var leftPos: Int = 0
    private var topPos: Int = 0

    private var pointsText: String = "0 / 0"
    private var pointsX: Int = 0
    private var pointsY: Int = 0

    private var hovered: DungeonTreeNode? = null
    private var fade = 0f

    override fun init() {
        repositionElements()
    }

    override fun tick() {
        super.tick()

        val mouseX = minecraft.mouseHandler.getScaledXPos(minecraft.window).toInt()
        val mouseY = minecraft.mouseHandler.getScaledYPos(minecraft.window).toInt()

        var hovering = false
        hovered = null

        val x = (width - INSIDE_WIDTH) / 2
        val y = (height - INSIDE_HEIGHT) / 2
        if (mouseX in x..<x + INSIDE_WIDTH && mouseY in y..<y + INSIDE_HEIGHT) {
            val intScrollX = Mth.floor(scrollX)
            val intScrollY = Mth.floor(scrollY)

            hovered = LAYOUT.nodes.values.firstOrNull { isMouseOverNode(it, intScrollX, intScrollY, mouseX, mouseY) }
            if (hovered != null) hovering = true
        }

        fade = Math.clamp(fade + if (hovering) 0.1f else -0.1f, 0.0f, 0.3f)
    }

    private fun isMouseOverNode(
        node: DungeonTreeNode,
        scrollX: Int,
        scrollY: Int,
        mouseX: Int,
        mouseY: Int,
    ): Boolean {
        val x0 = width / 2 + scrollX + node.xPos - NODE_SIZE / 2
        val x1 = x0 + NODE_SIZE
        val y0 = height / 2 + scrollY + node.yPos - NODE_SIZE / 2
        val y1 = y0 + NODE_SIZE
        return mouseX in x0..x1 && mouseY in y0..y1
    }

    override fun repositionElements() {
        leftPos = (width - WINDOW_WIDTH) / 2
        topPos = (height - WINDOW_HEIGHT) / 2

        val usedPoints = playerDungeonTree.activeNodes.size
        val unlockedPoints = playerDungeonTree.unlockedPoints
        pointsText = "$usedPoints / $unlockedPoints"
        pointsX = leftPos + INSIDE_X + INSIDE_WIDTH - font.width(pointsText) - POINTS_TEXT_PADDING
        pointsY = topPos + INSIDE_Y + INSIDE_HEIGHT - font.lineHeight - POINTS_TEXT_PADDING
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor) {
        super.extractRenderState(graphics)

        val mouseX = minecraft.mouseHandler.getScaledXPos(minecraft.window).toInt()
        val mouseY = minecraft.mouseHandler.getScaledYPos(minecraft.window).toInt()

        graphics.nextStratum()
        extractInside(graphics)
        extractPointsText(graphics)
        graphics.nextStratum()
        extractWindow(graphics)
        extractTooltip(graphics, mouseX, mouseY)
    }

    private fun extractInside(graphics: GuiGraphicsExtractor) {
        val windowLeft = leftPos + INSIDE_X
        val windowTop = topPos + INSIDE_Y

        graphics.enableScissor(windowLeft, windowTop, windowLeft + INSIDE_WIDTH, windowTop + INSIDE_HEIGHT)
        graphics.pose().pushMatrix()
        graphics.pose().translate(windowLeft.toFloat(), windowTop.toFloat())

        val intScrollX = Mth.floor(scrollX)
        val intScrollY = Mth.floor(scrollY)
        val left = intScrollX % 16
        val top = intScrollY % 16

        for (x in -1..INSIDE_WIDTH / 16 + 1) {
            for (y in -1..INSIDE_HEIGHT / 16 + 1) {
                graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, left + 16 * x, top + 16 * y, 0.0F, 0.0F, 16, 16, 16, 16)
            }
        }

        extractNodes(graphics, intScrollX, intScrollY)

        graphics.pose().popMatrix()
        graphics.disableScissor()
    }

    private fun extractNodes(graphics: GuiGraphicsExtractor, xo: Int, yo: Int) {
        val xOffset = HALF_INSIDE_WIDTH + xo
        val yOffset = HALF_INSIDE_HEIGHT + yo

        extractConnections(graphics, xOffset, yOffset)

        LAYOUT.nodes.values.forEach { node ->
            extractNode(graphics, node, xOffset, yOffset)
        }
    }

    private fun extractConnections(
        graphics: GuiGraphicsExtractor,
        xOffset: Int,
        yOffset: Int,
    ) {
        LAYOUT.connections.forEach {
            val node1 = it.first
            val node2 = it.second
            val x1 = node1.xPos + xOffset
            val y1 = node1.yPos + yOffset
            val x2 = node2.xPos + xOffset
            val y2 = node2.yPos + yOffset

            val outerColor = if (hasLevelActive(node1) && hasLevelActive(node2)) -16721946 else -16777216
            val centerColor = if (hasPlayerActive(node1) && hasPlayerActive(node2)) -5601777 else -1

            if (x1 == x2) {
                graphics.verticalLine(x1 - 1, y1, y2, outerColor)
                graphics.verticalLine(x1 + 1, y1, y2, outerColor)
                graphics.verticalLine(x1, y1, y2, centerColor)
                return@forEach
            }

            if (y1 == y2) {
                graphics.horizontalLine(x1, x2, y1 - 1, outerColor)
                graphics.horizontalLine(x1, x2, y1 + 1, outerColor)
                graphics.horizontalLine(x1, x2, y1, centerColor)
                return@forEach
            }
        }
    }

    private fun extractNode(
        graphics: GuiGraphicsExtractor,
        node: DungeonTreeNode,
        xOffset: Int,
        yOffset: Int,
    ) {
        val active = hasPlayerActive(node)
        val template = node.template
        val sprite = when (template.type) {
            NodeType.START -> NODE_START
            NodeType.MINOR -> if (active) NODE_SMALL_ACTIVE else NODE_SMALL_INACTIVE
            NodeType.MAJOR -> if (active) NODE_BIG_ACTIVE else NODE_BIG_INACTIVE
        }

        val xPos = node.xPos + xOffset - NODE_SIZE / 2
        val yPos = node.yPos + yOffset - NODE_SIZE / 2

        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, xPos, yPos, NODE_SIZE, NODE_SIZE)
        graphics.fakeItem(template.stackProvider(), xPos + NODE_ICON_OFFSET, yPos + NODE_ICON_OFFSET)
    }

    private fun hasPlayerActive(node: DungeonTreeNode) = node == LAYOUT.start || playerDungeonTree.activeNodes.contains(node)

    private fun hasLevelActive(node: DungeonTreeNode) = node == LAYOUT.start || levelDungeonTree.activeNodes.contains(node)

    private fun extractPointsText(
        graphics: GuiGraphicsExtractor,
    ) {
        graphics.text(font, pointsText, pointsX, pointsY, POINTS_TEXT_COLOR, false)
    }

    private fun extractWindow(graphics: GuiGraphicsExtractor) {
        graphics.blit(GuiPipeline.TEXTURED, FRAME, leftPos, topPos, 0.0F, 0.0F, WINDOW_WIDTH, WINDOW_HEIGHT, BACKGROUND_TEXTURE_WIDTH, BACKGROUND_TEXTURE_HEIGHT)
        graphics.text(font, TITLE, leftPos + WINDOW_TITLE_X, topPos + WINDOW_TITLE_Y, -12566464, false)
    }

    private fun extractTooltip(
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
    ) {
        if (hovered == LAYOUT.start) return

        graphics.pose().pushMatrix()
        graphics.pose().translate((leftPos + INSIDE_X).toFloat(), (topPos + INSIDE_Y).toFloat())
        graphics.nextStratum()

        graphics.fill(0, 0, INSIDE_WIDTH, INSIDE_HEIGHT, Mth.floor(fade * 255.0f) shl 24)

        hovered?.also { extractTooltip(it, graphics, mouseX, mouseY) }

        graphics.pose().popMatrix()
    }

    private fun extractTooltip(
        node: DungeonTreeNode,
        graphics: GuiGraphicsExtractor,
        mouseX: Int,
        mouseY: Int,
    ) {
        graphics.enableScissor(0, 0, INSIDE_WIDTH, INSIDE_HEIGHT)

        val xOffset = HALF_INSIDE_WIDTH + Mth.floor(scrollX)
        val yOffset = HALF_INSIDE_HEIGHT + Mth.floor(scrollY)
        extractNode(graphics, node, xOffset, yOffset)

        graphics.disableScissor()

        val template = node.template
        val color = if (template.type == NodeType.MAJOR) BIG_NODE_NAME_COLOR else SMALL_NODE_NAME_COLOR
        val lore = listOf(template.displayName.copy().withStyle(color)) +
                template.description.map { line -> line.copy().withStyle(NODE_DESCRIPTION_COLOR) } +
                template.infoText.map { line -> line.copy().withStyle(NODE_INFO_TEXT_COLOR) }
        graphics.setTooltipForNextFrame(
            font,
            lore,
            Optional.empty(),
            mouseX,
            mouseY,
        )
    }

    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean {
        if (event.button() != 1) {
            isScrolling = false
            return false
        }

        if (!isScrolling) isScrolling = true
        else scroll(dx, dy)

        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        isScrolling = false
        return super.mouseReleased(event)
    }

    override fun mouseScrolled(x: Double, y: Double, scrollX: Double, scrollY: Double): Boolean {
        scroll(scrollX * 16.0, scrollY * 16.0)
        return true
    }

    private fun scroll(dx: Double, dy: Double) {
        scrollX = Math.clamp(scrollX + dx, MIN_SCROLL_X, MAX_SCROLL_X)
        scrollY = Math.clamp(scrollY + dy, MIN_SCROLL_Y, MAX_SCROLL_Y)
    }

    override fun mouseClicked(event: MouseButtonEvent, doubleClick: Boolean): Boolean {
        if (hovered == LAYOUT.start) return false
        val nodeId = hovered?.id ?: return false

        val payload = DungeonTreeClickedPayload(nodeId)
        ClientPlayNetworking.send(payload)

        val sound = SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f, 0.25f)
        Minecraft.getInstance().soundManager.play(sound)

        return true
    }

    fun updateTree(playerTree: PlayerDungeonTree, levelTree: PlayerDungeonTree) {
        playerDungeonTree = playerTree
        levelDungeonTree = levelTree
        repositionElements()
    }
}
