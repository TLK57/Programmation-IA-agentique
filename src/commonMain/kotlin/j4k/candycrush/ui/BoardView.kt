package j4k.candycrush.ui

import com.soywiz.korge.view.Container
import com.soywiz.korge.view.Image
import com.soywiz.korge.view.image
import com.soywiz.korge.view.position
import com.soywiz.korge.view.roundRect
import com.soywiz.korge.view.scale
import com.soywiz.korim.color.RGBA
import j4k.candycrush.math.PositionGrid
import j4k.candycrush.math.PositionGrid.Position
import j4k.candycrush.model.GameField

/** Affichage de la grille : un panneau clair et un bonbon par case. */
class BoardView(private val assets: GameAssets, val positionGrid: PositionGrid) : Container() {

    private val candiesLayer = Container()

    init {
        addPanel()
        addChild(candiesLayer)
    }

    /** Redessine tous les bonbons de [field]. */
    fun showField(field: GameField) {
        candiesLayer.removeChildren()
        for (row in 0 until field.rowSize) {
            for (column in 0 until field.columnsSize) {
                createCandy(field, Position(column, row))
            }
        }
    }

    /** Centre de la case [position], en pixels. */
    fun cellCenter(position: Position): Pair<Double, Double> {
        val corner = positionGrid.getPosition(position.column, position.row)
        val half = positionGrid.tileSize / 2.0
        return corner.x + half to corner.y + half
    }

    private fun createCandy(field: GameField, position: Position): Image? {
        val slice = assets.candies[field[position]] ?: return null
        val (centerX, centerY) = cellCenter(position)
        val scale = positionGrid.tileSize * ScreenLayout.CANDY_SCALE_IN_CELL / GameAssets.CANDY_SHEET_CELL
        return candiesLayer.image(slice, anchorX = 0.5, anchorY = 0.5)
            .scale(scale)
            .position(centerX, centerY)
    }

    private fun addPanel() {
        val padding = ScreenLayout.BOARD_PANEL_PADDING
        val width = positionGrid.columns * positionGrid.tileSize + 2 * padding
        val height = positionGrid.rows * positionGrid.tileSize + 2 * padding
        roundRect(width, height, PANEL_CORNER_RADIUS, PANEL_CORNER_RADIUS, PANEL_COLOR)
            .position(positionGrid.x - padding, positionGrid.y - padding)
    }

    private companion object {
        const val PANEL_CORNER_RADIUS = 40.0
        val PANEL_COLOR = RGBA(255, 255, 255, 160)
    }
}
