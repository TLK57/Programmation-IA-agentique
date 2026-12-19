package j4k.candycrush

import com.soywiz.korge.Korge

/** Point d'entrée du jeu Candy Crush. */
suspend fun main() = Korge(
    title = "Candy Crush",
    width = WINDOW_WIDTH,
    height = WINDOW_HEIGHT,
    virtualWidth = VIRTUAL_WIDTH,
    virtualHeight = VIRTUAL_HEIGHT
) {
    val resources = CandyResources.load()
    CandyCrushPresentation(this, resources).start()
}

internal const val VIRTUAL_WIDTH = 810
internal const val VIRTUAL_HEIGHT = 1440
private const val WINDOW_WIDTH = 540
private const val WINDOW_HEIGHT = 960
internal const val GRID_COLUMNS = 5
internal const val GRID_ROWS = 9
internal const val CELL_SIZE = 125
internal const val GRID_TOP = 265
internal const val CANDY_SCALE = 0.85
internal const val COMBO_TEXT_X = 570
internal const val COMBO_TEXT_Y = 110
internal const val COMBO_TEXT_SIZE = 64.0
internal const val CANDY_INSET = 0.075

internal fun tileX(column: Int): Double = column * CELL_SIZE + CELL_SIZE * CANDY_INSET

internal fun tileY(row: Number): Double = row.toDouble() * CELL_SIZE + CELL_SIZE * CANDY_INSET

internal fun gridPosition(x: Double, y: Double): j4k.candycrush.math.PositionGrid.Position =
    j4k.candycrush.math.PositionGrid.Position(
        kotlin.math.floor(x / CELL_SIZE).toInt(),
        kotlin.math.floor(y / CELL_SIZE).toInt()
    )
