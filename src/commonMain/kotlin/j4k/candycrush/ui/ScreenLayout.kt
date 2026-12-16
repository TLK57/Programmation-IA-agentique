package j4k.candycrush.ui

import j4k.candycrush.math.PositionGrid
import kotlin.math.min

/** Dimensions et positions de l'écran, en résolution virtuelle (EF-33, EF-34). */
object ScreenLayout {
    /** Largeur de la fenêtre au lancement sur PC. */
    const val WINDOW_WIDTH = 540

    /** Hauteur de la fenêtre au lancement sur PC. */
    const val WINDOW_HEIGHT = 960

    /** Largeur de la résolution virtuelle. */
    const val VIRTUAL_WIDTH = 810

    /** Hauteur de la résolution virtuelle. */
    const val VIRTUAL_HEIGHT = 1440

    /** Haut de la grille. */
    const val GRID_TOP = 250

    /** Marge minimale à gauche et à droite de la grille. */
    private const val GRID_SIDE_MARGIN = 90

    /** Marge minimale sous la grille. */
    private const val GRID_BOTTOM_MARGIN = 90

    /** Part de la case occupée par un bonbon. */
    const val CANDY_SCALE_IN_CELL = 0.85

    /** Marge du panneau clair autour de la grille. */
    const val BOARD_PANEL_PADDING = 40.0

    /**
     * Grille de positions à l'écran pour une grille de [columns] × [rows] cases :
     * centrée horizontalement, commençant à [GRID_TOP], avec des cases carrées aussi grandes que possible.
     */
    fun positionGrid(columns: Int, rows: Int): PositionGrid {
        val maxWidth = (VIRTUAL_WIDTH - 2 * GRID_SIDE_MARGIN) / columns
        val maxHeight = (VIRTUAL_HEIGHT - GRID_TOP - GRID_BOTTOM_MARGIN) / rows
        val tileSize = min(maxWidth, maxHeight)
        val left = (VIRTUAL_WIDTH - tileSize * columns) / 2
        return PositionGrid(x = left, y = GRID_TOP, columns = columns, rows = rows, tileSize = tileSize)
    }
}
