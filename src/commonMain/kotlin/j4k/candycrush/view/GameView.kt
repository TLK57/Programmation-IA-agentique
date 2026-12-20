package j4k.candycrush.view

import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Text
import com.soywiz.korge.view.alpha
import com.soywiz.korge.view.container
import com.soywiz.korge.view.image
import com.soywiz.korge.view.roundRect
import com.soywiz.korge.view.size
import com.soywiz.korge.view.text
import com.soywiz.korge.view.xy
import com.soywiz.korim.color.Colors
import com.soywiz.korim.text.TextAlignment
import j4k.candycrush.GameSession
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.model.Tile
import kotlin.math.min

/**
 * Construit et met à jour l'affichage principal du jeu (fond, bandeau supérieur et grille).
 */
class GameView(
    root: Container,
    private val session: GameSession,
    private val resources: GameResources
) {
    private val positionGrid: PositionGrid = createPositionGrid()
    private val candySize: Double = positionGrid.tileSize * CANDY_FILL_RATIO
    private val candyOffset: Double = (positionGrid.tileSize - candySize) / 2.0

    private val boardContainer: Container
    private val movesText: Text
    private val objectiveTexts: MutableMap<Tile, Text> = mutableMapOf()
    private val scoreText: Text

    init {
        root.image(resources.background).apply {
            size(VIRTUAL_WIDTH.toDouble(), VIRTUAL_HEIGHT.toDouble())
        }

        // Bandeau supérieur : coups restants puis objectifs à gauche
        var hudCursorX = HUD_LEFT_X
        root.image(resources.movesIcon).apply {
            size(HUD_ICON_SIZE, HUD_ICON_SIZE)
            xy(hudCursorX, HUD_ICON_Y)
        }
        movesText = root.text(
            text = session.movesLeft.toString(),
            textSize = HUD_COUNTER_FONT_SIZE,
            font = resources.smallFont,
            alignment = TextAlignment.TOP_CENTER
        ).apply {
            xy(hudCursorX + HUD_ICON_SIZE / 2.0, HUD_COUNTER_Y)
        }

        for (objective in session.level.objectives) {
            hudCursorX += HUD_ITEM_SPACING
            val sprite = resources.candySprites[objective.tile]
            if (sprite != null) {
                root.image(sprite).apply {
                    size(HUD_ICON_SIZE, HUD_ICON_SIZE)
                    xy(hudCursorX, HUD_ICON_Y)
                }
            }
            val objText = root.text(
                text = session.remainingObjective(objective.tile).toString(),
                textSize = HUD_COUNTER_FONT_SIZE,
                font = resources.smallFont,
                alignment = TextAlignment.TOP_CENTER
            ).apply {
                xy(hudCursorX + HUD_ICON_SIZE / 2.0, HUD_COUNTER_Y)
            }
            objectiveTexts[objective.tile] = objText
        }

        // Score en haut à droite
        scoreText = root.text(
            text = session.score.toString(),
            textSize = SCORE_FONT_SIZE,
            font = resources.largeFont,
            alignment = TextAlignment.TOP_RIGHT
        ).apply {
            xy(SCORE_RIGHT_X, SCORE_Y)
        }

        // Bouton de réglages en haut à droite
        root.image(resources.settingsNormal).apply {
            size(SETTINGS_ICON_SIZE, SETTINGS_ICON_SIZE)
            xy(VIRTUAL_WIDTH - SETTINGS_ICON_SIZE - SETTINGS_MARGIN, SETTINGS_MARGIN)
        }

        // Panneau translucide derrière la grille
        val gridWidth = (positionGrid.columns * positionGrid.tileSize).toDouble()
        val gridHeight = (positionGrid.rows * positionGrid.tileSize).toDouble()
        root.roundRect(
            width = gridWidth + BOARD_PANEL_PADDING * 2,
            height = gridHeight + BOARD_PANEL_PADDING * 2,
            rx = BOARD_PANEL_RADIUS,
            fill = Colors.WHITE
        ).apply {
            alpha(BOARD_PANEL_ALPHA)
            xy(positionGrid.x - BOARD_PANEL_PADDING, positionGrid.y - BOARD_PANEL_PADDING)
        }

        boardContainer = root.container()
        renderGrid()
        refreshHud()
    }

    /**
     * Reconstruit l'affichage des bonbons de la grille d'après l'état actuel du modèle.
     */
    fun renderGrid() {
        boardContainer.removeChildren()
        val field = session.level.field
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                val tile = field[column, row]
                val sprite = resources.candySprites[tile] ?: continue
                val cellOrigin = positionGrid.getPosition(column, row)
                boardContainer.image(sprite).apply {
                    size(candySize, candySize)
                    xy(cellOrigin.x + candyOffset, cellOrigin.y + candyOffset)
                }
            }
        }
    }

    /**
     * Met à jour les compteurs de coups, d'objectifs et le score total dans le bandeau supérieur.
     */
    fun refreshHud() {
        movesText.text = session.movesLeft.toString()
        for ((tile, textView) in objectiveTexts) {
            textView.text = session.remainingObjective(tile).toString()
        }
        scoreText.text = session.score.toString()
    }

    private fun createPositionGrid(): PositionGrid {
        val columns = session.level.field.columnsSize
        val rows = session.level.field.rowSize
        val maxTileWidth = (VIRTUAL_WIDTH - GRID_HORIZONTAL_MARGIN * 2) / columns
        val maxTileHeight = (VIRTUAL_HEIGHT - GRID_TOP_Y - GRID_BOTTOM_MARGIN) / rows
        val tileSize = min(maxTileWidth, maxTileHeight)
        val gridWidth = columns * tileSize
        val gridX = (VIRTUAL_WIDTH - gridWidth) / 2
        return PositionGrid(
            x = gridX,
            y = GRID_TOP_Y,
            columns = columns,
            rows = rows,
            tileSize = tileSize
        )
    }

    companion object {
        const val VIRTUAL_WIDTH = 810
        const val VIRTUAL_HEIGHT = 1440
        const val WINDOW_WIDTH = 540
        const val WINDOW_HEIGHT = 960
        const val WINDOW_TITLE = "Candy Crush"

        private const val GRID_TOP_Y = 250
        private const val GRID_HORIZONTAL_MARGIN = 60
        private const val GRID_BOTTOM_MARGIN = 60
        private const val CANDY_FILL_RATIO = 0.85

        private const val BOARD_PANEL_PADDING = 22.0
        private const val BOARD_PANEL_RADIUS = 38.0
        private const val BOARD_PANEL_ALPHA = 0.7

        private const val HUD_LEFT_X = 110.0
        private const val HUD_ICON_Y = 72.0
        private const val HUD_ICON_SIZE = 68.0
        private const val HUD_ITEM_SPACING = 110.0
        private const val HUD_COUNTER_Y = 142.0
        private const val HUD_COUNTER_FONT_SIZE = 44.0

        private const val SCORE_RIGHT_X = 640.0
        private const val SCORE_Y = 58.0
        private const val SCORE_FONT_SIZE = 72.0

        private const val SETTINGS_ICON_SIZE = 92.0
        private const val SETTINGS_MARGIN = 22.0
    }
}
