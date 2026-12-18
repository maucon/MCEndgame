package de.fuballer.mcendgame.client.component.screen

import com.mojang.logging.LogUtils
import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.DungeonDeviceScreenHandler
import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.networking.DungeonDeviceTrainingPayload
import de.fuballer.mcendgame.main.component.block.blocks.dungeon_device.networking.UpdateDungeonLevelPayload
import de.fuballer.mcendgame.main.component.custom_attribute.data.CustomAttribute
import de.fuballer.mcendgame.main.component.dungeon.enemy.EnemyLevelScalingSettings
import de.fuballer.mcendgame.main.component.dungeon.level.DungeonLevelSettings
import de.fuballer.mcendgame.main.component.dungeon.tree.DungeonTreeCommand
import de.fuballer.mcendgame.main.component.item_filter.ItemFilterCommand
import de.fuballer.mcendgame.main.component.killer.KillerCommand
import de.fuballer.mcendgame.main.component.totem.TotemCommand
import de.fuballer.mcendgame.main.messaging.misc.GetCustomAttributesTextsCommand
import de.fuballer.mcendgame.main.util.minecraft.IdentifierUtil
import de.maucon.mauconframework.command.CommandGateway
import net.fabricmc.api.EnvType
import net.fabricmc.api.Environment
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.gui.components.*
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.player.Inventory
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

private val TEXTURE = IdentifierUtil.default("textures/gui/container/dungeon_device.png")
private val VANILLA_SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot")

private val OPEN_DUNGEON_BUTTON_TEXT = Component.translatable("container.mcendgame.dungeon_device.open")

private val LEVEL_INCREASE_TEXT = Component.literal("+")
private val LEVEL_INCREASE_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_increase_tooltip")
private const val LEVEL_INCREASE_LIMIT_TOOLTIP_KEY = "container.mcendgame.dungeon_device.level_increase_tooltip_limit"
private val LEVEL_DECREASE_TEXT = Component.literal("-")
private val LEVEL_DECREASE_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_decrease_tooltip")
private val LEVEL_DECREASE_ABOVE_INCREASE_LIMIT_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_decrease_above_increase_limit_tooltip")
    .withStyle { style -> style.withBold(false).withColor(ChatFormatting.RED) }
private val LEVEL_LOCK_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_lock_tooltip")
private val LEVEL_UNLOCK_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_unlock_tooltip")
private val LEVEL_LOCK_EXPLANATION_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_lock_explanation_tooltip")
private val LEVEL_UNLOCK_EXPLANATION_TOOLTIP = Component.translatable("container.mcendgame.dungeon_device.level_unlock_explanation_tooltip")
private val PROGRESS_TEXTURE = IdentifierUtil.default("textures/gui/sprites/dungeon_device/progress.png")

private const val GUI_WIDTH = 208
private const val GUI_HEIGHT = 196

private const val LEVEL_BUTTONS_X_OFFSET = 104
private const val LEVEL_BUTTONS_Y_OFFSET = 34
private const val LEVEL_BUTTONS_SIZE = 14
private const val LEVEL_BUTTONS_Y_SPACING = 2

private const val LEVEL_TEXT_X_OFFSET = 124
private const val LEVEL_TEXT_Y_OFFSET = 36
private const val PROGRESS_X_OFFSET = 124
private const val PROGRESS_Y_OFFSET = 50
private const val PROGRESS_WIDTH = 30
private const val PROGRESS_HEIGHT = 10

private const val OPEN_BUTTON_X_OFFSET = 124
private const val OPEN_BUTTON_Y_OFFSET = 68
private const val OPEN_BUTTON_WIDTH = 66
private const val OPEN_BUTTON_HEIGHT = 16

private const val INVENTORY_LABEL_X = 30
private const val INVENTORY_LABEL_Y = 98

private const val TEXT_COLOR = 0xFFFFE4DF.toInt()
private const val GOLD_TEXT_COLOR = 0xFFFFD245.toInt()
private const val GOLD_HIGHLIGHT_TEXT_COLOR = 0xFFFFF388.toInt()
private const val DISABLED_TEXT_COLOR = 0xFF77737B.toInt()

private val ATTRIBUTE_PANEL_TEXTURE = IdentifierUtil.default("textures/gui/container/dungeon_device_attribute_panel.png")
private val ENEMY_ATTRIBUTES_TEXT = Component.translatable("container.mcendgame.dungeon_device.enemy_attributes")
private val BOSS_ATTRIBUTES_TEXT = Component.translatable("container.mcendgame.dungeon_device.boss_attributes")
private val BANDIT_ATTRIBUTES_TEXT = Component.translatable("container.mcendgame.dungeon_device.bandit_attributes")
private const val ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH = 4
private const val ATTRIBUTE_PANEL_MAX_WIDTH = 150
private const val ATTRIBUTE_HEADER_WIDGET_HEIGHT = 10
private const val ATTRIBUTE_TEXT_WIDGET_SCALE = 0.75f
private const val ATTRIBUTE_TEXT_WIDGET_HEIGHT = 10
private const val ATTRIBUTE_TEXT_WIDGET_Y_OFFSET = 10

private const val SHOW_ATTRIBUTES_BUTTON_WIDTH = 10
private const val SHOW_ATTRIBUTES_BUTTON_HEIGHT = 20
private val SHOW_ATTRIBUTES_BUTTON_TEXT = Component.literal(">")
private val HIDE_ATTRIBUTES_BUTTON_TEXT = Component.literal("<")

private const val COMMAND_BUTTONS_SIZE = 22
private const val COMMAND_BUTTONS_OFFSET = 2
private const val COMMAND_BUTTONS_Y_OFFSET = 6
private val DUNGEON_TREE_BUTTON_TEXTURES = WidgetSprites(IdentifierUtil.default("dungeon_device/dungeon_tree"), IdentifierUtil.default("dungeon_device/dungeon_tree_highlighted"))
private val DUNGEON_TREE_BUTTON_TOOLTIP_TEXT = Component.translatable("container.mcendgame.dungeon_device.dungeon_tree_tooltip")
private val TOTEMS_BUTTON_TEXTURES = WidgetSprites(IdentifierUtil.default("dungeon_device/totems"), IdentifierUtil.default("dungeon_device/totems_highlighted"))
private val TOTEMS_BUTTON_TOOLTIP_TEXT = Component.translatable("container.mcendgame.dungeon_device.totems_tooltip")
private val FILTER_BUTTON_TEXTURES = WidgetSprites(IdentifierUtil.default("dungeon_device/filter"), IdentifierUtil.default("dungeon_device/filter_highlighted"))
private val FILTER_BUTTON_TOOLTIP_TEXT = Component.translatable("container.mcendgame.dungeon_device.filter_tooltip")
private val KILLER_BUTTON_TEXTURES = WidgetSprites(IdentifierUtil.default("dungeon_device/killer"), IdentifierUtil.default("dungeon_device/killer_highlighted"))
private val KILLER_BUTTON_TOOLTIP_TEXT = Component.translatable("container.mcendgame.dungeon_device.killer_tooltip")
private val TRAINING_BUTTON_TEXTURES = WidgetSprites(IdentifierUtil.default("dungeon_device/training"), IdentifierUtil.default("dungeon_device/training_highlighted"))
private val TRAINING_BUTTON_TOOLTIP_TEXT = Component.translatable("container.mcendgame.dungeon_device.training_tooltip")

private data class ButtonSprite(val u: Int, val v: Int, val width: Int, val height: Int)

private data class ButtonBackground(
    val normal: ButtonSprite,
    val highlighted: ButtonSprite,
    val disabled: ButtonSprite = normal,
)

// Button backgrounds live in the unused bottom part of the Dungeon Device texture.
private val SMALL_BUTTON_BACKGROUND = ButtonBackground(
    normal = ButtonSprite(0, 196, 14, 14),
    highlighted = ButtonSprite(14, 196, 14, 14),
    disabled = ButtonSprite(28, 196, 14, 14),
)
private val WIDE_BUTTON_BACKGROUND = ButtonBackground(
    normal = ButtonSprite(0, 212, 66, 16),
    highlighted = ButtonSprite(66, 212, 66, 16),
    disabled = ButtonSprite(0, 230, 66, 16),
)
private val ATTRIBUTES_TOGGLE_BACKGROUND = ButtonBackground(
    normal = ButtonSprite(44, 196, 10, 20),
    highlighted = ButtonSprite(54, 196, 10, 20),
)

/**
 * The default Minecraft button look is a little too plain next to the Dungeon Device's
 * stone-and-violet frame. This button keeps all of the vanilla Button behaviour (focus,
 * narration, tooltips, press handling) but paints the textured frame and icon from the
 * device's own GUI sheet.
 */
@Environment(EnvType.CLIENT)
private class DungeonDeviceButton(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
    message: Component,
    onPress: Button.OnPress,
    private val background: ButtonBackground,
    private val labelColor: Int = TEXT_COLOR,
    private val highlightedLabelColor: Int = GOLD_HIGHLIGHT_TEXT_COLOR,
    private val uppercaseLabel: Boolean = false,
    private val iconRenderer: ((GuiGraphicsExtractor, Int, Int, Boolean, Boolean) -> Unit)? = null,
) : Button(x, y, width, height, message, onPress, Button.CreateNarration { narration -> narration.get() }) {
    override fun extractContents(graphics: GuiGraphicsExtractor) {
        val highlighted = isHighlighted
        val sprite = when {
            !active -> background.disabled
            highlighted -> background.highlighted
            else -> background.normal
        }

        graphics.blit(
            GuiPipeline.TEXTURED,
            TEXTURE,
            this.x,
            this.y,
            sprite.u.toFloat(),
            sprite.v.toFloat(),
            sprite.width,
            sprite.height,
            256,
            256,
        )

        val color = when {
            !active -> DISABLED_TEXT_COLOR
            highlighted -> highlightedLabelColor
            else -> labelColor
        }

        if (iconRenderer != null) {
            iconRenderer(
                graphics,
                this.x + this.width / 2,
                this.y + this.height / 2,
                active,
                highlighted,
            )
            return
        }

        val text = if (uppercaseLabel) {
            Component.literal(this.message.string.uppercase(Locale.ROOT))
        } else {
            this.message
        }
        val font = Minecraft.getInstance().font
        graphics.text(
            font,
            text,
            this.x + (this.width - font.width(text)) / 2,
            this.y + (this.height - 8) / 2,
            color,
            true,
        )
    }
}

private fun renderPlusIcon(graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int, active: Boolean, highlighted: Boolean) {
    val color = when {
        !active -> DISABLED_TEXT_COLOR
        highlighted -> GOLD_HIGHLIGHT_TEXT_COLOR
        else -> TEXT_COLOR
    }
    graphics.fill(centerX - 4, centerY - 1, centerX + 4, centerY + 1, color)
    graphics.fill(centerX - 1, centerY - 4, centerX + 1, centerY + 4, color)
}

private fun renderMinusIcon(graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int, active: Boolean, highlighted: Boolean) {
    val color = when {
        !active -> DISABLED_TEXT_COLOR
        highlighted -> GOLD_HIGHLIGHT_TEXT_COLOR
        else -> TEXT_COLOR
    }
    graphics.fill(centerX - 4, centerY - 1, centerX + 4, centerY + 1, color)
}

private val LOCKED_ICON = arrayOf(
    "....kkk....",
    "...kGGGk...",
    "..kG...Gk..",
    "..kG...Gk..",
    "..kG...Gk..",
    ".kkkkkkkkk.",
    ".kBBBBBBBk.",
    ".kBBBbBBBk.",
    ".kBBBbBBBk.",
    ".kBBBBBBBk.",
    "..kkkkkkk..",
)

private val UNLOCKED_ICON = arrayOf(
    "....kkk....",
    "...kGGGk...",
    "..kG..kk...",
    "..kG.......",
    "..kG.......",
    ".kkkkkkkkk.",
    ".kBBBBBBBk.",
    ".kBBBbBBBk.",
    ".kBBBbBBBk.",
    ".kBBBBBBBk.",
    "..kkkkkkk..",
)

private fun renderLockIcon(
    graphics: GuiGraphicsExtractor,
    centerX: Int,
    centerY: Int,
    locked: Boolean,
    active: Boolean,
    highlighted: Boolean,
) {
    val rows = if (locked) LOCKED_ICON else UNLOCKED_ICON
    val outline = if (active) 0xFF0C0916.toInt() else 0xFF3C3232.toInt()
    val body = when {
        !active -> 0xFF4D494D.toInt()
        highlighted -> GOLD_HIGHLIGHT_TEXT_COLOR
        else -> GOLD_TEXT_COLOR
    }
    val shackle = when {
        !active -> 0xFF5A575A.toInt()
        highlighted -> TEXT_COLOR
        else -> GOLD_TEXT_COLOR
    }

    val startX = centerX - 5
    val startY = centerY - 5
    for ((rowIndex, row) in rows.withIndex()) {
        for ((columnIndex, pixel) in row.withIndex()) {
            val color = when (pixel) {
                'k' -> outline
                'G' -> shackle
                'B' -> body
                'b' -> outline
                else -> continue
            }
            val x = startX + columnIndex
            val y = startY + rowIndex
            graphics.fill(x, y, x + 1, y + 1, color)
        }
    }
}

@Environment(EnvType.CLIENT)
class DungeonDeviceScreen(
    handler: DungeonDeviceScreenHandler,
    private val inventory: Inventory,
    title: Component,
) : AbstractContainerScreen<DungeonDeviceScreenHandler>(handler, inventory, title, GUI_WIDTH, GUI_HEIGHT) {
    private val log = LogUtils.getLogger()
    private var showLevelAttributes = false
    private var levelScalingTextWidgets = mutableListOf<StringWidget>()

    val playerDungeonLevel = handler.payload.playerDungeonLevel

    private val createDungeonButton = DungeonDeviceButton(
        x = 0,
        y = 0,
        width = OPEN_BUTTON_WIDTH,
        height = OPEN_BUTTON_HEIGHT,
        message = OPEN_DUNGEON_BUTTON_TEXT,
        onPress = ::onCreateDungeonButtonPress,
        background = WIDE_BUTTON_BACKGROUND,
        labelColor = GOLD_TEXT_COLOR,
        highlightedLabelColor = GOLD_HIGHLIGHT_TEXT_COLOR,
        uppercaseLabel = true,
    )

    private lateinit var increaseLevelButton: Button
    private lateinit var decreaseLevelButton: Button
    private lateinit var lockLevelButton: Button

    override fun init() {
        super.init()

        val basePanelX = leftPos
        val basePanelY = topPos

        createDungeonButton.setPosition(basePanelX + OPEN_BUTTON_X_OFFSET, basePanelY + OPEN_BUTTON_Y_OFFSET)
        addRenderableWidget(createDungeonButton)

        val levelButtonsX = basePanelX + LEVEL_BUTTONS_X_OFFSET
        val plusButtonY = basePanelY + LEVEL_BUTTONS_Y_OFFSET
        val minusButtonY = plusButtonY + LEVEL_BUTTONS_SIZE + LEVEL_BUTTONS_Y_SPACING
        val lockButtonY = minusButtonY + LEVEL_BUTTONS_SIZE + LEVEL_BUTTONS_Y_SPACING

        increaseLevelButton = DungeonDeviceButton(
            x = levelButtonsX,
            y = plusButtonY,
            width = LEVEL_BUTTONS_SIZE,
            height = LEVEL_BUTTONS_SIZE,
            message = LEVEL_INCREASE_TEXT,
            onPress = {
                playerDungeonLevel.level = min(playerDungeonLevel.level + 1, DungeonLevelSettings.getClientSetLevelLimit(playerDungeonLevel.highestReached))
                playerDungeonLevel.levelProgress = 0
                updateDungeonLevel()
            },
            background = SMALL_BUTTON_BACKGROUND,
            iconRenderer = ::renderPlusIcon,
        )

        decreaseLevelButton = DungeonDeviceButton(
            x = levelButtonsX,
            y = minusButtonY,
            width = LEVEL_BUTTONS_SIZE,
            height = LEVEL_BUTTONS_SIZE,
            message = LEVEL_DECREASE_TEXT,
            onPress = {
                playerDungeonLevel.level = max(playerDungeonLevel.level - 1, 1)
                playerDungeonLevel.levelProgress = 0
                updateDungeonLevel()
            },
            background = SMALL_BUTTON_BACKGROUND,
            iconRenderer = ::renderMinusIcon,
        )

        lockLevelButton = DungeonDeviceButton(
            x = levelButtonsX,
            y = lockButtonY,
            width = LEVEL_BUTTONS_SIZE,
            height = LEVEL_BUTTONS_SIZE,
            message = Component.empty(),
            onPress = {
                playerDungeonLevel.locked = !playerDungeonLevel.locked
                updateDungeonLevel()
            },
            background = SMALL_BUTTON_BACKGROUND,
            iconRenderer = { graphics, centerX, centerY, active, highlighted ->
                renderLockIcon(graphics, centerX, centerY, playerDungeonLevel.locked, active, highlighted)
            },
        )

        updateLevelButtons()

        addRenderableWidget(increaseLevelButton)
        addRenderableWidget(decreaseLevelButton)
        addRenderableWidget(lockLevelButton)

        addRenderableWidget(
            DungeonDeviceButton(
                x = getToggleButtonX(),
                y = (height - SHOW_ATTRIBUTES_BUTTON_HEIGHT) / 2,
                width = SHOW_ATTRIBUTES_BUTTON_WIDTH,
                height = SHOW_ATTRIBUTES_BUTTON_HEIGHT,
                message = SHOW_ATTRIBUTES_BUTTON_TEXT,
                onPress = { toggleButton ->
                    showLevelAttributes = !showLevelAttributes
                    toggleButton.x = getToggleButtonX()
                    toggleButton.message = if (showLevelAttributes) HIDE_ATTRIBUTES_BUTTON_TEXT else SHOW_ATTRIBUTES_BUTTON_TEXT
                },
                background = ATTRIBUTES_TOGGLE_BACKGROUND,
                labelColor = TEXT_COLOR,
                highlightedLabelColor = GOLD_HIGHLIGHT_TEXT_COLOR,
            )
        )

        val commandButtonsX = basePanelX - COMMAND_BUTTONS_SIZE - COMMAND_BUTTONS_OFFSET
        val commandButtonsY = basePanelY + COMMAND_BUTTONS_Y_OFFSET
        val commandButtonStep = COMMAND_BUTTONS_SIZE + COMMAND_BUTTONS_OFFSET

        addRenderableWidget(
            ImageButton(
                commandButtonsX,
                commandButtonsY,
                COMMAND_BUTTONS_SIZE,
                COMMAND_BUTTONS_SIZE,
                DUNGEON_TREE_BUTTON_TEXTURES,
            ) { button ->
                Minecraft.getInstance().connection?.sendCommand(DungeonTreeCommand.NAME)
            }.apply { setTooltip(Tooltip.create(DUNGEON_TREE_BUTTON_TOOLTIP_TEXT)) }
        )
        addRenderableWidget(
            ImageButton(
                commandButtonsX,
                commandButtonsY + commandButtonStep,
                COMMAND_BUTTONS_SIZE,
                COMMAND_BUTTONS_SIZE,
                TOTEMS_BUTTON_TEXTURES,
            ) { button ->
                Minecraft.getInstance().connection?.sendCommand(TotemCommand.NAME)
            }.apply { setTooltip(Tooltip.create(TOTEMS_BUTTON_TOOLTIP_TEXT)) }
        )
        addRenderableWidget(
            ImageButton(
                commandButtonsX,
                commandButtonsY + 2 * commandButtonStep,
                COMMAND_BUTTONS_SIZE,
                COMMAND_BUTTONS_SIZE,
                FILTER_BUTTON_TEXTURES,
            ) { button ->
                Minecraft.getInstance().connection?.sendCommand(ItemFilterCommand.NAME)
            }.apply { setTooltip(Tooltip.create(FILTER_BUTTON_TOOLTIP_TEXT)) }
        )
        addRenderableWidget(
            ImageButton(
                commandButtonsX,
                commandButtonsY + 3 * commandButtonStep,
                COMMAND_BUTTONS_SIZE,
                COMMAND_BUTTONS_SIZE,
                KILLER_BUTTON_TEXTURES,
            ) { button ->
                Minecraft.getInstance().connection?.sendCommand(KillerCommand.NAME)
            }.apply { setTooltip(Tooltip.create(KILLER_BUTTON_TOOLTIP_TEXT)) }
        )
        addRenderableWidget(
            ImageButton(
                commandButtonsX,
                commandButtonsY + 4 * commandButtonStep,
                COMMAND_BUTTONS_SIZE,
                COMMAND_BUTTONS_SIZE,
                TRAINING_BUTTON_TEXTURES,
                ::onCreateTrainingDungeonButtonPress,
            ).apply { setTooltip(Tooltip.create(TRAINING_BUTTON_TOOLTIP_TEXT)) }
        )

        initLevelScalingDetails(playerDungeonLevel.level)
    }

    private fun updateDungeonLevel() {
        updateLevelButtons()
        initLevelScalingDetails(playerDungeonLevel.level)
        sendUpdateDungeonLevelPayload()
    }

    private fun updateLevelButtons() {
        val playerLevel = playerDungeonLevel.level
        val highestReached = playerDungeonLevel.highestReached
        val increaseLimit = DungeonLevelSettings.getClientSetLevelLimit(highestReached)

        // INCREASE BUTTON
        val increaseBlocked = playerLevel + 1 > increaseLimit
        val increaseTooltipText = LEVEL_INCREASE_TOOLTIP.copy()
        if (increaseBlocked) increaseTooltipText.append(Component.literal("\n"))
            .append(
                Component.translatable(
                    LEVEL_INCREASE_LIMIT_TOOLTIP_KEY,
                    increaseLimit,
                    (DungeonLevelSettings.CLIENT_SET_LEVEL_LIMIT_PERCENTAGE * 100).toInt(),
                    highestReached,
                ).withStyle { style -> style.withBold(false).withColor(ChatFormatting.DARK_GRAY) }
            )
        increaseLevelButton.setTooltip(Tooltip.create(increaseTooltipText))

        increaseLevelButton.active = !increaseBlocked

        // DECREASE BUTTON
        val decreaseTooltipText = LEVEL_DECREASE_TOOLTIP.copy()
        if (playerLevel > increaseLimit) decreaseTooltipText.append(Component.literal("\n"))
            .append(LEVEL_DECREASE_ABOVE_INCREASE_LIMIT_TOOLTIP.withStyle { style -> style.withBold(false).withColor(ChatFormatting.RED) })
        decreaseLevelButton.setTooltip(Tooltip.create(decreaseTooltipText))

        decreaseLevelButton.active = playerLevel > 1

        // LOCK BUTTON
        val locked = playerDungeonLevel.locked
        lockLevelButton.message = if (locked) LEVEL_UNLOCK_TOOLTIP else LEVEL_LOCK_TOOLTIP

        val lockTooltipText = if (locked) LEVEL_UNLOCK_TOOLTIP.copy() else LEVEL_LOCK_TOOLTIP.copy()
        val lockExplanationText = if (locked) LEVEL_UNLOCK_EXPLANATION_TOOLTIP else LEVEL_LOCK_EXPLANATION_TOOLTIP
        lockTooltipText.append("\n").append(lockExplanationText.withStyle { style -> style.withBold(false).withColor(ChatFormatting.DARK_GRAY) })
        lockLevelButton.setTooltip(Tooltip.create(lockTooltipText))
    }

    private fun getToggleButtonX(): Int {
        val hiddenX = (width + imageWidth) / 2
        if (!showLevelAttributes) return hiddenX
        return min(width - SHOW_ATTRIBUTES_BUTTON_WIDTH - 5, hiddenX + ATTRIBUTE_PANEL_MAX_WIDTH)
    }

    private fun initLevelScalingDetails(dungeonLevel: Int) {
        levelScalingTextWidgets = mutableListOf()

        val x = (width + imageWidth) / 2 + 6
        var y = (height - imageHeight) / 2 + 6
        val width = getLevelScalingTextWidgetWidth()

        val enemyAttributes = EnemyLevelScalingSettings.getEnemyLevelAttributes(dungeonLevel)
        if (enemyAttributes.isNotEmpty()) {
            y += initLevelScalingHeader(ENEMY_ATTRIBUTES_TEXT, x, y, width) + 3
            y += initLevelScalingAttributeTextsPart(enemyAttributes, x, y, width)
            y += 5
        }

        val bossAttributes = EnemyLevelScalingSettings.getBossLevelAttributes(dungeonLevel)
        if (bossAttributes.isNotEmpty()) {
            y += initLevelScalingHeader(BOSS_ATTRIBUTES_TEXT, x, y, width) + 3
            y += initLevelScalingAttributeTextsPart(bossAttributes, x, y, width)
            y += 5
        }

        val banditAttributes = EnemyLevelScalingSettings.getBanditLevelAttributes(dungeonLevel)
        if (banditAttributes.isNotEmpty()) {
            y += initLevelScalingHeader(BANDIT_ATTRIBUTES_TEXT, x, y, width) + 3
            y += initLevelScalingAttributeTextsPart(banditAttributes, x, y, width)
            y += 5
        }
    }

    private fun getLevelScalingTextWidgetWidth(): Int {
        val xStart = (width + imageWidth) / 2 + 5
        val widgetWidth = ((width - SHOW_ATTRIBUTES_BUTTON_WIDTH - 10) - xStart)
        return min(widgetWidth, ATTRIBUTE_PANEL_MAX_WIDTH - 10)
    }

    private fun initLevelScalingHeader(
        text: Component,
        x: Int,
        y: Int,
        width: Int,
    ): Int {
        levelScalingTextWidgets.add(
            ScalableTextWidget(x, y, width, ATTRIBUTE_HEADER_WIDGET_HEIGHT, text, font, 1f)
        )
        return ATTRIBUTE_HEADER_WIDGET_HEIGHT
    }

    private fun initLevelScalingAttributeTextsPart(
        attributes: List<CustomAttribute>,
        xStart: Int,
        yStart: Int,
        width: Int,
    ): Int {
        if (attributes.isEmpty()) return 0

        val attributeTextCommand = GetCustomAttributesTextsCommand(attributes)
        val cmd = CommandGateway.apply(attributeTextCommand)

        val widgetWidth = (width / ATTRIBUTE_TEXT_WIDGET_SCALE).toInt()

        for ((index, text) in cmd.texts.withIndex()) {
            levelScalingTextWidgets.add(
                ScalableTextWidget(
                    xStart,
                    yStart + index * ATTRIBUTE_TEXT_WIDGET_Y_OFFSET,
                    widgetWidth,
                    ATTRIBUTE_TEXT_WIDGET_HEIGHT,
                    text,
                    font,
                    ATTRIBUTE_TEXT_WIDGET_SCALE
                )
            )
        }

        return (attributes.size - 1) * ATTRIBUTE_TEXT_WIDGET_Y_OFFSET + ceil(ATTRIBUTE_TEXT_WIDGET_HEIGHT * ATTRIBUTE_TEXT_WIDGET_SCALE).toInt()
    }

    override fun extractLabels(graphics: GuiGraphicsExtractor) {
        // Vanilla screen-name styling: default font, normal case, regular weight, no shadow.
        // The labels stay light because this screen's background is dark.
        graphics.text(
            font,
            title,
            (imageWidth - font.width(title)) / 2,
            11,
            TEXT_COLOR,
            false,
        )
        graphics.text(font, playerInventoryTitle, INVENTORY_LABEL_X, INVENTORY_LABEL_Y, TEXT_COLOR, false)
    }

    override fun extractSlots(graphics: GuiGraphicsExtractor) {
        // Use Minecraft's real slot sprite and offset it exactly like SlotWidget does.
        // Slot.x/y are item coordinates, while the 18x18 slot frame starts one pixel earlier.
        menu.slots.forEach { slot ->
            graphics.blitSprite(
                GuiPipeline.TEXTURED,
                VANILLA_SLOT_SPRITE,
                leftPos + slot.x - 1,
                topPos + slot.y - 1,
                18,
                18,
            )
        }
        super.extractSlots(graphics)
    }

    override fun extractContents(graphics: GuiGraphicsExtractor) {
        super.extractContents(graphics)
        if (showLevelAttributes) renderAttributesPanel(graphics)

        val levelText = Component.translatable(
            "text.mcendgame.dungeon.device.level",
            playerDungeonLevel.level
        ).withStyle(ChatFormatting.BOLD)
        val displayLevelText = Component.literal(levelText.string.uppercase(Locale.ROOT))
        graphics.text(
            font,
            displayLevelText,
            leftPos + LEVEL_TEXT_X_OFFSET,
            topPos + LEVEL_TEXT_Y_OFFSET,
            TEXT_COLOR,
            true,
        )

        val progressScreenRect = getProgressScreenRect()
        graphics.blit(
            GuiPipeline.TEXTURED,
            PROGRESS_TEXTURE,
            progressScreenRect.left(), progressScreenRect.top(),
            0F, 10F * playerDungeonLevel.levelProgress,
            progressScreenRect.width, progressScreenRect.height,
            30, 30,
        )

        extractProgressTooltip(graphics)
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor) {
        extractTransparentBackground(graphics)

        graphics.blit(
            GuiPipeline.TEXTURED,
            TEXTURE,
            leftPos,
            topPos,
            0.0f,
            0.0f,
            imageWidth,
            imageHeight,
            256,
            256
        )
    }

    private fun extractProgressTooltip(graphics: GuiGraphicsExtractor) {
        val mouseX = graphics.mouseX()
        val mouseY = graphics.mouseY()
        val progressScreenRect = getProgressScreenRect()
        if (mouseX < progressScreenRect.left() || mouseX > progressScreenRect.right() ||
            mouseY < progressScreenRect.top() || mouseY > progressScreenRect.bottom()
        ) return
        graphics.setTooltipForNextFrame(
            this.font,
            Component.translatable(
                "container.mcendgame.dungeon_device.progress_tooltip",
                playerDungeonLevel.levelProgress,
                DungeonLevelSettings.LEVEL_INCREASE_THRESHOLD
            ),
            mouseX,
            mouseY,
        )
    }

    private fun getProgressScreenRect() = ScreenRectangle(
        leftPos + PROGRESS_X_OFFSET,
        topPos + PROGRESS_Y_OFFSET,
        PROGRESS_WIDTH,
        PROGRESS_HEIGHT,
    )

    private fun renderAttributesPanel(graphics: GuiGraphicsExtractor) {
        val x1 = (width + imageWidth) / 2
        val y1 = (height - imageHeight) / 2
        var x2 = width - SHOW_ATTRIBUTES_BUTTON_WIDTH - 5

        val w = min(x2 - x1, ATTRIBUTE_PANEL_MAX_WIDTH)
        x2 = x1 + w

        graphics.blit(
            GuiPipeline.TEXTURED,
            ATTRIBUTE_PANEL_TEXTURE,
            x1,
            y1,
            0f,
            0f,
            ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH,
            imageHeight,
            256,
            256
        )

        graphics.blit(
            GuiPipeline.TEXTURED,
            ATTRIBUTE_PANEL_TEXTURE,
            x1 + ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH,
            y1,
            ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH.toFloat(),
            0f,
            w - 2 * ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH,
            imageHeight,
            256,
            256
        )

        graphics.blit(
            GuiPipeline.TEXTURED,
            ATTRIBUTE_PANEL_TEXTURE,
            x2 - ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH,
            y1,
            176f - ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH,
            0f,
            ATTRIBUTE_PANEL_TEXTURE_EDGE_WIDTH,
            imageHeight,
            256,
            256
        )

        levelScalingTextWidgets.forEach { it.extractWidgetRenderState(graphics) }
    }

    private fun onCreateDungeonButtonPress(button: Button) {
        ClientPlayNetworking.send(menu.payload)
        onClose()
        log.info("You opened a dungeon")
    }

    private fun onCreateTrainingDungeonButtonPress(button: Button) {
        val payload = DungeonDeviceTrainingPayload.from(menu.payload)
        ClientPlayNetworking.send(payload)
        onClose()
        log.info("You opened a training dungeon")
    }

    private fun sendUpdateDungeonLevelPayload() {
        val payload = UpdateDungeonLevelPayload(inventory.player.uuid, playerDungeonLevel)
        ClientPlayNetworking.send(payload)
    }
}
